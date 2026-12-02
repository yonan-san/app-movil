package com.agrosoft.app.core.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.ByteArrayOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Reduce una foto para que quepa en el límite del backend (600.000 caracteres en base64 por imagen). */
interface PhotoCompressor {
    /** Devuelve la foto como JPEG de a lo sumo [MAX_BYTES], o nulo si no se pudo leer. */
    suspend fun compress(uri: Uri): ByteArray?

    companion object {
        /** 420 KB son ~560.000 caracteres en base64: dentro del límite de 600.000 con su encabezado. */
        const val MAX_BYTES = 420_000
    }
}

/**
 * Prueba calidades de la más alta a la más baja y devuelve la primera que cabe en [maxBytes];
 * nulo si ninguna cabe (entonces hay que reducir también las dimensiones).
 */
fun firstThatFits(maxBytes: Int, qualities: List<Int>, encode: (quality: Int) -> ByteArray): ByteArray? {
    for (quality in qualities) {
        val bytes = encode(quality)
        if (bytes.size <= maxBytes) return bytes
    }
    return null
}

class AndroidPhotoCompressor(context: Context) : PhotoCompressor {

    private val resolver = context.applicationContext.contentResolver

    override suspend fun compress(uri: Uri): ByteArray? = withContext(Dispatchers.IO) {
        runCatching {
            var bitmap = decode(uri) ?: return@runCatching null
            var result: ByteArray? = null
            // Si no cabe ni con la calidad más baja, se reduce el tamaño de la imagen y se vuelve a intentar.
            repeat(MAX_SHRINKS) {
                result = result ?: firstThatFits(PhotoCompressor.MAX_BYTES, QUALITIES) { quality ->
                    ByteArrayOutputStream().also { bitmap.compress(Bitmap.CompressFormat.JPEG, quality, it) }.toByteArray()
                }
                if (result == null) {
                    bitmap = Bitmap.createScaledBitmap(bitmap, (bitmap.width * SHRINK).toInt(), (bitmap.height * SHRINK).toInt(), true)
                }
            }
            result
        }.getOrNull()
    }

    /** Lee la imagen ya reducida a un lado máximo de [MAX_SIDE] píxeles, sin cargar la foto completa. */
    private fun decode(uri: Uri): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= MAX_SIDE) sample *= 2
        val options = BitmapFactory.Options().apply { inSampleSize = sample }
        return resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
    }

    private companion object {
        const val MAX_SIDE = 1280
        const val MAX_SHRINKS = 4
        const val SHRINK = 0.75f
        val QUALITIES = listOf(85, 75, 65, 55, 45, 35)
    }
}
