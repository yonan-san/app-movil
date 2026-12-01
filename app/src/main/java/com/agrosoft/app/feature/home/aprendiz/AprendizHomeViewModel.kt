package com.agrosoft.app.feature.home.aprendiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.agrosoft.app.core.di.AppContainer
import com.agrosoft.app.core.session.SessionManager
import com.agrosoft.app.core.session.SessionState
import com.agrosoft.app.data.auth.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AprendizHomeViewModel(
    sessionManager: SessionManager,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AprendizHomeUiState(name = (sessionManager.state.value as? SessionState.LoggedIn)?.user?.fullName.orEmpty())
    )
    val uiState: StateFlow<AprendizHomeUiState> = _uiState.asStateFlow()

    fun onLogout() {
        if (_uiState.value.isLoggingOut) return
        _uiState.update { it.copy(isLoggingOut = true) }
        // Al cerrar la sesión, la navegación vuelve sola al Login.
        viewModelScope.launch { authRepository.logout() }
    }

    companion object {
        fun factory(container: AppContainer) = viewModelFactory {
            initializer { AprendizHomeViewModel(container.sessionManager, container.authRepository) }
        }
    }
}
