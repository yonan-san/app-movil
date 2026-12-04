package com.agrosoft.app.data.fitosanitario

import com.agrosoft.app.core.network.AgrosoftJson
import com.agrosoft.app.core.network.ApiCaller
import com.agrosoft.app.core.network.ApiResult
import com.agrosoft.app.core.sync.OutboxRepository
import com.agrosoft.app.data.actividades.EvidenceFiles
import com.agrosoft.app.data.actividades.SyncState
import com.agrosoft.app.data.actividades.decodeNames
import com.agrosoft.app.data.actividades.encodeNames
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

/**
 * Contingencias fitosanitarias con trabajo sin internet. Room es la fuente de verdad: lo que registra el
 * técnico se guarda primero en el teléfono, marcado como pendiente, y se envía por la cola cuando hay red.
 */
class FitosanitarioRepository(
    private val api: FitosanitarioApi,
    private val dao: ContingenciasDao,
    private val outbox: OutboxRepository,
    private val files: EvidenceFiles,
    private val caller: ApiCaller,
    /** Usuario con la sesión abierta; nulo si no hay. */
    private val userId: () -> Int?,
    private val clock: () -> Long = System::currentTimeMillis,
    private val today: () -> String = { LocalDate.now().toString() },
) {

    fun observeByCultivo(cultivoId: Long): Flow<List<ContingenciaResumen>> {
        val uid = userId() ?: return flowOf(emptyList())
        return dao.observeByCultivo(cultivoId, uid).map { rows -> rows.map { it.toResumen() } }
    }

    /** Todas las contingencias del usuario, de todos los cultivos. */
    fun observeAll(): Flow<List<ContingenciaResumen>> {
        val uid = userId() ?: return flowOf(emptyList())
        return dao.observeAll(uid).map { rows -> rows.map { it.toResumen() } }
    }

    fun observe(id: Long): Flow<ContingenciaResumen?> = dao.observe(id).map { it?.toResumen() }

    fun observeUpdatedAt(): Flow<Long?> = dao.observeUpdatedAt().map { it.firstOrNull() }

    fun photo(name: String): ByteArray? = files.read(name)

    /** Descarga las contingencias; sin red o con error del servidor se conserva lo guardado. */
    suspend fun refresh(): ApiResult<Unit> {
        val list = when (val r = caller.call { api.contingencias() }) {
            is ApiResult.Success -> r.value
            is ApiResult.Failure -> return r
        }
        // La lista no trae las fotos: las que ya se bajaron al teléfono se conservan.
        val before = dao.synced().associateBy { it.id }
        val entities = list.map { dto -> dto.toEntity(fotos = before[dto.id]?.fotos ?: "[]") }
        dao.replaceSynced(entities, clock())
        val keptIds = entities.map { it.id }.toSet()
        before.values.filter { it.id !in keptIds }.forEach { files.delete(decodeNames(it.fotos)) }
        return ApiResult.Success(Unit)
    }

    /** Baja las fotos de una contingencia (solo el detalle las trae) para verlas sin internet. */
    suspend fun refreshPhotos(id: Long): ApiResult<Unit> {
        if (id < 0) return ApiResult.Success(Unit) // aún no existe en el servidor
        val current = dao.get(id)
        if (current != null && decodeNames(current.fotos).isNotEmpty()) return ApiResult.Success(Unit)
        val dto = when (val r = caller.call { api.contingencia(id) }) {
            is ApiResult.Success -> r.value
            is ApiResult.Failure -> return r
        }
        val names = dto.evidencias.mapNotNull(files::saveDataUrl)
        val row = dao.get(id) ?: return ApiResult.Success(Unit)
        if (row.syncState == SyncState.SYNCED.name) dao.upsert(row.copy(fotos = encodeNames(names), totalFotos = names.size))
        return ApiResult.Success(Unit)
    }

    /** Guarda la contingencia en el teléfono como pendiente. Devuelve su id local (negativo) o nulo sin sesión. */
    suspend fun create(cultivoId: Long, input: ContingenciaInput): Long? {
        val uid = userId() ?: return null
        var id = -clock()
        while (dao.get(id) != null) id--
        val names = input.photos.take(MAX_FOTOS_CONTINGENCIA).map(files::save)
        val entity = ContingenciaEntity(
            id = id,
            cultivoId = cultivoId,
            cultivo = input.cultivo,
            unidad = input.unidad,
            lote = input.lote,
            epa = input.epa.trim(),
            tipo = TIPO_CONTINGENCIA,
            fecha = today(),
            gravedad = input.gravedad,
            estado = input.estado,
            descripcion = input.descripcion.trim(),
            fotos = encodeNames(names),
            totalFotos = names.size,
            syncState = SyncState.PENDING.name,
            syncError = null,
            ownerId = uid,
        )
        dao.upsert(entity)
        outbox.enqueue(MODULE, OP_CREATE, AgrosoftJson.encodeToString(bodyOf(entity)), id)
        return id
    }

    /** El usuario pide reenviar una contingencia que el servidor rechazó. */
    suspend fun retry(id: Long) {
        val current = dao.get(id) ?: return
        dao.upsert(current.copy(syncState = SyncState.PENDING.name, syncError = null))
        outbox.retryFailed()
    }

    /** Descarta una contingencia que nunca llegó al servidor, con sus fotos. */
    suspend fun discard(id: Long) {
        if (id > 0) return
        val current = dao.get(id) ?: return
        outbox.discard(MODULE, id)
        files.delete(decodeNames(current.fotos))
        dao.delete(id)
    }

    /** Al cerrar sesión se borra lo ya sincronizado; lo pendiente de enviar nunca se toca. */
    suspend fun clearSynced() {
        dao.synced().forEach { files.delete(decodeNames(it.fotos)) }
        dao.clearSynced()
    }

    companion object {
        const val MODULE = "fitosanitario"
        const val OP_CREATE = "CREATE"
    }
}
