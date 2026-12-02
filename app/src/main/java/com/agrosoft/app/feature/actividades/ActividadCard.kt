package com.agrosoft.app.feature.actividades

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.HorizontalDivider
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
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.Green800
import com.agrosoft.app.core.ui.theme.Red700
import com.agrosoft.app.core.ui.theme.Slate200
import com.agrosoft.app.core.ui.theme.Slate500
import com.agrosoft.app.core.ui.theme.Slate700
import com.agrosoft.app.data.actividades.ActividadResumen
import com.agrosoft.app.data.actividades.SyncState
import com.agrosoft.app.feature.territorio.formatDate

/**
 * Tarjeta de una actividad en la lista del cultivo, como en el diseño: nombre y estado, "tipo · subtipo",
 * responsable y fecha entre dos líneas, y las horas. Añade la marca de sincronización y, si hay, el motivo del rechazo.
 */
@Composable
fun ActividadCard(activity: ActividadResumen, onOpen: () -> Unit) {
    val missing = stringResource(R.string.value_missing)
    AgrosoftCard(modifier = Modifier.clickable(role = Role.Button, onClick = onOpen)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceSm),
        ) {
            Text(
                text = activity.nombre,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Green800,
                modifier = Modifier.weight(1f),
            )
            AgrosoftStatusChip(label = estadoLabel(activity.estado), tone = estadoTone(activity.estado))
        }
        Text(
            text = listOf(activity.tipo, activity.subtipo).filter { it.isNotBlank() }.joinToString(" · ").ifBlank { missing },
            style = MaterialTheme.typography.bodySmall,
            color = Slate500,
        )
        HorizontalDivider(thickness = AgrosoftDimens.BorderThin, color = Slate200)
        responsablesText(activity.responsables).takeIf { it.isNotBlank() }?.let {
            Text(text = it, style = MaterialTheme.typography.bodySmall, color = Slate500)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceSm),
        ) {
            Text(
                text = formatDate(activity.fecha) ?: missing,
                style = MaterialTheme.typography.bodySmall,
                color = Slate500,
                modifier = Modifier.weight(1f),
            )
            SyncChip(activity.syncState)
        }
        HorizontalDivider(thickness = AgrosoftDimens.BorderThin, color = Slate200)
        Text(
            text = stringResource(R.string.activity_hours_value, activity.horas.toString().removeSuffix(".0")),
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = Slate700,
        )
        if (activity.syncState == SyncState.REJECTED && !activity.syncError.isNullOrBlank()) {
            Text(
                text = stringResource(R.string.activity_rejected_reason, activity.syncError),
                style = MaterialTheme.typography.bodySmall,
                color = Red700,
            )
        }
    }
}

/** Marca que dice si la actividad ya llegó al servidor, sigue pendiente o fue rechazada. */
@Composable
fun SyncChip(state: SyncState) {
    AgrosoftStatusChip(label = stringResource(syncLabel(state)), tone = syncTone(state))
}
