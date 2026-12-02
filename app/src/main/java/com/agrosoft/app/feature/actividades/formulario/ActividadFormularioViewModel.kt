package com.agrosoft.app.feature.actividades.formulario

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.agrosoft.app.R
import com.agrosoft.app.core.di.AppContainer
import com.agrosoft.app.core.session.SessionState
import com.agrosoft.app.core.ui.UiText
import com.agrosoft.app.data.actividades.ActividadEstado
import com.agrosoft.app.data.actividades.ActividadInput
import com.agrosoft.app.data.actividades.ActividadesRepository
import com.agrosoft.app.data.actividades.ResponsableActividad
import com.agrosoft.app.data.territorio.TerritorioRepository
import com.agrosoft.app.feature.actividades.parseApiDate
import com.agrosoft.app.feature.actividades.toApiDate
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Crear (o editar, si [activityId] no es 0) una actividad. Guarda siempre en el teléfono y deja el
 * envío en la cola: funciona igual con y sin internet.
 */
class ActividadFormularioViewModel(
    private val repository: ActividadesRepository,
    private val territorio: TerritorioRepository,
    private val currentUserId: () -> Int?,
    private val cultivoId: Long,
    private val activityId: Long,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ActividadFormularioUiState(isEditing = activityId != NEW, isLoading = activityId != NEW))
    val uiState: StateFlow<ActividadFormularioUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            if (activityId == NEW) loadResponsibles() else loadActivity()
        }
    }

    private suspend fun loadResponsibles() {
        val names = territorio.snapshot.first().responsables
        val options = names.map { (id, name) -> ResponsableOption(id, name) }.sortedBy { it.nombre }
        val me = currentUserId()?.toLong()
        _uiState.update { it.copy(responsableOptions = options, responsable = options.firstOrNull { o -> o.id == me }) }
    }

    private suspend fun loadActivity() {
        val activity = repository.observe(activityId).first()
        if (activity == null || activity.isCompleted) {
            _uiState.update { it.copy(isLoading = false, error = UiText.Resource(R.string.activity_form_not_editable)) }
            return
        }
        _uiState.update {
            it.copy(
                isLoading = false,
                nombre = activity.nombre,
                tipo = activity.tipo.ifBlank { it.tipo },
                subtipo = activity.subtipo,
                estado = activity.estado,
                fecha = parseApiDate(activity.fecha),
                plantas = activity.plantas?.toString().orEmpty(),
                descripcion = activity.descripcion,
            )
        }
    }

    fun onNombreChange(value: String) = change { copy(nombre = value) }
    fun onTipoChange(value: String) = change { copy(tipo = value) }
    fun onSubtipoChange(value: String) = change { copy(subtipo = value) }
    fun onEstadoChange(value: String) = change { copy(estado = value) }
    fun onFechaChange(value: LocalDate) = change { copy(fecha = value) }
    fun onPlantasChange(value: String) = change { copy(plantas = value.filter(Char::isDigit)) }
    fun onDescripcionChange(value: String) = change { copy(descripcion = value) }
    fun onResponsableChange(value: ResponsableOption) = change { copy(responsable = value) }

    private fun change(block: ActividadFormularioUiState.() -> ActividadFormularioUiState) {
        _uiState.update { it.block().copy(error = null) }
    }

    fun save() {
        val state = _uiState.value
        if (state.isSaving || state.isLoading) return
        val error = validate(state)
        if (error != null) {
            _uiState.update { it.copy(error = UiText.Resource(error)) }
            return
        }
        _uiState.update { it.copy(isSaving = true, error = null) }
        viewModelScope.launch {
            val input = ActividadInput(
                nombre = state.nombre,
                tipo = state.tipo,
                subtipo = state.subtipo,
                estado = state.estado,
                fecha = toApiDate(requireNotNull(state.fecha)),
                plantas = state.plantas.toIntOrNull(),
                descripcion = state.descripcion,
                responsable = state.responsable?.let { ResponsableActividad(usuarioId = it.id, nombre = it.nombre) },
            )
            val ok = if (activityId == NEW) repository.create(cultivoId, input) != null else repository.update(activityId, input)
            _uiState.update {
                if (ok) it.copy(isSaving = false, saved = true)
                else it.copy(isSaving = false, error = UiText.Resource(R.string.activity_form_save_failed))
            }
        }
    }

    private fun validate(state: ActividadFormularioUiState): Int? = when {
        state.nombre.isBlank() -> R.string.activity_form_error_name
        state.tipo.isBlank() -> R.string.activity_form_error_type
        state.estado.isBlank() -> R.string.activity_form_error_status
        state.fecha == null -> R.string.activity_form_error_date
        state.estado == ActividadEstado.COMPLETADA -> R.string.activity_form_not_editable
        else -> null
    }

    companion object {
        /** Valor de `activityId` cuando se está creando una actividad nueva. */
        const val NEW = 0L

        fun factory(container: AppContainer, cultivoId: Long, activityId: Long) = viewModelFactory {
            initializer {
                ActividadFormularioViewModel(
                    repository = container.actividadesRepository,
                    territorio = container.territorioRepository,
                    currentUserId = { (container.sessionManager.state.value as? SessionState.LoggedIn)?.user?.id },
                    cultivoId = cultivoId,
                    activityId = activityId,
                )
            }
        }
    }
}
