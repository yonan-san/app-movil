package com.agrosoft.app.feature.fitosanitario.lista

import com.agrosoft.app.core.ui.UiText
import com.agrosoft.app.data.fitosanitario.ContingenciaResumen

data class ContingenciasUiState(
    val cultivoName: String = "",
    val items: List<ContingenciaResumen> = emptyList(),
    /** Primera carga: no hay nada guardado y se está descargando. */
    val isLoading: Boolean = true,
    /** Hora (ms) de la última descarga de contingencias; nulo si nunca se ha descargado. */
    val lastUpdated: Long? = null,
    val error: UiText? = null,
)
