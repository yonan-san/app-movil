package com.agrosoft.app.core.media

import android.content.Context

/**
 * Recuerda que el usuario ya aceptó la hoja informativa de la galería, para no repetirla. El selector de fotos
 * de Android no pide permiso; la cámara sí, y su estado lo guarda el sistema.
 */
interface GalleryConsentStore {
    var accepted: Boolean
}

class PreferencesGalleryConsentStore(context: Context) : GalleryConsentStore {
    private val preferences = context.applicationContext.getSharedPreferences("media_consent", Context.MODE_PRIVATE)

    override var accepted: Boolean
        get() = preferences.getBoolean(KEY, false)
        set(value) = preferences.edit().putBoolean(KEY, value).apply()

    private companion object {
        const val KEY = "gallery_accepted"
    }
}
