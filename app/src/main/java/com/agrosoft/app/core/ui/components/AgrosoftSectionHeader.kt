package com.agrosoft.app.core.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.agrosoft.app.core.ui.theme.AgrosoftDimens

/**
 * Encabezado de una sección (título y subtítulo) con un botón de acción debajo, por ejemplo
 * "Registrar contingencia". Sin [actionText] solo muestra el encabezado.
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
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceMd),
    ) {
        AgrosoftScreenHeader(title = title, subtitle = subtitle, compact = true)
        if (actionText != null) {
            AgrosoftButton(text = actionText, onClick = onAction, trailingIcon = actionIcon)
        }
    }
}
