package com.agrosoft.app.data.fitosanitario

import com.agrosoft.app.data.actividades.SyncState
import com.agrosoft.app.data.actividades.decodeNames

/** Gravedades que ofrece el diseño; el backend además acepta `critica`, que solo se muestra. */
object Gravedad {
    const val ALTA = "alta"
    const val MEDIA = "media"
    const val BAJA = "baja"
    const val CRITICA = "critica"

    val opciones = listOf(ALTA, MEDIA, BAJA)
}

/** Estados que ofrece el diseño ("Abierta" = `activa`); `en_seguimiento` y `cerrada` solo se muestran. */
object EstadoContingencia {
    const val ACTIVA = "activa"
    const val EN_SEGUIMIENTO = "en_seguimiento"
    const val RESUELTA = "resuelta"
    const val CERRADA = "cerrada"

    val opciones = listOf(ACTIVA, RESUELTA)
}

/**
 * El diseño solo pide la EPA como texto; el backend exige además un `tipo`. La web ofrece
 * "Plaga, Enfermedad, Nutricional, Clima, Infraestructura y Otro": se usa el genérico.
 */
const val TIPO_CONTINGENCIA = "Otro"

/** Máximo de fotos por contingencia que admite el backend. */
const val MAX_FOTOS_CONTINGENCIA = 6

/** Lo que el técnico llena en el formulario, más el contexto del cultivo que muestra el diseño. */
data class ContingenciaInput(
    val epa: String,
    val gravedad: String,
    val estado: String,
    val descripcion: String,
    val photos: List<ByteArray>,
    val cultivo: String,
    val unidad: String,
    val lote: String,
)

data class ContingenciaResumen(
    val id: Long,
    val cultivoId: Long,
    val cultivo: String,
    val unidad: String,
    val lote: String,
    val epa: String,
    val fecha: String,
    val gravedad: String,
    val estado: String,
    val descripcion: String,
    /** Nombres de los archivos de foto guardados en el teléfono. */
    val fotos: List<String>,
    val totalFotos: Int,
    val syncState: SyncState,
    val syncError: String?,
) {
    /** Registrada en el teléfono y aún sin id del servidor. */
    val isLocal: Boolean get() = id < 0
}

private fun syncStateOf(name: String) = SyncState.entries.firstOrNull { it.name == name } ?: SyncState.SYNCED

fun ContingenciaEntity.toResumen(): ContingenciaResumen {
    val names = decodeNames(fotos)
    return ContingenciaResumen(
        id = id,
        cultivoId = cultivoId,
        cultivo = cultivo,
        unidad = unidad,
        lote = lote,
        epa = epa,
        fecha = fecha,
        gravedad = gravedad,
        estado = estado,
        descripcion = descripcion,
        fotos = names,
        totalFotos = maxOf(totalFotos, names.size),
        syncState = syncStateOf(syncState),
        syncError = syncError,
    )
}

/** Contingencia tal como la confirma el servidor; [fotos] son las que ya están guardadas en el teléfono. */
fun ContingenciaDto.toEntity(fotos: String = "[]", fallbackCultivoId: Long? = null) = ContingenciaEntity(
    id = id,
    cultivoId = cultivoId ?: fallbackCultivoId ?: 0L,
    cultivo = cultivo.orEmpty(),
    unidad = unidad.orEmpty(),
    lote = listOfNotNull(lote, sublote).joinToString(" · "),
    // Las que se registran desde la app llevan la EPA como nombre; las de la web, la EPA del catálogo.
    epa = epa?.nombre?.takeIf { it.isNotBlank() } ?: nombre,
    tipo = tipo.orEmpty(),
    fecha = fecha.orEmpty(),
    gravedad = gravedad.orEmpty(),
    estado = estado.orEmpty(),
    descripcion = descripcion.orEmpty(),
    fotos = fotos,
    totalFotos = maxOf(totalEvidencias, evidencias.size),
    syncState = SyncState.SYNCED.name,
    syncError = null,
    ownerId = null,
)

fun bodyOf(c: ContingenciaEntity) = CrearContingenciaBody(
    nombre = c.epa,
    tipo = c.tipo,
    cultivoId = c.cultivoId,
    fecha = c.fecha,
    gravedad = c.gravedad,
    estado = c.estado,
    descripcion = c.descripcion,
)
