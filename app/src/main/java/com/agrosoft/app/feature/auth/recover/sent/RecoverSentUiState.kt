package com.agrosoft.app.feature.auth.recover.sent

data class RecoverSentUiState(
    /** Correo al que se pidió el enlace de recuperación. */
    val email: String = "",
)
