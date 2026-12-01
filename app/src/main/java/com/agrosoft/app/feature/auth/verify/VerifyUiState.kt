package com.agrosoft.app.feature.auth.verify

import com.agrosoft.app.core.ui.components.CODE_INPUT_LENGTH

data class VerifyUiState(
    /** Correo con el inicio oculto, por ejemplo "•••••••@correo.com". */
    val maskedEmail: String = "",
    val code: String = "",
) {
    val isCodeComplete: Boolean get() = code.length == CODE_INPUT_LENGTH
}
