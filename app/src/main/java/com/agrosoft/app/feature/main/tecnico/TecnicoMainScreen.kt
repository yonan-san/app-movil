package com.agrosoft.app.feature.main.tecnico

import androidx.compose.runtime.Composable
import com.agrosoft.app.R
import com.agrosoft.app.feature.home.tecnico.TecnicoHomeScreen
import com.agrosoft.app.feature.main.MainScaffold

/** Estructura del Encargado técnico: la compartida con su inicio y su rol. */
@Composable
fun TecnicoMainScreen() {
    MainScaffold(roleLabel = R.string.home_role_tecnico) { TecnicoHomeScreen() }
}
