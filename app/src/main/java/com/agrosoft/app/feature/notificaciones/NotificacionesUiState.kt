package com.agrosoft.app.feature.notificaciones

import com.agrosoft.app.core.ui.UiText
import com.agrosoft.app.data.notificaciones.NotificacionResumen

data class NotificacionesUiState(
    val items: List<NotificacionResumen> = emptyList(),
    /** Primera carga: no hay nada guardado y se está descargando. */
    val isLoading: Boolean = true,
    /** Hora (ms) de la última descarga; nulo si nunca se ha descargado. */
    val lastUpdated: Long? = null,
    val error: UiText? = null,
)
