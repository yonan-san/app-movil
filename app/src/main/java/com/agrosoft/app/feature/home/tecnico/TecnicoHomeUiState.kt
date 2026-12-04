package com.agrosoft.app.feature.home.tecnico

import com.agrosoft.app.data.inicio.ResumenInicio

data class TecnicoHomeUiState(
    /** Solo el nombre de pila, como "Hola, {user.nombre}" en el diseño. */
    val name: String = "",
    val date: String = "",
    val summary: ResumenInicio = ResumenInicio(),
)
