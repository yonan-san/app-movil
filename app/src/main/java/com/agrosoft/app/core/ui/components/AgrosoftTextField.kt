package com.agrosoft.app.core.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.Slate400

/** Campo de una línea con etiqueta arriba e icono a la izquierda. */
@Composable
fun AgrosoftTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String = "",
    /** Sin ícono, el texto empieza en el borde del campo (por ejemplo, en el formulario de ventas). */
    @DrawableRes leadingIcon: Int?,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingContent: (@Composable () -> Unit)? = null,
    /** Con `false` el campo admite varias líneas (por ejemplo, una descripción). */
    singleLine: Boolean = true,
    minLines: Int = 1,
) {
    val textStyle = MaterialTheme.typography.bodyLarge

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        singleLine = singleLine,
        minLines = minLines,
        textStyle = textStyle.copy(color = MaterialTheme.colorScheme.onSurface),
        keyboardOptions = keyboardOptions,
        visualTransformation = visualTransformation,
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        decorationBox = { innerTextField ->
            // La etiqueta va dentro para que el lector de pantalla la lea con el campo.
            AgrosoftFieldContainer(label = label, supportingText = supportingText) {
                if (leadingIcon != null) {
                    Icon(
                        painter = painterResource(leadingIcon),
                        contentDescription = null,
                        tint = Slate400,
                        modifier = Modifier.size(AgrosoftDimens.IconField),
                    )
                    Spacer(Modifier.width(AgrosoftDimens.SpaceSm))
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = AgrosoftDimens.SpaceMd),
                ) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = textStyle,
                            color = Slate400,
                            maxLines = AgrosoftDimens.PlaceholderMaxLines,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    innerTextField()
                }
                trailingContent?.invoke()
            }
        },
    )
}
