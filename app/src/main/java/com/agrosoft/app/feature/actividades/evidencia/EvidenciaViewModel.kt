package com.agrosoft.app.feature.actividades.evidencia

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.agrosoft.app.R
import com.agrosoft.app.core.di.AppContainer
import com.agrosoft.app.core.media.PhotoCompressor
import com.agrosoft.app.core.ui.UiText
import com.agrosoft.app.data.actividades.ActividadesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Agregar una evidencia (descripción y hasta 4 fotos) a una actividad. Las fotos se comprimen al
 * momento y se guardan en el teléfono; el envío queda en la cola, con o sin internet.
 */
class EvidenciaViewModel(
    private val repository: ActividadesRepository,
    private val compressor: PhotoCompressor,
    private val activityId: Long,
) : ViewModel() {

    private val _uiState = MutableStateFlow(EvidenciaUiState())
    val uiState: StateFlow<EvidenciaUiState> = _uiState.asStateFlow()

    fun onDescripcionChange(value: String) = _uiState.update { it.copy(descripcion = value, error = null) }

    /** Comprime las fotos elegidas o tomadas; las que no caben (máximo 4) o no se pueden leer se omiten. */
    fun addPhotos(uris: List<Uri>) {
        val room = EvidenciaUiState.MAX_PHOTOS - _uiState.value.photos.size
        if (room <= 0 || uris.isEmpty()) return
        _uiState.update { it.copy(isProcessing = true, error = null) }
        viewModelScope.launch {
            val compressed = uris.take(room).mapNotNull { compressor.compress(it) }
            _uiState.update {
                it.copy(
                    isProcessing = false,
                    photos = (it.photos + compressed).take(EvidenciaUiState.MAX_PHOTOS),
                    error = if (compressed.size < uris.take(room).size) UiText.Resource(R.string.evidence_photo_failed) else null,
                )
            }
        }
    }

    fun removePhoto(index: Int) = _uiState.update { it.copy(photos = it.photos.filterIndexed { i, _ -> i != index }) }

    fun save() {
        val state = _uiState.value
        if (state.isSaving || state.isProcessing) return
        if (state.descripcion.isBlank()) {
            _uiState.update { it.copy(error = UiText.Resource(R.string.evidence_error_description)) }
            return
        }
        _uiState.update { it.copy(isSaving = true, error = null) }
        viewModelScope.launch {
            val ok = repository.addEvidence(activityId, state.descripcion, state.photos)
            _uiState.update {
                if (ok) it.copy(isSaving = false, saved = true)
                else it.copy(isSaving = false, error = UiText.Resource(R.string.activity_form_save_failed))
            }
        }
    }

    companion object {
        fun factory(container: AppContainer, activityId: Long) = viewModelFactory {
            initializer { EvidenciaViewModel(container.actividadesRepository, container.photoCompressor, activityId) }
        }
    }
}
