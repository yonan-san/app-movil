package com.agrosoft.app.data.territorio

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

// Solo se leen los campos que usa la pantalla; el resto (geometría, fechas de auditoría) se ignora.
// El backend envía áreas y costos a veces como número y a veces como texto: por eso son JsonPrimitive.

@Serializable
data class UnidadDto(
    val id: Long,
    val nombre: String,
    val descripcion: String? = null,
    @SerialName("responsable_id") val responsableId: Long? = null,
    val estado: String? = null,
)

@Serializable
data class LoteDto(
    val id: Long,
    val nombre: String,
    @SerialName("unidad_productiva_id") val unidadId: Long? = null,
    val areaHa: JsonPrimitive? = null,
    val estado: String? = null,
)

@Serializable
data class SubloteDto(
    val id: Long,
    val nombre: String,
    @SerialName("lote_id") val loteId: Long,
    val areaHa: JsonPrimitive? = null,
    val estado: String? = null,
)

@Serializable
data class CultivoDto(
    val id: Long,
    val nombreCultivo: String,
    val tipoCultivo: String? = null,
    val descripcion: String? = null,
    val loteId: Long,
    val subloteId: Long? = null,
    val encargadoId: Long? = null,
    val fechaSiembra: String? = null,
    val fechaFinalizacion: String? = null,
    val costoTotal: JsonPrimitive? = null,
    val estado: String? = null,
)

/** Del `GET /usuarios` solo se necesita el nombre para mostrar responsables y encargados. */
@Serializable
data class ResponsableDto(
    val id: Long,
    val nombre: String,
    val apellido: String? = null,
)

internal fun JsonPrimitive?.asDouble(): Double? = this?.contentOrNull?.toDoubleOrNull()

/** Cuerpo de `POST /cultivos`. Los campos nulos se omiten: el backend rechaza `null`. */
@Serializable
data class CrearCultivoBody(
    val nombreCultivo: String,
    val tipoCultivo: String,
    val loteId: Long,
    val subloteId: Long? = null,
    val encargadoId: Long? = null,
    /** `yyyy-MM-dd`. */
    val fechaSiembra: String,
    val costoTotal: Double? = null,
    val estado: String? = null,
)
