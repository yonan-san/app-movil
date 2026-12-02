package com.agrosoft.app.feature.fitosanitario

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.agrosoft.app.core.permissions.Permiso
import com.agrosoft.app.core.permissions.UserPermissions
import com.agrosoft.app.feature.fitosanitario.detalle.ContingenciaDetalleScreen
import com.agrosoft.app.feature.fitosanitario.formulario.ContingenciaFormularioScreen

object FitosanitarioRoutes {
    const val PREFIX = "fitosanitario/"
    const val CROP_ARG = "cultivoId"
    const val ID_ARG = "contingenciaId"

    const val FORM = "fitosanitario/formulario/{$CROP_ARG}"
    const val DETAIL = "fitosanitario/detalle/{$ID_ARG}"

    fun create(cropId: Long) = "fitosanitario/formulario/$cropId"
    fun detail(id: Long) = "fitosanitario/detalle/$id"
}

/**
 * Pantallas de Fitosanitario para cualquier rol: solo se registran con `fitosanitario.ver` (no importa el
 * rol). Registrar exige `fitosanitario.crear`; sin él la lista es de consulta y abre el detalle.
 */
fun NavGraphBuilder.fitosanitarioGraph(navController: NavHostController, permissions: UserPermissions) {
    if (!permissions.can(Permiso.FITOSANITARIO_VER)) return
    val canCreate = permissions.can(Permiso.FITOSANITARIO_CREAR)
    val cropArgument = navArgument(FitosanitarioRoutes.CROP_ARG) { type = NavType.LongType }
    val idArgument = navArgument(FitosanitarioRoutes.ID_ARG) { type = NavType.LongType }

    // Quien registra (técnico) no abre detalle: en el diseño el detalle es solo de consulta.
    if (!canCreate) {
        composable(FitosanitarioRoutes.DETAIL, arguments = listOf(idArgument)) { entry ->
            val id = entry.arguments?.getLong(FitosanitarioRoutes.ID_ARG) ?: return@composable
            ContingenciaDetalleScreen(id = id, onBack = navController::popBackStack)
        }
    }
    if (canCreate) {
        composable(FitosanitarioRoutes.FORM, arguments = listOf(cropArgument)) { entry ->
            val cropId = entry.arguments?.getLong(FitosanitarioRoutes.CROP_ARG) ?: return@composable
            ContingenciaFormularioScreen(cultivoId = cropId, onBack = navController::popBackStack, onSaved = navController::popBackStack)
        }
    }
}
