package com.agrosoft.app.feature.territorio

import com.agrosoft.app.core.ui.UiText
import com.agrosoft.app.data.territorio.UnidadResumen

data class TerritorioUiState(
    val units: List<UnidadResumen> = emptyList(),
    /** Primera carga: no hay nada guardado todavía y se está descargando. */
    val isLoading: Boolean = true,
    /** Fecha (ms) de la última carga completa; nulo si nunca se ha cargado. */
    val lastUpdated: Long? = null,
    /** Sin conexión: se muestra la fecha de lo guardado. */
    val isOffline: Boolean = false,
    val error: UiText? = null,
)
