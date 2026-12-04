package com.agrosoft.app.feature.main.aprendiz

import androidx.compose.runtime.Composable
import com.agrosoft.app.R
import com.agrosoft.app.feature.home.aprendiz.AprendizHomeScreen
import com.agrosoft.app.feature.main.MainScaffold
import com.agrosoft.app.feature.main.MainTab

/**
 * Estructura del Aprendiz: la misma del técnico (el diseño trae las tres mismas pestañas), pero con sus permisos
 * en modo de solo lectura, así que ninguna pantalla recibe acciones de crear, editar ni eliminar.
 */
@Composable
fun AprendizMainScreen() {
    MainScaffold(roleLabel = R.string.home_role_aprendiz) { openTab -> AprendizHomeScreen(onOpenTerritory = { openTab(MainTab.TERRITORY.route) }) }
}
