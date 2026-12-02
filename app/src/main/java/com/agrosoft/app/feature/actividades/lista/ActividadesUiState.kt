package com.agrosoft.app.feature.actividades.lista

import com.agrosoft.app.core.ui.UiText
import com.agrosoft.app.data.actividades.ActividadResumen

data class ActividadesUiState(
    val cultivoName: String = "",
    val items: List<ActividadResumen> = emptyList(),
    /** Primera carga: no hay nada guardado y se está descargando. */
    val isLoading: Boolean = true,
    /** Un cultivo finalizado o cancelado ya no admite actividades nuevas (lo valida el backend). */
    val cultivoAcceptsActivities: Boolean = true,
    val error: UiText? = null,
)
