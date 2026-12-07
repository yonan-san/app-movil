package com.agrosoft.app.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import com.agrosoft.app.R
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.Emerald500
import com.agrosoft.app.core.ui.theme.Slate400
import com.agrosoft.app.core.ui.theme.Slate500

/**
 * Círculo con borde punteado para elegir la foto de perfil, con un texto de ayuda al lado. Con [photo] la muestra
 * recortada en círculo (tocarla la cambia) y el texto pasa a ser el enlace [removeText], como en la web.
 */
@Composable
fun AgrosoftAvatarPicker(
    label: String,
    hint: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    photo: ByteArray? = null,
    photoDescription: String = "",
    removeText: String = "",
    onRemove: () -> Unit = {},
    isLoading: Boolean = false,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceMd),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(AgrosoftDimens.AvatarSize)
                .background(MaterialTheme.colorScheme.surface, CircleShape)
                .clip(CircleShape)
                .drawWithContent {
                    drawContent()
                    val strokeWidth = AgrosoftDimens.BorderField.toPx()
                    val dash = AgrosoftDimens.AvatarDash.toPx()
                    drawCircle(
                        color = Emerald500,
                        radius = (size.minDimension - strokeWidth) / 2,
                        style = Stroke(
                            width = strokeWidth,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash)),
                        ),
                    )
                }
                .clickable(role = Role.Button, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            if (isLoading) {
                LoadingIndicator(color = Emerald500)
            } else if (photo != null) {
                AgrosoftPhoto(
                    key = photo,
                    contentDescription = photoDescription,
                    size = AgrosoftDimens.AvatarSize,
                    cornerRadius = AgrosoftDimens.AvatarSize / 2,
                ) { photo }
            } else Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    painter = painterResource(R.drawable.ic_image_plus),
                    contentDescription = null,
                    tint = Emerald500,
                    modifier = Modifier.size(AgrosoftDimens.IconAction),
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (photo != null) {
            Box(
                modifier = Modifier
                    .width(AgrosoftDimens.AvatarHintWidth)
                    .heightIn(min = AgrosoftDimens.TouchTarget)
                    .clickable(role = Role.Button, onClick = onRemove),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(text = removeText, style = MaterialTheme.typography.bodySmall, color = Slate500)
            }
        } else {
            Text(
                text = hint,
                style = MaterialTheme.typography.bodySmall,
                color = Slate400,
                modifier = Modifier.width(AgrosoftDimens.AvatarHintWidth),
            )
        }
    }
}
