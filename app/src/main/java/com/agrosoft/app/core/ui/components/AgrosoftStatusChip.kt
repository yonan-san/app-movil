package com.agrosoft.app.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.agrosoft.app.core.ui.theme.Amber50
import com.agrosoft.app.core.ui.theme.Amber800
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.Green100
import com.agrosoft.app.core.ui.theme.Green700
import com.agrosoft.app.core.ui.theme.Red50
import com.agrosoft.app.core.ui.theme.Red700
import com.agrosoft.app.core.ui.theme.Slate200
import com.agrosoft.app.core.ui.theme.Slate600

/** Color de una etiqueta de estado. */
enum class StatusTone(val container: Color, val content: Color) {
    Positive(Green100, Green700),
    Warning(Amber50, Amber800),
    Danger(Red50, Red700),
    Neutral(Slate200, Slate600),
}

/** Etiqueta redondeada con el estado de un registro (por ejemplo "Activa" o "Finalizado"). */
@Composable
fun AgrosoftStatusChip(
    label: String,
    tone: StatusTone,
    modifier: Modifier = Modifier,
) {
    Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = tone.content,
        modifier = modifier
            .background(tone.container, CircleShape)
            .padding(horizontal = AgrosoftDimens.SpaceMd, vertical = AgrosoftDimens.SpaceXxs),
    )
}
