package com.agrosoft.app.feature.territorio.cultivo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agrosoft.app.R
import com.agrosoft.app.core.di.LocalAppContainer
import com.agrosoft.app.core.ui.components.AgrosoftBackButton
import com.agrosoft.app.core.ui.components.AgrosoftButton
import com.agrosoft.app.core.ui.components.AgrosoftCard
import com.agrosoft.app.core.ui.components.AgrosoftDatum
import com.agrosoft.app.core.ui.components.AgrosoftEmptyState
import com.agrosoft.app.core.ui.components.AgrosoftStatusChip
import com.agrosoft.app.core.ui.components.LoadingIndicator
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.AgrosoftTheme
import com.agrosoft.app.core.ui.theme.Green700
import com.agrosoft.app.core.ui.theme.Slate900
import com.agrosoft.app.data.territorio.CultivoResumen
import com.agrosoft.app.feature.territorio.formatDate
import com.agrosoft.app.feature.territorio.formatMoney
import com.agrosoft.app.feature.territorio.statusLabel
import com.agrosoft.app.feature.territorio.statusTone

/** Detalle de un cultivo (solo lectura). */
@Composable
fun CultivoScreen(
    cropId: Long,
    onBack: () -> Unit,
    onOpenActivities: ((Long) -> Unit)? = null,
    onOpenContingencies: ((Long) -> Unit)? = null,
    viewModel: CultivoViewModel = viewModel(
        key = "territorio-cultivo-$cropId",
        factory = CultivoViewModel.factory(LocalAppContainer.current, cropId),
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    CultivoContent(
        uiState = uiState,
        onBack = onBack,
        onOpenActivities = onOpenActivities?.let { open -> { open(cropId) } },
        onOpenContingencies = onOpenContingencies?.let { open -> { open(cropId) } },
    )
}

@Composable
private fun CultivoContent(
    uiState: CultivoUiState,
    onBack: () -> Unit,
    onOpenActivities: (() -> Unit)? = null,
    onOpenContingencies: (() -> Unit)? = null,
) {
    val crop = uiState.crop
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(AgrosoftDimens.SpaceScreen),
        verticalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceMd),
    ) {
        item { AgrosoftBackButton(text = stringResource(R.string.crop_back), onClick = onBack) }
        when {
            uiState.isLoading -> item {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    LoadingIndicator(color = Green700)
                }
            }
            crop == null -> item { AgrosoftEmptyState(stringResource(R.string.crop_not_found)) }
            else -> {
                item { CropDetail(crop) }
                // Las actividades se abren dentro del cultivo, según el diseño.
                if (onOpenActivities != null) {
                    item {
                        AgrosoftButton(
                            text = stringResource(R.string.crop_open_activities),
                            onClick = onOpenActivities,
                            trailingIcon = R.drawable.ic_clipboard_list,
                        )
                    }
                }
                if (onOpenContingencies != null) {
                    item {
                        AgrosoftButton(
                            text = stringResource(R.string.crop_open_contingencies),
                            onClick = onOpenContingencies,
                            trailingIcon = R.drawable.ic_triangle_alert,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CropDetail(crop: CultivoResumen) {
    val missing = stringResource(R.string.value_missing)
    AgrosoftCard {
        Text(
            text = stringResource(R.string.crop_eyebrow),
            style = MaterialTheme.typography.labelMedium,
            color = Green700,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceSm),
        ) {
            Text(
                text = crop.nombre,
                style = MaterialTheme.typography.headlineMedium,
                color = Slate900,
                modifier = Modifier.weight(1f),
            )
            AgrosoftStatusChip(label = statusLabel(crop.estado), tone = statusTone(crop.estado))
        }
        AgrosoftDatum(label = stringResource(R.string.crop_type), value = crop.tipo.ifBlank { missing })
        AgrosoftDatum(label = stringResource(R.string.crop_unit), value = crop.unidad.ifBlank { missing })
        AgrosoftDatum(label = stringResource(R.string.crop_location), value = crop.ubicacion.ifBlank { missing })
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceMd)) {
            AgrosoftDatum(
                label = stringResource(R.string.crop_planting),
                value = formatDate(crop.siembra) ?: missing,
                modifier = Modifier.weight(1f),
            )
            AgrosoftDatum(
                label = stringResource(R.string.crop_completion),
                value = formatDate(crop.finalizacion) ?: missing,
                modifier = Modifier.weight(1f),
            )
        }
        AgrosoftDatum(label = stringResource(R.string.crop_manager), value = crop.encargado ?: missing)
        AgrosoftDatum(
            label = stringResource(R.string.crop_total_cost),
            value = crop.costoTotal?.let(::formatMoney) ?: missing,
        )
        if (crop.descripcion.isNotBlank()) {
            AgrosoftDatum(label = stringResource(R.string.crop_description), value = crop.descripcion)
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 700)
@Composable
private fun CultivoContentPreview() {
    AgrosoftTheme {
        CultivoContent(
            uiState = CultivoUiState(
                isLoading = false,
                crop = CultivoResumen(
                    1, "Fríjol", "Leguminosa", "activo", "Cultivo de prueba", "Pancoger",
                    "Lote 1 · Sublote 1A", "2026-09-01", null, "Carlos Prueba", 150000.0,
                ),
            ),
            onBack = {},
        )
    }
}
