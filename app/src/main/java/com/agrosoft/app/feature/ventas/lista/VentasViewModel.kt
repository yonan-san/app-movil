package com.agrosoft.app.feature.ventas.lista

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.agrosoft.app.core.di.AppContainer
import com.agrosoft.app.core.network.ApiError
import com.agrosoft.app.core.network.ApiResult
import com.agrosoft.app.core.network.ConnectivityMonitor
import com.agrosoft.app.core.ui.toUiText
import com.agrosoft.app.data.territorio.TerritorioRepository
import com.agrosoft.app.data.territorio.cultivoDetalle
import com.agrosoft.app.data.ventas.VentasRepository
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
 * Ventas de un cultivo. Muestra lo guardado en el teléfono (incluido lo pendiente de enviar) y lo actualiza
 * desde el backend al abrir y al recuperar la conexión. También deja guardados los clientes y las cosechas
 * para que el formulario funcione sin internet.
 */
class VentasViewModel(
    private val repository: VentasRepository,
    territorio: TerritorioRepository,
    private val connectivity: ConnectivityMonitor,
    private val cultivoId: Long,
) : ViewModel() {

    private val refreshing = MutableStateFlow(true)
    private val failure = MutableStateFlow<ApiError?>(null)
    private val loadedOnce = MutableStateFlow(false)
    private var refreshJob: Job? = null

    val uiState: StateFlow<VentasUiState> = combine(
        repository.observeByCultivo(cultivoId),
        territorio.snapshot,
        refreshing,
        failure,
        loadedOnce,
    ) { items, snapshot, isRefreshing, error, loaded ->
        val hasCache = loaded || items.isNotEmpty()
        VentasUiState(
            cultivoName = snapshot.cultivoDetalle(cultivoId)?.nombre.orEmpty(),
            items = items,
            isLoading = isRefreshing && !hasCache,
            // Sin conexión con datos guardados no es un error: el aviso de la barra ya lo indica.
            error = error?.takeUnless { it is ApiError.Network && hasCache }?.toUiText(),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), VentasUiState())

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
            val result = repository.refresh()
            failure.value = (result as? ApiResult.Failure)?.error
            if (result is ApiResult.Success) loadedOnce.value = true
            refreshing.value = false
        }
    }

    /** Reenvía una venta que el servidor rechazó. */
    fun retry(id: Long) {
        viewModelScope.launch { repository.retry(id) }
    }

    /** Descarta una venta que nunca llegó al servidor. */
    fun discard(id: Long) {
        viewModelScope.launch { repository.discard(id) }
    }

    companion object {
        private const val STOP_TIMEOUT_MS = 5_000L

        fun factory(container: AppContainer, cultivoId: Long) = viewModelFactory {
            initializer {
                VentasViewModel(container.ventasRepository, container.territorioRepository, container.connectivity, cultivoId)
            }
        }
    }
}
