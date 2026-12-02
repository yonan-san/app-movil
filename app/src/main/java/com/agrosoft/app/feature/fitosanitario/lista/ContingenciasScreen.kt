package com.agrosoft.app.feature.fitosanitario.lista

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.agrosoft.app.core.ui.asString
import com.agrosoft.app.core.ui.components.AgrosoftBackButton
import com.agrosoft.app.core.ui.components.AgrosoftButton
import com.agrosoft.app.core.ui.components.AgrosoftEmptyState
import com.agrosoft.app.core.ui.components.AgrosoftLastUpdatedNotice
import com.agrosoft.app.core.ui.components.AgrosoftScreenHeader
import com.agrosoft.app.core.ui.components.AgrosoftTextLink
import com.agrosoft.app.core.ui.components.ErrorMessage
import com.agrosoft.app.core.ui.components.LoadingIndicator
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.AgrosoftTheme
import com.agrosoft.app.core.ui.theme.Green700
import com.agrosoft.app.data.actividades.SyncState
import com.agrosoft.app.data.fitosanitario.ContingenciaResumen
import com.agrosoft.app.feature.fitosanitario.ContingenciaCard
import com.agrosoft.app.feature.territorio.formatDateTime

/**
 * Contingencias de un cultivo. Con `fitosanitario.crear` ([canCreate]) se pueden registrar; sin él la lista
 * es de consulta y cada tarjeta abre su detalle ([onOpen]), como en el diseño.
 */
@Composable
fun ContingenciasScreen(
    cultivoId: Long,
    canCreate: Boolean,
    onBack: () -> Unit,
    onOpen: (Long) -> Unit,
    onCreate: () -> Unit,
    viewModel: ContingenciasViewModel = viewModel(
        key = "contingencias-cultivo-$cultivoId",
        factory = ContingenciasViewModel.factory(LocalAppContainer.current, cultivoId),
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ContingenciasContent(
        uiState = uiState,
        canCreate = canCreate,
        onBack = onBack,
        onOpen = onOpen,
        onCreate = onCreate,
        onRetry = viewModel::refresh,
        onRetrySend = viewModel::retry,
        onDiscard = viewModel::discard,
    )
}

@Composable
private fun ContingenciasContent(
    uiState: ContingenciasUiState,
    canCreate: Boolean,
    onBack: () -> Unit,
    onOpen: (Long) -> Unit,
    onCreate: () -> Unit,
    onRetry: () -> Unit,
    onRetrySend: (Long) -> Unit,
    onDiscard: (Long) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(AgrosoftDimens.SpaceScreen),
        verticalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceMd),
    ) {
        item { AgrosoftBackButton(text = stringResource(R.string.contingencies_back), onClick = onBack) }
        item {
            AgrosoftScreenHeader(
                title = stringResource(R.string.contingencies_title),
                subtitle = stringResource(R.string.contingencies_subtitle, uiState.cultivoName),
            )
        }
        if (canCreate) {
            item {
                AgrosoftButton(
                    text = stringResource(R.string.contingencies_new),
                    onClick = onCreate,
                    trailingIcon = R.drawable.ic_plus,
                )
            }
        }
        uiState.lastUpdated?.takeIf { uiState.isOffline }?.let { millis ->
            item { AgrosoftLastUpdatedNotice(stringResource(R.string.territory_last_updated, formatDateTime(millis))) }
        }
        uiState.error?.let { error ->
            item {
                Column(verticalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceXs)) {
                    ErrorMessage(error.asString())
                    AgrosoftTextLink(text = stringResource(R.string.territory_retry), onClick = onRetry)
                }
            }
        }
        when {
            uiState.isLoading -> item {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { LoadingIndicator(color = Green700) }
            }
            uiState.items.isEmpty() && uiState.error == null -> item {
                AgrosoftEmptyState(stringResource(R.string.contingencies_empty))
            }
            else -> items(uiState.items, key = { it.id }) { item ->
                // El técnico (que registra) no abre detalle: en el diseño solo la consulta lo abre.
                ContingenciaCard(
                    item = item,
                    onOpen = if (canCreate) null else ({ onOpen(item.id) }),
                    onRetry = { onRetrySend(item.id) },
                    onDiscard = { onDiscard(item.id) },
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 700)
@Composable
private fun ContingenciasContentPreview() {
    AgrosoftTheme {
        ContingenciasContent(
            uiState = ContingenciasUiState(
                cultivoName = "Fríjol",
                isLoading = false,
                items = listOf(
                    ContingenciaResumen(
                        1, 1, "Fríjol", "Pancoger", "Lote 1 · Sublote 1A", "Áfidos", "2026-10-23", "alta", "activa",
                        "Presencia extendida de áfidos en hojas jóvenes.", emptyList(), 0, SyncState.PENDING, null,
                    ),
                    ContingenciaResumen(
                        2, 1, "Fríjol", "Pancoger", "Lote 1 · Sublote 1A", "Gusano cogollero", "2026-10-14", "baja",
                        "resuelta", "Daño inicial controlado.", emptyList(), 2, SyncState.SYNCED, null,
                    ),
                ),
            ),
            canCreate = true, onBack = {}, onOpen = {}, onCreate = {}, onRetry = {},
            onRetrySend = {}, onDiscard = {},
        )
    }
}
