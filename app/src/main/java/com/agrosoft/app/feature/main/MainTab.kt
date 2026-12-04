package com.agrosoft.app.feature.main

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.agrosoft.app.R
import com.agrosoft.app.core.permissions.Permiso
import com.agrosoft.app.core.permissions.UserPermissions
import com.agrosoft.app.feature.territorio.TerritorioRoutes

/**
 * Pestañas de la barra inferior del Encargado técnico y del Aprendiz (diseño de Figma: las mismas tres).
 * Cada una se muestra solo si el usuario tiene su permiso; `null` significa que basta con tener sesión.
 */
enum class MainTab(
    val route: String,
    @StringRes val label: Int,
    @DrawableRes val icon: Int,
    val permission: String?,
) {
    HOME("inicio", R.string.main_tab_home, R.drawable.ic_home, null),
    TERRITORY(TerritorioRoutes.LIST, R.string.main_tab_territory, R.drawable.ic_map_pinned, Permiso.TERRITORIO_VER),
    NOTIFICATIONS("notificaciones", R.string.main_tab_notifications, R.drawable.ic_bell, null);

    companion object {
        fun visibleFor(permissions: UserPermissions): List<MainTab> =
            entries.filter { it.permission == null || permissions.can(it.permission) }
    }
}
