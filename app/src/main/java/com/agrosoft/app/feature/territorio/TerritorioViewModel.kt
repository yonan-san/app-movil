package com.agrosoft.app.feature.territorio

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
import com.agrosoft.app.data.territorio.unidadesResumen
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
 * Lista de unidades productivas. Muestra lo guardado en el dispositivo y lo actualiza desde el
 * backend al abrir y al recuperar la conexión. No depende del rol: quien tenga `territorio.ver`
 * (la navegación lo comprueba) puede reutilizarla.
 */
class TerritorioViewModel(
    private val repository: TerritorioRepository,
    private val connectivity: ConnectivityMonitor,
) : ViewModel() {

    private val refreshing = MutableStateFlow(true)
    private val failure = MutableStateFlow<ApiError?>(null)
    private var refreshJob: Job? = null

    val uiState: StateFlow<TerritorioUiState> = combine(
        repository.snapshot,
        refreshing,
        failure,
        connectivity.online,
    ) { snapshot, isRefreshing, error, online ->
        val hasCache = snapshot.updatedAt != null
        TerritorioUiState(
            units = snapshot.unidadesResumen(),
            isLoading = isRefreshing && !hasCache,
            lastUpdated = snapshot.updatedAt,
            isOffline = !online,
            // Sin conexión con datos guardados no es un error: el aviso de la barra ya lo indica.
            error = error?.takeUnless { it is ApiError.Network && hasCache }?.toUiText(),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), TerritorioUiState())

    init {
        refresh()
        connectivity.online.drop(1).filter { it }.onEach { refresh() }.launchIn(viewModelScope)
    }

    fun refresh() {
        if (refreshJob?.isActive == true) return
        refreshJob = viewModelScope.launch {
            // Sin conexión no se intenta la llamada (esperaría el tiempo de espera completo): se muestra lo guardado.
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

        fun factory(container: AppContainer) = viewModelFactory {
            initializer { TerritorioViewModel(container.territorioRepository, container.connectivity) }
        }
    }
}
