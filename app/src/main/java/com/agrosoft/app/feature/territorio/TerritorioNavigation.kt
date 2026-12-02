package com.agrosoft.app.feature.territorio

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.agrosoft.app.core.permissions.Permiso
import com.agrosoft.app.core.permissions.UserPermissions
import com.agrosoft.app.feature.territorio.cultivo.CultivoScreen
import com.agrosoft.app.feature.territorio.unidad.UnidadScreen

object TerritorioRoutes {
    /** Pestaña Territorio: lista de unidades. */
    const val LIST = "territorio"
    const val UNIT_ARG = "unidadId"
    const val CROP_ARG = "cultivoId"
    const val UNIT = "territorio/unidad/{$UNIT_ARG}"
    const val CROP = "territorio/cultivo/{$CROP_ARG}"

    fun unit(id: Long) = "territorio/unidad/$id"
    fun crop(id: Long) = "territorio/cultivo/$id"
}

/**
 * Pantallas de Territorio para cualquier rol: solo se registran si el usuario tiene `territorio.ver`
 * (no importa su rol), así que sin el permiso ni la barra ni la navegación directa las abren.
 */
fun NavGraphBuilder.territorioGraph(
    navController: NavHostController,
    permissions: UserPermissions,
    /** Abre las actividades de un cultivo; nulo si el usuario no tiene `actividades.ver`. */
    onOpenActivities: ((Long) -> Unit)? = null,
    /** Abre las contingencias de un cultivo; nulo si el usuario no tiene `fitosanitario.ver`. */
    onOpenContingencies: ((Long) -> Unit)? = null,
) {
    if (!permissions.can(Permiso.TERRITORIO_VER)) return

    composable(TerritorioRoutes.LIST) {
        TerritorioScreen(onOpenUnit = { navController.navigate(TerritorioRoutes.unit(it)) })
    }
    composable(
        route = TerritorioRoutes.UNIT,
        arguments = listOf(navArgument(TerritorioRoutes.UNIT_ARG) { type = NavType.LongType }),
    ) { entry ->
        UnidadScreen(
            unitId = entry.arguments?.getLong(TerritorioRoutes.UNIT_ARG) ?: return@composable,
            onBack = navController::popBackStack,
            onOpenCrop = { navController.navigate(TerritorioRoutes.crop(it)) },
        )
    }
    composable(
        route = TerritorioRoutes.CROP,
        arguments = listOf(navArgument(TerritorioRoutes.CROP_ARG) { type = NavType.LongType }),
    ) { entry ->
        CultivoScreen(
            cropId = entry.arguments?.getLong(TerritorioRoutes.CROP_ARG) ?: return@composable,
            onBack = navController::popBackStack,
            onOpenActivities = onOpenActivities,
            onOpenContingencies = onOpenContingencies,
        )
    }
}
