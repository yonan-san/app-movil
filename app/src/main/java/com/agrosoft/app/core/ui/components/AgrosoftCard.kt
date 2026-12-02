package com.agrosoft.app.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.Slate200
import com.agrosoft.app.core.ui.theme.White

/** Tarjeta blanca con borde suave, para agrupar el contenido de una lista o un detalle. */
@Composable
fun AgrosoftCard(
    modifier: Modifier = Modifier,
    /** Margen interior; con 0 el contenido (por ejemplo una imagen) llega hasta el borde. */
    contentPadding: Dp = AgrosoftDimens.SpaceScreen,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(AgrosoftDimens.RadiusCard)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(White, shape)
            .border(AgrosoftDimens.BorderThin, Slate200, shape)
            .padding(contentPadding),
        verticalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceMd),
        content = content,
    )
}
