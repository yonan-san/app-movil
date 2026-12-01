package com.agrosoft.app.feature.auth.register

import com.agrosoft.app.core.ui.UiText

data class RegisterUiState(
    val firstName: String = "",
    val lastName: String = "",
    val identification: String = "",
    val phone: String = "",
    val email: String = "",
    /** Clave del programa elegido, o null si aún no se elige. */
    val program: RegisterProgram? = null,
    val ficha: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val error: UiText? = null,
    /** Correo de la cuenta creada: la pantalla navega a la verificación y lo consume. */
    val emailToVerify: String? = null,
    /** El correo con el código no salió (503): la verificación debe pedir uno nuevo. */
    val resendOnVerify: Boolean = false,
)

/** `apiName` es el valor que espera `programaFormacion` en el backend. */
enum class RegisterProgram(val apiName: String) {
    ADSO("ADSO"),
    FARMERS("AGRICULTORES"),
}
