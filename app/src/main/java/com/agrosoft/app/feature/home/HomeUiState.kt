package com.agrosoft.app.feature.home

import com.agrosoft.app.data.inicio.ResumenInicio

data class HomeUiState(
    /** Solo el nombre de pila, como "Hola, {user.nombre}" en el diseño. */
    val name: String = "",
    val date: String = "",
    val summary: ResumenInicio = ResumenInicio(),
)
