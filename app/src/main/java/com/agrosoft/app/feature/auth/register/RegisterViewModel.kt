package com.agrosoft.app.feature.auth.register

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class RegisterViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onFirstNameChange(value: String) = _uiState.update { it.copy(firstName = value) }

    fun onLastNameChange(value: String) = _uiState.update { it.copy(lastName = value) }

    fun onIdentificationChange(value: String) = _uiState.update { it.copy(identification = value) }

    fun onPhoneChange(value: String) = _uiState.update { it.copy(phone = value) }

    fun onEmailChange(value: String) = _uiState.update { it.copy(email = value) }

    fun onRoleChange(value: RegisterRole) = _uiState.update { it.copy(role = value) }

    fun onProgramChange(value: RegisterProgram) = _uiState.update { it.copy(program = value) }

    fun onFichaChange(value: String) = _uiState.update { it.copy(ficha = value) }

    fun onPasswordChange(value: String) = _uiState.update { it.copy(password = value) }

    fun onConfirmPasswordChange(value: String) = _uiState.update { it.copy(confirmPassword = value) }

    fun onTogglePasswordVisibility() =
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
}
