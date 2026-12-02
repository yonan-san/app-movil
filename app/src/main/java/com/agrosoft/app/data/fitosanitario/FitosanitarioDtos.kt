package com.agrosoft.app.data.fitosanitario

import kotlinx.serialization.Serializable

// Respuestas del backend (`GET /contingencias` no trae las fotos; `GET /contingencias/:id` sí).

@Serializable
data class EpaDto(val id: Long? = null, val nombre: String? = null)

@Serializable
data class ContingenciaDto(
    val id: Long,
    val nombre: String,
    val tipo: String? = null,
    val epa: EpaDto? = null,
    val cultivoId: Long? = null,
    val cultivo: String? = null,
    val lote: String? = null,
    val sublote: String? = null,
    val unidad: String? = null,
    val fecha: String? = null,
    val gravedad: String? = null,
    val estado: String? = null,
    val descripcion: String? = null,
    val totalEvidencias: Int = 0,
    val registradoPor: String? = null,
    val evidencias: List<String> = emptyList(),
)

/** Cuerpo de `POST /contingencias` (`forbidNonWhitelisted`: solo campos declarados; los nulos se omiten). */
@Serializable
data class CrearContingenciaBody(
    val nombre: String,
    val tipo: String,
    val cultivoId: Long,
    val fecha: String,
    val gravedad: String,
    val estado: String,
    val descripcion: String,
    val evidencias: List<String>? = null,
)
