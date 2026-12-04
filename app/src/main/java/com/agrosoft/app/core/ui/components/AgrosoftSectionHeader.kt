package com.agrosoft.app.core.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.agrosoft.app.core.ui.theme.AgrosoftDimens

/**
 * Encabezado de una sección, como en el diseño: a la izquierda el título con su subtítulo y, a la derecha
 * y en la misma fila, el botón de acción (por ejemplo "+ Nueva venta"). Sin [actionText] solo muestra el encabezado.
 */
@Composable
fun AgrosoftSectionHeader(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onAction: () -> Unit = {},
    @DrawableRes actionIcon: Int? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceMd),
        verticalAlignment = Alignment.Top,
    ) {
        AgrosoftScreenHeader(title = title, subtitle = subtitle, compact = true, modifier = Modifier.weight(1f))
        if (actionText != null) {
            AgrosoftButton(text = actionText, onClick = onAction, leadingIcon = actionIcon, fillWidth = false)
        }
    }
}
