package com.agrosoft.app.feature.notificaciones

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.agrosoft.app.core.di.AppContainer
import com.agrosoft.app.core.network.ApiError
import com.agrosoft.app.core.network.ApiResult
import com.agrosoft.app.core.network.ConnectivityMonitor
import com.agrosoft.app.core.ui.toUiText
import com.agrosoft.app.data.notificaciones.NotificacionesRepository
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
 * Notificaciones del técnico. Muestra lo guardado en el teléfono y lo actualiza desde el backend al abrir y
 * al recuperar la conexión. Tocar un aviso lo marca como leído (sin internet queda en la cola).
 */
class NotificacionesViewModel(
    private val repository: NotificacionesRepository,
    private val connectivity: ConnectivityMonitor,
) : ViewModel() {

    private val refreshing = MutableStateFlow(true)
    private val failure = MutableStateFlow<ApiError?>(null)
    private val loadedOnce = MutableStateFlow(false)
    private var refreshJob: Job? = null

    val uiState: StateFlow<NotificacionesUiState> = combine(
        repository.observe(),
        refreshing,
        failure,
        loadedOnce,
        repository.observeUpdatedAt(),
    ) { items, isRefreshing, error, loaded, updatedAt ->
        val hasCache = loaded || items.isNotEmpty()
        NotificacionesUiState(
            items = items,
            lastUpdated = updatedAt,
            isLoading = isRefreshing && !hasCache,
            // Sin conexión con datos guardados no es un error: el aviso de la barra ya lo indica.
            error = error?.takeUnless { it is ApiError.Network && hasCache }?.toUiText(),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), NotificacionesUiState())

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

    /** Marca el aviso como leído; no navega a ningún sitio. */
    fun onNoticeClick(id: Long) {
        viewModelScope.launch { repository.markRead(id) }
    }

    companion object {
        private const val STOP_TIMEOUT_MS = 5_000L

        fun factory(container: AppContainer) = viewModelFactory {
            initializer { NotificacionesViewModel(container.notificacionesRepository, container.connectivity) }
        }
    }
}
