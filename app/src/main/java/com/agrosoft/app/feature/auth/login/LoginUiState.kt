package com.agrosoft.app.feature.auth.login

import com.agrosoft.app.core.ui.UiText

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    /** Por ahora es solo visual: no cambia nada de la sesión. */
    val rememberMe: Boolean = false,
    val isLoading: Boolean = false,
    val error: UiText? = null,
    /** Aviso de éxito, por ejemplo tras verificar el correo. */
    val notice: UiText? = null,
    /** Correo de una cuenta sin verificar: la pantalla navega al código y lo consume. */
    val emailToVerify: String? = null,
)
