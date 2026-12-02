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

/** Detalle de una unidad: sus lotes, sublotes y cultivos, leídos de lo guardado en el dispositivo. */
class UnidadViewModel(
    repository: TerritorioRepository,
    unitId: Long,
) : ViewModel() {

    val uiState: StateFlow<UnidadUiState> = repository.snapshot
        .map { UnidadUiState(detail = it.unidadDetalle(unitId), isLoading = false) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UnidadUiState())

    companion object {
        private const val STOP_TIMEOUT_MS = 5_000L

        fun factory(container: AppContainer, unitId: Long) = viewModelFactory {
            initializer { UnidadViewModel(container.territorioRepository, unitId) }
        }
    }
}
