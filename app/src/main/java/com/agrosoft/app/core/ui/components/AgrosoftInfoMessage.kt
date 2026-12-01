package com.agrosoft.app.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.agrosoft.app.R
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.Green200
import com.agrosoft.app.core.ui.theme.Green50
import com.agrosoft.app.core.ui.theme.Green700

/** Aviso informativo con fondo verde claro e icono. */
@Composable
fun AgrosoftInfoMessage(text: String, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(AgrosoftDimens.RadiusMessage)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Green50, shape)
            .border(AgrosoftDimens.BorderThin, Green200, shape)
            .padding(
                horizontal = AgrosoftDimens.SpaceMd,
                vertical = AgrosoftDimens.SpaceMessageVertical,
            ),
        horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceSm),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_circle_check),
            contentDescription = null,
            tint = Green700,
            modifier = Modifier
                .padding(top = AgrosoftDimens.SpaceXxs)
                .size(AgrosoftDimens.IconMessage),
        )
        Text(text = text, style = MaterialTheme.typography.bodySmall, color = Green700)
    }
}
