package com.agrosoft.app.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.Green700
import com.agrosoft.app.core.ui.theme.Slate200
import com.agrosoft.app.core.ui.theme.Slate50

/**
 * Recuadro de solo lectura con el contexto de lo que se está registrando (por ejemplo, "CONTEXTO DEL
 * CULTIVO" con unidad, cultivo, lote y sublote). Los datos se muestran de dos en dos, como en el diseño.
 */
@Composable
fun AgrosoftContextCard(
    title: String,
    items: List<Pair<String, String>>,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(AgrosoftDimens.RadiusCard)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Slate50, shape)
            .border(AgrosoftDimens.BorderThin, Slate200, shape)
            .padding(AgrosoftDimens.SpaceMd),
        verticalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceSm),
    ) {
        Text(text = title, style = MaterialTheme.typography.labelMedium, color = Green700)
        items.chunked(COLUMNS).forEach { row ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceSm)) {
                row.forEach { (label, value) ->
                    AgrosoftDatum(label = label, value = value, modifier = Modifier.weight(1f))
                }
                if (row.size < COLUMNS) Column(modifier = Modifier.weight((COLUMNS - row.size).toFloat())) {}
            }
        }
    }
}

private const val COLUMNS = 2
