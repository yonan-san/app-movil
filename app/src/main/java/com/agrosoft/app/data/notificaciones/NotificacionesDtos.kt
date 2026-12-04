package com.agrosoft.app.data.notificaciones

import kotlinx.serialization.Serializable

/** Una notificación tal como la manda el backend (`metadata` no se usa en la móvil). */
@Serializable
data class NotificacionDto(
    val id: Long,
    val titulo: String,
    val mensaje: String,
    val leida: Boolean = false,
    val tipo: String? = null,
    val fecha: String? = null,
)

@Serializable
data class ConteoDto(val noLeidas: Int = 0)
