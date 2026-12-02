package com.agrosoft.app.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.Green800
import com.agrosoft.app.core.ui.theme.Slate200

/** Tarjeta de un formulario con su título verde subrayado ("Datos generales") y los campos debajo. */
@Composable
fun AgrosoftFormSection(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    AgrosoftCard(modifier = modifier) {
        Text(text = title, style = MaterialTheme.typography.titleSmall, color = Green800)
        HorizontalDivider(thickness = AgrosoftDimens.BorderThin, color = Slate200)
        content()
    }
}
