package com.agrosoft.app.feature.territorio.cultivo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.agrosoft.app.core.di.AppContainer
import com.agrosoft.app.data.territorio.TerritorioRepository
import com.agrosoft.app.data.territorio.cultivoDetalle
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Detalle de un cultivo (solo lectura), leído de lo guardado en el dispositivo. */
class CultivoViewModel(
    repository: TerritorioRepository,
    cropId: Long,
) : ViewModel() {

    val uiState: StateFlow<CultivoUiState> = repository.snapshot
        .map { CultivoUiState(crop = it.cultivoDetalle(cropId), isLoading = false) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), CultivoUiState())

    companion object {
        private const val STOP_TIMEOUT_MS = 5_000L

        fun factory(container: AppContainer, cropId: Long) = viewModelFactory {
            initializer { CultivoViewModel(container.territorioRepository, cropId) }
        }
    }
}
