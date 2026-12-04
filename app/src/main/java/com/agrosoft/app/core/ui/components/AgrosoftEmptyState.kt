package com.agrosoft.app.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.EmptyStateTextStyle
import com.agrosoft.app.core.ui.theme.Slate500

/**
 * Mensaje centrado para una lista sin registros. Con [card] (lo normal en las listas) es la tarjeta del diseño:
 * 130 de alto mínimo, 18 de margen, esquinas de 16, sombra suave y el texto gris de 12 sp. Sin [card] es solo el
 * texto, para avisos que no son una lista (por ejemplo "no encontrado").
 */
@Composable
fun AgrosoftEmptyState(message: String, modifier: Modifier = Modifier, card: Boolean = true) {
    if (card) {
        AgrosoftCard(
            modifier = modifier.heightIn(min = AgrosoftDimens.EmptyStateMinHeight),
            contentPadding = AgrosoftDimens.EmptyStatePadding,
            cornerRadius = AgrosoftDimens.RadiusTechnicalCard,
            softShadow = true,
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(text = message, style = EmptyStateTextStyle, color = Slate500, textAlign = TextAlign.Center)
        }
    } else {
        Box(
            modifier = modifier.fillMaxWidth().padding(vertical = AgrosoftDimens.SpaceXxl),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}
