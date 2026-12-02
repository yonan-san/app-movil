package com.agrosoft.app.feature.fitosanitario.detalle

import com.agrosoft.app.data.fitosanitario.ContingenciaResumen

data class ContingenciaDetalleUiState(
    /** Nulo mientras carga o si la contingencia ya no existe en lo guardado. */
    val item: ContingenciaResumen? = null,
    val isLoading: Boolean = true,
)
