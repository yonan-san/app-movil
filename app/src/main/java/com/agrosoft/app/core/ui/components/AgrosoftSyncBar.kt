package com.agrosoft.app.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.agrosoft.app.R
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.Amber300
import com.agrosoft.app.core.ui.theme.Amber50
import com.agrosoft.app.core.ui.theme.Amber800

/**
 * Aviso del estado de sincronización: sin conexión y/o registros pendientes de enviar.
 * No se dibuja cuando hay conexión y no queda nada pendiente.
 */
@Composable
fun AgrosoftSyncBar(
    isOffline: Boolean,
    pendingCount: Int,
    modifier: Modifier = Modifier,
) {
    if (!isOffline && pendingCount == 0) return

    val pendingText = when {
        pendingCount == 0 -> null
        pendingCount == 1 -> stringResource(R.string.sync_pending_one)
        else -> stringResource(R.string.sync_pending_many, pendingCount)
    }
    val message = when {
        isOffline && pendingText != null -> stringResource(R.string.sync_offline_pending, pendingText)
        isOffline -> stringResource(R.string.sync_offline)
        else -> pendingText.orEmpty()
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Amber50)
            .border(AgrosoftDimens.BorderThin, Amber300)
            .heightIn(min = AgrosoftDimens.SyncBarMinHeight)
            .padding(horizontal = AgrosoftDimens.SpaceScreen, vertical = AgrosoftDimens.SpaceSm)
            .semantics { liveRegion = LiveRegionMode.Polite },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceSm),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_cloud_off),
            contentDescription = null,
            tint = Amber800,
            modifier = Modifier.size(AgrosoftDimens.IconSyncBar),
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = Amber800,
        )
    }
}
