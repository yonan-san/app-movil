package com.agrosoft.app.data.notificaciones

/** Notificación lista para mostrar: título, mensaje y fecha tal como los manda el backend. */
data class NotificacionResumen(
    val id: Long,
    val titulo: String,
    val mensaje: String,
    val tipo: String?,
    val fecha: String?,
    val leida: Boolean,
)

internal fun NotificacionEntity.toResumen() = NotificacionResumen(id, titulo, mensaje, tipo, fecha, leida)
