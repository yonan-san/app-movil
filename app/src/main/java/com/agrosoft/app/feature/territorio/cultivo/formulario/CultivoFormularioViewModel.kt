package com.agrosoft.app.feature.territorio.cultivo.formulario

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.agrosoft.app.R
import com.agrosoft.app.core.di.AppContainer
import com.agrosoft.app.core.ui.UiText
import com.agrosoft.app.data.territorio.CultivoInput
import com.agrosoft.app.data.territorio.TerritorioRepository
import com.agrosoft.app.data.territorio.ubicaciones
import com.agrosoft.app.feature.territorio.parseCostoTotal
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Registrar un cultivo en la unidad [unitId]. Guarda siempre en el teléfono y deja el envío en la cola:
 * funciona igual con y sin internet, y el cultivo aparece de inmediato en la lista de la unidad.
 */
class CultivoFormularioViewModel(
    private val repository: TerritorioRepository,
    private val unitId: Long,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CultivoFormularioUiState())
    val uiState: StateFlow<CultivoFormularioUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch { loadOptions() }
    }

    private suspend fun loadOptions() {
        val snapshot = repository.snapshot.first()
        val unidad = snapshot.unidades.firstOrNull { it.id == unitId }
        val encargados = snapshot.responsables.map { EncargadoOpcion(it.key, it.value) }.sortedBy { it.nombre }
        _uiState.update {
            it.copy(
                unidad = unidad?.nombre.orEmpty(),
                ubicaciones = snapshot.ubicaciones(unitId),
                encargados = encargados,
                // Como en el diseño, el encargado empieza siendo el responsable de la unidad.
                encargado = encargados.firstOrNull { e -> e.id == unidad?.responsableId },
            )
        }
    }

    fun onNombreChange(value: String) = change { copy(nombre = value) }
    fun onCategoriaChange(value: String) = change { copy(categoria = value) }
    fun onUbicacionChange(value: com.agrosoft.app.data.territorio.UbicacionOpcion) = change { copy(ubicacion = value) }
    fun onFechaChange(value: LocalDate) = change { copy(fechaSiembra = value) }
    fun onEncargadoChange(value: EncargadoOpcion) = change { copy(encargado = value) }
    fun onCostoChange(value: String) = change { copy(costoTotal = value) }

    private fun change(block: CultivoFormularioUiState.() -> CultivoFormularioUiState) {
        _uiState.update { it.block().copy(error = null) }
    }

    fun save() {
        val state = _uiState.value
        if (state.isSaving) return
        val error = validate(state)
        if (error != null) {
            _uiState.update { it.copy(error = UiText.Resource(error)) }
            return
        }
        _uiState.update { it.copy(isSaving = true, error = null) }
        viewModelScope.launch {
            val ubicacion = requireNotNull(state.ubicacion)
            val id = repository.createCultivo(
                CultivoInput(
                    nombre = state.nombre,
                    categoria = state.categoria,
                    loteId = ubicacion.loteId,
                    subloteId = ubicacion.subloteId,
                    encargadoId = requireNotNull(state.encargado).id,
                    fechaSiembra = state.fechaSiembra.toString(),
                    costoTotal = parseCostoTotal(state.costoTotal),
                ),
            )
            _uiState.update {
                if (id != null) it.copy(isSaving = false, saved = true)
                else it.copy(isSaving = false, error = UiText.Resource(R.string.crop_form_save_failed))
            }
        }
    }

    private fun validate(state: CultivoFormularioUiState): Int? = when {
        state.nombre.isBlank() -> R.string.crop_form_error_name
        state.categoria.isBlank() -> R.string.crop_form_error_category
        state.ubicacion == null -> R.string.crop_form_error_location
        state.encargado == null -> R.string.crop_form_error_manager
        parseCostoTotal(state.costoTotal) == null -> R.string.crop_form_error_cost
        else -> null
    }

    companion object {
        fun factory(container: AppContainer, unitId: Long) = viewModelFactory {
            initializer { CultivoFormularioViewModel(container.territorioRepository, unitId) }
        }
    }
}
