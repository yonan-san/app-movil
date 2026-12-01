package com.agrosoft.app

import com.agrosoft.app.core.session.JwtExpiry
import com.agrosoft.app.core.session.LogoutReason
import com.agrosoft.app.core.session.SessionManager
import com.agrosoft.app.core.session.SessionState
import com.agrosoft.app.core.session.SessionUser
import com.agrosoft.app.core.session.StoredSession
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionTest {

    private val now = 1_800_000_000_000L

    /** JWT de prueba con el `exp` indicado (la firma no se valida). */
    private fun token(expSeconds: Long): String {
        val payload = """{"id":"7","email":"c@agrosoft.co","exp":$expSeconds}"""
        val encoded = java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(payload.toByteArray())
        return "eyJhbGciOiJIUzI1NiJ9.$encoded.firma"
    }

    private val user = SessionUser(7, "Carlos", "Prueba", "c@agrosoft.co", "ENCARGADO_TECNICO")

    @Test
    fun `lee el vencimiento del token`() {
        assertEquals(1_800_086_400L, JwtExpiry.expiresAtSeconds(token(1_800_086_400L)))
        assertNull(JwtExpiry.expiresAtSeconds("no-es-un-jwt"))
    }

    @Test
    fun `token vigente o vencido`() {
        assertFalse(JwtExpiry.isExpired(token(now / 1000 + 3600), now))
        assertTrue(JwtExpiry.isExpired(token(now / 1000 - 1), now))
        assertTrue(JwtExpiry.isExpired("basura", now))
    }

    @Test
    fun `con token vigente abre la sesion guardada sin red`() = runTest {
        val store = FakeSessionStore(StoredSession(token(now / 1000 + 3600), user))
        val manager = SessionManager(store) { now }

        manager.restore()

        assertTrue(manager.state.value is SessionState.LoggedIn)
        assertEquals(token(now / 1000 + 3600), manager.token)
    }

    @Test
    fun `con token vencido pide iniciar sesion de nuevo`() = runTest {
        val store = FakeSessionStore(StoredSession(token(now / 1000 - 10), user))
        val manager = SessionManager(store) { now }

        manager.restore()

        assertEquals(SessionState.LoggedOut(LogoutReason.EXPIRED), manager.state.value)
        assertNull(manager.token)
        assertNull(store.stored)
    }

    @Test
    fun `sin sesion guardada queda cerrada`() = runTest {
        val manager = SessionManager(FakeSessionStore()) { now }
        manager.restore()
        assertEquals(SessionState.LoggedOut(LogoutReason.USER), manager.state.value)
    }
}
