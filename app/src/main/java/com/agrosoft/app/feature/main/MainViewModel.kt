package com.agrosoft.app.feature.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.agrosoft.app.core.di.AppContainer
import com.agrosoft.app.core.network.ConnectivityMonitor
import com.agrosoft.app.core.permissions.UserPermissions
import com.agrosoft.app.core.session.SessionManager
import com.agrosoft.app.core.session.SessionState
import com.agrosoft.app.core.sync.OutboxRepository
import com.agrosoft.app.data.auth.AuthRepository
import com.agrosoft.app.data.notificaciones.NotificacionesRepository
import com.agrosoft.app.data.permisos.PermisosStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Estructura común del técnico y del Aprendiz: permisos, conexión, pendientes por sincronizar y cierre de sesión. */
class MainViewModel(
    sessionManager: SessionManager,
    permisosStore: PermisosStore,
    connectivity: ConnectivityMonitor,
    outbox: OutboxRepository,
    private val authRepository: AuthRepository,
    notificaciones: NotificacionesRepository,
) : ViewModel() {

    private val loggingOut = MutableStateFlow(false)

    /** El Aprendiz solo consulta: sus permisos se reducen a los de "ver" aunque tenga otros. */
    private val readOnly = (sessionManager.state.value as? SessionState.LoggedIn)?.role?.readOnly == true

    val uiState: StateFlow<MainUiState> = combine(
        permisosStore.observe(),
        connectivity.online,
        outbox.pendingCount,
        loggingOut,
        notificaciones.observeBadge(connectivity.online),
    ) { keys, online, pending, isLoggingOut, unread ->
        MainUiState(
            name = (sessionManager.state.value as? SessionState.LoggedIn)?.user?.fullName.orEmpty(),
            permissions = UserPermissions(keys.toSet(), readOnly),
            isOffline = !online,
            pendingCount = pending,
            isLoggingOut = isLoggingOut,
            unreadNotifications = unread,
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        // La sesión ya está en memoria: el nombre se ve desde el primer cuadro, sin esperar a Room.
        MainUiState(
            name = (sessionManager.state.value as? SessionState.LoggedIn)?.user?.fullName.orEmpty(),
            permissions = UserPermissions(permisosStore.current.toSet(), readOnly),
            isOffline = !connectivity.isOnline(),
        ),
    )

    fun onLogout() {
        if (loggingOut.value) return
        loggingOut.update { true }
        // Al cerrar la sesión, la navegación vuelve sola al Login. Los pendientes se conservan.
        viewModelScope.launch { authRepository.logout() }
    }

    companion object {
        private const val STOP_TIMEOUT_MS = 5_000L

        fun factory(container: AppContainer) = viewModelFactory {
            initializer {
                MainViewModel(
                    sessionManager = container.sessionManager,
                    permisosStore = container.permisosStore,
                    connectivity = container.connectivity,
                    outbox = container.outbox,
                    authRepository = container.authRepository,
                    notificaciones = container.notificacionesRepository,
                )
            }
        }
    }
}
