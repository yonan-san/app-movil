package com.agrosoft.app.core.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.Black
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import com.agrosoft.app.core.ui.theme.AgrosoftAlpha
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.Green700

/**
 * Botón principal: ancho completo. Por defecto tiene fondo verde en degradado;
 * con [containerColor] el fondo es de un solo color. Con [isLoading] muestra un indicador
 * y no responde a toques. Con [fillWidth] en `false` ocupa solo su contenido. Con [large] mide 52 dp,
 * tiene esquinas más redondas y una sombra neutra.
 */
@Composable
fun AgrosoftButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes trailingIcon: Int? = null,
    /** Ícono antes del texto (por ejemplo "+"). */
    @DrawableRes leadingIcon: Int? = null,
    /** Con `false` el botón mide solo lo que ocupa su contenido, para ir junto a otro elemento en una fila. */
    fillWidth: Boolean = true,
    containerColor: Color? = null,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    large: Boolean = false,
    /** Color inicial del degradado verde. */
    gradientStart: Color = Green700,
) {
    val shape = RoundedCornerShape(if (large) AgrosoftDimens.RadiusButtonLarge else AgrosoftDimens.RadiusControl)
    val primary = MaterialTheme.colorScheme.primary
    val onPrimary = MaterialTheme.colorScheme.onPrimary

    Row(
        modifier = modifier
            .then(if (fillWidth) Modifier.fillMaxWidth() else Modifier)
            .heightIn(min = if (large) AgrosoftDimens.ButtonLargeHeight else AgrosoftDimens.TouchTarget)
            .alpha(if (enabled || isLoading) 1f else AgrosoftAlpha.Disabled)
            // El color de la sombra solo se aplica desde Android 9.
            .shadow(
                elevation = AgrosoftDimens.ButtonShadow,
                shape = shape,
                ambientColor = if (large) Black else primary,
                spotColor = if (large) Black else primary,
            )
            .clip(shape)
            .background(
                if (containerColor != null) {
                    Brush.linearGradient(listOf(containerColor, containerColor))
                } else {
                    Brush.linearGradient(listOf(gradientStart, primary))
                }
            )
            .clickable(enabled = enabled && !isLoading, role = Role.Button, onClick = onClick)
            .padding(horizontal = AgrosoftDimens.SpaceScreen),
        horizontalArrangement = Arrangement.spacedBy(
            AgrosoftDimens.SpaceSm,
            Alignment.CenterHorizontally,
        ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isLoading) {
            LoadingIndicator(color = onPrimary)
        }
        if (leadingIcon != null && !isLoading) {
            Icon(
                painter = painterResource(leadingIcon),
                contentDescription = null,
                tint = onPrimary,
                modifier = Modifier.size(AgrosoftDimens.IconAction),
            )
        }
        Text(text = text, style = MaterialTheme.typography.titleSmall, color = onPrimary)
        if (trailingIcon != null && !isLoading) {
            Icon(
                painter = painterResource(trailingIcon),
                contentDescription = null,
                tint = onPrimary,
                modifier = Modifier.size(AgrosoftDimens.IconAction),
            )
        }
    }
}
