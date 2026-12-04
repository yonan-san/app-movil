package com.agrosoft.app.core.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import com.agrosoft.app.R
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.Green50
import com.agrosoft.app.core.ui.theme.Green600
import com.agrosoft.app.core.ui.theme.Green800
import com.agrosoft.app.core.ui.theme.ShortcutLabelTextStyle
import com.agrosoft.app.core.ui.theme.Slate200
import com.agrosoft.app.core.ui.theme.Slate800
import com.agrosoft.app.core.ui.theme.White

/** Acceso rápido de Inicio: ícono en cuadro verde claro, texto y flecha. Toda la tarjeta se toca. */
@Composable
fun AgrosoftShortcutCard(
    @DrawableRes icon: Int,
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(AgrosoftDimens.RadiusCompactCard)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(White, shape)
            .border(AgrosoftDimens.BorderThin, Slate200, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = AgrosoftDimens.ShortcutMinHeight)
            .padding(horizontal = AgrosoftDimens.ShortcutPaddingHorizontal, vertical = AgrosoftDimens.ShortcutPaddingVertical),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.ShortcutGap),
    ) {
        Box(
            modifier = Modifier
                .size(AgrosoftDimens.ShortcutIconBox)
                .background(Green50, RoundedCornerShape(AgrosoftDimens.RadiusShortcutIcon)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                tint = Green800,
                modifier = Modifier.size(AgrosoftDimens.ShortcutIcon),
            )
        }
        Text(text = text, style = ShortcutLabelTextStyle, color = Slate800, modifier = Modifier.weight(1f))
        Icon(
            painter = painterResource(R.drawable.ic_chevron_right),
            contentDescription = null,
            tint = Green600,
            modifier = Modifier.size(AgrosoftDimens.ShortcutChevron),
        )
    }
}
