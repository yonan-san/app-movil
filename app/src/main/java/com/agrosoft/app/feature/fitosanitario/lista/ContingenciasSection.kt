package com.agrosoft.app.feature.fitosanitario.lista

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
import com.agrosoft.app.core.ui.components.AgrosoftLastUpdatedNotice
import com.agrosoft.app.core.ui.components.AgrosoftSectionHeader
import com.agrosoft.app.core.ui.components.AgrosoftTextLink
import com.agrosoft.app.core.ui.components.ErrorMessage
import com.agrosoft.app.core.ui.components.LoadingIndicator
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.Green700
import com.agrosoft.app.feature.fitosanitario.ContingenciaCard

/** Estado de la sección Contingencias del cultivo y sus acciones; lo lee la pantalla del cultivo. */
class ContingenciasSectionState(
    val uiState: ContingenciasUiState,
    val onRefresh: () -> Unit,
    val onRetrySend: (Long) -> Unit,
    val onDiscard: (Long) -> Unit,
)

@Composable
fun rememberContingenciasState(cultivoId: Long): ContingenciasSectionState {
    val viewModel: ContingenciasViewModel = viewModel(
        key = "contingencias-cultivo-$cultivoId",
        factory = ContingenciasViewModel.factory(LocalAppContainer.current, cultivoId),
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    return ContingenciasSectionState(uiState, viewModel::refresh, viewModel::retry, viewModel::discard)
}

/**
 * Sección "Contingencias" dentro del cultivo, como en el diseño. Con `fitosanitario.crear` ([onCreate]) se
 * pueden registrar y las tarjetas no se abren; sin él la lista es de consulta y cada tarjeta abre su detalle ([onOpen]).
 */
fun LazyListScope.contingenciasSection(
    state: ContingenciasSectionState,
    onOpen: ((Long) -> Unit)?,
    onCreate: (() -> Unit)?,
    /** Solo lectura (Aprendiz): las tarjetas rechazadas no ofrecen reintentar ni descartar. */
    readOnly: Boolean = false,
) {
    val uiState = state.uiState
    item(key = "contingencias-header") {
        AgrosoftSectionHeader(
            title = stringResource(R.string.contingencies_title),
            subtitle = stringResource(R.string.contingencies_subtitle, uiState.cultivoName),
            actionText = stringResource(R.string.contingencies_new).takeIf { onCreate != null },
            onAction = { onCreate?.invoke() },
            actionIcon = R.drawable.ic_plus,
        )
    }
    // Solo el Aprendiz (solo lectura) lleva la hora de la última descarga guardada.
    uiState.lastUpdated?.takeIf { readOnly }?.let { millis ->
        item(key = "contingencias-last-updated") { AgrosoftLastUpdatedNotice(millis) }
    }
    uiState.error?.let { error ->
        item(key = "contingencias-error") {
            Column(verticalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceXs)) {
                ErrorMessage(error.asString())
                AgrosoftTextLink(text = stringResource(R.string.territory_retry), onClick = state.onRefresh)
            }
        }
    }
    when {
        uiState.isLoading -> item(key = "contingencias-loading") {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { LoadingIndicator(color = Green700) }
        }
        uiState.items.isEmpty() && uiState.error == null -> item(key = "contingencias-empty") {
            AgrosoftEmptyState(stringResource(R.string.contingencies_empty))
        }
        else -> items(uiState.items, key = { "contingencia-${it.id}" }) { item ->
            ContingenciaCard(
                item = item,
                onOpen = onOpen?.let { open -> { open(item.id) } },
                onRetry = { state.onRetrySend(item.id) }.takeUnless { readOnly },
                onDiscard = { state.onDiscard(item.id) }.takeUnless { readOnly },
            )
        }
    }
}
