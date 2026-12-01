package com.agrosoft.app.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import com.agrosoft.app.core.ui.theme.AgrosoftAlpha
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.Slate800
import com.agrosoft.app.core.ui.theme.Transparent

/** Cantidad de caracteres del código de verificación. */
const val CODE_INPUT_LENGTH = 6

/**
 * Código de verificación de [length] caracteres, dibujado como casillas sueltas pero
 * escrito en un único campo, para que el pegado y el autocompletado funcionen.
 */
@Composable
fun AgrosoftCodeInput(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    length: Int = CODE_INPUT_LENGTH,
) {
    val shape = RoundedCornerShape(AgrosoftDimens.RadiusCodeBox)
    var isFocused by remember { mutableStateOf(false) }

    BasicTextField(
        value = value,
        onValueChange = { typed ->
            onValueChange(typed.filter { it.isLetterOrDigit() }.uppercase().take(length))
        },
        modifier = modifier
            .fillMaxWidth()
            .onFocusChanged { isFocused = it.isFocused },
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Characters,
            autoCorrectEnabled = false,
            keyboardType = KeyboardType.Ascii,
        ),
        cursorBrush = SolidColor(Transparent),
        decorationBox = { innerTextField ->
            Box {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.CodeBoxSpacing),
                ) {
                    repeat(length) { index ->
                        val character = value.getOrNull(index)
                        val borderColor = when {
                            character != null -> MaterialTheme.colorScheme.primary
                            isFocused && index == value.length -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.outlineVariant
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(AgrosoftDimens.CodeBoxHeight)
                                .background(MaterialTheme.colorScheme.surface, shape)
                                .border(AgrosoftDimens.BorderField, borderColor, shape),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (character != null) {
                                Text(
                                    text = character.toString(),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Slate800,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }
                // El campo real queda invisible encima de las casillas para recibir el toque y el texto.
                Box(modifier = Modifier.matchParentSize().alpha(AgrosoftAlpha.Invisible)) {
                    Box(modifier = Modifier.fillMaxSize()) { innerTextField() }
                }
            }
        },
    )
}
