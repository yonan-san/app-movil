package com.agrosoft.app.core.session

import kotlinx.serialization.Serializable

/** Roles que pueden usar la app móvil. El Administrador usa solo la web. */
enum class AppRole(val apiName: String) {
    TECNICO("ENCARGADO_TECNICO"),
    APRENDIZ("APRENDIZ");

    /** El Aprendiz solo consulta: no crea, edita ni elimina nada, tenga los permisos que tenga. */
    val readOnly: Boolean get() = this == APRENDIZ

    companion object {
        /** Devuelve null para `ADMINISTRADOR`, para `null` y para cualquier rol desconocido. */
        fun fromApi(name: String?): AppRole? = entries.firstOrNull { it.apiName == name }
    }
}

/** Datos del usuario que se guardan con la sesión (la foto no se guarda aquí). */
@Serializable
data class SessionUser(
    val id: Int,
    val nombre: String,
    val apellido: String,
    val correo: String,
    /** Valor del backend: `ENCARGADO_TECNICO` o `APRENDIZ`. */
    val rol: String,
) {
    val appRole: AppRole? get() = AppRole.fromApi(rol)
    val fullName: String get() = "$nombre $apellido".trim()
}

/** Por qué se cerró la sesión; el Login lo usa para explicarlo. */
enum class LogoutReason { USER, EXPIRED, DEACTIVATED, ADMIN }

sealed interface SessionState {
    /** Todavía se está leyendo la sesión guardada. */
    data object Loading : SessionState
    data class LoggedIn(val user: SessionUser, val role: AppRole) : SessionState
    data class LoggedOut(val reason: LogoutReason = LogoutReason.USER) : SessionState
}

data class StoredSession(val token: String, val user: SessionUser)
