package com.agrosoft.app.feature.actividades.detalle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.agrosoft.app.core.di.AppContainer
import com.agrosoft.app.core.network.ConnectivityMonitor
import com.agrosoft.app.data.actividades.ActividadesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Detalle de una actividad con sus evidencias, leído de lo guardado en el teléfono. */
class ActividadDetalleViewModel(
    private val repository: ActividadesRepository,
    private val connectivity: ConnectivityMonitor,
    private val activityId: Long,
) : ViewModel() {

    val uiState: StateFlow<ActividadDetalleUiState> = combine(
        repository.observe(activityId),
        repository.observeEvidences(activityId),
        connectivity.online,
    ) { activity, evidences, online ->
        ActividadDetalleUiState(activity = activity, evidences = evidences, isLoading = false, isOffline = !online)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), ActividadDetalleUiState())

    init {
        refreshEvidences()
        connectivity.online.drop(1).filter { it }.onEach { refreshEvidences() }.launchIn(viewModelScope)
    }

    /** Descarga las evidencias para tenerlas también sin internet; sin red se muestran las guardadas. */
    private fun refreshEvidences() {
        viewModelScope.launch {
            if (connectivity.isOnline()) repository.refreshEvidences(activityId)
        }
    }

    /** Foto guardada en el teléfono; se lee fuera del hilo principal. */
    fun photo(name: String): ByteArray? = repository.photo(name)

    /** Completar funciona sin internet: queda "completada, pendiente de sincronizar". */
    fun complete() {
        viewModelScope.launch { repository.complete(activityId) }
    }

    fun retry() {
        viewModelScope.launch { repository.retry(activityId) }
    }

    fun dismissRejection() {
        viewModelScope.launch { repository.dismissRejection(activityId) }
    }

    /** Descarta una actividad que nunca llegó al servidor; [onDone] vuelve a la lista. */
    fun discard(onDone: () -> Unit) {
        viewModelScope.launch {
            repository.discard(activityId)
            onDone()
        }
    }

    fun discardEvidence(id: Long) {
        viewModelScope.launch { repository.discardEvidence(id) }
    }

    companion object {
        private const val STOP_TIMEOUT_MS = 5_000L

        fun factory(container: AppContainer, activityId: Long) = viewModelFactory {
            initializer {
                ActividadDetalleViewModel(container.actividadesRepository, container.connectivity, activityId)
            }
        }
    }
}
