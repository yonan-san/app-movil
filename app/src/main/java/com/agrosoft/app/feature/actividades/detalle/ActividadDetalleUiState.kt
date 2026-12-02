package com.agrosoft.app.feature.actividades.detalle

import com.agrosoft.app.data.actividades.ActividadResumen
import com.agrosoft.app.data.actividades.EvidenciaResumen

data class ActividadDetalleUiState(
    /** Nulo mientras carga o si la actividad ya no existe en lo guardado. */
    val activity: ActividadResumen? = null,
    val evidences: List<EvidenciaResumen> = emptyList(),
    val isLoading: Boolean = true,
    val isOffline: Boolean = false,
)
