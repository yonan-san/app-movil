package com.agrosoft.app.feature.territorio.unidad

import com.agrosoft.app.data.territorio.UnidadDetalle

data class UnidadUiState(
    /** Nulo mientras carga o si la unidad ya no existe en lo guardado. */
    val detail: UnidadDetalle? = null,
    val isLoading: Boolean = true,
    /** Hora (ms) de la última descarga de Territorio; nulo si nunca se ha descargado. */
    val lastUpdated: Long? = null,
)
