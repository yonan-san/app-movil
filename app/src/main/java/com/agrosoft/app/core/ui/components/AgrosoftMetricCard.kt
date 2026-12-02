package com.agrosoft.app.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.Green800
import com.agrosoft.app.core.ui.theme.Slate200
import com.agrosoft.app.core.ui.theme.Slate500
import com.agrosoft.app.core.ui.theme.White

/** Tarjeta pequeña con una cifra destacada (por ejemplo "Cultivos activos" y "2"). */
@Composable
fun AgrosoftMetricCard(label: String, value: String, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(AgrosoftDimens.RadiusSelectableCard)
    Column(
        modifier = modifier
            .heightIn(min = AgrosoftDimens.MetricCardMinHeight)
            .background(White, shape)
            .border(AgrosoftDimens.BorderThin, Slate200, shape)
            .padding(AgrosoftDimens.SpaceMd),
        verticalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceSm),
    ) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.ExtraBold,
            color = Slate500,
        )
        Text(text = value, style = MaterialTheme.typography.titleLarge, color = Green800)
    }
}
