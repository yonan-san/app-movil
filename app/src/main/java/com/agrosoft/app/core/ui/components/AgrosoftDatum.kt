package com.agrosoft.app.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.CompactValueTextStyle
import com.agrosoft.app.core.ui.theme.Eyebrow
import com.agrosoft.app.core.ui.theme.EyebrowTextStyle
import com.agrosoft.app.core.ui.theme.Slate700
import com.agrosoft.app.core.ui.theme.Slate800

/** Un dato con su etiqueta encima, por ejemplo "Área total" y "1,82 ha". */
@Composable
fun AgrosoftDatum(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    /** Estilo de las tarjetas compactas del técnico: etiqueta en mayúsculas pequeñas y dato de 11,5 sp. */
    compact: Boolean = false,
) {
    if (compact) {
        Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceXs)) {
            Text(text = label.uppercase(), style = EyebrowTextStyle, color = Eyebrow)
            Text(text = value, style = CompactValueTextStyle, color = Slate700)
        }
        return
    }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceXxs)) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = Slate800,
        )
    }
}
