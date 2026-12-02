package com.agrosoft.app.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.Green800
import com.agrosoft.app.core.ui.theme.Slate200
import com.agrosoft.app.core.ui.theme.Slate500
import com.agrosoft.app.core.ui.theme.Transparent

/** Pestañas de texto con una línea verde bajo la elegida ("Cultivos | Mapa"). */
@Composable
fun <T> AgrosoftTabs(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceLg)) {
            options.forEach { (key, label) ->
                val isSelected = key == selected
                Column(
                    modifier = Modifier
                        .width(IntrinsicSize.Max)
                        .clickable(role = Role.Tab, onClick = { onSelect(key) }),
                ) {
                    Box(
                        modifier = Modifier.heightIn(min = AgrosoftDimens.TouchTarget),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                            color = if (isSelected) Green800 else Slate500,
                        )
                    }
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(AgrosoftDimens.TabIndicator)
                            .background(if (isSelected) Green800 else Transparent),
                    )
                }
            }
        }
        HorizontalDivider(thickness = AgrosoftDimens.BorderThin, color = Slate200)
    }
}
