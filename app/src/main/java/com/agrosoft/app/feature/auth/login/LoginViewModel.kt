package com.agrosoft.app.feature.auth.login

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.agrosoft.app.R
import com.agrosoft.app.core.di.AppContainer
import com.agrosoft.app.core.navigation.AppRoutes
import com.agrosoft.app.core.session.LogoutReason
import com.agrosoft.app.core.session.SessionManager
import com.agrosoft.app.core.session.SessionState
import com.agrosoft.app.core.ui.UiText
import com.agrosoft.app.core.ui.toUiText
import com.agrosoft.app.core.validation.FormValidators
import com.agrosoft.app.data.auth.AuthRepository
import com.agrosoft.app.data.auth.LoginResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(
    private val authRepository: AuthRepository,
    private val sessionManager: SessionManager,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState(error = logoutMessage()))
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    init {
        sessionManager.clearLogoutReason()
        // La verificación del correo deja un aviso en esta pantalla al volver.
        viewModelScope.launch {
            savedStateHandle.getStateFlow(AppRoutes.KEY_EMAIL_VERIFIED, false).collect { verified ->
                _uiState.update {
                    it.copy(notice = if (verified) UiText.Resource(R.string.login_notice_verified) else null)
                }
            }
        }
    }

    private fun logoutMessage(): UiText? {
        val reason = (sessionManager.state.value as? SessionState.LoggedOut)?.reason
        return when (reason) {
            LogoutReason.EXPIRED -> UiText.Resource(R.string.login_session_expired)
            LogoutReason.DEACTIVATED -> UiText.Resource(R.string.login_error_inactive)
            LogoutReason.ADMIN -> UiText.Resource(R.string.login_error_admin)
            LogoutReason.USER, null -> null
        }
    }

    fun onEmailChange(email: String) {
        _uiState.update { it.copy(email = email, error = null) }
    }

    fun onPasswordChange(password: String) {
        _uiState.update { it.copy(password = password, error = null) }
    }

    fun onTogglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun onRememberMeChange(rememberMe: Boolean) {
        _uiState.update { it.copy(rememberMe = rememberMe) }
    }

    fun onVerificationNavigationHandled() {
        _uiState.update { it.copy(emailToVerify = null) }
    }

    fun onSubmit() {
        val state = _uiState.value
        if (state.isLoading) return
        val problem = validate(state)
        if (problem != null) {
            _uiState.update { it.copy(error = UiText.Resource(problem)) }
            return
        }
        savedStateHandle[AppRoutes.KEY_EMAIL_VERIFIED] = false
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            val result = authRepository.login(state.email, state.password)
            _uiState.update { current ->
                when (result) {
                    // La sesión abierta hace que la navegación pase al inicio del rol.
                    is LoginResult.Success -> current.copy(isLoading = false)
                    is LoginResult.NeedsVerification ->
                        current.copy(isLoading = false, emailToVerify = result.email)
                    LoginResult.AdminNotAllowed ->
                        current.copy(isLoading = false, error = UiText.Resource(R.string.login_error_admin))
                    LoginResult.Inactive ->
                        current.copy(isLoading = false, error = UiText.Resource(R.string.login_error_inactive))
                    LoginResult.InvalidCredentials ->
                        current.copy(isLoading = false, error = UiText.Resource(R.string.login_error_credentials))
                    is LoginResult.Failure -> current.copy(isLoading = false, error = result.error.toUiText())
                }
            }
        }
    }

    private fun validate(state: LoginUiState): Int? = when {
        state.email.isBlank() -> R.string.login_error_email_required
        state.password.isEmpty() -> R.string.login_error_password_required
        !FormValidators.isValidEmail(state.email) -> R.string.error_email_invalid
        else -> null
    }

    companion object {
        fun factory(container: AppContainer) = viewModelFactory {
            initializer {
                LoginViewModel(container.authRepository, container.sessionManager, createSavedStateHandle())
            }
        }
    }
}
