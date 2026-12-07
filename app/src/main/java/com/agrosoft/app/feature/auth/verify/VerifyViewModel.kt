package com.agrosoft.app.feature.auth.verify

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.agrosoft.app.R
import com.agrosoft.app.core.di.AppContainer
import com.agrosoft.app.core.navigation.AppRoutes
import com.agrosoft.app.core.network.ApiResult
import com.agrosoft.app.core.ui.UiText
import com.agrosoft.app.core.ui.toUiText
import com.agrosoft.app.data.auth.AuthRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class VerifyViewModel(
    private val authRepository: AuthRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val email: String = savedStateHandle[AppRoutes.ARG_EMAIL] ?: ""

    private val _uiState = MutableStateFlow(
        VerifyUiState(maskedEmail = maskEmail(email), photoNotSaved = savedStateHandle[AppRoutes.ARG_PHOTO_FAILED] ?: false),
    )
    val uiState: StateFlow<VerifyUiState> = _uiState.asStateFlow()

    init {
        // Cuenta regresiva de 10 min, como en la web.
        viewModelScope.launch {
            while (true) {
                delay(ONE_SECOND_MS)
                _uiState.update { if (it.secondsLeft > 0) it.copy(secondsLeft = it.secondsLeft - 1) else it }
            }
        }
        // Al llegar desde un login sin verificar (o un registro sin correo enviado) el código
        // anterior pudo vencer: se pide uno nuevo. Si el servidor lo rechaza (60 s) no se muestra error.
        if (savedStateHandle[AppRoutes.ARG_RESEND] ?: false) resend(silent = true)
    }

    fun onCodeChange(code: String) {
        _uiState.update { it.copy(code = code, error = null) }
    }

    fun onSubmit() {
        val state = _uiState.value
        if (state.isExpired) {
            _uiState.update { it.copy(error = UiText.Resource(R.string.verify_error_expired)) }
            return
        }
        if (!state.canSubmit) return
        _uiState.update { it.copy(isLoading = true, error = null, notice = null) }
        viewModelScope.launch {
            val result = authRepository.verifyEmail(email, state.code)
            _uiState.update {
                when (result) {
                    is ApiResult.Success -> it.copy(isLoading = false, verified = true)
                    is ApiResult.Failure -> it.copy(isLoading = false, error = result.error.toUiText())
                }
            }
        }
    }

    fun onResend() = resend(silent = false)

    private fun resend(silent: Boolean) {
        if (_uiState.value.isResending) return
        _uiState.update { it.copy(isResending = true, error = null) }
        viewModelScope.launch {
            val result = authRepository.resendCode(email)
            _uiState.update {
                when (result) {
                    is ApiResult.Success -> it.copy(
                        isResending = false,
                        code = "",
                        secondsLeft = CODE_LIFETIME_SECONDS,
                        notice = UiText.Resource(R.string.verify_resent),
                    )
                    is ApiResult.Failure -> it.copy(
                        isResending = false,
                        error = if (silent) null else result.error.toUiText(),
                    )
                }
            }
        }
    }

    fun onVerifiedHandled() = _uiState.update { it.copy(verified = false) }

    private fun maskEmail(email: String): String {
        val hidden = "•••••••"
        return if (email.contains('@')) hidden + "@" + email.substringAfterLast('@') else hidden + email.takeLast(4)
    }

    companion object {
        private const val ONE_SECOND_MS = 1_000L

        fun factory(container: AppContainer) = viewModelFactory {
            initializer { VerifyViewModel(container.authRepository, createSavedStateHandle()) }
        }
    }
}
