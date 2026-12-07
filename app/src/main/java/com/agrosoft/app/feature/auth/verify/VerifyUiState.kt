package com.agrosoft.app.feature.auth.verify

import com.agrosoft.app.core.ui.UiText
import com.agrosoft.app.core.ui.components.CODE_INPUT_LENGTH

/** Vigencia del código en el backend: 10 minutos. */
const val CODE_LIFETIME_SECONDS = 600

data class VerifyUiState(
    /** Correo con el inicio oculto, por ejemplo "•••••••@correo.com". */
    val maskedEmail: String = "",
    val code: String = "",
    val secondsLeft: Int = CODE_LIFETIME_SECONDS,
    val isLoading: Boolean = false,
    val isResending: Boolean = false,
    val error: UiText? = null,
    val notice: UiText? = null,
    /** La cuenta se creó, pero la foto de perfil no se guardó. */
    val photoNotSaved: Boolean = false,
    /** El código se validó: la pantalla vuelve al Login y consume este valor. */
    val verified: Boolean = false,
) {
    val isExpired: Boolean get() = secondsLeft <= 0
    val canSubmit: Boolean get() = code.length == CODE_INPUT_LENGTH && !isExpired && !isLoading
}
