package com.agrosoft.app.feature.territorio.cultivo.formulario

import com.agrosoft.app.core.ui.UiText
import com.agrosoft.app.data.territorio.UbicacionOpcion
import java.time.LocalDate

/** Una persona elegible como encargado del cultivo. */
data class EncargadoOpcion(val id: Long, val nombre: String)

data class CultivoFormularioUiState(
    /** Nombre de la unidad, para el subtítulo "Registra un cultivo nuevo en ...". */
    val unidad: String = "",
    val nombre: String = "",
    val categoria: String = "",
    val ubicaciones: List<UbicacionOpcion> = emptyList(),
    val ubicacion: UbicacionOpcion? = null,
    val fechaSiembra: LocalDate = LocalDate.now(),
    val encargados: List<EncargadoOpcion> = emptyList(),
    val encargado: EncargadoOpcion? = null,
    val costoTotal: String = "",
    val error: UiText? = null,
    val isSaving: Boolean = false,
    val saved: Boolean = false,
)
