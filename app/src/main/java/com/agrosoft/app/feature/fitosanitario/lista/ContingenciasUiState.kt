package com.agrosoft.app.feature.fitosanitario.lista

import com.agrosoft.app.core.ui.UiText
import com.agrosoft.app.data.fitosanitario.ContingenciaResumen

data class ContingenciasUiState(
    val cultivoName: String = "",
    val items: List<ContingenciaResumen> = emptyList(),
    /** Primera carga: no hay nada guardado y se está descargando. */
    val isLoading: Boolean = true,
    val lastUpdated: Long? = null,
    val isOffline: Boolean = false,
    val error: UiText? = null,
)
