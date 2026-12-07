package com.agrosoft.app.core.media

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

/**
 * Archivo temporal donde la cámara deja la foto. Se comparte con la cámara mediante un FileProvider;
 * la foto se comprime y el temporal se borra. El manifest declara el permiso de cámara, así que hay que
 * tenerlo concedido antes de abrirla.
 */
object CameraCapture {
    private const val DIRECTORY = "captures"

    fun newUri(context: Context): Uri {
        val dir = File(context.cacheDir, DIRECTORY).apply { mkdirs() }
        val file = File.createTempFile("foto_", ".jpg", dir)
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    fun clear(context: Context) {
        File(context.cacheDir, DIRECTORY).listFiles()?.forEach { it.delete() }
    }
}
