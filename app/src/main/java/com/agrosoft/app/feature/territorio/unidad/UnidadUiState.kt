package com.agrosoft.app.feature.territorio.unidad

import com.agrosoft.app.data.territorio.UnidadDetalle

data class UnidadUiState(
    /** Nulo mientras carga o si la unidad ya no existe en lo guardado. */
    val detail: UnidadDetalle? = null,
    val isLoading: Boolean = true,
)
