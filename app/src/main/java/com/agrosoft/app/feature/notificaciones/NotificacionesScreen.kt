package com.agrosoft.app.feature.notificaciones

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
import com.agrosoft.app.core.ui.components.AgrosoftEmptyState
import com.agrosoft.app.core.ui.components.AgrosoftLastUpdatedNotice
import com.agrosoft.app.core.ui.components.AgrosoftNoticeCard
import com.agrosoft.app.core.ui.components.AgrosoftScreenHeader
import com.agrosoft.app.core.ui.components.AgrosoftTextLink
import com.agrosoft.app.core.ui.components.ErrorMessage
import com.agrosoft.app.core.ui.components.LoadingIndicator
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.AgrosoftTheme
import com.agrosoft.app.core.ui.theme.Green700
import com.agrosoft.app.data.notificaciones.NotificacionResumen
import com.agrosoft.app.feature.ventas.formatSaleDateTime
import java.time.ZoneId

/** Notificaciones del Encargado técnico: lista de avisos con su punto verde si están sin leer. */
@Composable
fun NotificacionesScreen(
    /** Solo el Aprendiz: muestra la hora de la última descarga guardada. */
    showLastUpdated: Boolean = false,
    viewModel: NotificacionesViewModel = viewModel(factory = NotificacionesViewModel.factory(LocalAppContainer.current)),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    NotificacionesContent(
        uiState = uiState,
        onRetry = viewModel::refresh,
        onNoticeClick = viewModel::onNoticeClick,
        showLastUpdated = showLastUpdated,
    )
}

@Composable
private fun NotificacionesContent(
    uiState: NotificacionesUiState,
    onRetry: () -> Unit,
    onNoticeClick: (Long) -> Unit,
    showLastUpdated: Boolean = false,
    /** Da formato a la fecha de un aviso; la vista previa usa una zona fija. */
    formatDate: (String) -> String = { formatSaleDateTime(it) },
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(AgrosoftDimens.SpaceScreen),
        verticalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceMd),
    ) {
        item {
            AgrosoftScreenHeader(
                compact = true,
                technicalScreen = true,
                title = stringResource(R.string.notifications_title),
                subtitle = stringResource(R.string.notifications_subtitle),
            )
        }
        uiState.lastUpdated?.takeIf { showLastUpdated }?.let { millis -> item { AgrosoftLastUpdatedNotice(millis) } }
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
                AgrosoftEmptyState(stringResource(R.string.notifications_empty))
            }
            else -> items(uiState.items, key = { it.id }) { notice ->
                AgrosoftNoticeCard(
                    icon = R.drawable.ic_bell,
                    tone = noticeTone(notice.tipo),
                    title = notice.titulo,
                    detail = notice.mensaje,
                    date = notice.fecha?.let(formatDate).orEmpty(),
                    unread = !notice.leida,
                    onClick = { onNoticeClick(notice.id) },
                )
            }
        }
    }
}

/** Los tres avisos de ejemplo de Figma. Solo existen en las vistas previas: la app muestra los reales. */
private val figmaSamples = listOf(
    NotificacionResumen(1, "Actividad pendiente", "Riego por goteo · Tomate chonto", "actividad_proxima", "2026-10-23T07:00:00-05:00", false),
    NotificacionResumen(2, "Contingencia de gravedad alta", "Áfidos detectados en Frijol · Pancoger", "contingencia_fitosanitaria", "2026-10-23T08:15:00-05:00", false),
    NotificacionResumen(3, "Venta pendiente de pago", "Restaurante El Fogón · \$168.000", "factura_por_vencer", "2026-10-23T08:30:00-05:00", false),
)

@Preview(showBackground = true, widthDp = 360, heightDp = 640, name = "Notificaciones (Figma)")
@Composable
private fun NotificacionesContentPreview() {
    AgrosoftTheme {
        NotificacionesContent(
            uiState = NotificacionesUiState(isLoading = false, items = figmaSamples),
            onRetry = {},
            onNoticeClick = {},
            formatDate = { formatSaleDateTime(it, ZoneId.of("America/Bogota")) },
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 640, name = "Notificaciones leídas y vacío")
@Composable
private fun NotificacionesReadPreview() {
    AgrosoftTheme {
        NotificacionesContent(
            uiState = NotificacionesUiState(isLoading = false, items = figmaSamples.take(2).map { it.copy(leida = true) }),
            onRetry = {},
            onNoticeClick = {},
            formatDate = { formatSaleDateTime(it, ZoneId.of("America/Bogota")) },
        )
    }
}
