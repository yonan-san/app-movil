package com.agrosoft.app.feature.actividades.lista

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
import com.agrosoft.app.feature.actividades.ActividadCard

/** Estado de la sección Actividades del cultivo y la acción de actualizar; lo lee la pantalla del cultivo. */
@Composable
fun rememberActividadesState(cultivoId: Long): Pair<ActividadesUiState, () -> Unit> {
    val viewModel: ActividadesViewModel = viewModel(
        key = "actividades-cultivo-$cultivoId",
        factory = ActividadesViewModel.factory(LocalAppContainer.current, cultivoId),
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    return uiState to viewModel::refresh
}

/**
 * Sección "Actividades" dentro del cultivo, como en el diseño: encabezado y lista, **solo de consulta**.
 * En la móvil las actividades no se registran ni se editan (regla del proyecto, ver CLAUDE.md).
 */
fun LazyListScope.actividadesSection(
    uiState: ActividadesUiState,
    onRetry: () -> Unit,
    onOpen: (Long) -> Unit,
    /** Solo el Aprendiz: muestra la hora de la última descarga guardada. */
    showLastUpdated: Boolean = false,
) {
    item(key = "actividades-header") {
        AgrosoftSectionHeader(
            title = stringResource(R.string.activities_title),
            subtitle = stringResource(R.string.activities_subtitle),
        )
    }
    uiState.lastUpdated?.takeIf { showLastUpdated }?.let { millis ->
        item(key = "actividades-last-updated") { AgrosoftLastUpdatedNotice(millis) }
    }
    uiState.error?.let { error ->
        item(key = "actividades-error") {
            Column(verticalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceXs)) {
                ErrorMessage(error.asString())
                AgrosoftTextLink(text = stringResource(R.string.territory_retry), onClick = onRetry)
            }
        }
    }
    when {
        uiState.isLoading -> item(key = "actividades-loading") {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { LoadingIndicator(color = Green700) }
        }
        uiState.items.isEmpty() && uiState.error == null -> item(key = "actividades-empty") {
            AgrosoftEmptyState(stringResource(R.string.activities_empty))
        }
        else -> items(uiState.items, key = { "actividad-${it.id}" }) { activity ->
            ActividadCard(activity = activity, onOpen = { onOpen(activity.id) })
        }
    }
}
