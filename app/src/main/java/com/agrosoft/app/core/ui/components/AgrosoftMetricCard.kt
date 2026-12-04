package com.agrosoft.app.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.Eyebrow
import com.agrosoft.app.core.ui.theme.EyebrowTextStyle
import com.agrosoft.app.core.ui.theme.GreenDark
import com.agrosoft.app.core.ui.theme.MetricValueTextStyle

/** Tarjeta pequeña con una cifra destacada (`UnitMetric` del diseño), por ejemplo "Cultivos activos" y "2". */
@Composable
fun AgrosoftMetricCard(label: String, value: String, modifier: Modifier = Modifier) {
    AgrosoftCard(
        modifier = modifier.heightIn(min = AgrosoftDimens.MetricCardMinHeight),
        contentPadding = AgrosoftDimens.SpaceMd,
        cornerRadius = AgrosoftDimens.RadiusTechnicalCard,
        softShadow = true,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceSm)) {
            Text(text = label.uppercase(), style = EyebrowTextStyle, color = Eyebrow)
            Text(text = value, style = MetricValueTextStyle, color = GreenDark)
        }
    }
}
