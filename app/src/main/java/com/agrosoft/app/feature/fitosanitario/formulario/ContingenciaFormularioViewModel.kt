package com.agrosoft.app.feature.fitosanitario.formulario

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.agrosoft.app.R
import com.agrosoft.app.core.di.AppContainer
import com.agrosoft.app.core.media.GalleryConsentStore
import com.agrosoft.app.core.media.PhotoCompressor
import com.agrosoft.app.core.ui.UiText
import com.agrosoft.app.data.fitosanitario.ContingenciaInput
import com.agrosoft.app.data.fitosanitario.FitosanitarioRepository
import com.agrosoft.app.data.fitosanitario.MAX_FOTOS_CONTINGENCIA
import com.agrosoft.app.data.territorio.TerritorioRepository
import com.agrosoft.app.data.territorio.cultivoDetalle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Registrar una contingencia del cultivo [cultivoId]. Guarda siempre en el teléfono y deja el envío en la
 * cola: funciona igual con y sin internet.
 */
class ContingenciaFormularioViewModel(
    private val repository: FitosanitarioRepository,
    private val territorio: TerritorioRepository,
    private val compressor: PhotoCompressor,
    private val galleryConsent: GalleryConsentStore,
    private val cultivoId: Long,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ContingenciaFormularioUiState())
    val uiState: StateFlow<ContingenciaFormularioUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch { loadContext() }
    }

    private suspend fun loadContext() {
        val crop = territorio.snapshot.first().cultivoDetalle(cultivoId) ?: return
        // La ubicación llega como "Lote X · Sublote Y".
        val parts = crop.ubicacion.split(LOCATION_SEPARATOR)
        _uiState.update {
            it.copy(unidad = crop.unidad, cultivo = crop.nombre, lote = parts.firstOrNull().orEmpty(), sublote = parts.getOrNull(1).orEmpty())
        }
    }

    fun onEpaChange(value: String) = change { copy(epa = value) }
    fun onGravedadChange(value: String) = change { copy(gravedad = value) }
    fun onEstadoChange(value: String) = change { copy(estado = value) }
    fun onDescripcionChange(value: String) = change { copy(descripcion = value) }

    private fun change(block: ContingenciaFormularioUiState.() -> ContingenciaFormularioUiState) {
        _uiState.update { it.block().copy(error = null) }
    }

    fun showPermissionSheet(source: PhotoSource) = _uiState.update { it.copy(permissionSheet = source) }

    fun dismissPermissionSheet() = _uiState.update { it.copy(permissionSheet = null) }

    fun onCameraPermission(granted: Boolean) = _uiState.update { it.copy(cameraDenied = !granted) }

    /** `true` si ya se puede abrir la galería; si no, muestra primero la hoja informativa. */
    fun onPickPhotosClick(): Boolean {
        if (galleryConsent.accepted) return true
        showPermissionSheet(PhotoSource.GALLERY)
        return false
    }

    fun acceptGallery() {
        galleryConsent.accepted = true
        dismissPermissionSheet()
    }

    /** Comprime las fotos elegidas o tomadas; las que no caben o no se pueden leer se omiten. */
    fun addPhotos(uris: List<Uri>) {
        val room = MAX_FOTOS_CONTINGENCIA - _uiState.value.photos.size
        if (room <= 0 || uris.isEmpty()) return
        _uiState.update { it.copy(isProcessing = true, error = null) }
        viewModelScope.launch {
            val chosen = uris.take(room)
            val compressed = chosen.mapNotNull { compressor.compress(it) }
            _uiState.update {
                it.copy(
                    isProcessing = false,
                    photos = (it.photos + compressed).take(MAX_FOTOS_CONTINGENCIA),
                    error = if (compressed.size < chosen.size) UiText.Resource(R.string.evidence_photo_failed) else null,
                )
            }
        }
    }

    fun removePhoto(index: Int) = _uiState.update { it.copy(photos = it.photos.filterIndexed { i, _ -> i != index }) }

    fun save() {
        val state = _uiState.value
        if (state.isSaving || state.isProcessing) return
        val error = validate(state)
        if (error != null) {
            _uiState.update { it.copy(error = UiText.Resource(error)) }
            return
        }
        _uiState.update { it.copy(isSaving = true, error = null) }
        viewModelScope.launch {
            val input = ContingenciaInput(
                epa = state.epa,
                gravedad = requireNotNull(state.gravedad),
                estado = requireNotNull(state.estado),
                descripcion = state.descripcion,
                photos = state.photos,
                cultivo = state.cultivo,
                unidad = state.unidad,
                lote = listOf(state.lote, state.sublote).filter { it.isNotBlank() }.joinToString(LOCATION_SEPARATOR),
            )
            val ok = repository.create(cultivoId, input) != null
            _uiState.update {
                if (ok) it.copy(isSaving = false, saved = true)
                else it.copy(isSaving = false, error = UiText.Resource(R.string.contingency_save_failed))
            }
        }
    }

    private fun validate(state: ContingenciaFormularioUiState): Int? = when {
        state.epa.isBlank() -> R.string.contingency_error_epa
        state.gravedad == null -> R.string.contingency_error_severity
        state.estado == null -> R.string.contingency_error_status
        state.descripcion.isBlank() -> R.string.contingency_error_description
        else -> null
    }

    companion object {
        private const val LOCATION_SEPARATOR = " · "

        fun factory(container: AppContainer, cultivoId: Long) = viewModelFactory {
            initializer {
                ContingenciaFormularioViewModel(
                    container.fitosanitarioRepository,
                    container.territorioRepository,
                    container.photoCompressor,
                    container.galleryConsent,
                    cultivoId,
                )
            }
        }
    }
}
