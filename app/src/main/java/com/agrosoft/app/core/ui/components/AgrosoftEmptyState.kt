package com.agrosoft.app.core.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.agrosoft.app.R
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.EmptyStateTextStyle
import com.agrosoft.app.core.ui.theme.EmptyStateTitleTextStyle
import com.agrosoft.app.core.ui.theme.Green800
import com.agrosoft.app.core.ui.theme.GreenDark
import com.agrosoft.app.core.ui.theme.Slate500

/**
 * Mensaje centrado para una lista sin registros. Con [card] (lo normal en las listas) es la tarjeta del diseño:
 * 130 de alto mínimo, 18 de margen, esquinas de 16, sombra suave y el texto gris de 12 sp. Sin [card] es solo el
 * texto, para avisos que no son una lista (por ejemplo "no encontrado").
 *
 * Con [icon] es la variante del diseño de los cultivos del técnico: 210 de alto, ícono verde y texto en negrita;
 * con [actionText] y [onAction] lleva debajo un botón (quien llama decide si el usuario puede usarlo: sin
 * [onAction] no se dibuja).
 */
@Composable
fun AgrosoftEmptyState(
    message: String,
    modifier: Modifier = Modifier,
    card: Boolean = true,
    @DrawableRes icon: Int? = null,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
) {
    if (card) {
        val withIcon = icon != null
        val hasAction = actionText != null && onAction != null
        AgrosoftCard(
            modifier = modifier.heightIn(
                min = if (withIcon) AgrosoftDimens.EmptyStateActionMinHeight else AgrosoftDimens.EmptyStateMinHeight,
            ),
            contentPadding = if (withIcon) AgrosoftDimens.EmptyStateActionPadding else AgrosoftDimens.EmptyStatePadding,
            cornerRadius = AgrosoftDimens.RadiusTechnicalCard,
            softShadow = true,
            spacing = 0.dp,
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (icon != null) {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = null,
                    tint = Green800,
                    modifier = Modifier.size(AgrosoftDimens.EmptyStateIcon),
                )
            }
            Text(
                text = message,
                style = if (withIcon) EmptyStateTitleTextStyle else EmptyStateTextStyle,
                color = if (withIcon) GreenDark else Slate500,
                textAlign = TextAlign.Center,
                modifier = if (withIcon) {
                    Modifier.padding(
                        top = AgrosoftDimens.EmptyStateTitleTop,
                        bottom = if (hasAction) AgrosoftDimens.EmptyStateTitleBottom else 0.dp,
                    )
                } else Modifier,
            )
            if (hasAction) {
                AgrosoftButton(text = actionText!!, onClick = onAction!!, leadingIcon = R.drawable.ic_plus, fillWidth = false)
            }
        }
    } else {
        Box(
            modifier = modifier.fillMaxWidth().padding(vertical = AgrosoftDimens.SpaceXxl),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}
