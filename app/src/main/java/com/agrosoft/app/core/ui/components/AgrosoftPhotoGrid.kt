package com.agrosoft.app.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import com.agrosoft.app.R
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.Slate700
import com.agrosoft.app.core.ui.theme.White

/** Cuadrícula de 3 columnas con las fotos por guardar; cada una lleva una "x" para quitarla. */
@Composable
fun AgrosoftPhotoGrid(
    photos: List<ByteArray>,
    photoDescription: String,
    removeDescription: String,
    onRemove: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val columns = AgrosoftDimens.PhotoGridColumns
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceMd)) {
        photos.indices.chunked(columns).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceMd)) {
                row.forEach { index ->
                    Box(modifier = Modifier.weight(1f).aspectRatio(1f)) {
                        AgrosoftPhoto(
                            key = photos[index],
                            contentDescription = photoDescription,
                            size = null,
                            cornerRadius = AgrosoftDimens.RadiusPhotoGrid,
                        ) { photos[index] }
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(AgrosoftDimens.SpaceXxs)
                                .size(AgrosoftDimens.PhotoRemoveSize)
                                .clip(CircleShape)
                                .background(Slate700)
                                .clickable(role = Role.Button, onClick = { onRemove(index) }),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_x),
                                contentDescription = removeDescription,
                                tint = White,
                                modifier = Modifier.size(AgrosoftDimens.PhotoRemoveIcon),
                            )
                        }
                    }
                }
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}
