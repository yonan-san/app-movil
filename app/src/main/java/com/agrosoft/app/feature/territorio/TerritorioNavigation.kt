package com.agrosoft.app.feature.territorio

import androidx.compose.ui.window.DialogProperties
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.compose.dialog
import androidx.navigation.navArgument
import com.agrosoft.app.core.permissions.Permiso
import com.agrosoft.app.core.permissions.UserPermissions
import com.agrosoft.app.feature.territorio.cultivo.CropSectionLinks
import com.agrosoft.app.feature.territorio.cultivo.CultivoScreen
import com.agrosoft.app.feature.territorio.cultivo.formulario.CultivoFormularioScreen
import com.agrosoft.app.feature.territorio.unidad.UnidadScreen

object TerritorioRoutes {
    /** Pestaña Territorio: lista de unidades. */
    const val LIST = "territorio"
    const val UNIT_ARG = "unidadId"
    const val CROP_ARG = "cultivoId"
    const val UNIT = "territorio/unidad/{$UNIT_ARG}"
    const val CROP = "territorio/cultivo/{$CROP_ARG}"
    const val CROP_FORM = "territorio/unidad/{$UNIT_ARG}/cultivo/nuevo"

    fun unit(id: Long) = "territorio/unidad/$id"
    fun crop(id: Long) = "territorio/cultivo/$id"

    /** Ventana "Agregar cultivo" de la unidad. */
    fun newCrop(unitId: Long) = "territorio/unidad/$unitId/cultivo/nuevo"
}

/**
 * Pantallas de Territorio para cualquier rol: solo se registran si el usuario tiene `territorio.ver`
 * (no importa su rol), así que sin el permiso ni la barra ni la navegación directa las abren.
 */
fun NavGraphBuilder.territorioGraph(
    navController: NavHostController,
    permissions: UserPermissions,
    /** Secciones del cultivo (Ventas, Actividades, Contingencias) según los permisos del usuario. */
    cropSections: CropSectionLinks = CropSectionLinks(),
) {
    if (!permissions.can(Permiso.TERRITORIO_VER)) return
    // El Aprendiz (solo lectura) nunca crea, aunque el servidor le haya dado `territorio.crear`.
    val readOnly = permissions.readOnly
    val canCreate = !readOnly && permissions.can(Permiso.TERRITORIO_CREAR)

    composable(TerritorioRoutes.LIST) {
        TerritorioScreen(onOpenUnit = { navController.navigate(TerritorioRoutes.unit(it)) }, readOnly = readOnly)
    }
    composable(
        route = TerritorioRoutes.UNIT,
        arguments = listOf(navArgument(TerritorioRoutes.UNIT_ARG) { type = NavType.LongType }),
    ) { entry ->
        UnidadScreen(
            unitId = entry.arguments?.getLong(TerritorioRoutes.UNIT_ARG) ?: return@composable,
            onBack = navController::popBackStack,
            onOpenCrop = { navController.navigate(TerritorioRoutes.crop(it)) },
            onAddCrop = if (canCreate) { unitId -> navController.navigate(TerritorioRoutes.newCrop(unitId)) } else null,
            readOnly = readOnly,
        )
    }
    composable(
        route = TerritorioRoutes.CROP,
        arguments = listOf(navArgument(TerritorioRoutes.CROP_ARG) { type = NavType.LongType }),
    ) { entry ->
        CultivoScreen(
            cropId = entry.arguments?.getLong(TerritorioRoutes.CROP_ARG) ?: return@composable,
            onBack = navController::popBackStack,
            links = cropSections,
        )
    }
    if (canCreate) {
        dialog(
            route = TerritorioRoutes.CROP_FORM,
            arguments = listOf(navArgument(TerritorioRoutes.UNIT_ARG) { type = NavType.LongType }),
            dialogProperties = DialogProperties(usePlatformDefaultWidth = false),
        ) { entry ->
            CultivoFormularioScreen(
                unitId = entry.arguments?.getLong(TerritorioRoutes.UNIT_ARG) ?: return@dialog,
                onCancel = navController::popBackStack,
                onSaved = navController::popBackStack,
            )
        }
    }
}
