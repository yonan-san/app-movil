package com.agrosoft.app.feature.auth.register

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.agrosoft.app.R
import com.agrosoft.app.core.di.AppContainer
import com.agrosoft.app.core.ui.UiText
import com.agrosoft.app.core.ui.toUiText
import com.agrosoft.app.core.validation.FormValidators
import com.agrosoft.app.data.auth.AuthRepository
import com.agrosoft.app.data.auth.RegisterData
import com.agrosoft.app.data.auth.RegisterResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RegisterViewModel(
    private val authRepository: AuthRepository,
    /** Lee y comprime la foto de la dirección dada; nulo si no se puede leer. */
    private val loadPhoto: suspend (String) -> ByteArray?,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onFirstNameChange(value: String) = _uiState.update { it.copy(firstName = value, error = null) }

    fun onLastNameChange(value: String) = _uiState.update { it.copy(lastName = value, error = null) }

    fun onIdentificationChange(value: String) = _uiState.update { it.copy(identification = value, error = null) }

    fun onPhoneChange(value: String) = _uiState.update { it.copy(phone = value, error = null) }

    fun onEmailChange(value: String) = _uiState.update { it.copy(email = value, error = null) }

    fun onProgramChange(value: RegisterProgram) = _uiState.update { it.copy(program = value, error = null) }

    fun onFichaChange(value: String) = _uiState.update { it.copy(ficha = value.filter(Char::isDigit), error = null) }

    fun onPasswordChange(value: String) = _uiState.update { it.copy(password = value, error = null) }

    fun onConfirmPasswordChange(value: String) = _uiState.update { it.copy(confirmPassword = value, error = null) }

    fun onTogglePasswordVisibility() =
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }

    fun onPhotoPicked(uri: String) {
        _uiState.update { it.copy(isProcessingPhoto = true, photoError = false) }
        viewModelScope.launch {
            val photo = loadPhoto(uri)
            // Si falla se conserva la foto anterior, si había.
            _uiState.update { it.copy(isProcessingPhoto = false, photo = photo ?: it.photo, photoError = photo == null) }
        }
    }

    fun onRemovePhoto() = _uiState.update { it.copy(photo = null, photoError = false) }

    fun onVerificationNavigationHandled() = _uiState.update { it.copy(emailToVerify = null) }

    fun onSubmit() {
        val state = _uiState.value
        if (state.isLoading || state.isProcessingPhoto) return
        val problem = validate(state)
        if (problem != null) {
            _uiState.update { it.copy(error = UiText.Resource(problem)) }
            return
        }
        val data = RegisterData(
            firstName = state.firstName,
            lastName = state.lastName,
            identification = state.identification,
            phone = state.phone,
            email = state.email,
            programApiName = requireNotNull(state.program).apiName,
            ficha = requireNotNull(state.ficha.toIntOrNull()),
            password = state.password,
            photo = state.photo,
        )
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            val email = state.email.trim().lowercase()
            val outcome = authRepository.register(data)
            val result = if (outcome is RegisterResult.PhotoRejected) outcome.result else outcome
            _uiState.update { state ->
                val current = state.copy(photoNotSaved = outcome is RegisterResult.PhotoRejected)
                when (result) {
                    // Con 503 la cuenta quedó creada pero el código no salió: la verificación lo pide de nuevo.
                    RegisterResult.Success -> current.copy(isLoading = false, emailToVerify = email)
                    RegisterResult.CodeNotSent ->
                        current.copy(isLoading = false, emailToVerify = email, resendOnVerify = true)
                    RegisterResult.EmailTaken ->
                        current.copy(isLoading = false, error = UiText.Resource(R.string.register_error_email_taken))
                    RegisterResult.IdentificationTaken ->
                        current.copy(isLoading = false, error = UiText.Resource(R.string.register_error_id_taken))
                    is RegisterResult.Failure -> current.copy(isLoading = false, error = result.error.toUiText())
                    // El segundo intento va sin foto: no puede volver a rechazarla.
                    is RegisterResult.PhotoRejected -> current.copy(isLoading = false)
                }
            }
        }
    }

    private fun validate(state: RegisterUiState): Int? = when {
        state.firstName.isBlank() || state.lastName.isBlank() || state.identification.isBlank() ||
            state.email.isBlank() || state.password.isEmpty() || state.confirmPassword.isEmpty() ||
            state.program == null || state.ficha.isBlank() -> R.string.register_error_required
        !FormValidators.isValidEmail(state.email) -> R.string.error_email_invalid
        state.ficha.toIntOrNull() == null -> R.string.register_error_ficha
        state.password.length < MIN_PASSWORD_LENGTH -> R.string.register_error_password_short
        state.password != state.confirmPassword -> R.string.register_error_password_mismatch
        else -> null
    }

    companion object {
        private const val MIN_PASSWORD_LENGTH = 8

        fun factory(container: AppContainer) = viewModelFactory {
            initializer {
                RegisterViewModel(container.authRepository) { container.photoCompressor.compress(Uri.parse(it), upright = true) }
            }
        }
    }
}
