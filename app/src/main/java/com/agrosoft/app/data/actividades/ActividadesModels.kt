package com.agrosoft.app.data.actividades

import com.agrosoft.app.core.network.AgrosoftJson
import com.agrosoft.app.data.territorio.asDouble
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer

/** Estados de una actividad (los que usa la web). Se completa solo con la acción "Completar". */
object ActividadEstado {
    const val PENDIENTE = "pendiente"
    const val EN_PROGRESO = "en_progreso"
    const val COMPLETADA = "completada"

    /** Los que el técnico puede elegir al crear o editar. */
    val editables = listOf(PENDIENTE, EN_PROGRESO)
}

/**
 * Tipos de la web. El backend acepta cualquier texto; "Riego" del diseño no está en la lista de la web
 * y por eso no se ofrece.
 */
val TIPOS_ACTIVIDAD = listOf("Mantenimiento", "Monitoreo", "Fertilización", "Siembra", "Cosecha")

@Serializable
data class ResponsableActividad(
    val usuarioId: Long? = null,
    val nombre: String,
    val horas: Double = 0.0,
    val costo: Double = 0.0,
)

/** Lo que el técnico llena en el formulario de crear o editar. */
data class ActividadInput(
    val nombre: String,
    val tipo: String,
    val subtipo: String,
    val estado: String,
    /** Fecha en formato `yyyy-MM-dd'T'HH:mm:ss`. */
    val fecha: String,
    val plantas: Int?,
    val descripcion: String,
    /** Solo al crear: igual que la web, queda asignado un responsable con 0 horas y 0 de precio. */
    val responsable: ResponsableActividad? = null,
)

/** Actividad lista para mostrar. */
data class ActividadResumen(
    val id: Long,
    val cultivoId: Long,
    val nombre: String,
    val tipo: String,
    val subtipo: String,
    val estado: String,
    val fecha: String,
    val descripcion: String,
    val plantas: Int?,
    val horas: Double,
    val costoManoObra: Double,
    val responsables: List<ResponsableActividad>,
    val syncState: SyncState,
    val syncError: String?,
) {
    /** Creada en el teléfono y aún sin id del servidor. */
    val isLocal: Boolean get() = id < 0
    val isCompleted: Boolean get() = estado == ActividadEstado.COMPLETADA
}

data class EvidenciaResumen(
    val id: Long,
    val descripcion: String,
    /** Nombres de los archivos de foto guardados en el teléfono. */
    val fotos: List<String>,
    val fecha: String?,
    val syncState: SyncState,
    val syncError: String?,
)

private val responsablesSerializer = ListSerializer(ResponsableActividad.serializer())
private val namesSerializer = ListSerializer(String.serializer())

fun encodeResponsables(items: List<ResponsableActividad>): String =
    AgrosoftJson.encodeToString(responsablesSerializer, items)

fun decodeResponsables(json: String): List<ResponsableActividad> =
    runCatching { AgrosoftJson.decodeFromString(responsablesSerializer, json) }.getOrDefault(emptyList())

fun encodeNames(items: List<String>): String = AgrosoftJson.encodeToString(namesSerializer, items)

fun decodeNames(json: String): List<String> =
    runCatching { AgrosoftJson.decodeFromString(namesSerializer, json) }.getOrDefault(emptyList())

private fun syncStateOf(name: String) = SyncState.entries.firstOrNull { it.name == name } ?: SyncState.SYNCED

fun ActividadEntity.toResumen() = ActividadResumen(
    id = id,
    cultivoId = cultivoId,
    nombre = nombre,
    tipo = tipo,
    subtipo = subtipo,
    estado = estado,
    fecha = fecha,
    descripcion = descripcion,
    plantas = cantidadPlantas,
    horas = horas,
    costoManoObra = costoManoObra,
    responsables = decodeResponsables(responsables),
    syncState = syncStateOf(syncState),
    syncError = syncError,
)

fun EvidenciaEntity.toResumen() = EvidenciaResumen(
    id = id,
    descripcion = descripcion,
    fotos = decodeNames(fotos),
    fecha = fecha,
    syncState = syncStateOf(syncState),
    syncError = syncError,
)

/** Actividad tal como la confirma el servidor. */
fun ActividadDto.toEntity() = ActividadEntity(
    id = id,
    cultivoId = cultivoId,
    nombre = nombre,
    tipo = tipo.orEmpty(),
    subtipo = subtipo.orEmpty(),
    descripcion = descripcion.orEmpty(),
    estado = estado.orEmpty().ifBlank { ActividadEstado.PENDIENTE },
    fecha = fecha.orEmpty(),
    cantidadPlantas = cantidadPlantas.asDouble()?.toInt(),
    horas = horasActividad.asDouble() ?: 0.0,
    costoManoObra = costoManoObra.asDouble() ?: 0.0,
    responsables = encodeResponsables(
        responsables.map {
            ResponsableActividad(it.usuarioId, it.nombre.orEmpty(), it.horas.asDouble() ?: 0.0, it.costo.asDouble() ?: 0.0)
        }
    ),
    syncState = SyncState.SYNCED.name,
    syncError = null,
    base = null,
    ownerId = null,
)

/** Copia de la actividad como la última versión confirmada por el servidor (a la que se vuelve si rechaza un cambio). */
fun ActividadEntity.asBaseJson(): String =
    AgrosoftJson.encodeToString(
        ActividadEntity.serializer(),
        copy(syncState = SyncState.SYNCED.name, syncError = null, base = null, ownerId = null),
    )

fun baseFrom(json: String?): ActividadEntity? =
    json?.let { runCatching { AgrosoftJson.decodeFromString(ActividadEntity.serializer(), it) }.getOrNull() }

fun createBodyOf(a: ActividadEntity) = CrearActividadBody(
    nombre = a.nombre,
    tipo = a.tipo,
    subtipo = a.subtipo.ifBlank { null },
    cultivoId = a.cultivoId,
    fecha = a.fecha,
    descripcion = a.descripcion.ifBlank { null },
    estado = a.estado,
    cantidadPlantas = a.cantidadPlantas,
    responsables = decodeResponsables(a.responsables)
        .mapNotNull { r -> r.usuarioId?.let { ResponsableBody(it, 0.0, 0.0) } }
        .ifEmpty { null },
)

fun updateBodyOf(a: ActividadEntity) = ActualizarActividadBody(
    nombre = a.nombre,
    tipo = a.tipo,
    subtipo = a.subtipo,
    descripcion = a.descripcion,
    estado = a.estado,
    fecha = a.fecha,
    cantidadPlantas = a.cantidadPlantas,
    motivo = "Edición desde la app móvil",
)
