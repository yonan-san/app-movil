package com.agrosoft.app.feature.actividades.formulario

import com.agrosoft.app.core.ui.UiText
import com.agrosoft.app.data.actividades.ActividadEstado
import com.agrosoft.app.data.actividades.TIPOS_ACTIVIDAD
import java.time.LocalDate

data class ResponsableOption(val id: Long, val nombre: String)

data class ActividadFormularioUiState(
    val isEditing: Boolean = false,
    /** Al editar, mientras se lee la actividad guardada. */
    val isLoading: Boolean = false,
    val nombre: String = "",
    val tipo: String = TIPOS_ACTIVIDAD.first(),
    val subtipo: String = "",
    val estado: String = ActividadEstado.PENDIENTE,
    val fecha: LocalDate? = LocalDate.now(),
    val plantas: String = "",
    val descripcion: String = "",
    /** Solo al crear: como en la web, queda asignado un responsable (con 0 horas y 0 de precio). */
    val responsable: ResponsableOption? = null,
    val responsableOptions: List<ResponsableOption> = emptyList(),
    val error: UiText? = null,
    val isSaving: Boolean = false,
    val saved: Boolean = false,
)
