package com.agrosoft.app.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.agrosoft.app.core.ui.theme.AgrosoftDimens

/**
 * Estructura común de las pantallas de autenticación: contenido centrado, con ancho
 * máximo, que se desplaza si no cabe (por ejemplo con el teclado abierto).
 * Con [asCard] el contenido va dentro de una tarjeta blanca.
 */
@Composable
fun AgrosoftAuthLayout(
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colorScheme.background,
    asCard: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(
                horizontal = AgrosoftDimens.SpaceScreen,
                vertical = AgrosoftDimens.SpaceVertical,
            ),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val contentModifier = Modifier
            .widthIn(max = AgrosoftDimens.ContentMaxWidth)
            .fillMaxWidth()
            .then(
                if (asCard) {
                    val shape = RoundedCornerShape(AgrosoftDimens.RadiusCard)
                    Modifier
                        .background(MaterialTheme.colorScheme.surface, shape)
                        .border(AgrosoftDimens.BorderThin, MaterialTheme.colorScheme.outlineVariant, shape)
                        .padding(AgrosoftDimens.SpaceVertical)
                } else {
                    Modifier
                }
            )

        Column(
            modifier = contentModifier,
            horizontalAlignment = Alignment.CenterHorizontally,
            content = content,
        )
    }
}
