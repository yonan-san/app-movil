package com.agrosoft.app.core.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.HomeSectionTextStyle
import com.agrosoft.app.core.ui.theme.Slate800

/** Título de una sección de Inicio ("Resumen del día", "Accesos rápidos"). */
@Composable
fun AgrosoftHomeSectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = HomeSectionTextStyle,
        color = Slate800,
        modifier = modifier.padding(bottom = AgrosoftDimens.HomeSectionBottom),
    )
}
