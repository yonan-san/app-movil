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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.AgrosoftAlpha
import com.agrosoft.app.core.ui.theme.Slate200
import com.agrosoft.app.core.ui.theme.Slate900
import com.agrosoft.app.core.ui.theme.White

/** Tarjeta blanca con borde suave, para agrupar el contenido de una lista o un detalle. */
@Composable
fun AgrosoftCard(
    modifier: Modifier = Modifier,
    /** Margen interior; con 0 el contenido (por ejemplo una imagen) llega hasta el borde. */
    contentPadding: Dp = AgrosoftDimens.SpaceScreen,
    /** Radio de las esquinas; las tarjetas del técnico del diseño usan 16. */
    cornerRadius: Dp = AgrosoftDimens.RadiusCard,
    /** Con `true` lleva la sombra suave de las tarjetas del técnico. */
    softShadow: Boolean = false,
    /** Espacio entre los elementos; con 0 cada elemento lleva su propio margen, como en el diseño. */
    spacing: Dp = AgrosoftDimens.SpaceMd,
    /** Distribución vertical del contenido; por defecto, [spacing] entre elementos (para centrarlo: `Arrangement.Center`). */
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(spacing),
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (softShadow) {
                    val shadow = Slate900.copy(alpha = AgrosoftAlpha.CardShadow)
                    Modifier.shadow(AgrosoftDimens.TechnicalCardShadow, shape, ambientColor = shadow, spotColor = shadow)
                } else Modifier,
            )
            .background(White, shape)
            .border(AgrosoftDimens.BorderThin, Slate200, shape)
            .padding(contentPadding),
        verticalArrangement = verticalArrangement,
        horizontalAlignment = horizontalAlignment,
        content = content,
    )
}
