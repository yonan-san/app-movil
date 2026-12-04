package com.agrosoft.app.feature.home.aprendiz

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agrosoft.app.R
import com.agrosoft.app.core.di.LocalAppContainer
import com.agrosoft.app.core.ui.components.AgrosoftHomeHeader
import com.agrosoft.app.core.ui.components.AgrosoftHomeSectionTitle
import com.agrosoft.app.core.ui.components.AgrosoftShortcutCard
import com.agrosoft.app.core.ui.components.AgrosoftSummaryCard
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.AgrosoftTheme
import com.agrosoft.app.core.ui.theme.Blue600
import com.agrosoft.app.core.ui.theme.Green800
import com.agrosoft.app.core.ui.theme.Red600
import com.agrosoft.app.data.inicio.ResumenInicio
import com.agrosoft.app.feature.home.HomeUiState
import com.agrosoft.app.feature.home.HomeViewModel

/**
 * Inicio del Aprendiz (solo consulta): fecha, saludo, tres tarjetas informativas en una fila y el acceso rápido
 * "Consultar territorio". Los datos y las reglas son los del técnico ([HomeViewModel]).
 */
@Composable
fun AprendizHomeScreen(
    onOpenTerritory: () -> Unit,
    viewModel: HomeViewModel = viewModel(factory = HomeViewModel.factory(LocalAppContainer.current)),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    AprendizHomeContent(uiState = uiState, onOpenTerritory = onOpenTerritory)
}

private class SummaryItem(val icon: Int, val color: Color, val value: String, val label: String, val detail: String)

@Composable
private fun AprendizHomeContent(uiState: HomeUiState, onOpenTerritory: () -> Unit) {
    val summary = uiState.summary
    val items = buildList {
        summary.unidadesActivas?.let {
            add(
                SummaryItem(
                    R.drawable.ic_map_pinned, Green800, it.toString(), stringResource(R.string.home_card_territories),
                    pluralStringResource(R.plurals.home_card_territories_detail, it, it),
                ),
            )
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
        // Tres columnas iguales, como en el diseño; si falta un módulo, las demás conservan su ancho.
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceSummaryCompact)) {
            items.forEach { item ->
                AgrosoftSummaryCard(
                    icon = item.icon, color = item.color, value = item.value, label = item.label, detail = item.detail,
                    modifier = Modifier.weight(1f), compact = true,
                )
            }
            repeat(MAX_CARDS - items.size) { Spacer(Modifier.weight(1f)) }
        }
        // El único acceso rápido del diseño del Aprendiz es Territorio: sin su permiso no hay a dónde ir.
        if (summary.unidadesActivas != null) {
            Spacer(Modifier.height(AgrosoftDimens.HomeGridBottom))
            AgrosoftHomeSectionTitle(text = stringResource(R.string.home_shortcuts_title))
            Column(verticalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceShortcuts)) {
                AgrosoftShortcutCard(
                    icon = R.drawable.ic_map_pinned,
                    text = stringResource(R.string.home_shortcut_territory),
                    onClick = onOpenTerritory,
                )
            }
        }
    }
}

private const val MAX_CARDS = 3

@Preview(showBackground = true, backgroundColor = 0xFFF8FAFC, widthDp = 360, heightDp = 640, name = "Inicio del Aprendiz (Figma)")
@Composable
private fun AprendizHomeContentPreview() {
    AgrosoftTheme {
        AprendizHomeContent(
            uiState = HomeUiState(
                name = "Laura",
                date = "Miércoles, 23 de octubre",
                summary = ResumenInicio(unidadesActivas = 3, actividades = 5, actividadesPendientes = 2, contingenciasAbiertas = 1),
            ),
            onOpenTerritory = {},
        )
    }
}
