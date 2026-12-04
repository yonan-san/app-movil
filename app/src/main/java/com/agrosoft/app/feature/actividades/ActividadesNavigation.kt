package com.agrosoft.app.feature.actividades

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.agrosoft.app.core.permissions.Permiso
import com.agrosoft.app.core.permissions.UserPermissions
import com.agrosoft.app.feature.actividades.detalle.ActividadDetalleScreen

object ActividadesRoutes {
    const val ACTIVITY_ARG = "actividadId"

    const val DETAIL = "actividades/detalle/{$ACTIVITY_ARG}"

    fun detail(id: Long) = "actividades/detalle/$id"
}

/**
 * Pantallas de Actividades: **solo consulta**, para cualquier rol con `actividades.ver`. En la móvil no se
 * registran, editan ni completan actividades, aunque el usuario tenga `actividades.crear` o `editar`
 * (eso se hace desde la web). No agregar rutas de formulario ni de evidencias.
 */
fun NavGraphBuilder.actividadesGraph(navController: NavHostController, permissions: UserPermissions) {
    if (!permissions.can(Permiso.ACTIVIDADES_VER)) return
    composable(
        ActividadesRoutes.DETAIL,
        arguments = listOf(navArgument(ActividadesRoutes.ACTIVITY_ARG) { type = NavType.LongType }),
    ) { entry ->
        ActividadDetalleScreen(
            activityId = entry.arguments?.getLong(ActividadesRoutes.ACTIVITY_ARG) ?: return@composable,
            onBack = navController::popBackStack,
        )
    }
}
