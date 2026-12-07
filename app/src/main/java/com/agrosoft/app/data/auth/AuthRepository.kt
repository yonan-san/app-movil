package com.agrosoft.app.data.auth

import com.agrosoft.app.core.network.ApiCaller
import com.agrosoft.app.core.network.ApiError
import com.agrosoft.app.core.network.ApiResult
import com.agrosoft.app.core.session.AppRole
import com.agrosoft.app.core.session.LogoutReason
import com.agrosoft.app.core.session.SessionManager
import com.agrosoft.app.core.session.SessionState
import com.agrosoft.app.core.session.SessionUser
import com.agrosoft.app.data.permisos.PermisosApi
import com.agrosoft.app.data.permisos.PermisosStore
import okio.ByteString.Companion.toByteString

sealed interface LoginResult {
    data class Success(val role: AppRole) : LoginResult

    /** La cuenta existe pero falta verificar el correo: se lleva a la pantalla del código. */
    data class NeedsVerification(val email: String) : LoginResult

    /** El Administrador usa solo la web. */
    data object AdminNotAllowed : LoginResult
    data object Inactive : LoginResult
    data object InvalidCredentials : LoginResult
    data class Failure(val error: ApiError) : LoginResult
}

sealed interface RegisterResult {
    data object Success : RegisterResult

    /** 503: la cuenta quedó creada pero el correo con el código no salió; se puede reenviar. */
    data object CodeNotSent : RegisterResult
    data object EmailTaken : RegisterResult
    data object IdentificationTaken : RegisterResult
    data class Failure(val error: ApiError) : RegisterResult

    /** El servidor rechazó la foto y se registró sin ella; [result] es lo que pasó en ese segundo intento. */
    data class PhotoRejected(val result: RegisterResult) : RegisterResult
}

data class RegisterData(
    val firstName: String,
    val lastName: String,
    val identification: String,
    val phone: String,
    val email: String,
    val programApiName: String,
    val ficha: Int,
    val password: String,
    /** Foto de perfil ya comprimida (JPEG), si eligió una. */
    val photo: ByteArray? = null,
)

/** Rol que envía siempre el registro de la móvil: quien se registra desde la app es Aprendiz. */
const val REGISTER_ROLE = "APRENDIZ"

