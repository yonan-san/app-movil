package com.agrosoft.app.feature.auth.login

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    /** Por ahora es solo visual: no cambia nada de la sesión. */
    val rememberMe: Boolean = false,
)
