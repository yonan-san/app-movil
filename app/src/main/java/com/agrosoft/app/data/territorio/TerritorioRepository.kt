package com.agrosoft.app.data.territorio

import com.agrosoft.app.core.network.AgrosoftJson
import com.agrosoft.app.core.network.ApiCaller
import com.agrosoft.app.core.network.ApiResult
import com.agrosoft.app.core.sync.OutboxRepository
import com.agrosoft.app.data.actividades.SyncState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/**
 * Territorio con caché sin conexión. Room es la fuente de verdad: las pantallas observan el caché y
 * [refresh] lo reemplaza con lo que devuelve el backend. Sin red, o si el servidor falla, el caché anterior
 * se conserva. Los cultivos que el técnico registra se guardan primero en el teléfono, marcados como
 * pendientes, y se envían por la cola cuando hay red; [refresh] nunca los borra.
 */
class TerritorioRepository(
    private val api: TerritorioApi,
    private val dao: TerritorioDao,
    private val caller: ApiCaller,
    private val outbox: OutboxRepository,
    /** Usuario con la sesión abierta; nulo si no hay. */
    private val userId: () -> Int?,
    private val now: () -> Long = System::currentTimeMillis,
) {

    val snapshot: Flow<TerritorioSnapshot> = combine(
        dao.observeUnidades(),
        dao.observeLotes(),
        dao.observeSublotes(),
        dao.observeCultivos(),
        dao.observeResponsables(),
    ) { unidades, lotes, sublotes, cultivos, responsables ->
        // Los pendientes de otra cuenta no se ven.
        val uid = userId()
        val visibles = cultivos.filter { it.syncState == SyncState.SYNCED.name || it.ownerId == uid }
        TerritorioSnapshot(unidades, lotes, sublotes, visibles, responsables.associate { it.id to it.nombre })
    }.combine(dao.observeUpdatedAt()) { snapshot, updated -> snapshot.copy(updatedAt = updated.firstOrNull()) }

    /** Descarga unidades, lotes, sublotes y cultivos; si cualquiera falla no se toca el caché. */
    suspend fun refresh(): ApiResult<Unit> {
        val unidades = when (val r = caller.call { api.unidades() }) {
            is ApiResult.Success -> r.value
            is ApiResult.Failure -> return r
        }
        val lotes = when (val r = caller.call { api.lotes() }) {
            is ApiResult.Success -> r.value
            is ApiResult.Failure -> return r
        }
        val sublotes = when (val r = caller.call { api.sublotes() }) {
            is ApiResult.Success -> r.value
            is ApiResult.Failure -> return r
        }
        val cultivos = when (val r = caller.call { api.cultivos() }) {
            is ApiResult.Success -> r.value
            is ApiResult.Failure -> return r
        }
        // Los nombres de responsables son un extra: si no llegan se conservan los guardados.
        val responsables = (caller.call { api.usuarios() } as? ApiResult.Success)?.value?.map {
            ResponsableEntity(it.id, listOfNotNull(it.nombre, it.apellido).joinToString(" ").trim())
        }

        dao.replaceAll(
            unidades = unidades.map {
                UnidadEntity(it.id, it.nombre, it.descripcion.orEmpty(), it.responsableId, it.estado.orEmpty())
            },
            lotes = lotes.map { LoteEntity(it.id, it.unidadId, it.nombre, it.areaHa.asDouble() ?: 0.0, it.estado.orEmpty()) },
            sublotes = sublotes.map { SubloteEntity(it.id, it.loteId, it.nombre, it.areaHa.asDouble() ?: 0.0, it.estado.orEmpty()) },
            cultivos = cultivos.map {
                CultivoEntity(
                    id = it.id,
                    nombre = it.nombreCultivo,
                    tipo = it.tipoCultivo.orEmpty(),
                    descripcion = it.descripcion.orEmpty(),
                    loteId = it.loteId,
                    subloteId = it.subloteId,
                    encargadoId = it.encargadoId,
                    fechaSiembra = it.fechaSiembra,
                    fechaFinalizacion = it.fechaFinalizacion,
                    costoTotal = it.costoTotal.asDouble(),
                    estado = it.estado.orEmpty(),
                )
            },
            responsables = responsables,
            updatedAt = now(),
        )
        return ApiResult.Success(Unit)
    }

    /** Guarda el cultivo en el teléfono como pendiente y lo deja en la cola. Devuelve su id local (negativo) o nulo sin sesión. */
    suspend fun createCultivo(input: CultivoInput): Long? {
        val uid = userId() ?: return null
        var id = -now()
        while (dao.getCultivo(id) != null) id--
        val entity = CultivoEntity(
            id = id,
            nombre = input.nombre.trim(),
            tipo = input.categoria.trim(),
            descripcion = "",
            loteId = input.loteId,
            subloteId = input.subloteId,
            encargadoId = input.encargadoId,
            fechaSiembra = input.fechaSiembra,
            fechaFinalizacion = null,
            costoTotal = input.costoTotal,
            estado = ESTADO_NUEVO,
            syncState = SyncState.PENDING.name,
            syncError = null,
            ownerId = uid,
        )
        dao.upsertCultivo(entity)
        outbox.enqueue(MODULE, OP_CREATE_CULTIVO, AgrosoftJson.encodeToString(bodyOf(entity)), id)
        return id
    }

    /** El usuario pide reenviar un cultivo que el servidor rechazó. */
    suspend fun retryCultivo(id: Long) {
        val current = dao.getCultivo(id) ?: return
        dao.upsertCultivo(current.copy(syncState = SyncState.PENDING.name, syncError = null))
        outbox.retryFailed()
    }

    /** Descarta un cultivo que nunca llegó al servidor. */
    suspend fun discardCultivo(id: Long) {
        if (id > 0) return
        outbox.discard(MODULE, id)
        dao.deleteCultivo(id)
    }

    /** Borra el caché. Se llama al cerrar sesión por decisión del usuario. */
    suspend fun clear() = dao.clear()

    companion object {
        const val MODULE = "territorio"
        const val OP_CREATE_CULTIVO = "CREATE_CULTIVO"

        /** Estado con el que nace un cultivo, como en el diseño ("Activo"). */
        const val ESTADO_NUEVO = "activo"

        fun bodyOf(c: CultivoEntity) = CrearCultivoBody(
            nombreCultivo = c.nombre,
            tipoCultivo = c.tipo,
            loteId = c.loteId,
            subloteId = c.subloteId,
            encargadoId = c.encargadoId,
            fechaSiembra = requireNotNull(c.fechaSiembra),
            costoTotal = c.costoTotal,
            estado = c.estado,
        )
    }
}
