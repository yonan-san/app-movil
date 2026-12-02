package com.agrosoft.app.feature.territorio

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agrosoft.app.R
import com.agrosoft.app.core.di.LocalAppContainer
import com.agrosoft.app.core.ui.asString
import com.agrosoft.app.core.ui.components.AgrosoftCard
import com.agrosoft.app.core.ui.components.AgrosoftDatum
import com.agrosoft.app.core.ui.components.AgrosoftEmptyState
import com.agrosoft.app.core.ui.components.AgrosoftLastUpdatedNotice
import com.agrosoft.app.core.ui.components.AgrosoftScreenHeader
import com.agrosoft.app.core.ui.components.AgrosoftStatusChip
import com.agrosoft.app.core.ui.components.AgrosoftTextLink
import com.agrosoft.app.core.ui.components.ErrorMessage
import com.agrosoft.app.core.ui.components.LoadingIndicator
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.AgrosoftTheme
import com.agrosoft.app.core.ui.theme.Green700
import com.agrosoft.app.core.ui.theme.Slate900
import com.agrosoft.app.data.territorio.UnidadResumen

/** Territorio y cultivos: unidades productivas, de solo lectura. Funciona sin internet con lo guardado. */
@Composable
fun TerritorioScreen(
    onOpenUnit: (Long) -> Unit,
    viewModel: TerritorioViewModel = viewModel(factory = TerritorioViewModel.factory(LocalAppContainer.current)),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    TerritorioContent(uiState = uiState, onRetry = viewModel::refresh, onOpenUnit = onOpenUnit)
}

@Composable
private fun TerritorioContent(
    uiState: TerritorioUiState,
    onRetry: () -> Unit,
    onOpenUnit: (Long) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(AgrosoftDimens.SpaceScreen),
        verticalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceMd),
    ) {
        item {
            AgrosoftScreenHeader(
                title = stringResource(R.string.territory_title),
                subtitle = stringResource(R.string.territory_subtitle),
            )
        }
        uiState.lastUpdated?.takeIf { uiState.isOffline }?.let { millis ->
            item {
                AgrosoftLastUpdatedNotice(stringResource(R.string.territory_last_updated, formatDateTime(millis)))
            }
        }
        uiState.error?.let { error ->
            item {
                LoadError(message = error.asString(), onRetry = onRetry)
            }
        }
        when {
            uiState.isLoading -> item {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    LoadingIndicator(color = Green700)
                }
            }
            uiState.units.isEmpty() && uiState.error == null -> item {
                AgrosoftEmptyState(stringResource(R.string.territory_empty))
            }
            else -> items(uiState.units, key = { it.id }) { unit ->
                UnitCard(unit = unit, onOpen = { onOpenUnit(unit.id) })
            }
        }
    }
}

@Composable
private fun LoadError(message: String, onRetry: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceXs)) {
        ErrorMessage(message)
        AgrosoftTextLink(text = stringResource(R.string.territory_retry), onClick = onRetry)
    }
}

@Composable
private fun UnitCard(unit: UnidadResumen, onOpen: () -> Unit) {
    AgrosoftCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceSm),
        ) {
            Text(
                text = unit.nombre,
                style = MaterialTheme.typography.titleMedium,
                color = Slate900,
                modifier = Modifier.weight(1f),
            )
            AgrosoftStatusChip(label = statusLabel(unit.estado), tone = statusTone(unit.estado))
        }
        Text(
            text = stringResource(
                R.string.territory_responsible,
                unit.responsable ?: stringResource(R.string.territory_no_responsible),
            ),
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (unit.descripcion.isNotBlank()) {
            Text(
                text = unit.descripcion,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceMd)) {
            AgrosoftDatum(
                label = stringResource(R.string.territory_active_crops),
                value = pluralStringResource(R.plurals.territory_crops_count, unit.cultivosActivos, unit.cultivosActivos),
                modifier = Modifier.weight(1f),
            )
            AgrosoftDatum(
                label = stringResource(R.string.territory_total_area),
                value = formatHectares(unit.areaHa),
                modifier = Modifier.weight(1f),
            )
        }
        AgrosoftTextLink(text = stringResource(R.string.territory_view_crops), onClick = onOpen)
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 700)
@Composable
private fun TerritorioContentPreview() {
    AgrosoftTheme {
        TerritorioContent(
            uiState = TerritorioUiState(
                isLoading = false,
                lastUpdated = 1_790_000_000_000,
                isOffline = true,
                units = listOf(
                    UnidadResumen(1, "Pancoger", "Alimentos esenciales para la finca.", "activa", "Laura Gómez", 2, 1.82, 3, 4),
                    UnidadResumen(2, "Frutales", "", "en_seguimiento", null, 0, 0.0, 1, 0),
                ),
            ),
            onRetry = {},
            onOpenUnit = {},
        )
    }
}
