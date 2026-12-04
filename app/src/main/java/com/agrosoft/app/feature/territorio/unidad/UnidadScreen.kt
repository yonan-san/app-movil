package com.agrosoft.app.feature.territorio.unidad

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agrosoft.app.R
import com.agrosoft.app.core.di.LocalAppContainer
import com.agrosoft.app.core.ui.components.AgrosoftImagePlaceholder
import com.agrosoft.app.core.ui.components.AgrosoftMetricCard
import com.agrosoft.app.core.ui.components.AgrosoftOutlinedBackButton
import com.agrosoft.app.core.ui.components.AgrosoftTabs
import com.agrosoft.app.core.ui.components.AgrosoftButton
import com.agrosoft.app.core.ui.components.AgrosoftCard
import com.agrosoft.app.core.ui.components.AgrosoftDatum
import com.agrosoft.app.core.ui.components.AgrosoftEmptyState
import com.agrosoft.app.core.ui.components.AgrosoftLastUpdatedNotice
import com.agrosoft.app.core.ui.components.AgrosoftResponsibleLine
import com.agrosoft.app.core.ui.components.AgrosoftScreenHeader
import com.agrosoft.app.core.ui.components.AgrosoftStatusChip
import com.agrosoft.app.core.ui.components.LoadingIndicator
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.AgrosoftTheme
import com.agrosoft.app.core.ui.theme.CardDescriptionTextStyle
import com.agrosoft.app.core.ui.theme.Eyebrow
import com.agrosoft.app.core.ui.theme.EyebrowTextStyle
import com.agrosoft.app.core.ui.theme.Green700
import com.agrosoft.app.core.ui.theme.GreenDark
import com.agrosoft.app.core.ui.theme.ResponsibleName
import com.agrosoft.app.core.ui.theme.ScreenTitleTextStyle
import com.agrosoft.app.core.ui.theme.Slate500
import com.agrosoft.app.core.ui.theme.Slate900
import com.agrosoft.app.data.territorio.CultivoResumen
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
    /** Abre el registro de un cultivo en esta unidad; nulo oculta el botón (sin `territorio.crear`). */
    onAddCrop: ((unitId: Long) -> Unit)? = null,
    /** Modo del Aprendiz: sin reintentar ni descartar y con el vacío genérico del diseño. */
    readOnly: Boolean = false,
    viewModel: UnidadViewModel = viewModel(
        key = "territorio-unidad-$unitId",
        factory = UnidadViewModel.factory(LocalAppContainer.current, unitId),
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    UnidadContent(
        uiState = uiState,
        onBack = onBack,
        onOpenCrop = onOpenCrop,
        onAddCrop = onAddCrop?.let { add -> { add(unitId) } },
        onRetryCrop = viewModel::retry.takeUnless { readOnly },
        onDiscardCrop = viewModel::discard.takeUnless { readOnly },
        readOnly = readOnly,
    )
}

