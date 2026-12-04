package com.agrosoft.app.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.Slate200

/**
 * Datos en una fila (etiqueta en mayúsculas pequeñas y dato de 11,5 sp), repartidos por igual y entre dos líneas
 * divisorias, como las métricas de una unidad (`metricGridStyle` del diseño).
 */
@Composable
fun AgrosoftDatumRow(items: List<Pair<String, String>>, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        HorizontalDivider(thickness = AgrosoftDimens.BorderThin, color = Slate200)
        Row(
            Modifier.fillMaxWidth().padding(vertical = AgrosoftDimens.MetricRowPadding),
            horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.MetricRowGap),
        ) {
            items.forEach { (label, value) ->
                AgrosoftDatum(label = label, value = value, compact = true, modifier = Modifier.weight(1f))
            }
        }
        HorizontalDivider(thickness = AgrosoftDimens.BorderThin, color = Slate200)
    }
}
