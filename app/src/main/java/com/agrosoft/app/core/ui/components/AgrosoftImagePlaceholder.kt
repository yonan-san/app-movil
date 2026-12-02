package com.agrosoft.app.core.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import com.agrosoft.app.R
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.Mint100
import com.agrosoft.app.core.ui.theme.Mint300

/** Marcador de imagen verde claro con el icono de imagen al centro; [overlay] se dibuja encima (por ejemplo, un chip). */
@Composable
fun AgrosoftImagePlaceholder(
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int = R.drawable.ic_image,
    /** Con true las cuatro esquinas son redondas (el marcador va solo, sin nada debajo). */
    fullyRounded: Boolean = false,
    overlay: @Composable BoxScope.() -> Unit = {},
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(AgrosoftDimens.CropImageHeight)
            .clip(
                if (fullyRounded) {
                    RoundedCornerShape(AgrosoftDimens.RadiusCard)
                } else {
                    RoundedCornerShape(topStart = AgrosoftDimens.RadiusCard, topEnd = AgrosoftDimens.RadiusCard)
                },
            )
            .background(Mint100),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = Mint300,
            modifier = Modifier.size(AgrosoftDimens.IconCropImage),
        )
        overlay()
    }
}
