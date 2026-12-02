package com.agrosoft.app.feature.actividades.lista

import com.agrosoft.app.core.ui.UiText
import com.agrosoft.app.data.actividades.ActividadResumen

/** Filtros de la lista, como en el diseño, más "Por enviar" para ver lo que falta sincronizar. */
enum class ActividadesFilter { ALL, PENDING, COMPLETED, UNSENT }

data class ActividadesUiState(
    val cultivoName: String = "",
    val items: List<ActividadResumen> = emptyList(),
    val filter: ActividadesFilter = ActividadesFilter.ALL,
    /** Primera carga: no hay nada guardado y se está descargando. */
    val isLoading: Boolean = true,
    val lastUpdated: Long? = null,
    val isOffline: Boolean = false,
    /** Cuántas actividades rechazó el servidor y esperan corrección. */
    val rejectedCount: Int = 0,
    /** Un cultivo finalizado o cancelado ya no admite actividades nuevas (lo valida el backend). */
    val cultivoAcceptsActivities: Boolean = true,
    val error: UiText? = null,
)
