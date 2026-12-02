package com.agrosoft.app.feature.territorio.cultivo

import com.agrosoft.app.data.territorio.CultivoResumen

data class CultivoUiState(
    /** Nulo mientras carga o si el cultivo ya no existe en lo guardado. */
    val crop: CultivoResumen? = null,
    val isLoading: Boolean = true,
)
