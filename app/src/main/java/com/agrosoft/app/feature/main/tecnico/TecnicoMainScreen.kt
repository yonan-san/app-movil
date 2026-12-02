package com.agrosoft.app.feature.main.tecnico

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
import com.agrosoft.app.core.ui.components.AgrosoftBottomBar
import com.agrosoft.app.core.ui.components.AgrosoftSyncBar
import com.agrosoft.app.core.ui.components.AgrosoftTopBar
import com.agrosoft.app.core.ui.components.BottomBarItem
import com.agrosoft.app.core.ui.theme.AgrosoftTheme
import com.agrosoft.app.feature.home.tecnico.TecnicoHomeScreen
import com.agrosoft.app.feature.notificaciones.NotificacionesScreen
import com.agrosoft.app.feature.territorio.territorioGraph

/**
 * Estructura del Encargado técnico: barra superior, aviso de sincronización y barra inferior.
 * Solo se ofrecen (y solo se pueden abrir) las pestañas que sus permisos permiten.
 */
@Composable
fun TecnicoMainScreen(
    viewModel: TecnicoMainViewModel = viewModel(factory = TecnicoMainViewModel.factory(LocalAppContainer.current)),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    TecnicoMainContent(uiState = uiState, onLogoutClick = viewModel::onLogout)
}

@Composable
private fun TecnicoMainContent(
    uiState: TecnicoMainUiState,
    onLogoutClick: () -> Unit,
) {
    val navController = rememberNavController()
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    val tabs = TecnicoTab.visibleFor(uiState.permissions)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            Column {
                AgrosoftTopBar(
                    title = stringResource(R.string.app_name).uppercase(),
                    subtitle = stringResource(R.string.main_user_line, uiState.name, stringResource(R.string.home_role_tecnico)),
                    logo = R.drawable.logo_sena,
                    actionIcon = R.drawable.ic_log_out,
                    actionDescription = stringResource(R.string.main_logout_description),
                    onActionClick = onLogoutClick,
                )
                AgrosoftSyncBar(isOffline = uiState.isOffline, pendingCount = uiState.pendingCount)
            }
        },
        bottomBar = {
            AgrosoftBottomBar(
                items = tabs.map { BottomBarItem(it.route, stringResource(it.label), it.icon) },
                // Dentro de una unidad o un cultivo la pestaña Territorio sigue marcada.
                selectedRoute = tabs.firstOrNull { currentRoute?.startsWith(it.route) == true }?.route,
                onSelect = { route ->
                    navController.navigate(route) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
            )
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = TecnicoTab.HOME.route,
            modifier = Modifier.padding(padding),
        ) {
            // Una pestaña sin permiso no se registra: ni con la barra ni por navegación directa se abre.
            composable(TecnicoTab.HOME.route) { TecnicoHomeScreen() }
            territorioGraph(navController, uiState.permissions)
            composable(TecnicoTab.NOTIFICATIONS.route) { NotificacionesScreen() }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 760)
@Composable
private fun TecnicoMainContentPreview() {
    AgrosoftTheme {
        TecnicoMainContent(
            uiState = TecnicoMainUiState(name = "Carlos Prueba", isOffline = true, pendingCount = 2),
            onLogoutClick = {},
        )
    }
}
