package com.agrosoft.app.feature.territorio.cultivo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agrosoft.app.R
import com.agrosoft.app.core.di.LocalAppContainer
import com.agrosoft.app.core.ui.components.AgrosoftCompactEntityCard
import com.agrosoft.app.core.ui.components.AgrosoftEmptyState
import com.agrosoft.app.core.ui.components.AgrosoftOutlinedBackButton
import com.agrosoft.app.core.ui.components.AgrosoftSelectableCardRow
import com.agrosoft.app.core.ui.components.LoadingIndicator
import com.agrosoft.app.core.ui.components.SelectableCardOption
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.AgrosoftTheme
import com.agrosoft.app.core.ui.theme.Green700
import com.agrosoft.app.data.territorio.CultivoResumen
import com.agrosoft.app.feature.actividades.lista.actividadesSection
import com.agrosoft.app.feature.actividades.lista.rememberActividadesState
import com.agrosoft.app.feature.fitosanitario.lista.contingenciasSection
import com.agrosoft.app.feature.fitosanitario.lista.rememberContingenciasState
import com.agrosoft.app.feature.ventas.lista.rememberVentasState
import com.agrosoft.app.feature.ventas.lista.ventasSection
import com.agrosoft.app.feature.territorio.formatDate
import com.agrosoft.app.feature.territorio.cropChipLabel
import com.agrosoft.app.feature.territorio.cropChipTone

/** Secciones que se eligen dentro del cultivo, como en el diseño. */
enum class CropSection { SALES, ACTIVITIES, CONTINGENCIES }

/**
 * Detalle de un cultivo: tarjeta compacta, tarjetas de sección (Ventas, Actividades, Contingencias) y,
 * debajo, el contenido de la sección elegida en la misma pantalla. Las secciones salen de los permisos ([links]).
 */
@Composable
fun CultivoScreen(
    cropId: Long,
    onBack: () -> Unit,
    links: CropSectionLinks = CropSectionLinks(),
    viewModel: CultivoViewModel = viewModel(
        key = "territorio-cultivo-$cropId",
        factory = CultivoViewModel.factory(LocalAppContainer.current, cropId),
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val available = buildList {
        if (links.showSales) add(CropSection.SALES)
        if (links.activities != null) add(CropSection.ACTIVITIES)
        if (links.contingencies != null) add(CropSection.CONTINGENCIES)
    }
    var chosen by rememberSaveable { mutableStateOf<CropSection?>(null) }
    val selected = chosen?.takeIf { it in available } ?: available.firstOrNull()

    // Cada sección carga sus datos solo mientras está elegida.
    val activities = if (selected == CropSection.ACTIVITIES) rememberActividadesState(cropId) else null
    val ventas = if (selected == CropSection.SALES) rememberVentasState(cropId) else null
    val contingencies = if (selected == CropSection.CONTINGENCIES) rememberContingenciasState(cropId) else null

    CultivoContent(
        uiState = uiState,
        onBack = onBack,
        available = available,
        selected = selected,
        onSelect = { chosen = it },
    ) {
        when (selected) {
            CropSection.SALES -> if (ventas != null) {
                ventasSection(
                    state = ventas,
                    onCreate = links.onCreateSale?.let { create -> { create(cropId) } },
                )
            }
            CropSection.ACTIVITIES -> if (activities != null && links.activities != null) {
                actividadesSection(
                    uiState = activities.first,
                    onRetry = activities.second,
                    onOpen = { links.activities.onOpen?.invoke(it) },
                    showLastUpdated = links.readOnly,
                )
            }
            CropSection.CONTINGENCIES -> if (contingencies != null && links.contingencies != null) {
                contingenciasSection(
                    state = contingencies,
                    onOpen = links.contingencies.onOpen,
                    onCreate = links.contingencies.onCreate?.let { create -> { create(cropId) } },
                    readOnly = links.readOnly,
                )
            }
            null -> Unit
        }
    }
}

@Composable
private fun CultivoContent(
    uiState: CultivoUiState,
    onBack: () -> Unit,
    available: List<CropSection>,
    selected: CropSection?,
    onSelect: (CropSection) -> Unit,
    section: androidx.compose.foundation.lazy.LazyListScope.() -> Unit,
) {
    val crop = uiState.crop
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(AgrosoftDimens.SpaceScreen),
        verticalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceMd),
    ) {
        item { AgrosoftOutlinedBackButton(text = stringResource(R.string.crop_back), onClick = onBack) }
        when {
            uiState.isLoading -> item {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    LoadingIndicator(color = Green700)
                }
            }
            crop == null -> item { AgrosoftEmptyState(stringResource(R.string.crop_not_found), card = false) }
            else -> {
                item { CropSummary(crop) }
                if (selected != null) {
                    item {
                        val labels = mapOf(
                            CropSection.SALES to stringResource(R.string.crop_section_sales),
                            CropSection.ACTIVITIES to stringResource(R.string.crop_section_activities),
                            CropSection.CONTINGENCIES to stringResource(R.string.crop_section_contingencies),
                        )
                        val icons = mapOf(
                            CropSection.SALES to R.drawable.ic_shopping_cart,
                            CropSection.ACTIVITIES to R.drawable.ic_clipboard_list,
                            CropSection.CONTINGENCIES to R.drawable.ic_triangle_alert,
                        )
                        AgrosoftSelectableCardRow(
                            options = available.map { SelectableCardOption(it, labels.getValue(it), icons.getValue(it)) },
                            selected = selected,
                            onSelect = onSelect,
                        )
                    }
                    section()
                }
            }
        }
    }
}

@Composable
private fun CropSummary(crop: CultivoResumen) {
    val missing = stringResource(R.string.value_missing)
    AgrosoftCompactEntityCard(
        icon = R.drawable.ic_sprout,
        title = crop.nombre,
        subtitle = stringResource(
            R.string.crop_context,
            crop.unidad.ifBlank { missing },
            crop.lote.ifBlank { missing },
            crop.sublote ?: stringResource(R.string.crop_no_sublot),
        ),
        statusLabel = cropChipLabel(crop),
        statusTone = cropChipTone(crop),
        data = listOf(
            stringResource(R.string.crop_manager) to (crop.encargado ?: missing),
            stringResource(R.string.crop_planting_date) to (formatDate(crop.siembra) ?: missing),
        ),
    )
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
            available = CropSection.entries,
            selected = CropSection.SALES,
            onSelect = {},
        ) {}
    }
}
