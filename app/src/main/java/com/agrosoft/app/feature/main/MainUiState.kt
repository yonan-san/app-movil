package com.agrosoft.app.feature.main

import com.agrosoft.app.core.permissions.UserPermissions

data class MainUiState(
    val name: String = "",
    val permissions: UserPermissions = UserPermissions(),
    val isOffline: Boolean = false,
    val pendingCount: Int = 0,
    val isLoggingOut: Boolean = false,
    /** Notificaciones sin leer: el número de la pestaña Notificaciones. */
    val unreadNotifications: Int = 0,
)
