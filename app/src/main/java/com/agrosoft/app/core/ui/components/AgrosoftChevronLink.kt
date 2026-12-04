package com.agrosoft.app.core.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import com.agrosoft.app.R
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.CardLinkTextStyle
import com.agrosoft.app.core.ui.theme.Green800

/** Enlace de ancho completo: texto verde a la izquierda y una flecha a la derecha ("Ver cultivos ›"). */
@Composable
fun AgrosoftChevronLink(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = AgrosoftDimens.CardLinkMinHeight)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(top = AgrosoftDimens.CardLinkTop),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = text, style = CardLinkTextStyle, color = Green800)
        Icon(
            painter = painterResource(R.drawable.ic_chevron_right),
            contentDescription = null,
            tint = Green800,
            modifier = Modifier.size(AgrosoftDimens.CardLinkIcon),
        )
    }
}
