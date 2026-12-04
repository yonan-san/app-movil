package com.agrosoft.app.core.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.agrosoft.app.R
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.AgrosoftTheme
import com.agrosoft.app.core.ui.theme.Green800
import com.agrosoft.app.core.ui.theme.GreenDark
import com.agrosoft.app.core.ui.theme.NoticeDate
import com.agrosoft.app.core.ui.theme.NoticeDateTextStyle
import com.agrosoft.app.core.ui.theme.NoticeDetailTextStyle
import com.agrosoft.app.core.ui.theme.NoticeTitleTextStyle
import com.agrosoft.app.core.ui.theme.Slate500
import com.agrosoft.app.core.ui.theme.Transparent

/**
 * Tarjeta de un aviso: ícono tintado, título, mensaje y fecha, y a la derecha un punto verde si está sin leer.
 * Con [onClick] toda la tarjeta se puede tocar.
 */
@Composable
fun AgrosoftNoticeCard(
    @DrawableRes icon: Int,
    tone: NoticeTone,
    title: String,
    detail: String,
    date: String,
    unread: Boolean,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val unreadLabel = stringResource(R.string.notice_unread)
    AgrosoftCard(
        cornerRadius = AgrosoftDimens.RadiusTechnicalCard,
        softShadow = true,
        modifier = if (onClick != null) modifier.clickable(role = Role.Button, onClick = onClick) else modifier,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceNotice),
        ) {
            AgrosoftTintedIcon(icon = icon, tone = tone)
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = NoticeTitleTextStyle, color = GreenDark)
                Text(
                    text = detail,
                    style = NoticeDetailTextStyle,
                    color = Slate500,
                    modifier = Modifier.padding(vertical = AgrosoftDimens.SpaceNoticeDetail),
                )
                Text(text = date, style = NoticeDateTextStyle, color = NoticeDate)
            }
            // Leída: el punto sigue ocupando su lugar, transparente, para que el texto no se mueva.
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .size(AgrosoftDimens.NoticeDot)
                    .background(if (unread) Green800 else Transparent, CircleShape)
                    .then(if (unread) Modifier.semantics { contentDescription = unreadLabel } else Modifier),
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF8FAFC, widthDp = 360, name = "Tarjetas de aviso (Figma)")
@Composable
private fun AgrosoftNoticeCardPreview() {
    AgrosoftTheme {
        Column(
            modifier = Modifier.padding(AgrosoftDimens.SpaceScreen),
            verticalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceMd),
        ) {
            AgrosoftNoticeCard(R.drawable.ic_bell, NoticeTone.Amber, "Actividad pendiente", "Riego por goteo · Tomate chonto", "23/10/2026 · 07:00", unread = true)
            AgrosoftNoticeCard(R.drawable.ic_bell, NoticeTone.Red, "Contingencia de gravedad alta", "Áfidos detectados en Frijol · Pancoger", "23/10/2026 · 08:15", unread = true)
            AgrosoftNoticeCard(R.drawable.ic_bell, NoticeTone.Green, "Venta pendiente de pago", "Restaurante El Fogón · \$168.000", "23/10/2026 · 08:30", unread = true)
            AgrosoftNoticeCard(R.drawable.ic_bell, NoticeTone.Green, "Aviso ya leído", "Sin punto verde", "23/10/2026 · 09:00", unread = false)
        }
    }
}
