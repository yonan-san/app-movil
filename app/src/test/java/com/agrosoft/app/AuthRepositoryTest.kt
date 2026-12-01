package com.agrosoft.app

import com.agrosoft.app.core.network.ApiError
import com.agrosoft.app.core.network.ApiResult
import com.agrosoft.app.core.session.AppRole
import com.agrosoft.app.core.session.LogoutReason
import com.agrosoft.app.core.session.SessionState
import com.agrosoft.app.data.auth.LoginResult
import com.agrosoft.app.data.auth.RegisterData
import com.agrosoft.app.data.auth.RegisterResult
import com.agrosoft.app.data.permisos.PermisosResponse
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthRepositoryTest {

    private val registerData = RegisterData("Ana", "Pérez", "123456", "", "Ana@Correo.com", "ADSO", 2500000, "Clave1234")

    @Test
    fun `login de tecnico abre sesion y guarda permisos`() = runTest {
        val f = AuthFixture()
        f.authApi.loginHandler = { loginResponse("ENCARGADO_TECNICO") }
        f.permisosApi.handler = { PermisosResponse("ENCARGADO_TECNICO", listOf("actividades.ver", "actividades.crear")) }

        val result = f.repository.login("  Tecnico@Agrosoft.co ", "Tecnico2026")

        assertEquals(LoginResult.Success(AppRole.TECNICO), result)
        assertEquals("tecnico@agrosoft.co", f.authApi.lastLogin?.email)
        assertEquals("Bearer token-de-prueba", f.permisosApi.lastAuthorization)
        assertEquals(listOf("actividades.ver", "actividades.crear"), f.permisosStore.keys)
        assertTrue(f.session.state.value is SessionState.LoggedIn)
        assertEquals("token-de-prueba", f.sessionStore.stored?.token)
    }

    @Test
    fun `administrador no entra y su token no se guarda`() = runTest {
        val f = AuthFixture()
        f.authApi.loginHandler = { loginResponse("ADMINISTRADOR") }

        assertEquals(LoginResult.AdminNotAllowed, f.repository.login("a@a.co", "x"))
        assertNull(f.sessionStore.stored)
        assertNull(f.session.token)
        assertTrue(f.permisosStore.keys.isEmpty())
    }

    @Test
    fun `rol nulo tampoco entra`() = runTest {
        val f = AuthFixture()
        f.authApi.loginHandler = { loginResponse(null) }
        assertEquals(LoginResult.AdminNotAllowed, f.repository.login("a@a.co", "x"))
    }

    @Test
    fun `permisos con rol administrador no abren sesion`() = runTest {
        val f = AuthFixture()
        f.authApi.loginHandler = { loginResponse("APRENDIZ") }
        f.permisosApi.handler = { PermisosResponse("ADMINISTRADOR", emptyList()) }

        assertEquals(LoginResult.AdminNotAllowed, f.repository.login("a@a.co", "x"))
        assertNull(f.sessionStore.stored)
    }

    @Test
    fun `permisos 403 significa cuenta desactivada`() = runTest {
        val f = AuthFixture()
        f.authApi.loginHandler = { loginResponse("APRENDIZ") }
        f.permisosApi.handler = { throw httpError(403, """{"message":"Forbidden"}""") }

        assertEquals(LoginResult.Inactive, f.repository.login("a@a.co", "x"))
        assertNull(f.sessionStore.stored)
    }

    @Test
    fun `401 con cuenta inactiva`() = runTest {
        val f = AuthFixture()
        f.authApi.loginHandler = { throw httpError(401, """{"message":"Tu cuenta está inactiva. Contacta al administrador."}""") }
        assertEquals(LoginResult.Inactive, f.repository.login("a@a.co", "x"))
    }

    @Test
    fun `401 sin verificar lleva a la pantalla del codigo`() = runTest {
        val f = AuthFixture()
        f.authApi.loginHandler = {
            throw httpError(401, """{"message":"Debes verificar tu correo con el código que te enviamos antes de iniciar sesión."}""")
        }
        assertEquals(LoginResult.NeedsVerification("a@a.co"), f.repository.login("A@a.co", "x"))
    }

    @Test
    fun `401 credenciales invalidas`() = runTest {
        val f = AuthFixture()
        f.authApi.loginHandler = { throw httpError(401, """{"message":"Credenciales inválidas"}""") }
        assertEquals(LoginResult.InvalidCredentials, f.repository.login("a@a.co", "x"))
    }

    @Test
    fun `sin red y con red pero sin servidor`() = runTest {
        val f = AuthFixture(online = false)
        f.authApi.loginHandler = { throw offlineError() }
        assertEquals(LoginResult.Failure(ApiError.Network), f.repository.login("a@a.co", "x"))

        val g = AuthFixture(online = true)
        g.authApi.loginHandler = { throw offlineError() }
        assertEquals(LoginResult.Failure(ApiError.Server()), g.repository.login("a@a.co", "x"))
    }

    @Test
    fun `registro envia siempre APRENDIZ y omite el telefono vacio`() = runTest {
        val f = AuthFixture()
        assertEquals(RegisterResult.Success, f.repository.register(registerData))
        val sent = f.authApi.lastRegister!!
        assertEquals("APRENDIZ", sent.rol)
        assertEquals("ana@correo.com", sent.correo)
        assertNull(sent.telefono)
    }

    @Test
    fun `registro 409 y 503`() = runTest {
        val f = AuthFixture()
        f.authApi.registerHandler = { throw httpError(409, """{"message":"Ya existe una cuenta con ese correo"}""") }
        assertEquals(RegisterResult.EmailTaken, f.repository.register(registerData))

        f.authApi.registerHandler = { throw httpError(409, """{"message":"La identificación ya existe"}""") }
        assertEquals(RegisterResult.IdentificationTaken, f.repository.register(registerData))

        f.authApi.registerHandler = { throw httpError(503, """{"message":"No se pudo enviar el correo"}""") }
        assertEquals(RegisterResult.CodeNotSent, f.repository.register(registerData))
    }

    @Test
    fun `codigo incorrecto devuelve el mensaje del servidor`() = runTest {
        val f = AuthFixture()
        f.authApi.verifyHandler = { throw httpError(400, """{"message":["El código es incorrecto"]}""") }
        val result = f.repository.verifyEmail("a@a.co", "ABC123")
        assertEquals(ApiResult.Failure(ApiError.Http(400, "El código es incorrecto")), result)
    }

    @Test
    fun `revalidar con 403 cierra la sesion por desactivacion`() = runTest {
        val f = AuthFixture()
        f.authApi.loginHandler = { loginResponse("APRENDIZ") }
        f.repository.login("a@a.co", "x")

        f.permisosApi.handler = { throw httpError(403, """{"message":"Forbidden"}""") }
        f.repository.revalidateSession()

        assertEquals(SessionState.LoggedOut(LogoutReason.DEACTIVATED), f.session.state.value)
        assertNull(f.sessionStore.stored)
    }

    @Test
    fun `revalidar sin red mantiene la sesion`() = runTest {
        val f = AuthFixture()
        f.authApi.loginHandler = { loginResponse("APRENDIZ") }
        f.repository.login("a@a.co", "x")

        f.goOffline()
        f.permisosApi.handler = { throw offlineError() }
        f.repository.revalidateSession()

        assertTrue(f.session.state.value is SessionState.LoggedIn)
    }

    @Test
    fun `cerrar sesion borra token y permisos`() = runTest {
        val f = AuthFixture()
        f.authApi.loginHandler = { loginResponse("APRENDIZ") }
        f.repository.login("a@a.co", "x")

        f.repository.logout()

        assertEquals(SessionState.LoggedOut(LogoutReason.USER), f.session.state.value)
        assertNull(f.sessionStore.stored)
        assertTrue(f.permisosStore.keys.isEmpty())
    }
}
