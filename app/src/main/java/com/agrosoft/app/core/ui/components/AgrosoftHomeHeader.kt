package com.agrosoft.app.core.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.GreenDark
import com.agrosoft.app.core.ui.theme.HomeDateTextStyle
import com.agrosoft.app.core.ui.theme.HomeGreetingTextStyle
import com.agrosoft.app.core.ui.theme.Slate500

/** Encabezado de Inicio: la fecha en gris y debajo el saludo "Hola, nombre". */
@Composable
fun AgrosoftHomeHeader(date: String, greeting: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(text = date, style = HomeDateTextStyle, color = Slate500)
        Text(
            text = greeting,
            style = HomeGreetingTextStyle,
            color = GreenDark,
            modifier = Modifier
                .padding(top = AgrosoftDimens.HomeTitleTop, bottom = AgrosoftDimens.HomeHeaderBottom)
                .semantics { heading() },
        )
    }
}
