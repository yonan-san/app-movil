package com.agrosoft.app.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.Slate50
import com.agrosoft.app.core.ui.theme.Slate500
import com.agrosoft.app.core.ui.theme.Slate600

/**
 * Etiqueta y marco con borde que comparten los campos de texto y los desplegables.
 * Con [onClick] todo el marco se puede tocar (desplegables).
 */
@Composable
fun AgrosoftFieldContainer(
    label: String,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    onClick: (() -> Unit)? = null,
    /** Con `false` el campo se ve apagado (fondo gris) y no se puede tocar. */
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    val shape = RoundedCornerShape(AgrosoftDimens.RadiusControl)

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Slate600,
            modifier = Modifier.padding(bottom = AgrosoftDimens.SpaceXs),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = AgrosoftDimens.TouchTarget)
                .background(if (enabled) MaterialTheme.colorScheme.surface else Slate50, shape)
                .border(AgrosoftDimens.BorderField, MaterialTheme.colorScheme.outlineVariant, shape)
                .then(
                    if (onClick != null && enabled) Modifier.clickable(role = Role.DropdownList, onClick = onClick)
                    else Modifier
                )
                .padding(start = AgrosoftDimens.SpaceMd),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
        if (supportingText != null) {
            Text(
                text = supportingText,
                style = MaterialTheme.typography.bodySmall,
                color = Slate500,
                modifier = Modifier.padding(top = AgrosoftDimens.SpaceSm),
            )
        }
    }
}
