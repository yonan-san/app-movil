package com.agrosoft.app.core.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.agrosoft.app.core.ui.theme.Green800

/** Título de un formulario, en verde y sin subtítulo, como en el diseño ("Registrar actividad"). */
@Composable
fun AgrosoftFormHeading(title: String, modifier: Modifier = Modifier) {
    Text(
        text = title,
        style = MaterialTheme.typography.headlineSmall,
        color = Green800,
        modifier = modifier.fillMaxWidth().semantics { heading() },
    )
}
