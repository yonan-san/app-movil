package com.agrosoft.app.core.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.Green800
import com.agrosoft.app.core.ui.theme.Mint100
import com.agrosoft.app.core.ui.theme.Mint300
import com.agrosoft.app.core.ui.theme.SectionCardLabelStyle
import com.agrosoft.app.core.ui.theme.Slate200
import com.agrosoft.app.core.ui.theme.Slate500
import com.agrosoft.app.core.ui.theme.White

/** Tarjeta con icono y etiqueta que se puede seleccionar; la elegida se pinta de verde claro. */
@Composable
fun AgrosoftSelectableCard(
    label: String,
    @DrawableRes icon: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(AgrosoftDimens.RadiusSelectableCard)
    val content = if (selected) Green800 else Slate500
    Column(
        modifier = modifier
            .heightIn(min = AgrosoftDimens.SelectableCardMinHeight)
            .clip(shape)
            .background(if (selected) Mint100 else White)
            .border(AgrosoftDimens.BorderThin, if (selected) Mint300 else Slate200, shape)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .padding(horizontal = AgrosoftDimens.SpaceXxs, vertical = AgrosoftDimens.SpaceSm),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceXs, Alignment.CenterVertically),
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = content,
            modifier = Modifier.size(AgrosoftDimens.IconSelectableCard),
        )
        Text(
            text = label,
            style = SectionCardLabelStyle,
            color = content,
        )
    }
}
