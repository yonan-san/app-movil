package com.agrosoft.app.data.auth

import kotlinx.serialization.Serializable

// Cuerpos de /auth/*. El login usa `email`; registro y verificación usan `correo`.

@Serializable
data class LoginRequest(val email: String, val password: String)

@Serializable
data class UsuarioDto(
    val id: Int,
    val nombre: String,
    val apellido: String,
    val correo: String,
    val estado: String? = null,
    val rol: String? = null,
)

@Serializable
data class LoginResponse(val token: String, val usuario: UsuarioDto)

@Serializable
data class RegisterRequest(
    val nombre: String,
    val apellido: String,
    val identificacion: String,
    val correo: String,
    val password: String,
    val rol: String,
    val programaFormacion: String,
    val idFicha: Int,
    /** Se omite cuando es null: el backend rechaza cadenas vacías en opcionales. */
    val telefono: String? = null,
    /** Data URL (`data:image/jpeg;base64,...`); se omite sin foto. */
    val fotoPerfil: String? = null,
)

@Serializable
data class VerifyRequest(val correo: String, val codigo: String)

@Serializable
data class ResendRequest(val correo: String)

@Serializable
data class ForgotPasswordRequest(val email: String)

@Serializable
data class MessageResponse(val mensaje: String? = null)
