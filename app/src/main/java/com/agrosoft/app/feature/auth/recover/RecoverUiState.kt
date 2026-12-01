package com.agrosoft.app.feature.auth.recover

import com.agrosoft.app.core.ui.UiText

data class RecoverUiState(
    val email: String = "",
    val isLoading: Boolean = false,
    val error: UiText? = null,
    /** Correo al que se envió el enlace: la pantalla navega a "Correo enviado" y lo consume. */
    val sentToEmail: String? = null,
)
