package com.agrosoft.app.feature.ventas.lista

import com.agrosoft.app.core.ui.UiText
import com.agrosoft.app.data.ventas.VentaResumen

data class VentasUiState(
    val cultivoName: String = "",
    val items: List<VentaResumen> = emptyList(),
    /** Primera carga: no hay nada guardado y se está descargando. */
    val isLoading: Boolean = true,
    val error: UiText? = null,
)
