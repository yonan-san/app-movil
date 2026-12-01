package com.agrosoft.app.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.Red200

/** Mensaje de error con fondo rojo claro; el lector de pantalla lo anuncia al aparecer. */
@Composable
fun ErrorMessage(message: String, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(AgrosoftDimens.RadiusMessage)

    Text(
        text = message,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.error,
        modifier = modifier
            .fillMaxWidth()
            .semantics { liveRegion = LiveRegionMode.Polite }
            .background(MaterialTheme.colorScheme.errorContainer, shape)
            .border(AgrosoftDimens.BorderThin, Red200, shape)
            .padding(
                horizontal = AgrosoftDimens.SpaceMd,
                vertical = AgrosoftDimens.SpaceMessageVertical,
            ),
    )
}
