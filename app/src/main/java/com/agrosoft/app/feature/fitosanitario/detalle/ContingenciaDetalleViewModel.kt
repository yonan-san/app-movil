package com.agrosoft.app.feature.fitosanitario.detalle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.agrosoft.app.core.di.AppContainer
import com.agrosoft.app.core.network.ConnectivityMonitor
import com.agrosoft.app.data.fitosanitario.FitosanitarioRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Detalle de una contingencia (solo consulta), leído de lo guardado en el teléfono. */
class ContingenciaDetalleViewModel(
    private val repository: FitosanitarioRepository,
    private val connectivity: ConnectivityMonitor,
    private val id: Long,
) : ViewModel() {

    val uiState: StateFlow<ContingenciaDetalleUiState> = repository.observe(id)
        .map { ContingenciaDetalleUiState(item = it, isLoading = false) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), ContingenciaDetalleUiState())

    init {
        refreshPhotos()
        connectivity.online.drop(1).filter { it }.onEach { refreshPhotos() }.launchIn(viewModelScope)
    }

    /** La lista no trae las fotos: se descargan aquí para verlas también sin internet. */
    private fun refreshPhotos() {
        viewModelScope.launch {
            if (connectivity.isOnline()) repository.refreshPhotos(id)
        }
    }

    /** Foto guardada en el teléfono; se lee fuera del hilo principal. */
    fun photo(name: String): ByteArray? = repository.photo(name)

    companion object {
        private const val STOP_TIMEOUT_MS = 5_000L

        fun factory(container: AppContainer, id: Long) = viewModelFactory {
            initializer { ContingenciaDetalleViewModel(container.fitosanitarioRepository, container.connectivity, id) }
        }
    }
}
