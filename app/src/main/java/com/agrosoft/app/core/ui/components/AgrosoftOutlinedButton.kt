package com.agrosoft.app.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.Green800
import com.agrosoft.app.core.ui.theme.White

/** Botón secundario con borde y texto verdes, por ejemplo "Ver detalle" en la tarjeta de un cultivo. */
@Composable
fun AgrosoftOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    /** Color del texto y del borde; por defecto verde. El botón "Cancelar" del diseño es gris. */
    contentColor: Color = Green800,
    borderColor: Color = Green800,
) {
    val shape = RoundedCornerShape(AgrosoftDimens.RadiusControl)
    Box(
        modifier = modifier
            .heightIn(min = AgrosoftDimens.TouchTarget)
            .clip(shape)
            .background(White)
            .border(AgrosoftDimens.BorderThin, borderColor, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = AgrosoftDimens.SpaceMd),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge, color = contentColor)
    }
}
