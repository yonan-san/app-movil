package com.agrosoft.app.feature.ventas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.agrosoft.app.R
import com.agrosoft.app.core.ui.components.AgrosoftCard
import com.agrosoft.app.core.ui.components.AgrosoftStatusChip
import com.agrosoft.app.core.ui.components.AgrosoftRejectedActions
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.Green800
import com.agrosoft.app.core.ui.theme.Red700
import com.agrosoft.app.core.ui.theme.Slate200
import com.agrosoft.app.core.ui.theme.Slate500
import com.agrosoft.app.core.ui.theme.Slate700
import com.agrosoft.app.data.actividades.SyncState
import com.agrosoft.app.data.ventas.VentaResumen
import com.agrosoft.app.feature.actividades.SyncChip
import com.agrosoft.app.feature.territorio.formatMoney

/**
 * Tarjeta de una venta en la lista del cultivo, como en el diseño: cliente y fecha con el estado, cantidad y
 * producto entre dos líneas, y el total con la marca de "Pendiente de sincronizar". Sin botones de editar,
 * anular ni eliminar: eso solo lo hace el Administrador desde la web.
 */
@Composable
fun VentaCard(
    item: VentaResumen,
    onRetry: () -> Unit = {},
    onDiscard: () -> Unit = {},
) {
    AgrosoftCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceSm),
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceXxs)) {
                Text(
                    text = item.cliente,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Green800,
                )
                Text(text = formatSaleDateTime(item.fecha), style = MaterialTheme.typography.bodySmall, color = Slate500)
            }
            AgrosoftStatusChip(label = stringResource(saleStatusLabel(item.estado)), tone = saleStatusTone(item.estado))
        }
        HorizontalDivider(thickness = AgrosoftDimens.BorderThin, color = Slate200)
        Column(verticalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceXxs)) {
            Text(
                text = formatKg(item.cantidadKg),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = Slate700,
            )
            Text(text = item.producto, style = MaterialTheme.typography.bodySmall, color = Slate500)
        }
        HorizontalDivider(thickness = AgrosoftDimens.BorderThin, color = Slate200)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(text = formatMoney(item.total), style = MaterialTheme.typography.titleSmall, color = Green800)
            if (item.syncState != SyncState.SYNCED) SyncChip(item.syncState)
        }
        if (item.syncState == SyncState.REJECTED && !item.syncError.isNullOrBlank()) {
            Text(
                text = stringResource(R.string.activity_rejected_reason, item.syncError),
                style = MaterialTheme.typography.bodySmall,
                color = Red700,
            )
            // Lo que nunca llegó al servidor sigue guardado en el teléfono: se puede reenviar o descartar.
            if (item.isLocal) {
                AgrosoftRejectedActions(onRetry = onRetry, onDiscard = onDiscard)
            }
        }
    }
}
