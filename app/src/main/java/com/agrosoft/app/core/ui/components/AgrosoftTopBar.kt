package com.agrosoft.app.core.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.Green700
import com.agrosoft.app.core.ui.theme.White

/** Barra superior verde con el logo (opcional), el nombre de la app, quién inició sesión y una acción (cerrar sesión). */
@Composable
fun AgrosoftTopBar(
    title: String,
    subtitle: String,
    @DrawableRes actionIcon: Int,
    actionDescription: String,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes logo: Int? = null,
) {
    val onBar = White
    val shape = RoundedCornerShape(AgrosoftDimens.RadiusControl)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Green700)
            .windowInsetsPadding(WindowInsets.statusBars)
            .heightIn(min = AgrosoftDimens.TopBarMinHeight)
            .padding(horizontal = AgrosoftDimens.SpaceScreen, vertical = AgrosoftDimens.SpaceSm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceMd),
    ) {
        if (logo != null) {
            Image(
                painter = painterResource(logo),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(AgrosoftDimens.TopBarActionSize)
                    .clip(CircleShape)
                    .background(onBar),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = onBar)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = onBar.copy(alpha = SUBTITLE_ALPHA),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Box(
            modifier = Modifier
                .size(AgrosoftDimens.TopBarActionSize)
                .clip(shape)
                .background(onBar.copy(alpha = ACTION_BACKGROUND_ALPHA))
                .border(AgrosoftDimens.BorderThin, onBar.copy(alpha = ACTION_BORDER_ALPHA), shape)
                .clickable(role = Role.Button, onClickLabel = actionDescription, onClick = onActionClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(actionIcon),
                contentDescription = actionDescription,
                tint = onBar,
                modifier = Modifier.size(AgrosoftDimens.IconTopBar),
            )
        }
    }
}

private const val SUBTITLE_ALPHA = 0.74f
private const val ACTION_BACKGROUND_ALPHA = 0.1f
private const val ACTION_BORDER_ALPHA = 0.2f
