package com.agrosoft.app.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.Amber300
import com.agrosoft.app.core.ui.theme.Amber50
import com.agrosoft.app.core.ui.theme.Amber800

/** Caja ámbar para un permiso negado, con el enlace que explica cómo activarlo. */
@Composable
fun AgrosoftPermissionWarning(text: String, linkText: String, onLinkClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(AgrosoftDimens.RadiusMessage)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Amber50, shape)
            .border(AgrosoftDimens.BorderThin, Amber300, shape)
            .padding(start = AgrosoftDimens.SpaceMd, end = AgrosoftDimens.SpaceMd, top = AgrosoftDimens.SpaceMessageVertical),
    ) {
        Text(text = text, style = MaterialTheme.typography.bodySmall, color = Amber800)
        AgrosoftTextLink(text = linkText, onClick = onLinkClick)
    }
}
