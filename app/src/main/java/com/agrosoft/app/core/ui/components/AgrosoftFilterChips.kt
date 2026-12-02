package com.agrosoft.app.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.Green100
import com.agrosoft.app.core.ui.theme.Green700
import com.agrosoft.app.core.ui.theme.Slate200
import com.agrosoft.app.core.ui.theme.Slate600
import com.agrosoft.app.core.ui.theme.White

/** Fila de filtros de una lista ("Todas", "Pendientes"…): uno solo está elegido. */
@Composable
fun <T> AgrosoftFilterChips(
    options: List<T>,
    selected: T,
    optionLabel: (T) -> String,
    onSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceSm),
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            Text(
                text = optionLabel(option),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) Green700 else Slate600,
                modifier = Modifier
                    .heightIn(min = AgrosoftDimens.TouchTarget)
                    .background(if (isSelected) Green100 else White, CircleShape)
                    .border(AgrosoftDimens.BorderThin, if (isSelected) Green700 else Slate200, CircleShape)
                    .semantics { this.selected = isSelected }
                    .clickable(role = Role.Tab) { onSelected(option) }
                    .padding(horizontal = AgrosoftDimens.SpaceScreen)
                    .padding(vertical = AgrosoftDimens.SpaceMd),
            )
        }
    }
}
