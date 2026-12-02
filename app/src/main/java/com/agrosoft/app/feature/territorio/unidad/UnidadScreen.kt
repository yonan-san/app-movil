package com.agrosoft.app.feature.territorio.unidad

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agrosoft.app.R
import com.agrosoft.app.core.di.LocalAppContainer
import com.agrosoft.app.core.ui.components.AgrosoftBackButton
import com.agrosoft.app.core.ui.components.AgrosoftCard
import com.agrosoft.app.core.ui.components.AgrosoftDatum
import com.agrosoft.app.core.ui.components.AgrosoftEmptyState
import com.agrosoft.app.core.ui.components.AgrosoftScreenHeader
import com.agrosoft.app.core.ui.components.AgrosoftStatusChip
import com.agrosoft.app.core.ui.components.LoadingIndicator
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.AgrosoftTheme
import com.agrosoft.app.core.ui.theme.Green700
import com.agrosoft.app.core.ui.theme.Slate900
import com.agrosoft.app.data.territorio.CultivoResumen
import com.agrosoft.app.data.territorio.LoteResumen
import com.agrosoft.app.data.territorio.SubloteResumen
import com.agrosoft.app.data.territorio.UnidadDetalle
import com.agrosoft.app.data.territorio.UnidadResumen
import com.agrosoft.app.feature.territorio.CultivoCard
import com.agrosoft.app.feature.territorio.formatHectares
import com.agrosoft.app.feature.territorio.statusLabel
import com.agrosoft.app.feature.territorio.statusTone

/** Detalle de una unidad productiva (solo lectura): cultivos, y lotes con sus sublotes. */
@Composable
fun UnidadScreen(
    unitId: Long,
    onBack: () -> Unit,
    onOpenCrop: (Long) -> Unit,
    viewModel: UnidadViewModel = viewModel(
        key = "territorio-unidad-$unitId",
        factory = UnidadViewModel.factory(LocalAppContainer.current, unitId),
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    UnidadContent(uiState = uiState, onBack = onBack, onOpenCrop = onOpenCrop)
}

@Composable
private fun UnidadContent(
    uiState: UnidadUiState,
    onBack: () -> Unit,
    onOpenCrop: (Long) -> Unit,
) {
    val detail = uiState.detail
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(AgrosoftDimens.SpaceScreen),
        verticalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceMd),
    ) {
        item { AgrosoftBackButton(text = stringResource(R.string.territory_back), onClick = onBack) }
        when {
            uiState.isLoading -> item {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    LoadingIndicator(color = Green700)
                }
            }
            detail == null -> item { AgrosoftEmptyState(stringResource(R.string.unit_not_found)) }
            else -> {
                item { UnitHeader(detail.unidad) }
                item {
                    AgrosoftScreenHeader(
                        title = stringResource(R.string.unit_crops_title),
                        subtitle = stringResource(R.string.unit_crops_subtitle),
                    )
                }
                if (detail.cultivos.isEmpty()) {
                    item { AgrosoftEmptyState(stringResource(R.string.unit_crops_empty)) }
                } else {
                    items(detail.cultivos, key = { "cultivo-${it.id}" }) { crop ->
                        CultivoCard(crop = crop, onOpen = { onOpenCrop(crop.id) })
                    }
                }
                item {
                    AgrosoftScreenHeader(
                        title = stringResource(R.string.unit_lots_title),
                        subtitle = stringResource(R.string.unit_lots_subtitle),
                    )
                }
                if (detail.lotes.isEmpty()) {
                    item { AgrosoftEmptyState(stringResource(R.string.unit_lots_empty)) }
                } else {
                    items(detail.lotes, key = { "lote-${it.id}" }) { lot -> LotCard(lot) }
                }
            }
        }
    }
}

@Composable
private fun UnitHeader(unit: UnidadResumen) {
    AgrosoftCard {
        Text(
            text = stringResource(R.string.unit_eyebrow),
            style = MaterialTheme.typography.labelMedium,
            color = Green700,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceSm),
        ) {
            Text(
                text = unit.nombre,
                style = MaterialTheme.typography.headlineMedium,
                color = Slate900,
                modifier = Modifier.weight(1f),
            )
            AgrosoftStatusChip(label = statusLabel(unit.estado), tone = statusTone(unit.estado))
        }
        if (unit.descripcion.isNotBlank()) {
            Text(
                text = unit.descripcion,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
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
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceMd)) {
            AgrosoftDatum(
                label = stringResource(R.string.territory_active_crops),
                value = unit.cultivosActivos.toString(),
                modifier = Modifier.weight(1f),
            )
            AgrosoftDatum(
                label = stringResource(R.string.territory_total_area),
                value = formatHectares(unit.areaHa),
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun LotCard(lot: LoteResumen) {
    AgrosoftCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceSm),
        ) {
            Text(
                text = lot.nombre,
                style = MaterialTheme.typography.titleSmall,
                color = Slate900,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = formatHectares(lot.areaHa),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (lot.sublotes.isEmpty()) {
            Text(
                text = stringResource(R.string.unit_sublots_none),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            lot.sublotes.forEach { sublot ->
                Text(
                    text = stringResource(R.string.unit_lot_line, sublot.nombre, formatHectares(sublot.areaHa)),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun UnidadContentPreview() {
    val unit = UnidadResumen(1, "Pancoger", "Alimentos esenciales para la finca.", "activa", "Laura Gómez", 2, 1.82, 1, 2)
    AgrosoftTheme {
        UnidadContent(
            uiState = UnidadUiState(
                isLoading = false,
                detail = UnidadDetalle(
                    unidad = unit,
                    lotes = listOf(
                        LoteResumen(1, "Lote 1", 1.2, listOf(SubloteResumen(1, "Sublote 1A", 0.6), SubloteResumen(2, "Sublote 1B", 0.6))),
                    ),
                    cultivos = listOf(
                        CultivoResumen(1, "Fríjol", "Leguminosa", "activo", "", "Pancoger", "Lote 1 · Sublote 1A", "2026-09-01", null, "Laura Gómez", 150000.0),
                    ),
                ),
            ),
            onBack = {},
            onOpenCrop = {},
        )
    }
}
