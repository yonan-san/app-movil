package com.agrosoft.app.feature.auth.register

data class RegisterUiState(
    val firstName: String = "",
    val lastName: String = "",
    val identification: String = "",
    val phone: String = "",
    val email: String = "",
    /** Rol que pide la persona; el valor por defecto es Aprendiz, como en el diseño. */
    val role: RegisterRole = RegisterRole.APPRENTICE,
    /** Clave del programa elegido, o null si aún no se elige. */
    val program: RegisterProgram? = null,
    val ficha: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isPasswordVisible: Boolean = false,
)

enum class RegisterProgram { ADSO, FARMERS }

/**
 * Roles que se pueden pedir desde la móvil. [apiValue] es el valor que espera el campo `rol`
 * de `POST /auth/register` (enum `RolNombre` del backend). El Administrador no se puede pedir.
 */
enum class RegisterRole(val apiValue: String) {
    APPRENTICE("APRENDIZ"),
    TECHNICIAN("ENCARGADO_TECNICO"),
}
