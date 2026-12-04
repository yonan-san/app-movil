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
import com.agrosoft.app.core.ui.theme.Orange200
import com.agrosoft.app.core.ui.theme.Orange50
import com.agrosoft.app.core.ui.theme.Orange800
import androidx.compose.ui.graphics.Color

/** Color del aviso de sincronización: ámbar (Encargado técnico) o naranja (Aprendiz), como en el diseño. */
enum class SyncBarTone(val background: Color, val border: Color, val content: Color) {
    Amber(Amber50, Amber300, Amber800),
    Orange(Orange50, Orange200, Orange800),
}

/**
 * Aviso de sincronización, siempre visible como en el diseño: "N registros pendientes de sincronizar",
 * también con 0.
 */
@Composable
fun AgrosoftSyncBar(
    pendingCount: Int,
    modifier: Modifier = Modifier,
    tone: SyncBarTone = SyncBarTone.Amber,
) {
    val message = if (pendingCount == 1) {
        stringResource(R.string.sync_pending_one)
    } else {
        stringResource(R.string.sync_pending_many, pendingCount)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(tone.background)
            .border(AgrosoftDimens.BorderThin, tone.border)
            .heightIn(min = AgrosoftDimens.SyncBarMinHeight)
            .padding(horizontal = AgrosoftDimens.SpaceScreen, vertical = AgrosoftDimens.SpaceSm)
            .semantics { liveRegion = LiveRegionMode.Polite },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceSm),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_cloud_off),
            contentDescription = null,
            tint = tone.content,
            modifier = Modifier.size(AgrosoftDimens.IconSyncBar),
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = tone.content,
        )
    }
}
