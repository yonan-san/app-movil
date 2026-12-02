package com.agrosoft.app.feature.home.tecnico

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agrosoft.app.R
import com.agrosoft.app.core.di.LocalAppContainer
import com.agrosoft.app.core.ui.components.AgrosoftScreenHeader
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.AgrosoftTheme

/** Inicio del Encargado técnico. El resumen del día se completa cuando existan los módulos. */
@Composable
fun TecnicoHomeScreen(
    viewModel: TecnicoHomeViewModel = viewModel(factory = TecnicoHomeViewModel.factory(LocalAppContainer.current)),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    TecnicoHomeContent(uiState = uiState)
}

@Composable
private fun TecnicoHomeContent(uiState: TecnicoHomeUiState) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(AgrosoftDimens.SpaceScreen),
        verticalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceLg),
    ) {
        AgrosoftScreenHeader(
                compact = true,
            title = stringResource(R.string.home_greeting, uiState.name),
            subtitle = stringResource(R.string.home_tecnico_subtitle),
        )
        Text(
            text = stringResource(R.string.home_tecnico_empty),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 760)
@Composable
private fun TecnicoHomeContentPreview() {
    AgrosoftTheme {
        TecnicoHomeContent(uiState = TecnicoHomeUiState(name = "Carlos Prueba"))
    }
}