class AuthRepository(
    private val authApi: AuthApi,
    private val permisosApi: PermisosApi,
    private val permisosStore: PermisosStore,
    private val session: SessionManager,
    private val caller: ApiCaller,
    /** Se ejecuta al cerrar sesión por decisión del usuario (por ejemplo, para vaciar cachés de datos). */
    private val onLoggedOut: suspend () -> Unit = {},
) {

    suspend fun login(email: String, password: String): LoginResult {
        val login = when (val result = caller.call { authApi.login(LoginRequest(email.trim().lowercase(), password)) }) {
            is ApiResult.Success -> result.value
            is ApiResult.Failure -> return loginFailure(result.error, email)
        }
        // El Administrador y los roles desconocidos no entran: el token no se guarda.
        if (AppRole.fromApi(login.usuario.rol) == null) return LoginResult.AdminNotAllowed

        val permisos = when (val result = caller.call { permisosApi.mine("Bearer ${login.token}") }) {
            is ApiResult.Success -> result.value
            is ApiResult.Failure -> return when ((result.error as? ApiError.Http)?.status) {
                HTTP_FORBIDDEN -> LoginResult.Inactive
                else -> LoginResult.Failure(result.error)
            }
        }
        val role = AppRole.fromApi(permisos.rol) ?: return LoginResult.AdminNotAllowed

        permisosStore.replace(permisos.permisos)
        val user = login.usuario.run { SessionUser(id, nombre, apellido, correo, role.apiName) }
        session.open(login.token, user, role)
        return LoginResult.Success(role)
    }

    private fun loginFailure(error: ApiError, email: String): LoginResult {
        if (error !is ApiError.Http || error.status != HTTP_UNAUTHORIZED) return LoginResult.Failure(error)
        // El backend no manda un código de error: se distingue el caso por su mensaje.
        val text = error.message.lowercase()
        return when {
            text.contains(UNVERIFIED_MARKER) -> LoginResult.NeedsVerification(email.trim().lowercase())
            text.contains(INACTIVE_MARKER) -> LoginResult.Inactive
            else -> LoginResult.InvalidCredentials
        }
    }

    suspend fun register(data: RegisterData): RegisterResult {
        val body = RegisterRequest(
            nombre = data.firstName.trim(),
            apellido = data.lastName.trim(),
            identificacion = data.identification.trim(),
            correo = data.email.trim().lowercase(),
            password = data.password,
            rol = REGISTER_ROLE,
            programaFormacion = data.programApiName,
            idFicha = data.ficha,
            telefono = data.phone.trim().ifEmpty { null },
            fotoPerfil = data.photo?.let { "data:image/jpeg;base64," + it.toByteString().base64() },
        )
        return when (val result = caller.call { authApi.register(body) }) {
            is ApiResult.Success -> RegisterResult.Success
            is ApiResult.Failure ->
                // La foto es opcional: si es lo que el servidor rechaza, la cuenta se crea sin ella.
                if (body.fotoPerfil != null && isPhotoRejection(result.error)) {
                    RegisterResult.PhotoRejected(register(data.copy(photo = null)))
                } else {
                    registerFailure(result.error)
                }
        }
    }

    private fun isPhotoRejection(error: ApiError): Boolean = error is ApiError.Http &&
        (error.status == HTTP_TOO_LARGE || (error.status == HTTP_BAD_REQUEST && error.message.contains("fotoPerfil")))

    private fun registerFailure(error: ApiError): RegisterResult = when {
        error is ApiError.Http && error.status == HTTP_CONFLICT ->
            if (error.message.lowercase().contains("identific")) {
                RegisterResult.IdentificationTaken
            } else {
                RegisterResult.EmailTaken
            }
        error is ApiError.Server && error.status == HTTP_UNAVAILABLE -> RegisterResult.CodeNotSent
        else -> RegisterResult.Failure(error)
    }

    suspend fun verifyEmail(email: String, code: String): ApiResult<Unit> =
        unit(caller.call { authApi.verifyEmail(VerifyRequest(email.trim().lowercase(), code)) })

    suspend fun resendCode(email: String): ApiResult<Unit> =
        unit(caller.call { authApi.resendCode(ResendRequest(email.trim().lowercase())) })

    suspend fun requestPasswordReset(email: String): ApiResult<Unit> =
        unit(caller.call { authApi.forgotPassword(ForgotPasswordRequest(email.trim().lowercase())) })

    /** Cierra la sesión y borra permisos. Los datos pendientes de sincronizar no se tocan. */
    suspend fun logout() {
        permisosStore.clear()
        onLoggedOut()
        session.close(LogoutReason.USER)
    }

    /**
     * Comprueba con el servidor que la cuenta siga activa y que el rol sea válido.
     * Sin conexión no hace nada: la sesión guardada sigue abierta.
     */
    suspend fun revalidateSession() {
        if (session.state.value !is SessionState.LoggedIn) return
        val token = session.token ?: return
        when (val result = caller.call { permisosApi.mine("Bearer $token") }) {
            is ApiResult.Success -> {
                if (AppRole.fromApi(result.value.rol) == null) {
                    permisosStore.clear()
                    session.close(LogoutReason.ADMIN)
                } else {
                    permisosStore.replace(result.value.permisos)
                }
            }
            is ApiResult.Failure -> when ((result.error as? ApiError.Http)?.status) {
                HTTP_FORBIDDEN -> {
                    permisosStore.clear()
                    session.close(LogoutReason.DEACTIVATED)
                }
                HTTP_UNAUTHORIZED -> session.close(LogoutReason.EXPIRED)
                else -> Unit
            }
        }
    }

    private fun unit(result: ApiResult<*>): ApiResult<Unit> = when (result) {
        is ApiResult.Success -> ApiResult.Success(Unit)
        is ApiResult.Failure -> result
    }

    private companion object {
        const val HTTP_BAD_REQUEST = 400
        const val HTTP_TOO_LARGE = 413
        const val HTTP_UNAUTHORIZED = 401
        const val HTTP_FORBIDDEN = 403
        const val HTTP_CONFLICT = 409
        const val HTTP_UNAVAILABLE = 503
        const val UNVERIFIED_MARKER = "verificar tu correo"
        const val INACTIVE_MARKER = "inactiva"
    }
}
