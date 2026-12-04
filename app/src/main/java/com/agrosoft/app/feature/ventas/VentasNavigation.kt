package com.agrosoft.app.feature.ventas

import androidx.compose.ui.window.DialogProperties
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.dialog
import androidx.navigation.navArgument
import com.agrosoft.app.core.permissions.Permiso
import com.agrosoft.app.core.permissions.UserPermissions
import com.agrosoft.app.feature.ventas.formulario.VentaFormularioScreen

object VentasRoutes {
    const val CROP_ARG = "cultivoId"
    const val FORM = "ventas/formulario/{$CROP_ARG}"

    /** Ventana "Nueva venta" del cultivo. */
    fun create(cropId: Long) = "ventas/formulario/$cropId"
}

/**
 * Pantallas de Ventas: solo se registran si el usuario tiene `ventas.ver` y `ventas.crear` (no importa su rol).
 * No hay pantallas de editar, anular ni eliminar: eso solo lo hace el Administrador desde la web.
 */
fun NavGraphBuilder.ventasGraph(navController: NavHostController, permissions: UserPermissions) {
    if (!permissions.can(Permiso.VENTAS_VER) || !permissions.can(Permiso.VENTAS_CREAR)) return
    dialog(
        route = VentasRoutes.FORM,
        arguments = listOf(navArgument(VentasRoutes.CROP_ARG) { type = NavType.LongType }),
        dialogProperties = DialogProperties(usePlatformDefaultWidth = false),
    ) { entry ->
        VentaFormularioScreen(
            cultivoId = entry.arguments?.getLong(VentasRoutes.CROP_ARG) ?: return@dialog,
            onCancel = navController::popBackStack,
            onSaved = navController::popBackStack,
        )
    }
}
