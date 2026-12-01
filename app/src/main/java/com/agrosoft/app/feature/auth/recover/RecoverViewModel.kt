package com.agrosoft.app.feature.auth.recover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.agrosoft.app.R
import com.agrosoft.app.core.di.AppContainer
import com.agrosoft.app.core.network.ApiResult
import com.agrosoft.app.core.ui.UiText
import com.agrosoft.app.core.ui.toUiText
import com.agrosoft.app.core.validation.FormValidators
import com.agrosoft.app.data.auth.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RecoverViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(RecoverUiState())
    val uiState: StateFlow<RecoverUiState> = _uiState.asStateFlow()

    fun onEmailChange(email: String) {
        _uiState.update { it.copy(email = email, error = null) }
    }

    fun onSentHandled() {
        _uiState.update { it.copy(sentToEmail = null) }
    }

    fun onSubmit() {
        val state = _uiState.value
        if (state.isLoading) return
        val problem = when {
            state.email.isBlank() -> R.string.login_error_email_required
            !FormValidators.isValidEmail(state.email) -> R.string.error_email_invalid
            else -> null
        }
        if (problem != null) {
            _uiState.update { it.copy(error = UiText.Resource(problem)) }
            return
        }
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            val email = state.email.trim().lowercase()
            val result = authRepository.requestPasswordReset(email)
            _uiState.update {
                when (result) {
                    is ApiResult.Success -> it.copy(isLoading = false, sentToEmail = email)
                    is ApiResult.Failure -> it.copy(isLoading = false, error = result.error.toUiText())
                }
            }
        }
    }

    companion object {
        fun factory(container: AppContainer) = viewModelFactory {
            initializer { RecoverViewModel(container.authRepository) }
        }
    }
}
