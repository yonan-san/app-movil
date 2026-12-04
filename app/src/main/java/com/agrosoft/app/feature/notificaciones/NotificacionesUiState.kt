package com.agrosoft.app.feature.notificaciones

import com.agrosoft.app.core.ui.UiText
import com.agrosoft.app.data.notificaciones.NotificacionResumen

data class NotificacionesUiState(
    val items: List<NotificacionResumen> = emptyList(),
    /** Primera carga: no hay nada guardado y se está descargando. */
    val isLoading: Boolean = true,
    val error: UiText? = null,
)
