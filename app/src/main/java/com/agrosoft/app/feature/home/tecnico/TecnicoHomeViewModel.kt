package com.agrosoft.app.feature.home.tecnico

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.agrosoft.app.core.di.AppContainer
import com.agrosoft.app.core.session.SessionManager
import com.agrosoft.app.core.session.SessionState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class TecnicoHomeViewModel(sessionManager: SessionManager) : ViewModel() {

    private val _uiState = MutableStateFlow(
        TecnicoHomeUiState(name = (sessionManager.state.value as? SessionState.LoggedIn)?.user?.nombre.orEmpty())
    )
    val uiState: StateFlow<TecnicoHomeUiState> = _uiState.asStateFlow()

    companion object {
        fun factory(container: AppContainer) = viewModelFactory {
            initializer { TecnicoHomeViewModel(container.sessionManager) }
        }
    }
}
