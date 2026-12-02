package com.agrosoft.app.feature.actividades.evidencia

import com.agrosoft.app.core.ui.UiText

data class EvidenciaUiState(
    val descripcion: String = "",
    /** Fotos ya comprimidas, listas para guardarse (hasta [MAX_PHOTOS]). */
    val photos: List<ByteArray> = emptyList(),
    /** Se está comprimiendo una foto recién tomada. */
    val isProcessing: Boolean = false,
    val isSaving: Boolean = false,
    val error: UiText? = null,
    val saved: Boolean = false,
) {
    val canAddMore: Boolean get() = photos.size < MAX_PHOTOS

    companion object {
        /** El backend admite hasta 4 imágenes por evidencia. */
        const val MAX_PHOTOS = 4
    }
}
