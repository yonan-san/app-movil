package com.agrosoft.app.feature.fitosanitario.formulario

import com.agrosoft.app.core.ui.UiText
import com.agrosoft.app.data.fitosanitario.MAX_FOTOS_CONTINGENCIA

data class ContingenciaFormularioUiState(
    // Contexto del cultivo (solo lectura), como en el diseño.
    val unidad: String = "",
    val cultivo: String = "",
    val lote: String = "",
    val sublote: String = "",
    val epa: String = "",
    /** Valor del backend (`alta`, `media`, `baja`); nulo hasta que el técnico lo elige. */
    val gravedad: String? = null,
    /** Valor del backend (`activa`, `resuelta`); nulo hasta que el técnico lo elige. */
    val estado: String? = null,
    val descripcion: String = "",
    /** Fotos ya comprimidas, listas para guardarse. */
    val photos: List<ByteArray> = emptyList(),
    /** Se está comprimiendo una foto recién tomada. */
    val isProcessing: Boolean = false,
    val error: UiText? = null,
    val isSaving: Boolean = false,
    val saved: Boolean = false,
) {
    val canAddMore: Boolean get() = photos.size < MAX_FOTOS_CONTINGENCIA
}
