package com.agrosoft.app.feature.territorio.unidad

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.agrosoft.app.core.di.AppContainer
import com.agrosoft.app.data.territorio.TerritorioRepository
import com.agrosoft.app.data.territorio.unidadDetalle
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Detalle de una unidad: sus lotes, sublotes y cultivos, leídos de lo guardado en el dispositivo. */
class UnidadViewModel(
    private val repository: TerritorioRepository,
    unitId: Long,
) : ViewModel() {

    val uiState: StateFlow<UnidadUiState> = repository.snapshot
        .map { UnidadUiState(detail = it.unidadDetalle(unitId), isLoading = false, lastUpdated = it.updatedAt) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UnidadUiState())

    /** Reenvía un cultivo que el servidor rechazó. */
    fun retry(id: Long) {
        viewModelScope.launch { repository.retryCultivo(id) }
    }

    /** Descarta un cultivo que nunca llegó al servidor. */
    fun discard(id: Long) {
        viewModelScope.launch { repository.discardCultivo(id) }
    }

    companion object {
        private const val STOP_TIMEOUT_MS = 5_000L

        fun factory(container: AppContainer, unitId: Long) = viewModelFactory {
            initializer { UnidadViewModel(container.territorioRepository, unitId) }
        }
    }
}
