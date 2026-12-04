package com.agrosoft.app.feature.fitosanitario.detalle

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
import com.agrosoft.app.core.ui.components.AgrosoftCard
import com.agrosoft.app.core.ui.components.AgrosoftDatum
import com.agrosoft.app.core.ui.components.AgrosoftEmptyState
import com.agrosoft.app.core.ui.components.AgrosoftPhoto
import com.agrosoft.app.core.ui.components.AgrosoftScreenHeader
import com.agrosoft.app.core.ui.components.AgrosoftStatusChip
import com.agrosoft.app.core.ui.components.LoadingIndicator
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.AgrosoftTheme
import com.agrosoft.app.core.ui.theme.Green700
import com.agrosoft.app.core.ui.theme.Slate500
import com.agrosoft.app.core.ui.theme.Slate900
import com.agrosoft.app.data.actividades.SyncState
import com.agrosoft.app.data.fitosanitario.ContingenciaResumen
import com.agrosoft.app.feature.fitosanitario.estadoLabel
import com.agrosoft.app.feature.fitosanitario.estadoTone
import com.agrosoft.app.feature.fitosanitario.gravedadLabel
import com.agrosoft.app.feature.fitosanitario.gravedadTone
import com.agrosoft.app.feature.territorio.formatDate

/** Detalle de una contingencia en modo de consulta, como en el diseño. */
@Composable
fun ContingenciaDetalleScreen(
    id: Long,
    onBack: () -> Unit,
    viewModel: ContingenciaDetalleViewModel = viewModel(
        key = "contingencia-detalle-$id",
        factory = ContingenciaDetalleViewModel.factory(LocalAppContainer.current, id),
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ContingenciaDetalleContent(uiState = uiState, onBack = onBack, loadPhoto = viewModel::photo)
}

@Composable
private fun ContingenciaDetalleContent(
    uiState: ContingenciaDetalleUiState,
    onBack: () -> Unit,
    loadPhoto: (String) -> ByteArray?,
) {
    val item = uiState.item
    val missing = stringResource(R.string.value_missing)
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(AgrosoftDimens.SpaceScreen),
        verticalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceMd),
    ) {
        item { AgrosoftBackButton(text = stringResource(R.string.contingency_detail_back), onClick = onBack) }
        when {
            uiState.isLoading -> item {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { LoadingIndicator(color = Green700) }
            }
            item == null -> item { AgrosoftEmptyState(stringResource(R.string.contingency_not_found), card = false) }
            else -> {
                item {
                    AgrosoftScreenHeader(compact = true, title = item.epa, subtitle = stringResource(R.string.contingency_detail_subtitle))
                }
                item {
                    AgrosoftCard {
                        Text(
                            text = stringResource(R.string.contingency_general_data),
                            style = MaterialTheme.typography.titleMedium,
                            color = Slate900,
                        )
                        AgrosoftDatum(label = stringResource(R.string.contingency_affected_crop), value = item.cultivo.ifBlank { missing })
                        AgrosoftDatum(label = stringResource(R.string.contingency_production_unit), value = item.unidad.ifBlank { missing })
                        AgrosoftDatum(label = stringResource(R.string.contingency_lot), value = item.lote.ifBlank { missing })
                        AgrosoftDatum(label = stringResource(R.string.contingency_epa), value = item.epa)
                        AgrosoftDatum(label = stringResource(R.string.contingency_date), value = formatDate(item.fecha) ?: missing)
                        Row(horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceSm)) {
                            AgrosoftStatusChip(label = stringResource(gravedadLabel(item.gravedad)), tone = gravedadTone(item.gravedad))
                            AgrosoftStatusChip(label = stringResource(estadoLabel(item.estado)), tone = estadoTone(item.estado))
                        }
                        AgrosoftDatum(label = stringResource(R.string.contingency_description), value = item.descripcion.ifBlank { missing })
                    }
                }
                item {
                    AgrosoftCard {
                        Text(
                            text = stringResource(R.string.contingency_evidences),
                            style = MaterialTheme.typography.titleMedium,
                            color = Slate900,
                        )
                        if (item.fotos.isEmpty()) {
                            Text(
                                text = stringResource(R.string.activity_evidences_empty),
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate500,
                            )
                        } else {
                            val label = stringResource(R.string.contingency_photo)
                            Row(horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceSm)) {
                                item.fotos.forEach { name -> AgrosoftPhoto(key = name, contentDescription = label) { loadPhoto(name) } }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800, backgroundColor = 0xFFFFFFFF)
@Composable
private fun ContingenciaDetalleContentPreview() {
    AgrosoftTheme {
        ContingenciaDetalleContent(
            uiState = ContingenciaDetalleUiState(
                isLoading = false,
                item = ContingenciaResumen(
                    1, 1, "Fríjol", "Pancoger", "Lote 1 · Sublote 1A", "Áfidos", "2026-10-23", "alta", "activa",
                    "Presencia extendida de áfidos en hojas jóvenes.", emptyList(), 3, SyncState.SYNCED, null,
                ),
            ),
            onBack = {}, loadPhoto = { null },
        )
    }
}
