package com.agrosoft.app.feature.territorio

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agrosoft.app.R
import com.agrosoft.app.core.di.LocalAppContainer
import com.agrosoft.app.core.ui.asString
import com.agrosoft.app.core.ui.components.AgrosoftCard
import com.agrosoft.app.core.ui.components.AgrosoftChevronLink
import com.agrosoft.app.core.ui.components.AgrosoftDatumRow
import com.agrosoft.app.core.ui.components.AgrosoftEmptyState
import com.agrosoft.app.core.ui.components.AgrosoftLastUpdatedNotice
import com.agrosoft.app.core.ui.components.AgrosoftResponsibleLine
import com.agrosoft.app.core.ui.components.AgrosoftScreenHeader
import com.agrosoft.app.core.ui.components.AgrosoftStatusChip
import com.agrosoft.app.core.ui.components.AgrosoftTextLink
import com.agrosoft.app.core.ui.components.ErrorMessage
import com.agrosoft.app.core.ui.components.LoadingIndicator
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.AgrosoftTheme
import com.agrosoft.app.core.ui.theme.Green700
import com.agrosoft.app.core.ui.theme.CardDescriptionTextStyle
import com.agrosoft.app.core.ui.theme.CardTitleTextStyle
import com.agrosoft.app.core.ui.theme.CompactSubtitleTextStyle
import com.agrosoft.app.core.ui.theme.GreenDark
import com.agrosoft.app.core.ui.theme.Slate500
import com.agrosoft.app.data.territorio.UnidadResumen

/** Territorio y cultivos: unidades productivas, de solo lectura. Funciona sin internet con lo guardado. */
@Composable
fun TerritorioScreen(
    onOpenUnit: (Long) -> Unit,
    /** Modo del Aprendiz: el vacío es el genérico del diseño ("Aún no hay registros"). */
    readOnly: Boolean = false,
    viewModel: TerritorioViewModel = viewModel(factory = TerritorioViewModel.factory(LocalAppContainer.current)),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    TerritorioContent(uiState = uiState, onRetry = viewModel::refresh, onOpenUnit = onOpenUnit, readOnly = readOnly)
}

@Composable
private fun TerritorioContent(
    uiState: TerritorioUiState,
    onRetry: () -> Unit,
    onOpenUnit: (Long) -> Unit,
    readOnly: Boolean = false,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(AgrosoftDimens.SpaceScreen),
        verticalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceMd),
    ) {
        item {
            AgrosoftScreenHeader(
                technicalScreen = true,
                title = stringResource(R.string.territory_title),
                subtitle = stringResource(R.string.territory_subtitle),
            )
        }
        // Solo el Aprendiz (solo lectura) lo lleva: la hora de la última descarga guardada.
        uiState.lastUpdated?.takeIf { readOnly }?.let { millis -> item { AgrosoftLastUpdatedNotice(millis) } }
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
                AgrosoftEmptyState(stringResource(if (readOnly) R.string.list_empty_default else R.string.territory_empty))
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
    AgrosoftCard(
        contentPadding = AgrosoftDimens.UnitListCardPadding,
        cornerRadius = AgrosoftDimens.RadiusTechnicalCard,
        softShadow = true,
        spacing = 0.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceSm),
        ) {
            Text(
                text = unit.nombre,
                style = CardTitleTextStyle,
                color = GreenDark,
                modifier = Modifier.weight(1f),
            )
            AgrosoftStatusChip(label = statusLabel(unit.estado), tone = statusTone(unit.estado))
        }
        Spacer(Modifier.height(AgrosoftDimens.UnitCardGapAfterTitle))
        val responsible = unit.responsable ?: stringResource(R.string.territory_no_responsible)
        AgrosoftResponsibleLine(
            text = stringResource(R.string.territory_responsible, responsible),
            name = responsible,
            style = CompactSubtitleTextStyle,
            color = Slate500,
        )
        if (unit.descripcion.isNotBlank()) {
            Spacer(Modifier.height(AgrosoftDimens.UnitCardGapAfterResponsible))
            Text(text = unit.descripcion, style = CardDescriptionTextStyle, color = Slate500)
        }
        Spacer(Modifier.height(AgrosoftDimens.UnitCardGapAfterDescription))
        AgrosoftDatumRow(
            items = listOf(
                stringResource(R.string.territory_active_crops) to
                    pluralStringResource(R.plurals.territory_crops_count, unit.cultivosActivos, unit.cultivosActivos),
                stringResource(R.string.territory_total_area) to formatHectares(unit.areaHa),
            ),
        )
        AgrosoftChevronLink(text = stringResource(R.string.territory_view_crops), onClick = onOpen)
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
