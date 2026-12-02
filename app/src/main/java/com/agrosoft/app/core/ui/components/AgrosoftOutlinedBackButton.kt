package com.agrosoft.app.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import com.agrosoft.app.R
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.Green800
import com.agrosoft.app.core.ui.theme.Slate200
import com.agrosoft.app.core.ui.theme.White

/** Botón de volver con borde, blanco y texto verde: el "Volver a ..." de las pantallas de detalle del diseño. */
@Composable
fun AgrosoftOutlinedBackButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(AgrosoftDimens.RadiusControl)
    Row(
        modifier = modifier
            .heightIn(min = AgrosoftDimens.TouchTarget)
            .clip(shape)
            .background(White)
            .border(AgrosoftDimens.BorderThin, Slate200, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = AgrosoftDimens.SpaceMd),
        horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceXs, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_arrow_left),
            contentDescription = null,
            tint = Green800,
            modifier = Modifier.size(AgrosoftDimens.IconAction),
        )
        Text(text = text, style = MaterialTheme.typography.labelLarge, color = Green800)
    }
}
