package com.agrosoft.app.feature.actividades.lista

import com.agrosoft.app.core.ui.UiText
import com.agrosoft.app.data.actividades.ActividadResumen

data class ActividadesUiState(
    val cultivoName: String = "",
    val items: List<ActividadResumen> = emptyList(),
    /** Primera carga: no hay nada guardado y se está descargando. */
    val isLoading: Boolean = true,
    /** Hora (ms) de la última descarga de actividades; nulo si nunca se ha descargado. */
    val lastUpdated: Long? = null,
    val error: UiText? = null,
)
