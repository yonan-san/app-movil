package com.agrosoft.app.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.Slate200

/** Datos en una fila, repartidos por igual y entre dos líneas divisorias, como las métricas de una unidad. */
@Composable
fun AgrosoftDatumRow(items: List<Pair<String, String>>, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceMd)) {
        HorizontalDivider(thickness = AgrosoftDimens.BorderThin, color = Slate200)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceMd)) {
            items.forEach { (label, value) -> AgrosoftDatum(label = label, value = value, modifier = Modifier.weight(1f)) }
        }
        HorizontalDivider(thickness = AgrosoftDimens.BorderThin, color = Slate200)
    }
}
