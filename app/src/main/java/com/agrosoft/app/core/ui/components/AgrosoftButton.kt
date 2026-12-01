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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.Green700

/** Botón principal: ancho completo y fondo verde en degradado. */
@Composable
fun AgrosoftButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes trailingIcon: Int? = null,
) {
    val shape = RoundedCornerShape(AgrosoftDimens.RadiusControl)
    val primary = MaterialTheme.colorScheme.primary
    val onPrimary = MaterialTheme.colorScheme.onPrimary

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = AgrosoftDimens.TouchTarget)
            // El color de la sombra solo se aplica desde Android 9.
            .shadow(
                elevation = AgrosoftDimens.ButtonShadow,
                shape = shape,
                ambientColor = primary,
                spotColor = primary,
            )
            .clip(shape)
            .background(Brush.linearGradient(listOf(Green700, primary)))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = AgrosoftDimens.SpaceScreen),
        horizontalArrangement = Arrangement.spacedBy(
            AgrosoftDimens.SpaceSm,
            Alignment.CenterHorizontally,
        ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = text, style = MaterialTheme.typography.titleSmall, color = onPrimary)
        if (trailingIcon != null) {
            Icon(
                painter = painterResource(trailingIcon),
                contentDescription = null,
                tint = onPrimary,
                modifier = Modifier.size(AgrosoftDimens.IconAction),
            )
        }
    }
}
