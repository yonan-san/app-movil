package com.agrosoft.app.feature.fitosanitario

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import com.agrosoft.app.R
import com.agrosoft.app.core.ui.components.AgrosoftCard
import com.agrosoft.app.core.ui.components.AgrosoftStatusChip
import com.agrosoft.app.core.ui.components.AgrosoftTextLink
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.Green800
import com.agrosoft.app.core.ui.theme.Red700
import com.agrosoft.app.core.ui.theme.Slate500
import com.agrosoft.app.data.actividades.SyncState
import com.agrosoft.app.data.fitosanitario.ContingenciaResumen
import com.agrosoft.app.feature.actividades.SyncChip
import com.agrosoft.app.feature.territorio.formatDate

/**
 * Tarjeta de una contingencia en la lista del cultivo: EPA, fecha, gravedad, descripción, estado y la
 * marca de "Pendiente de sincronizar". Solo se puede tocar ([onOpen]) en modo consulta, como en el diseño.
 */
@Composable
fun ContingenciaCard(
    item: ContingenciaResumen,
    onOpen: (() -> Unit)? = null,
    onRetry: () -> Unit = {},
    onDiscard: () -> Unit = {},
) {
    val missing = stringResource(R.string.value_missing)
    AgrosoftCard(
        modifier = if (onOpen != null) Modifier.clickable(role = Role.Button, onClick = onOpen) else Modifier,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceSm),
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceXxs)) {
                Text(
                    text = item.epa,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Green800,
                )
                Text(
                    text = formatDate(item.fecha) ?: missing,
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate500,
                )
            }
            AgrosoftStatusChip(label = stringResource(gravedadLabel(item.gravedad)), tone = gravedadTone(item.gravedad))
        }
        Text(text = item.descripcion, style = MaterialTheme.typography.bodySmall, color = Slate500)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceSm),
        ) {
            AgrosoftStatusChip(label = stringResource(estadoLabel(item.estado)), tone = estadoTone(item.estado))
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
                Text(
                    text = stringResource(R.string.contingency_rejected_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate500,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceScreen)) {
                    AgrosoftTextLink(text = stringResource(R.string.activity_retry_send), onClick = onRetry)
                    AgrosoftTextLink(text = stringResource(R.string.activity_discard), onClick = onDiscard)
                }
            }
        }
    }
}