@Composable
private fun UnidadContent(
    uiState: UnidadUiState,
    onBack: () -> Unit,
    onOpenCrop: (Long) -> Unit,
    onAddCrop: (() -> Unit)?,
    onRetryCrop: ((Long) -> Unit)? = null,
    onDiscardCrop: ((Long) -> Unit)? = null,
    readOnly: Boolean = false,
) {
    val detail = uiState.detail
    var tab by rememberSaveable { mutableStateOf(UnitTab.CROPS) }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(AgrosoftDimens.SpaceScreen),
        verticalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceMd),
    ) {
        item { AgrosoftOutlinedBackButton(text = stringResource(R.string.territory_back), onClick = onBack) }
        when {
            uiState.isLoading -> item {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    LoadingIndicator(color = Green700)
                }
            }
            detail == null -> item { AgrosoftEmptyState(stringResource(R.string.unit_not_found), card = false) }
            else -> {
                item { UnitHeader(detail.unidad) }
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceSm)) {
                        AgrosoftMetricCard(
                            label = stringResource(R.string.territory_active_crops),
                            value = detail.unidad.cultivosActivos.toString(),
                            modifier = Modifier.weight(1f),
                        )
                        AgrosoftMetricCard(
                            label = stringResource(R.string.territory_total_area),
                            value = formatHectares(detail.unidad.areaHa),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                item {
                    AgrosoftTabs(
                        options = listOf(
                            UnitTab.CROPS to stringResource(R.string.unit_tab_crops),
                            UnitTab.MAP to stringResource(R.string.unit_tab_map),
                        ),
                        selected = tab,
                        onSelect = { tab = it },
                    )
                }
                if (tab == UnitTab.CROPS) {
                    item {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceSm),
                            verticalAlignment = Alignment.Top,
                        ) {
                            AgrosoftScreenHeader(
                                technicalScreen = true,
                                title = stringResource(R.string.unit_crops_title),
                                subtitle = stringResource(R.string.unit_crops_subtitle),
                                modifier = Modifier.weight(1f),
                            )
                            if (onAddCrop != null) {
                                AgrosoftButton(
                                    text = stringResource(R.string.unit_add_crop),
                                    onClick = onAddCrop,
                                    leadingIcon = R.drawable.ic_plus,
                                    fillWidth = false,
                                )
                            }
                        }
                    }
                    uiState.lastUpdated?.takeIf { readOnly }?.let { millis -> item { AgrosoftLastUpdatedNotice(millis) } }
                    if (detail.cultivos.isEmpty()) {
                        item {
                            if (readOnly) {
                                AgrosoftEmptyState(stringResource(R.string.list_empty_default))
                            } else {
                                // El botón sigue la misma regla que "Agregar cultivo" del encabezado: sin `onAddCrop` no existe.
                                AgrosoftEmptyState(
                                    message = stringResource(R.string.unit_crops_empty),
                                    icon = R.drawable.ic_sprout,
                                    actionText = stringResource(R.string.unit_add_crop),
                                    onAction = onAddCrop,
                                )
                            }
                        }
                    } else {
                        items(detail.cultivos, key = { "cultivo-${it.id}" }) { crop ->
                            CultivoCard(
                                crop = crop,
                                onOpen = { onOpenCrop(crop.id) },
                                onRetry = onRetryCrop?.let { retry -> { retry(crop.id) } },
                                onDiscard = onDiscardCrop?.let { discard -> { discard(crop.id) } },
                            )
                        }
                    }
                } else {
                    // El mapa del diseño aún no existe: marcador simple hasta construirlo.
                    item {
                        AgrosoftImagePlaceholder(icon = R.drawable.ic_map_pinned, fullyRounded = true)
                    }
                }
            }
        }
    }
}

private enum class UnitTab { CROPS, MAP }

@Composable
private fun UnitHeader(unit: UnidadResumen) {
    AgrosoftCard(cornerRadius = AgrosoftDimens.RadiusTechnicalCard, softShadow = true, spacing = 0.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceSm),
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AgrosoftDimens.UnitDetailEyebrowGap)) {
                Text(text = stringResource(R.string.unit_eyebrow), style = EyebrowTextStyle, color = Eyebrow)
                Text(text = unit.nombre, style = ScreenTitleTextStyle, color = GreenDark)
            }
            AgrosoftStatusChip(label = statusLabel(unit.estado), tone = statusTone(unit.estado))
        }
        Spacer(Modifier.height(AgrosoftDimens.UnitDetailDescriptionTop))
        if (unit.descripcion.isNotBlank()) {
            Text(text = unit.descripcion, style = CardDescriptionTextStyle, color = Slate500)
            Spacer(Modifier.height(AgrosoftDimens.UnitDetailDescriptionBottom))
        }
        val responsible = unit.responsable ?: stringResource(R.string.territory_no_responsible)
        AgrosoftResponsibleLine(
            text = stringResource(R.string.territory_responsible, responsible),
            name = responsible,
            style = MaterialTheme.typography.bodySmall,
            color = ResponsibleName,
        )
    }
}
