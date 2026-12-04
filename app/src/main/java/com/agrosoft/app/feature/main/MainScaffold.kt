package com.agrosoft.app.feature.main

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.agrosoft.app.R
import com.agrosoft.app.core.di.LocalAppContainer
import com.agrosoft.app.core.permissions.Permiso
import com.agrosoft.app.core.ui.components.AgrosoftBottomBar
import com.agrosoft.app.core.ui.components.AgrosoftSyncBar
import com.agrosoft.app.core.ui.components.AgrosoftTopBar
import com.agrosoft.app.core.ui.components.BottomBarItem
import com.agrosoft.app.core.ui.theme.AgrosoftTheme
import com.agrosoft.app.feature.notificaciones.NotificacionesScreen
import com.agrosoft.app.feature.actividades.ActividadesRoutes
import com.agrosoft.app.feature.fitosanitario.FitosanitarioRoutes
import com.agrosoft.app.feature.fitosanitario.fitosanitarioGraph
import com.agrosoft.app.feature.actividades.actividadesGraph
import com.agrosoft.app.feature.territorio.cultivo.CropSectionLinks
import com.agrosoft.app.feature.territorio.cultivo.SectionLink
import com.agrosoft.app.feature.territorio.territorioGraph
import com.agrosoft.app.feature.ventas.VentasRoutes
import com.agrosoft.app.feature.ventas.ventasGraph

/**
 * Estructura de las pantallas principales (Encargado técnico y Aprendiz, que en el diseño son la misma): barra
 * superior, aviso de sincronización y barra inferior. Solo se ofrecen (y solo se pueden abrir) las pestañas que
 * sus permisos permiten; con permisos de solo lectura ninguna pantalla recibe acciones de crear o editar.
 */
@Composable
fun MainScaffold(
    viewModel: MainViewModel = viewModel(factory = MainViewModel.factory(LocalAppContainer.current)),
    @StringRes roleLabel: Int,
    home: @Composable (openTab: (String) -> Unit) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    MainContent(uiState = uiState, roleLabel = roleLabel, home = home, onLogoutClick = viewModel::onLogout)
}

@Composable
private fun MainContent(
    uiState: MainUiState,
    @StringRes roleLabel: Int,
    home: @Composable (openTab: (String) -> Unit) -> Unit,
    onLogoutClick: () -> Unit,
) {
    val navController = rememberNavController()
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    val tabs = MainTab.visibleFor(uiState.permissions)
    // Abrir una pestaña desde la barra o desde un acceso de Inicio es lo mismo.
    val selectTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            Column {
                AgrosoftTopBar(
                    title = stringResource(R.string.app_name).uppercase(),
                    subtitle = stringResource(R.string.main_user_line, uiState.name, stringResource(roleLabel)),
                    logo = R.drawable.logo_sena,
                    actionIcon = R.drawable.ic_log_out,
                    actionDescription = stringResource(R.string.main_logout_description),
                    onActionClick = onLogoutClick,
                )
                AgrosoftSyncBar(pendingCount = uiState.pendingCount)
            }
        },
        bottomBar = {
            AgrosoftBottomBar(
                items = tabs.map {
                    BottomBarItem(
                        route = it.route,
                        label = stringResource(it.label),
                        icon = it.icon,
                        badge = if (it == MainTab.NOTIFICATIONS) uiState.unreadNotifications else 0,
                    )
                },
                // Dentro de una unidad o un cultivo la pestaña Territorio sigue marcada.
                // Las actividades se abren dentro del cultivo: mientras se usan, sigue marcada la pestaña Territorio.
                selectedRoute = tabs.firstOrNull { currentRoute?.startsWith(it.route) == true }?.route
                    ?: MainTab.TERRITORY.route.takeIf { route ->
                        (currentRoute?.startsWith("actividades/") == true ||
                            currentRoute?.startsWith(FitosanitarioRoutes.PREFIX) == true) && tabs.any { it.route == route }
                    },
                onSelect = selectTab,
            )
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = MainTab.HOME.route,
            modifier = Modifier.padding(padding),
        ) {
            // Una pestaña sin permiso no se registra: ni con la barra ni por navegación directa se abre.
            composable(MainTab.HOME.route) { home(selectTab) }
            territorioGraph(
                navController = navController,
                permissions = uiState.permissions,
                // Ventas, actividades y contingencias se eligen dentro del cultivo, cada una con su permiso.
                cropSections = CropSectionLinks(
                    showSales = uiState.permissions.can(Permiso.VENTAS_VER),
                    onCreateSale = { cropId: Long -> navController.navigate(VentasRoutes.create(cropId)) }
                        .takeIf { uiState.permissions.can(Permiso.VENTAS_CREAR) },
                    activities = SectionLink(
                        onOpen = { id: Long -> navController.navigate(ActividadesRoutes.detail(id)) },
                    ).takeIf { uiState.permissions.can(Permiso.ACTIVIDADES_VER) },
                    contingencies = SectionLink(
                        // Quien registra (técnico) no abre detalle: en el diseño solo la consulta lo abre.
                        onOpen = { id: Long -> navController.navigate(FitosanitarioRoutes.detail(id)) }
                            .takeIf { !uiState.permissions.can(Permiso.FITOSANITARIO_CREAR) },
                        onCreate = { cropId: Long -> navController.navigate(FitosanitarioRoutes.create(cropId)) }
                            .takeIf { uiState.permissions.can(Permiso.FITOSANITARIO_CREAR) },
                    ).takeIf { uiState.permissions.can(Permiso.FITOSANITARIO_VER) },
                ),
            )
            actividadesGraph(navController, uiState.permissions)
            fitosanitarioGraph(navController, uiState.permissions)
            ventasGraph(navController, uiState.permissions)
            composable(MainTab.NOTIFICATIONS.route) { NotificacionesScreen() }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 760)
@Composable
private fun MainContentPreview() {
    AgrosoftTheme {
        MainContent(
            uiState = MainUiState(name = "Carlos Prueba", pendingCount = 2),
            roleLabel = R.string.home_role_tecnico,
            home = { _ -> },
            onLogoutClick = {},
        )
    }
}
