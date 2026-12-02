package com.agrosoft.app.data.actividades

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonPrimitive

// Respuestas del backend. Los números decimales pueden llegar como texto, por eso son JsonPrimitive.

@Serializable
data class ResponsableActividadDto(
    val usuarioId: Long? = null,
    val nombre: String? = null,
    val horas: JsonPrimitive? = null,
    val precioHora: JsonPrimitive? = null,
    val costo: JsonPrimitive? = null,
)

@Serializable
data class ActividadDto(
    val id: Long,
    val nombre: String,
    val tipo: String? = null,
    val subtipo: String? = null,
    val cultivoId: Long,
    val fecha: String? = null,
    val descripcion: String? = null,
    val estado: String? = null,
    val cantidadPlantas: JsonPrimitive? = null,
    val horasActividad: JsonPrimitive? = null,
    val costoManoObra: JsonPrimitive? = null,
    val creadoPorUsuarioId: Long? = null,
    val responsables: List<ResponsableActividadDto> = emptyList(),
)

@Serializable
data class EvidenciaDto(
    val id: Long,
    val actividadId: Long? = null,
    val descripcion: String? = null,
    val imagenes: List<String> = emptyList(),
    val createdAt: String? = null,
)

// Cuerpos de las peticiones (`forbidNonWhitelisted`: solo campos declarados; los nulos se omiten).

@Serializable
data class ResponsableBody(val usuarioId: Long, val horas: Double, val precioHora: Double)

@Serializable
data class CrearActividadBody(
    val nombre: String,
    val tipo: String,
    val subtipo: String? = null,
    val cultivoId: Long,
    val fecha: String,
    val descripcion: String? = null,
    val estado: String? = null,
    val cantidadPlantas: Int? = null,
    val responsables: List<ResponsableBody>? = null,
)

@Serializable
data class ActualizarActividadBody(
    val nombre: String,
    val tipo: String,
    val subtipo: String,
    val descripcion: String,
    val estado: String,
    val fecha: String,
    val cantidadPlantas: Int? = null,
    val motivo: String? = null,
)

/** Completar sin insumos ni herramientas: el backend toma lo reservado. */
@Serializable
data class CompletarBody(val motivo: String? = null)

@Serializable
data class EvidenciaBody(val descripcion: String, val imagenes: List<String>? = null)

/** Lo que queda en la cola de pendientes para enviar una evidencia (las fotos son archivos del teléfono). */
@Serializable
data class EvidenciaPayload(val evidenciaId: Long, val descripcion: String, val fotos: List<String>)
