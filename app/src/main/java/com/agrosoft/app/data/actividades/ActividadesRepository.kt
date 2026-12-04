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

    /** Todas las actividades del usuario, de todos los cultivos. */
    fun observeAll(): Flow<List<ActividadResumen>> {
        val uid = userId() ?: return flowOf(emptyList())
        return dao.observeAll(uid).map { rows -> rows.map { it.toResumen() } }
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
