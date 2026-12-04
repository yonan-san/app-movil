package com.agrosoft.app.core.ui.components

import android.os.Build
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import com.agrosoft.app.core.ui.theme.AgrosoftAlpha
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.White

/**
 * Pantalla de autenticación con foto de fondo (sin capa oscura) y una tarjeta de vidrio:
 * blanco translúcido, borde blanco fino y sombra suave. En Android 12+ la foto se
 * difumina detrás de la tarjeta; antes solo queda el blanco translúcido.
 * La tarjeta se ajusta al contenido, va centrada y la pantalla se desplaza si no cabe.
 */
@Composable
fun AgrosoftGlassAuthLayout(
    @DrawableRes background: Int,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(AgrosoftDimens.RadiusCard)
    val canBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val screenWidth = maxWidth
        val screenHeight = maxHeight
        Image(
            painter = painterResource(background),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AgrosoftDimens.SpaceGlassScreen, vertical = AgrosoftDimens.SpaceScreen),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            var cardOrigin by remember { mutableStateOf(Offset.Zero) }
            val density = LocalDensity.current

            Box(
                modifier = Modifier
                    .widthIn(max = AgrosoftDimens.ContentMaxWidth)
                    .fillMaxWidth()
                    .shadow(AgrosoftDimens.GlassShadow, shape, clip = false)
                    .clip(shape)
                    .onGloballyPositioned { cardOrigin = it.positionInRoot() },
            ) {
                if (canBlur) {
                    // Capa del tamaño de la tarjeta (la define el contenido) que recorta la foto difuminada.
                    Box(Modifier.matchParentSize().clip(shape)) {
                        // Copia de la foto, alineada con la de fondo y difuminada.
                        Image(
                            painter = painterResource(background),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .requiredSize(screenWidth, screenHeight)
                                .offset(
                                    x = with(density) { -cardOrigin.x.toDp() },
                                    y = with(density) { -cardOrigin.y.toDp() },
                                )
                                .blur(AgrosoftDimens.GlassBlur, BlurredEdgeTreatment.Unbounded),
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .background(White.copy(alpha = AgrosoftAlpha.GlassFill), shape)
                        .border(AgrosoftDimens.BorderThin, White.copy(alpha = AgrosoftAlpha.GlassBorder), shape)
                        .padding(AgrosoftDimens.SpaceGlassCard),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    content = content,
                )
            }
        }
    }
}
