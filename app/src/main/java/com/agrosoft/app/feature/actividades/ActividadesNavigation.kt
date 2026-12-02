package com.agrosoft.app.feature.actividades

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.agrosoft.app.core.permissions.Permiso
import com.agrosoft.app.core.permissions.UserPermissions
import com.agrosoft.app.feature.actividades.detalle.ActividadDetalleScreen
import com.agrosoft.app.feature.actividades.evidencia.EvidenciaScreen
import com.agrosoft.app.feature.actividades.formulario.ActividadFormularioScreen
import com.agrosoft.app.feature.actividades.formulario.ActividadFormularioViewModel
import com.agrosoft.app.feature.actividades.lista.ActividadesScreen

object ActividadesRoutes {
    const val CROP_ARG = "cultivoId"
    const val ACTIVITY_ARG = "actividadId"

    /** Actividades de un cultivo; se abre desde el detalle del cultivo. */
    const val LIST = "actividades/cultivo/{$CROP_ARG}"
    const val DETAIL = "actividades/detalle/{$ACTIVITY_ARG}"
    const val FORM = "actividades/formulario/{$CROP_ARG}/{$ACTIVITY_ARG}"
    const val EVIDENCE = "actividades/evidencia/{$ACTIVITY_ARG}"

    fun list(cropId: Long) = "actividades/cultivo/$cropId"
    fun detail(id: Long) = "actividades/detalle/$id"

    /** Registrar una actividad nueva en el cultivo. */
    fun create(cropId: Long) = "actividades/formulario/$cropId/${ActividadFormularioViewModel.NEW}"

    /** Editar una actividad existente (el cultivo no cambia). */
    fun edit(id: Long) = "actividades/formulario/0/$id"
    fun evidence(id: Long) = "actividades/evidencia/$id"
}

/**
 * Pantallas de Actividades para cualquier rol: solo se registran si el usuario tiene `actividades.ver`
 * (no importa su rol). Crear y editar dependen de `actividades.crear` y `actividades.editar`, así que
 * el Aprendiz las verá en solo consulta sin cambios.
 */
fun NavGraphBuilder.actividadesGraph(navController: NavHostController, permissions: UserPermissions) {
    if (!permissions.can(Permiso.ACTIVIDADES_VER)) return
    val canCreate = permissions.can(Permiso.ACTIVIDADES_CREAR)
    val canEdit = permissions.can(Permiso.ACTIVIDADES_EDITAR)
    val cropArgument = navArgument(ActividadesRoutes.CROP_ARG) { type = NavType.LongType }
    val activityArgument = navArgument(ActividadesRoutes.ACTIVITY_ARG) { type = NavType.LongType }

    composable(ActividadesRoutes.LIST, arguments = listOf(cropArgument)) { entry ->
        val cropId = entry.arguments?.getLong(ActividadesRoutes.CROP_ARG) ?: return@composable
        ActividadesScreen(
            cultivoId = cropId,
            canCreate = canCreate,
            onBack = navController::popBackStack,
            onOpen = { navController.navigate(ActividadesRoutes.detail(it)) },
            onCreate = { navController.navigate(ActividadesRoutes.create(cropId)) },
        )
    }
    composable(ActividadesRoutes.DETAIL, arguments = listOf(activityArgument)) { entry ->
        val id = entry.arguments?.getLong(ActividadesRoutes.ACTIVITY_ARG) ?: return@composable
        ActividadDetalleScreen(
            activityId = id,
            canEdit = canEdit,
            onBack = navController::popBackStack,
            onEdit = { navController.navigate(ActividadesRoutes.edit(id)) },
            onAddEvidence = { navController.navigate(ActividadesRoutes.evidence(id)) },
        )
    }
    if (canCreate || canEdit) {
        composable(ActividadesRoutes.FORM, arguments = listOf(cropArgument, activityArgument)) { entry ->
            val cropId = entry.arguments?.getLong(ActividadesRoutes.CROP_ARG) ?: return@composable
            val id = entry.arguments?.getLong(ActividadesRoutes.ACTIVITY_ARG) ?: return@composable
            // Crear exige `actividades.crear` y editar `actividades.editar`.
            val allowed = if (id == ActividadFormularioViewModel.NEW) canCreate else canEdit
            if (!allowed) return@composable
            ActividadFormularioScreen(
                cultivoId = cropId,
                activityId = id,
                onBack = navController::popBackStack,
                onSaved = navController::popBackStack,
            )
        }
    }
    if (canEdit) {
        composable(ActividadesRoutes.EVIDENCE, arguments = listOf(activityArgument)) { entry ->
            val id = entry.arguments?.getLong(ActividadesRoutes.ACTIVITY_ARG) ?: return@composable
            EvidenciaScreen(
                activityId = id,
                onBack = navController::popBackStack,
                onSaved = navController::popBackStack,
            )
        }
    }
}
