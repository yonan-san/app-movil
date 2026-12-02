package com.agrosoft.app.data.actividades

import com.agrosoft.app.core.network.AgrosoftJson
import com.agrosoft.app.core.network.ApiCaller
import com.agrosoft.app.core.network.ApiResult
import com.agrosoft.app.core.sync.OutboxRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

/**
 * Actividades y evidencias con trabajo sin internet. Room es la fuente de verdad: todo lo que hace el
 * técnico se guarda primero en el teléfono, marcado como pendiente, y se envía por la cola cuando hay red.
 * Una actividad completada sin internet queda "completada, pendiente de sincronizar"; si el servidor
 * la rechaza, el manejador la devuelve a su estado anterior con el motivo.
 */
class ActividadesRepository(
    private val api: ActividadesApi,
    private val dao: ActividadesDao,
    private val outbox: OutboxRepository,
    private val files: EvidenceFiles,
    private val caller: ApiCaller,
    /** Usuario con la sesión abierta; nulo si no hay. */
    private val userId: () -> Int?,
    private val clock: () -> Long = System::currentTimeMillis,
) {

    fun observeByCultivo(cultivoId: Long): Flow<List<ActividadResumen>> {
        val uid = userId() ?: return flowOf(emptyList())
        return dao.observeByCultivo(cultivoId, uid).map { rows -> rows.map { it.toResumen() } }
    }

    fun observe(id: Long): Flow<ActividadResumen?> = dao.observe(id).map { it?.toResumen() }

    fun observeEvidences(actividadId: Long): Flow<List<EvidenciaResumen>> {
        val uid = userId() ?: return flowOf(emptyList())
        return dao.observeEvidences(actividadId, uid).map { rows -> rows.map { it.toResumen() } }
    }

    /** Cuántas actividades del usuario rechazó el servidor y siguen esperando que las corrija. */
    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeRejectedCount(): Flow<Int> {
        val uid = userId() ?: return flowOf(0)
        return dao.observeRejectedCount(uid)
    }

    fun observeUpdatedAt(): Flow<Long?> = dao.observeUpdatedAt().map { it.firstOrNull() }

    fun photo(name: String): ByteArray? = files.read(name)

    /** Descarga las actividades; sin red o con error del servidor se conserva lo guardado. */
    suspend fun refresh(): ApiResult<Unit> {
        val list = when (val r = caller.call { api.actividades() }) {
            is ApiResult.Success -> r.value
            is ApiResult.Failure -> return r
        }
        dao.replaceSynced(list.map { it.toEntity() }, clock())
        return ApiResult.Success(Unit)
    }

    /** Descarga las evidencias de una actividad (con sus fotos) para verlas sin internet. */
    suspend fun refreshEvidences(actividadId: Long): ApiResult<Unit> {
        if (actividadId < 0) return ApiResult.Success(Unit) // aún no existe en el servidor
        val list = when (val r = caller.call { api.evidencias(actividadId) }) {
            is ApiResult.Success -> r.value
            is ApiResult.Failure -> return r
        }
        val existing = dao.evidencesOf(actividadId)
        val serverIds = list.map { it.id }.toSet()
        existing.filter { it.syncState == SyncState.SYNCED.name && it.id !in serverIds }.forEach { removeEvidence(it) }
        val have = existing.map { it.id }.toSet()
        list.filter { it.id !in have }.forEach { dto ->
            val names = dto.imagenes.mapNotNull(files::saveDataUrl)
            dao.upsertEvidence(
                EvidenciaEntity(
                    id = dto.id,
                    actividadId = actividadId,
                    descripcion = dto.descripcion.orEmpty(),
                    fotos = encodeNames(names),
                    fecha = dto.createdAt,
                    syncState = SyncState.SYNCED.name,
                    syncError = null,
                    ownerId = null,
                )
            )
        }
        return ApiResult.Success(Unit)
    }

    /** Guarda la actividad en el teléfono como pendiente. Devuelve su id local (negativo) o nulo sin sesión. */
    suspend fun create(cultivoId: Long, input: ActividadInput): Long? {
        val uid = userId() ?: return null
        var id = -clock()
        while (dao.get(id) != null) id--
        val entity = ActividadEntity(
            id = id,
            cultivoId = cultivoId,
            nombre = input.nombre.trim(),
            tipo = input.tipo,
            subtipo = input.subtipo.trim(),
            descripcion = input.descripcion.trim(),
            estado = input.estado,
            fecha = input.fecha,
            cantidadPlantas = input.plantas,
            horas = 0.0,
            costoManoObra = 0.0,
            responsables = encodeResponsables(listOfNotNull(input.responsable)),
            syncState = SyncState.PENDING.name,
            syncError = null,
            base = null,
            ownerId = uid,
        )
        dao.upsert(entity)
        outbox.enqueue(MODULE, OP_CREATE, AgrosoftJson.encodeToString(createBodyOf(entity)), id)
        return id
    }

    /** Guarda los cambios como pendientes. Una actividad completada ya no se edita. */
    suspend fun update(id: Long, input: ActividadInput): Boolean {
        val uid = userId() ?: return false
        val current = dao.get(id) ?: return false
        if (current.estado == ActividadEstado.COMPLETADA) return false
        val updated = current.copy(
            nombre = input.nombre.trim(),
            tipo = input.tipo,
            subtipo = input.subtipo.trim(),
            descripcion = input.descripcion.trim(),
            estado = input.estado,
            fecha = input.fecha,
            cantidadPlantas = input.plantas,
            syncState = SyncState.PENDING.name,
            syncError = null,
            ownerId = uid,
            base = current.base ?: current.takeIf { id > 0 }?.asBaseJson(),
        )
        dao.upsert(updated)
        if (id < 0) {
            // Todavía no se creó en el servidor: el cambio se une al envío de la creación.
            outbox.enqueueOrMerge(MODULE, OP_CREATE, id, AgrosoftJson.encodeToString(createBodyOf(updated))) { existing ->
                val old = runCatching { AgrosoftJson.decodeFromString(CrearActividadBody.serializer(), existing) }.getOrNull()
                val fresh = createBodyOf(updated)
                AgrosoftJson.encodeToString(fresh.copy(responsables = old?.responsables ?: fresh.responsables))
            }
        } else {
            outbox.enqueueOrMerge(MODULE, OP_UPDATE, id, AgrosoftJson.encodeToString(updateBodyOf(updated))) {
                AgrosoftJson.encodeToString(updateBodyOf(updated))
            }
        }
        return true
    }

    /** Marca la actividad como "completada, pendiente de sincronizar" y la deja en cola, detrás de lo que ya esperaba. */
    suspend fun complete(id: Long): Boolean {
        val uid = userId() ?: return false
        val current = dao.get(id) ?: return false
        if (current.estado == ActividadEstado.COMPLETADA) return false
        dao.upsert(
            current.copy(
                estado = ActividadEstado.COMPLETADA,
                syncState = SyncState.PENDING.name,
                syncError = null,
                ownerId = uid,
                // La versión anterior queda guardada: si el servidor rechaza el cierre, la actividad vuelve a ella.
                base = current.base ?: current.asBaseJson(),
            )
        )
        outbox.enqueue(MODULE, OP_COMPLETE, AgrosoftJson.encodeToString(CompletarBody()), id)
        return true
    }

    /** Guarda la evidencia (con sus fotos ya comprimidas) como pendiente. */
    suspend fun addEvidence(actividadId: Long, descripcion: String, photos: List<ByteArray>): Boolean {
        val uid = userId() ?: return false
        if (dao.get(actividadId) == null) return false
        val names = photos.map(files::save)
        var evidenceId = -clock()
        while (dao.getEvidence(evidenceId) != null) evidenceId--
        dao.upsertEvidence(
            EvidenciaEntity(
                id = evidenceId,
                actividadId = actividadId,
                descripcion = descripcion.trim(),
                fotos = encodeNames(names),
                fecha = null,
                syncState = SyncState.PENDING.name,
                syncError = null,
                ownerId = uid,
            )
        )
        val payload = EvidenciaPayload(evidenceId, descripcion.trim(), names)
        outbox.enqueue(MODULE, OP_EVIDENCE, AgrosoftJson.encodeToString(payload), actividadId)
        return true
    }

    /** El usuario pide reenviar lo que el servidor rechazó (por ejemplo, una actividad nueva con un dato corregido). */
    suspend fun retry(id: Long) {
        val current = dao.get(id) ?: return
        dao.upsert(current.copy(syncState = SyncState.PENDING.name, syncError = null))
        outbox.retryFailed()
    }

    /** Descarta una actividad que nunca llegó al servidor, con todo lo que esperaba para enviarse. */
    suspend fun discard(id: Long) {
        if (id > 0) return
        outbox.discard(MODULE, id)
        dao.evidencesOf(id).forEach { removeEvidence(it) }
        dao.delete(id)
    }

    /** Quita el aviso de rechazo de una actividad que ya volvió a su versión anterior. */
    suspend fun dismissRejection(id: Long) {
        val current = dao.get(id) ?: return
        if (current.syncState != SyncState.REJECTED.name || id < 0) return
        val state = if (outbox.othersFor(MODULE, id, ignoredOperation = OP_EVIDENCE) > 0) SyncState.PENDING else SyncState.SYNCED
        dao.upsert(current.copy(syncState = state.name, syncError = null))
    }

    suspend fun discardEvidence(id: Long) {
        dao.getEvidence(id)?.let { removeEvidence(it) }
    }

    /** Al cerrar sesión se borra lo ya sincronizado; lo pendiente de enviar nunca se toca. */
    suspend fun clearSynced() {
        dao.syncedEvidences().forEach { files.delete(decodeNames(it.fotos)) }
        dao.clearSynced()
    }

    private suspend fun removeEvidence(entity: EvidenciaEntity) {
        files.delete(decodeNames(entity.fotos))
        dao.deleteEvidence(entity.id)
    }

    companion object {
        const val MODULE = "actividades"
        const val OP_CREATE = "CREATE"
        const val OP_UPDATE = "UPDATE"
        const val OP_COMPLETE = "COMPLETE"
        const val OP_EVIDENCE = "EVIDENCE"
    }
}
