package com.agrosoft.app.feature.fitosanitario.lista

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.agrosoft.app.core.di.AppContainer
import com.agrosoft.app.core.network.ApiError
import com.agrosoft.app.core.network.ApiResult
import com.agrosoft.app.core.network.ConnectivityMonitor
import com.agrosoft.app.core.ui.toUiText
import com.agrosoft.app.data.fitosanitario.ContingenciaResumen
import com.agrosoft.app.data.fitosanitario.FitosanitarioRepository
import com.agrosoft.app.data.territorio.TerritorioRepository
import com.agrosoft.app.data.territorio.TerritorioSnapshot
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
 * Contingencias de un cultivo. Muestra lo guardado en el teléfono (incluido lo pendiente de enviar) y
 * lo actualiza desde el backend al abrir y al recuperar la conexión. No depende del rol.
 */
class ContingenciasViewModel(
    private val repository: FitosanitarioRepository,
    territorio: TerritorioRepository,
    private val connectivity: ConnectivityMonitor,
    private val cultivoId: Long,
) : ViewModel() {

    private val refreshing = MutableStateFlow(true)
    private val failure = MutableStateFlow<ApiError?>(null)
    private var refreshJob: Job? = null

    val uiState: StateFlow<ContingenciasUiState> = combine(
        repository.observeByCultivo(cultivoId),
        territorio.snapshot,
        repository.observeUpdatedAt(),
        refreshing,
        failure,
        connectivity.online,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val items = values[0] as List<ContingenciaResumen>
        val snapshot = values[1] as TerritorioSnapshot
        val updatedAt = values[2] as Long?
        val isRefreshing = values[3] as Boolean
        val error = values[4] as ApiError?
        val online = values[5] as Boolean
        val hasCache = updatedAt != null || items.isNotEmpty()
        ContingenciasUiState(
            cultivoName = snapshot.cultivoDetalle(cultivoId)?.nombre.orEmpty(),
            items = items,
            isLoading = isRefreshing && !hasCache,
            lastUpdated = updatedAt,
            isOffline = !online,
            // Sin conexión con datos guardados no es un error: el aviso de la barra ya lo indica.
            error = error?.takeUnless { it is ApiError.Network && hasCache }?.toUiText(),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), ContingenciasUiState())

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

    /** Reenvía una contingencia que el servidor rechazó. */
    fun retry(id: Long) {
        viewModelScope.launch { repository.retry(id) }
    }

    /** Descarta una contingencia que nunca llegó al servidor. */
    fun discard(id: Long) {
        viewModelScope.launch { repository.discard(id) }
    }

    companion object {
        private const val STOP_TIMEOUT_MS = 5_000L

        fun factory(container: AppContainer, cultivoId: Long) = viewModelFactory {
            initializer {
                ContingenciasViewModel(
                    container.fitosanitarioRepository,
                    container.territorioRepository,
                    container.connectivity,
                    cultivoId,
                )
            }
        }
    }
}
