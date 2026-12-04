package com.agrosoft.app.core.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.Amber500
import com.agrosoft.app.core.ui.theme.Green800
import com.agrosoft.app.core.ui.theme.Red600

/** Color de un aviso: ámbar, rojo o verde, como en el diseño. */
enum class NoticeTone(val color: Color) {
    Amber(Amber500),
    Red(Red600),
    Green(Green800),
}

/** Ícono dentro de un cuadro redondeado del mismo color con el fondo muy suave (≈ 9 %), como en los avisos. */
@Composable
fun AgrosoftTintedIcon(@DrawableRes icon: Int, tone: NoticeTone, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(AgrosoftDimens.NoticeIconBox)
            .background(tone.color.copy(alpha = TINT_ALPHA), RoundedCornerShape(AgrosoftDimens.RadiusNoticeIcon)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = tone.color,
            modifier = Modifier.size(AgrosoftDimens.NoticeIcon),
        )
    }
}

/** `18` en hexadecimal sobre 255, el valor que usa el diseño para el fondo (`color + "18"`). */
private const val TINT_ALPHA = 24f / 255f
