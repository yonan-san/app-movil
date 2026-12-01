package com.agrosoft.app.core.validation

/** Validaciones mínimas compartidas por las pantallas de autenticación. */
object FormValidators {

    // Misma expresión que usa la web (LoginForm.tsx).
    private val EMAIL = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")

    fun isValidEmail(email: String): Boolean = EMAIL.matches(email.trim())

    fun isDigits(value: String): Boolean = value.isNotEmpty() && value.all { it in '0'..'9' }
}
