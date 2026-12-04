package com.agrosoft.app.core.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.CompactSubtitleTextStyle
import com.agrosoft.app.core.ui.theme.Green800
import com.agrosoft.app.core.ui.theme.Mint100
import com.agrosoft.app.core.ui.theme.Slate200
import com.agrosoft.app.core.ui.theme.Slate500

/**
 * Tarjeta compacta de un registro: icono, nombre, línea de contexto, chip de estado y, debajo de una
 * línea divisoria, sus datos principales de dos en dos.
 */
@Composable
fun AgrosoftCompactEntityCard(
    @DrawableRes icon: Int,
    title: String,
    subtitle: String,
    statusLabel: String,
    statusTone: StatusTone,
    data: List<Pair<String, String>>,
    modifier: Modifier = Modifier,
) {
    AgrosoftCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceMd),
        ) {
            Box(
                modifier = Modifier
                    .size(AgrosoftDimens.EntityIconBox)
                    .background(Mint100, RoundedCornerShape(AgrosoftDimens.RadiusEntityIcon)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = null,
                    tint = Green800,
                    modifier = Modifier.size(AgrosoftDimens.EntityIcon),
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceXs)) {
                Text(text = title, style = MaterialTheme.typography.headlineSmall, color = Green800)
                Text(text = subtitle, style = CompactSubtitleTextStyle, color = Slate500)
            }
            AgrosoftStatusChip(label = statusLabel, tone = statusTone)
        }
        HorizontalDivider(thickness = AgrosoftDimens.BorderThin, color = Slate200)
        data.chunked(2).forEach { pair ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceMd)) {
                pair.forEach { (label, value) -> AgrosoftDatum(label = label, value = value, compact = true, modifier = Modifier.weight(1f)) }
            }
        }
    }
}
