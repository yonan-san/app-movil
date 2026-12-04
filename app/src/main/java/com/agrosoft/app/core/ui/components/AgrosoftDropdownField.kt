package com.agrosoft.app.core.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import com.agrosoft.app.R
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.Slate400

/**
 * Selector desplegable con el mismo aspecto que [AgrosoftTextField]. Sirve para cualquier
 * tipo de opción: [optionLabel] da el texto visible y quien lo usa conserva el valor real.
 */
@Composable
fun <T> AgrosoftDropdownField(
    label: String,
    @DrawableRes leadingIcon: Int?,
    options: List<T>,
    selectedOption: T?,
    optionLabel: (T) -> String,
    onOptionSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    supportingText: String? = null,
    /** Con `false` el campo se muestra apagado y no abre la lista (por ejemplo, un valor fijo). */
    enabled: Boolean = true,
) {
    var expanded by remember { mutableStateOf(false) }
    val textStyle = MaterialTheme.typography.bodyLarge

    Box(modifier = modifier) {
        AgrosoftFieldContainer(label = label, supportingText = supportingText, onClick = { expanded = true }, enabled = enabled) {
            if (leadingIcon != null) {
                Icon(
                    painter = painterResource(leadingIcon),
                    contentDescription = null,
                    tint = Slate400,
                    modifier = Modifier.size(AgrosoftDimens.IconField),
                )
                Spacer(Modifier.width(AgrosoftDimens.SpaceSm))
            }
            Text(
                text = selectedOption?.let(optionLabel) ?: placeholder,
                style = textStyle,
                color = if (selectedOption != null && enabled) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    Slate400
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Icon(
                painter = painterResource(R.drawable.ic_chevron_down),
                contentDescription = null,
                tint = Slate400,
                modifier = Modifier
                    .padding(horizontal = AgrosoftDimens.SpaceMd)
                    .size(AgrosoftDimens.IconAction),
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(text = optionLabel(option), style = textStyle) },
                    onClick = {
                        onOptionSelected(option)
                        expanded = false
                    },
                )
            }
        }
    }
}
