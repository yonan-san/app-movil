package com.agrosoft.app.core.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import com.agrosoft.app.core.ui.theme.ResponsibleName

/**
 * Línea "Responsable: nombre" de las tarjetas de unidad: el texto en [color] y solo el nombre en negrita y
 * [nameColor]. [text] es la frase completa y [name] el nombre con el que termina.
 */
@Composable
fun AgrosoftResponsibleLine(
    text: String,
    name: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    nameColor: Color = ResponsibleName,
) {
    Text(
        text = buildAnnotatedString {
            append(text.removeSuffix(name))
            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = nameColor)) { append(name) }
        },
        style = style,
        color = color,
        modifier = modifier.fillMaxWidth(),
    )
}
