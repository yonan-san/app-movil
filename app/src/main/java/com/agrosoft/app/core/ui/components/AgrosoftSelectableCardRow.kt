package com.agrosoft.app.core.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.agrosoft.app.core.ui.theme.AgrosoftDimens

/** Una opción de [AgrosoftSelectableCardRow]. */
data class SelectableCardOption<T>(val key: T, val label: String, @DrawableRes val icon: Int)

/** Fila de [AgrosoftSelectableCard] del mismo ancho: la sección elegida se muestra debajo. */
@Composable
fun <T> AgrosoftSelectableCardRow(
    options: List<SelectableCardOption<T>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth().height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceSm),
    ) {
        options.forEach { option ->
            AgrosoftSelectableCard(
                label = option.label,
                icon = option.icon,
                selected = option.key == selected,
                onClick = { onSelect(option.key) },
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
        }
    }
}
