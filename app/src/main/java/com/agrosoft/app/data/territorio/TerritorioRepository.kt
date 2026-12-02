package com.agrosoft.app.data.territorio

import com.agrosoft.app.core.network.ApiCaller
import com.agrosoft.app.core.network.ApiResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/**
 * Territorio de solo lectura. Room es la fuente de verdad: las pantallas observan el caché y
 * [refresh] lo reemplaza completo con lo que devuelve el backend. Sin red, o si el servidor
 * falla, el caché anterior se conserva.
 */
class TerritorioRepository(
    private val api: TerritorioApi,
    private val dao: TerritorioDao,
    private val caller: ApiCaller,
    private val now: () -> Long = System::currentTimeMillis,
) {

    val snapshot: Flow<TerritorioSnapshot> = combine(
        dao.observeUnidades(),
        dao.observeLotes(),
        dao.observeSublotes(),
        dao.observeCultivos(),
        dao.observeResponsables(),
    ) { unidades, lotes, sublotes, cultivos, responsables ->
        TerritorioSnapshot(unidades, lotes, sublotes, cultivos, responsables.associate { it.id to it.nombre })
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

    /** Borra el caché. Se llama al cerrar sesión por decisión del usuario. */
    suspend fun clear() = dao.clear()
}
