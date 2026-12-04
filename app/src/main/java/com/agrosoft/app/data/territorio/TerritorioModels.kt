package com.agrosoft.app.data.territorio

/** Todo lo guardado de Territorio en un instante. De aquí salen los modelos que muestran las pantallas. */
data class TerritorioSnapshot(
    val unidades: List<UnidadEntity> = emptyList(),
    val lotes: List<LoteEntity> = emptyList(),
    val sublotes: List<SubloteEntity> = emptyList(),
    val cultivos: List<CultivoEntity> = emptyList(),
    val responsables: Map<Long, String> = emptyMap(),
    /** Fecha (ms) de la última carga completa; nulo si nunca se ha cargado. */
    val updatedAt: Long? = null,
)

data class UnidadResumen(
    val id: Long,
    val nombre: String,
    val descripcion: String,
    val estado: String,
    val responsable: String?,
    val cultivosActivos: Int,
    val areaHa: Double,
    val lotes: Int,
    val sublotes: Int,
)

data class SubloteResumen(val id: Long, val nombre: String, val areaHa: Double)

data class LoteResumen(
    val id: Long,
    val nombre: String,
    val areaHa: Double,
    val sublotes: List<SubloteResumen>,
)

data class CultivoResumen(
    val id: Long,
    val nombre: String,
    val tipo: String,
    val estado: String,
    val descripcion: String,
    val unidad: String,
    /** "Lote X · Sublote Y". */
    val ubicacion: String,
    val siembra: String?,
    val finalizacion: String?,
    val encargado: String?,
    val costoTotal: Double?,
    /** `SYNCED`, `PENDING` o `REJECTED`: un cultivo registrado sin internet aún no está en el servidor. */
    val syncState: String = "SYNCED",
    val syncError: String? = null,
    /** Nombre del lote y del sublote por separado (nulo si el cultivo no tiene sublote). */
    val lote: String = "",
    val sublote: String? = null,
)

/** Datos que escribe el técnico al registrar un cultivo. */
data class CultivoInput(
    val nombre: String,
    val categoria: String,
    val loteId: Long,
    val subloteId: Long?,
    val encargadoId: Long?,
    /** `yyyy-MM-dd`. */
    val fechaSiembra: String,
    val costoTotal: Double?,
)

/** Una ubicación elegible al registrar un cultivo: un lote, o un lote con uno de sus sublotes. */
data class UbicacionOpcion(val loteId: Long, val subloteId: Long?, val etiqueta: String)

/** Lotes y sublotes de la unidad [unidadId] como opciones de "Ubicación": "Lote 1", "Lote 1 · Sublote 1A", ... */
fun TerritorioSnapshot.ubicaciones(unidadId: Long): List<UbicacionOpcion> =
    lotes.filter { it.unidadId == unidadId }.flatMap { lote ->
        listOf(UbicacionOpcion(lote.id, null, lote.nombre)) +
            sublotes.filter { it.loteId == lote.id }
                .map { UbicacionOpcion(lote.id, it.id, "${lote.nombre} · ${it.nombre}") }
    }

data class UnidadDetalle(
    val unidad: UnidadResumen,
    val lotes: List<LoteResumen>,
    val cultivos: List<CultivoResumen>,
)

/** Estados que cuentan como "cultivo activo" (los mismos que usa la web). */
private val ACTIVE_CROP_STATES = setOf("activo", "en_desarrollo")

fun TerritorioSnapshot.unidadesResumen(): List<UnidadResumen> = unidades.map(::resumen)

fun TerritorioSnapshot.unidadDetalle(id: Long): UnidadDetalle? {
    val unidad = unidades.firstOrNull { it.id == id } ?: return null
    val lotesDeUnidad = lotes.filter { it.unidadId == id }
    val idsLotes = lotesDeUnidad.map { it.id }.toSet()
    return UnidadDetalle(
        unidad = resumen(unidad),
        lotes = lotesDeUnidad.map { lote ->
            LoteResumen(
                id = lote.id,
                nombre = lote.nombre,
                areaHa = lote.areaHa,
                sublotes = sublotes.filter { it.loteId == lote.id }
                    .map { SubloteResumen(it.id, it.nombre, it.areaHa) },
            )
        },
        cultivos = cultivos.filter { it.loteId in idsLotes }.map { cultivoResumen(it, unidad.nombre) },
    )
}

fun TerritorioSnapshot.cultivoDetalle(id: Long): CultivoResumen? {
    val cultivo = cultivos.firstOrNull { it.id == id } ?: return null
    val unidadId = lotes.firstOrNull { it.id == cultivo.loteId }?.unidadId
    val unidad = unidades.firstOrNull { it.id == unidadId }?.nombre.orEmpty()
    return cultivoResumen(cultivo, unidad)
}

private fun TerritorioSnapshot.resumen(unidad: UnidadEntity): UnidadResumen {
    val lotesDeUnidad = lotes.filter { it.unidadId == unidad.id }
    val idsLotes = lotesDeUnidad.map { it.id }.toSet()
    return UnidadResumen(
        id = unidad.id,
        nombre = unidad.nombre,
        descripcion = unidad.descripcion,
        estado = unidad.estado,
        responsable = unidad.responsableId?.let { responsables[it] },
        cultivosActivos = cultivos.count { it.loteId in idsLotes && it.estado in ACTIVE_CROP_STATES },
        areaHa = lotesDeUnidad.sumOf { it.areaHa },
        lotes = lotesDeUnidad.size,
        sublotes = sublotes.count { it.loteId in idsLotes },
    )
}

private fun TerritorioSnapshot.cultivoResumen(cultivo: CultivoEntity, unidad: String): CultivoResumen {
    val lote = lotes.firstOrNull { it.id == cultivo.loteId }?.nombre
    val sublote = cultivo.subloteId?.let { id -> sublotes.firstOrNull { it.id == id }?.nombre }
    return CultivoResumen(
        id = cultivo.id,
        nombre = cultivo.nombre,
        tipo = cultivo.tipo,
        estado = cultivo.estado,
        descripcion = cultivo.descripcion,
        unidad = unidad,
        ubicacion = listOfNotNull(lote, sublote).joinToString(" · "),
        siembra = cultivo.fechaSiembra,
        finalizacion = cultivo.fechaFinalizacion,
        encargado = cultivo.encargadoId?.let { responsables[it] },
        costoTotal = cultivo.costoTotal,
        syncState = cultivo.syncState,
        syncError = cultivo.syncError,
        lote = lote.orEmpty(),
        sublote = sublote,
    )
}
