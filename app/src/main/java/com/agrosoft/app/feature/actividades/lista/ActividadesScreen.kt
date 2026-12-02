package com.agrosoft.app.feature.actividades.lista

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
import com.agrosoft.app.core.ui.components.AgrosoftFilterChips
import com.agrosoft.app.core.ui.components.AgrosoftLastUpdatedNotice
import com.agrosoft.app.core.ui.components.AgrosoftScreenHeader
import com.agrosoft.app.core.ui.components.AgrosoftTextLink
import com.agrosoft.app.core.ui.components.ErrorMessage
import com.agrosoft.app.core.ui.components.LoadingIndicator
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.AgrosoftTheme
import com.agrosoft.app.core.ui.theme.Green700
import com.agrosoft.app.data.actividades.ActividadResumen
import com.agrosoft.app.data.actividades.SyncState
import com.agrosoft.app.feature.actividades.ActividadCard
import com.agrosoft.app.feature.territorio.formatDateTime

/** Actividades de un cultivo. Quien tenga `actividades.crear` puede registrar una nueva. */
@Composable
fun ActividadesScreen(
    cultivoId: Long,
    canCreate: Boolean,
    onBack: () -> Unit,
    onOpen: (Long) -> Unit,
    onCreate: () -> Unit,
    viewModel: ActividadesViewModel = viewModel(
        key = "actividades-cultivo-$cultivoId",
        factory = ActividadesViewModel.factory(LocalAppContainer.current, cultivoId),
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ActividadesContent(
        uiState = uiState,
        canCreate = canCreate,
        onBack = onBack,
        onOpen = onOpen,
        onCreate = onCreate,
        onFilter = viewModel::onFilterSelected,
        onRetry = viewModel::refresh,
    )
}

@Composable
private fun ActividadesContent(
    uiState: ActividadesUiState,
    canCreate: Boolean,
    onBack: () -> Unit,
    onOpen: (Long) -> Unit,
    onCreate: () -> Unit,
    onFilter: (ActividadesFilter) -> Unit,
    onRetry: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(AgrosoftDimens.SpaceScreen),
        verticalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceMd),
    ) {
        item { AgrosoftBackButton(text = stringResource(R.string.activities_back), onClick = onBack) }
        item {
            AgrosoftScreenHeader(
                title = stringResource(R.string.activities_title),
                subtitle = uiState.cultivoName.ifBlank { stringResource(R.string.activities_subtitle) },
            )
        }
        if (canCreate && uiState.cultivoAcceptsActivities) {
            item {
                AgrosoftButton(text = stringResource(R.string.activities_new), onClick = onCreate, trailingIcon = R.drawable.ic_plus)
            }
        }
        item {
            val labels = ActividadesFilter.entries.associateWith { stringResource(it.label()) }
            AgrosoftFilterChips(
                options = ActividadesFilter.entries,
                selected = uiState.filter,
                optionLabel = { labels.getValue(it) },
                onSelected = onFilter,
            )
        }
        if (uiState.rejectedCount > 0) {
            item { ErrorMessage(stringResource(R.string.activities_rejected_banner, uiState.rejectedCount)) }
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
                AgrosoftEmptyState(stringResource(R.string.activities_empty))
            }
            else -> items(uiState.items, key = { it.id }) { activity ->
                ActividadCard(activity = activity, onOpen = { onOpen(activity.id) })
            }
        }
    }
}

private fun ActividadesFilter.label() = when (this) {
    ActividadesFilter.ALL -> R.string.activities_filter_all
    ActividadesFilter.PENDING -> R.string.activities_filter_pending
    ActividadesFilter.COMPLETED -> R.string.activities_filter_completed
    ActividadesFilter.UNSENT -> R.string.activities_filter_unsent
}

@Preview(showBackground = true, widthDp = 360, heightDp = 700)
@Composable
private fun ActividadesContentPreview() {
    AgrosoftTheme {
        ActividadesContent(
            uiState = ActividadesUiState(
                cultivoName = "Fríjol Prueba",
                isLoading = false,
                rejectedCount = 1,
                items = listOf(
                    ActividadResumen(
                        1, 1, "Poda de formación", "Mantenimiento", "Poda", "completada", "2026-12-01T12:00:00",
                        "", 120, 0.0, 0.0, emptyList(), SyncState.PENDING, null,
                    ),
                    ActividadResumen(
                        2, 1, "Riego de prueba", "Monitoreo", "", "pendiente", "2026-12-02T12:00:00",
                        "", null, 0.0, 0.0, emptyList(), SyncState.REJECTED, "No hay insumo suficiente",
                    ),
                ),
            ),
            canCreate = true, onBack = {}, onOpen = {}, onCreate = {}, onFilter = {}, onRetry = {},
        )
    }
}
