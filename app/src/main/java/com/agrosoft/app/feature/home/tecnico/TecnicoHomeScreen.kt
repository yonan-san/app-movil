package com.agrosoft.app.feature.home.tecnico

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agrosoft.app.R
import com.agrosoft.app.core.di.LocalAppContainer
import com.agrosoft.app.core.ui.components.AgrosoftHomeHeader
import com.agrosoft.app.core.ui.components.AgrosoftHomeSectionTitle
import com.agrosoft.app.core.ui.components.AgrosoftSummaryCard
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.AgrosoftTheme
import com.agrosoft.app.core.ui.theme.Blue600
import com.agrosoft.app.core.ui.theme.Green800
import com.agrosoft.app.core.ui.theme.Red600
import com.agrosoft.app.data.inicio.ResumenInicio
import com.agrosoft.app.feature.home.HomeUiState
import com.agrosoft.app.feature.home.formatSummaryMoney
import com.agrosoft.app.feature.home.HomeViewModel

/** Inicio del Encargado técnico: fecha, saludo y cuatro tarjetas informativas de resumen. */
@Composable
fun TecnicoHomeScreen(
    viewModel: HomeViewModel = viewModel(factory = HomeViewModel.factory(LocalAppContainer.current)),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    TecnicoHomeContent(uiState = uiState)
}

/** Una tarjeta lista para dibujar; las del módulo sin permiso no se crean. */
private class SummaryItem(val icon: Int, val color: androidx.compose.ui.graphics.Color, val value: String, val label: String, val detail: String)

@Composable
private fun TecnicoHomeContent(uiState: HomeUiState) {
    val summary = uiState.summary
    val items = buildList {
        summary.unidadesActivas?.let {
            add(SummaryItem(R.drawable.ic_map_pinned, Green800, it.toString(), stringResource(R.string.home_card_territory), stringResource(R.string.home_card_territory_detail)))
        }
        summary.ventas?.let {
            add(SummaryItem(R.drawable.ic_shopping_cart, Green800, it.toString(), stringResource(R.string.home_card_sales), formatSummaryMoney(summary.ventasTotal)))
        }
        summary.actividades?.let {
            add(
                SummaryItem(
                    R.drawable.ic_clipboard_list, Blue600, it.toString(), stringResource(R.string.home_card_activities),
                    pluralStringResource(R.plurals.home_card_activities_detail, summary.actividadesPendientes, summary.actividadesPendientes),
                ),
            )
        }
        summary.contingenciasAbiertas?.let {
            add(SummaryItem(R.drawable.ic_triangle_alert, Red600, it.toString(), stringResource(R.string.home_card_contingencies), stringResource(R.string.home_card_contingencies_detail)))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(AgrosoftDimens.SpaceScreen),
    ) {
        AgrosoftHomeHeader(date = uiState.date, greeting = stringResource(R.string.home_greeting, uiState.name))
        AgrosoftHomeSectionTitle(text = stringResource(R.string.home_tecnico_subtitle))
        // Cuadrícula de 2 columnas; una tarjeta sola ocupa media fila.
        Column(verticalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceMd)) {
            items.chunked(2).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceMd)) {
                    row.forEach { item ->
                        AgrosoftSummaryCard(
                            icon = item.icon, color = item.color, value = item.value, label = item.label, detail = item.detail,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
        Spacer(Modifier.padding(bottom = AgrosoftDimens.HomeGridBottom))
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF8FAFC, widthDp = 360, heightDp = 640, name = "Inicio (Figma)")
@Composable
private fun TecnicoHomeContentPreview() {
    AgrosoftTheme {
        TecnicoHomeContent(
            HomeUiState(
                name = "Laura",
                date = "Miércoles, 23 de octubre",
                summary = ResumenInicio(
                    unidadesActivas = 3, ventas = 3, ventasTotal = 438_000.0,
                    actividades = 5, actividadesPendientes = 2, contingenciasAbiertas = 1,
                ),
            ),
        )
    }
}
