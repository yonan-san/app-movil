package com.agrosoft.app.feature.territorio

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.agrosoft.app.R
import com.agrosoft.app.core.ui.components.AgrosoftCard
import com.agrosoft.app.core.ui.components.AgrosoftDatum
import com.agrosoft.app.core.ui.components.AgrosoftImagePlaceholder
import com.agrosoft.app.core.ui.components.AgrosoftOutlinedButton
import com.agrosoft.app.core.ui.components.AgrosoftRejectedActions
import com.agrosoft.app.core.ui.components.AgrosoftStatusChip
import com.agrosoft.app.core.ui.components.StatusTone
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.Red700
import com.agrosoft.app.core.ui.theme.Slate800
import com.agrosoft.app.data.actividades.SyncState
import com.agrosoft.app.data.territorio.CultivoResumen

/** Resumen de un cultivo en la lista de una unidad, como en el diseño. Solo combina componentes compartidos. */
@Composable
fun CultivoCard(
    crop: CultivoResumen,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
    /** Reenviar un cultivo rechazado; nulo (solo lectura) oculta la acción. */
    onRetry: (() -> Unit)? = null,
    /** Descartar un cultivo rechazado; nulo (solo lectura) oculta la acción. */
    onDiscard: (() -> Unit)? = null,
) {
    val missing = stringResource(R.string.value_missing)
    AgrosoftCard(modifier = modifier, contentPadding = AgrosoftDimens.NoPadding) {
        AgrosoftImagePlaceholder {
            AgrosoftStatusChip(
                label = cropChipLabel(crop),
                tone = cropChipTone(crop),
                modifier = Modifier.align(Alignment.TopEnd).padding(AgrosoftDimens.SpaceMd),
            )
        }
        Column(
            modifier = Modifier.padding(AgrosoftDimens.SpaceScreen),
            verticalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceMd),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceSm),
            ) {
                Text(
                    text = crop.nombre,
                    style = MaterialTheme.typography.titleSmall,
                    color = Slate800,
                    modifier = Modifier.weight(1f),
                )
                if (crop.tipo.isNotBlank()) AgrosoftStatusChip(label = crop.tipo, tone = StatusTone.Neutral)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceMd)) {
                AgrosoftDatum(label = stringResource(R.string.crop_location), value = crop.ubicacion.ifBlank { missing }, modifier = Modifier.weight(1f))
                AgrosoftDatum(label = stringResource(R.string.crop_planting), value = formatDate(crop.siembra) ?: missing, modifier = Modifier.weight(1f))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceMd)) {
                AgrosoftDatum(label = stringResource(R.string.crop_completion), value = formatDate(crop.finalizacion) ?: missing, modifier = Modifier.weight(1f))
                AgrosoftDatum(label = stringResource(R.string.crop_manager), value = crop.encargado ?: missing, modifier = Modifier.weight(1f))
            }
            AgrosoftDatum(label = stringResource(R.string.crop_total_cost), value = crop.costoTotal?.let(::formatMoney) ?: missing)
            // Un cultivo que el servidor rechazó sigue guardado en el teléfono: se puede reenviar o descartar.
            if (crop.syncState == SyncState.REJECTED.name) {
                crop.syncError?.takeIf { it.isNotBlank() }?.let {
                    Text(
                        text = stringResource(R.string.activity_rejected_reason, it),
                        style = MaterialTheme.typography.bodySmall,
                        color = Red700,
                    )
                }
                if (onRetry != null && onDiscard != null) AgrosoftRejectedActions(onRetry = onRetry, onDiscard = onDiscard)
            }
            AgrosoftOutlinedButton(text = stringResource(R.string.crop_view_detail), onClick = onOpen)
        }
    }
}

/** Un cultivo registrado sin internet muestra "Pendiente de sincronizar" (o "Rechazada") en lugar de su estado. */
@Composable
internal fun cropChipLabel(crop: CultivoResumen): String = when (crop.syncState) {
    SyncState.PENDING.name -> stringResource(R.string.sync_state_pending)
    SyncState.REJECTED.name -> stringResource(R.string.sync_state_rejected)
    else -> statusLabel(crop.estado)
}

internal fun cropChipTone(crop: CultivoResumen): StatusTone = when (crop.syncState) {
    SyncState.PENDING.name -> StatusTone.Warning
    SyncState.REJECTED.name -> StatusTone.Danger
    else -> statusTone(crop.estado)
}
