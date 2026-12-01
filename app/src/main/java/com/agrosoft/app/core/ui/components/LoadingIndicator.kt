package com.agrosoft.app.core.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.agrosoft.app.core.ui.theme.AgrosoftDimens

/** Indicador de carga pequeño, pensado para ir dentro de un botón. */
@Composable
fun LoadingIndicator(color: Color, modifier: Modifier = Modifier) {
    CircularProgressIndicator(
        modifier = modifier.size(AgrosoftDimens.ProgressSize),
        color = color,
        strokeWidth = AgrosoftDimens.ProgressStroke,
    )
}
