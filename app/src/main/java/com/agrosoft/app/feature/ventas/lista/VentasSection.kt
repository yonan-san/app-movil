package com.agrosoft.app.feature.ventas.lista

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agrosoft.app.R
import com.agrosoft.app.core.di.LocalAppContainer
import com.agrosoft.app.core.ui.asString
import com.agrosoft.app.core.ui.components.AgrosoftEmptyState
import com.agrosoft.app.core.ui.components.AgrosoftSectionHeader
import com.agrosoft.app.core.ui.components.AgrosoftTextLink
import com.agrosoft.app.core.ui.components.ErrorMessage
import com.agrosoft.app.core.ui.components.LoadingIndicator
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.Green700
import com.agrosoft.app.feature.ventas.VentaCard

/** Estado de la sección Ventas del cultivo y sus acciones; lo lee la pantalla del cultivo. */
class VentasSectionState(
    val uiState: VentasUiState,
    val onRefresh: () -> Unit,
    val onRetrySend: (Long) -> Unit,
    val onDiscard: (Long) -> Unit,
)

@Composable
fun rememberVentasState(cultivoId: Long): VentasSectionState {
    val viewModel: VentasViewModel = viewModel(
        key = "ventas-cultivo-$cultivoId",
        factory = VentasViewModel.factory(LocalAppContainer.current, cultivoId),
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    return VentasSectionState(uiState, viewModel::refresh, viewModel::retry, viewModel::discard)
}

/**
 * Sección "Ventas" dentro del cultivo, como en el diseño. Con `ventas.crear` ([onCreate]) el encabezado trae
 * el botón "+ Nueva venta". Las tarjetas no se abren ni tienen acciones de editar, anular o eliminar.
 */
fun LazyListScope.ventasSection(state: VentasSectionState, onCreate: (() -> Unit)?) {
    val uiState = state.uiState
    item(key = "ventas-header") {
        AgrosoftSectionHeader(
            title = stringResource(R.string.sales_title),
            subtitle = stringResource(R.string.sales_subtitle, uiState.cultivoName),
            actionText = stringResource(R.string.sales_new).takeIf { onCreate != null },
            onAction = { onCreate?.invoke() },
            actionIcon = R.drawable.ic_plus,
        )
    }
    uiState.error?.let { error ->
        item(key = "ventas-error") {
            Column(verticalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceXs)) {
                ErrorMessage(error.asString())
                AgrosoftTextLink(text = stringResource(R.string.territory_retry), onClick = state.onRefresh)
            }
        }
    }
    when {
        uiState.isLoading -> item(key = "ventas-loading") {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { LoadingIndicator(color = Green700) }
        }
        uiState.items.isEmpty() && uiState.error == null -> item(key = "ventas-empty") {
            AgrosoftEmptyState(stringResource(R.string.sales_empty))
        }
        else -> items(uiState.items, key = { "venta-${it.id}" }) { item ->
            VentaCard(
                item = item,
                onRetry = { state.onRetrySend(item.id) },
                onDiscard = { state.onDiscard(item.id) },
            )
        }
    }
}
