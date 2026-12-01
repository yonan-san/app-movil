package com.agrosoft.app.feature.home.tecnico

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agrosoft.app.R
import com.agrosoft.app.core.di.LocalAppContainer
import com.agrosoft.app.core.ui.components.AgrosoftAuthLayout
import com.agrosoft.app.core.ui.components.AgrosoftButton
import com.agrosoft.app.core.ui.components.AgrosoftFooter
import com.agrosoft.app.core.ui.components.AgrosoftIconBadge
import com.agrosoft.app.core.ui.components.AgrosoftScreenHeader
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.AgrosoftTheme

/** Inicio provisional del Encargado técnico: nombre, rol y cierre de sesión. */
@Composable
fun TecnicoHomeScreen(
    viewModel: TecnicoHomeViewModel = viewModel(factory = TecnicoHomeViewModel.factory(LocalAppContainer.current)),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    TecnicoHomeContent(uiState = uiState, onLogoutClick = viewModel::onLogout)
}

@Composable
private fun TecnicoHomeContent(
    uiState: TecnicoHomeUiState,
    onLogoutClick: () -> Unit,
) {
    AgrosoftAuthLayout {
        AgrosoftIconBadge(icon = R.drawable.ic_user)
        Spacer(Modifier.height(AgrosoftDimens.SpaceLg))

        AgrosoftScreenHeader(
            title = stringResource(R.string.home_greeting, uiState.name),
            subtitle = stringResource(R.string.home_role_tecnico),
            centered = true,
        )
        Spacer(Modifier.height(AgrosoftDimens.SpaceXl))

        AgrosoftButton(
            text = stringResource(R.string.home_logout),
            onClick = onLogoutClick,
            isLoading = uiState.isLoggingOut,
        )
        Spacer(Modifier.height(AgrosoftDimens.SpaceXl))

        AgrosoftFooter()
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 760)
@Composable
private fun TecnicoHomeContentPreview() {
    AgrosoftTheme {
        TecnicoHomeContent(uiState = TecnicoHomeUiState(name = "Carlos Prueba"), onLogoutClick = {})
    }
}
