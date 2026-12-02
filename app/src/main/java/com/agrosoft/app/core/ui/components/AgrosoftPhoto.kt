package com.agrosoft.app.core.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.Slate200
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Miniatura cuadrada de una foto. [key] identifica la foto (si cambia, se vuelve a leer) y [load]
 * la entrega; se lee fuera del hilo principal y ya reducida, para no gastar memoria.
 */
@Composable
fun AgrosoftPhoto(
    key: Any,
    contentDescription: String,
    modifier: Modifier = Modifier,
    size: Dp = AgrosoftDimens.PhotoThumb,
    load: () -> ByteArray?,
) {
    val bitmap: ImageBitmap? by produceState<ImageBitmap?>(initialValue = null, key) {
        value = withContext(Dispatchers.IO) { load()?.let(::decodeSampled) }
    }
    val shape = RoundedCornerShape(AgrosoftDimens.RadiusControl)
    Box(modifier = modifier.size(size).clip(shape).background(Slate200, shape)) {
        bitmap?.let {
            Image(
                bitmap = it,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(size),
            )
        }
    }
}

private const val THUMB_SIDE = 320

private fun decodeSampled(bytes: ByteArray): ImageBitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
    var sample = 1
    while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= THUMB_SIDE) sample *= 2
    val options = BitmapFactory.Options().apply { inSampleSize = sample }
    return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)?.asImageBitmap()
}
