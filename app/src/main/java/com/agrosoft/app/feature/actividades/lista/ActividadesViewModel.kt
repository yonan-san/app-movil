package com.agrosoft.app.feature.actividades.lista

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.agrosoft.app.core.di.AppContainer
import com.agrosoft.app.core.network.ApiError
import com.agrosoft.app.core.network.ApiResult
import com.agrosoft.app.core.network.ConnectivityMonitor
import com.agrosoft.app.core.ui.toUiText
import com.agrosoft.app.data.actividades.ActividadResumen
import com.agrosoft.app.data.actividades.ActividadesRepository
import com.agrosoft.app.data.territorio.TerritorioRepository
import com.agrosoft.app.data.territorio.cultivoDetalle
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Actividades de un cultivo. Muestra lo guardado en el teléfono (incluido lo pendiente de enviar) y
 * lo actualiza desde el backend al abrir y al recuperar la conexión. No depende del rol.
 */
class ActividadesViewModel(
    private val repository: ActividadesRepository,
    territorio: TerritorioRepository,
    private val connectivity: ConnectivityMonitor,
    private val cultivoId: Long,
) : ViewModel() {

    private val refreshing = MutableStateFlow(true)
    private val failure = MutableStateFlow<ApiError?>(null)
    private var refreshJob: Job? = null

    private data class Stored(
        val items: List<ActividadResumen>,
        val cultivoName: String,
        val accepts: Boolean,
        val updatedAt: Long?,
    )

    private val stored = combine(
        repository.observeByCultivo(cultivoId),
        territorio.snapshot,
        repository.observeUpdatedAt(),
    ) { items, snapshot, updatedAt ->
        val cultivo = snapshot.cultivoDetalle(cultivoId)
        Stored(
            items = items,
            cultivoName = cultivo?.nombre.orEmpty(),
            accepts = cultivo?.estado !in CLOSED_CROP_STATES,
            updatedAt = updatedAt,
        )
    }

    val uiState: StateFlow<ActividadesUiState> = combine(
        stored,
        refreshing,
        failure,
    ) { data, isRefreshing, error ->
        val hasCache = data.updatedAt != null || data.items.isNotEmpty()
        ActividadesUiState(
            cultivoName = data.cultivoName,
            items = data.items,
            isLoading = isRefreshing && !hasCache,
            cultivoAcceptsActivities = data.accepts,
            // Sin conexión con datos guardados no es un error: el aviso de la barra ya lo indica.
            error = error?.takeUnless { it is ApiError.Network && hasCache }?.toUiText(),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), ActividadesUiState())

    init {
        refresh()
        connectivity.online.drop(1).filter { it }.onEach { refresh() }.launchIn(viewModelScope)
    }

    fun refresh() {
        if (refreshJob?.isActive == true) return
        refreshJob = viewModelScope.launch {
            // Sin conexión no se intenta la llamada: se muestra lo guardado.
            if (!connectivity.isOnline()) {
                failure.value = ApiError.Network
                refreshing.value = false
                return@launch
            }
            refreshing.value = true
            failure.value = (repository.refresh() as? ApiResult.Failure)?.error
            refreshing.value = false
        }
    }

    companion object {
        private const val STOP_TIMEOUT_MS = 5_000L
        private val CLOSED_CROP_STATES = setOf("finalizado", "cancelado")

        fun factory(container: AppContainer, cultivoId: Long) = viewModelFactory {
            initializer {
                ActividadesViewModel(
                    container.actividadesRepository,
                    container.territorioRepository,
                    container.connectivity,
                    cultivoId,
                )
            }
        }
    }
}
