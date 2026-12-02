package com.agrosoft.app

import com.agrosoft.app.core.network.ApiCaller
import com.agrosoft.app.core.session.SessionManager
import com.agrosoft.app.core.session.SessionStore
import com.agrosoft.app.core.session.StoredSession
import com.agrosoft.app.data.auth.AuthApi
import com.agrosoft.app.data.auth.AuthRepository
import com.agrosoft.app.data.auth.ForgotPasswordRequest
import com.agrosoft.app.data.auth.LoginRequest
import com.agrosoft.app.data.auth.LoginResponse
import com.agrosoft.app.data.auth.MessageResponse
import com.agrosoft.app.data.auth.RegisterRequest
import com.agrosoft.app.data.auth.ResendRequest
import com.agrosoft.app.data.auth.UsuarioDto
import com.agrosoft.app.data.auth.VerifyRequest
import com.agrosoft.app.data.permisos.PermisosApi
import com.agrosoft.app.data.permisos.PermisosResponse
import com.agrosoft.app.data.permisos.PermisosStore
import java.io.IOException
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import retrofit2.Response

class FakeSessionStore(var stored: StoredSession? = null) : SessionStore {
    override suspend fun read() = stored
    override suspend fun save(session: StoredSession) { stored = session }
    override suspend fun clear() { stored = null }
}

class FakePermisosStore : PermisosStore {
    override fun observe() = kotlinx.coroutines.flow.flowOf(keys)
    var keys: List<String> = emptyList()
    override suspend fun replace(keys: List<String>) { this.keys = keys }
    override suspend fun keys() = keys
    override suspend fun clear() { keys = emptyList() }
}

fun httpError(status: Int, body: String): HttpException =
    HttpException(Response.error<Any>(status, body.toResponseBody()))

/** Cada propiedad `…Handler` decide qué responde (o lanza) la llamada correspondiente. */
class FakeAuthApi : AuthApi {
    var loginHandler: () -> LoginResponse = { error("sin configurar") }
    var registerHandler: () -> MessageResponse = { MessageResponse("ok") }
    var verifyHandler: () -> MessageResponse = { MessageResponse("ok") }
    var resendHandler: () -> MessageResponse = { MessageResponse("ok") }
    var lastLogin: LoginRequest? = null
    var lastRegister: RegisterRequest? = null

    override suspend fun login(body: LoginRequest): LoginResponse { lastLogin = body; return loginHandler() }
    override suspend fun register(body: RegisterRequest): MessageResponse { lastRegister = body; return registerHandler() }
    override suspend fun verifyEmail(body: VerifyRequest) = verifyHandler()
    override suspend fun resendCode(body: ResendRequest) = resendHandler()
    override suspend fun forgotPassword(body: ForgotPasswordRequest) = MessageResponse("ok")
}

class FakePermisosApi : PermisosApi {
    var handler: () -> PermisosResponse = { PermisosResponse("APRENDIZ", listOf("actividades.ver")) }
    var lastAuthorization: String? = null
    override suspend fun mine(authorization: String): PermisosResponse {
        lastAuthorization = authorization
        return handler()
    }
}

fun loginResponse(rol: String?, token: String = "token-de-prueba") =
    LoginResponse(token, UsuarioDto(id = 7, nombre = "Carlos", apellido = "Prueba", correo = "c@agrosoft.co", rol = rol))

class AuthFixture(online: Boolean = true) {
    val authApi = FakeAuthApi()
    val permisosApi = FakePermisosApi()
    val permisosStore = FakePermisosStore()
    val sessionStore = FakeSessionStore()
    val session = SessionManager(sessionStore)
    private var onlineFlag = online
    val repository = AuthRepository(authApi, permisosApi, permisosStore, session, ApiCaller(isOnline = { onlineFlag }))

    fun goOffline() { onlineFlag = false }
}

fun offlineError() = IOException("sin red")
