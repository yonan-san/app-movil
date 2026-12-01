package com.agrosoft.app.core.session

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Estado de la sesión en memoria, respaldado por un [SessionStore]. */
class SessionManager(
    private val store: SessionStore,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    private val _state = MutableStateFlow<SessionState>(SessionState.Loading)
    val state: StateFlow<SessionState> = _state.asStateFlow()

    /** Token de la sesión abierta; el cliente HTTP lo lee en cada petición. */
    @Volatile
    var token: String? = null
        private set

    /**
     * Lee la sesión guardada. Si el token está vigente abre la sesión sin pedir red;
     * si venció, la cierra con el motivo [LogoutReason.EXPIRED].
     */
    suspend fun restore() {
        val stored = store.read()
        if (stored == null) {
            _state.value = SessionState.LoggedOut()
            return
        }
        val role = stored.user.appRole
        when {
            role == null -> close(LogoutReason.ADMIN)
            JwtExpiry.isExpired(stored.token, clock()) -> close(LogoutReason.EXPIRED)
            else -> {
                token = stored.token
                _state.value = SessionState.LoggedIn(stored.user, role)
            }
        }
    }

    suspend fun open(token: String, user: SessionUser, role: AppRole) {
        store.save(StoredSession(token, user))
        this.token = token
        _state.value = SessionState.LoggedIn(user, role)
    }

    suspend fun close(reason: LogoutReason) {
        token = null
        store.clear()
        _state.value = SessionState.LoggedOut(reason)
    }

    /** Quita el motivo del cierre una vez que el Login lo mostró. */
    fun clearLogoutReason() {
        if (_state.value is SessionState.LoggedOut) _state.value = SessionState.LoggedOut()
    }
}
