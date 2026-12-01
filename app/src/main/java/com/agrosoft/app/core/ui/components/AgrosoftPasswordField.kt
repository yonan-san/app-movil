package com.agrosoft.app.core.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.agrosoft.app.R
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.Slate400

/** [AgrosoftTextField] para contraseñas, con botón para mostrarlas u ocultarlas. */
@Composable
fun AgrosoftPasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    isPasswordVisible: Boolean,
    onToggleVisibility: () -> Unit,
    modifier: Modifier = Modifier,
    imeAction: ImeAction = ImeAction.Done,
) {
    AgrosoftTextField(
        value = value,
        onValueChange = onValueChange,
        label = label,
        placeholder = placeholder,
        leadingIcon = R.drawable.ic_lock,
        modifier = modifier,
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.None,
            autoCorrectEnabled = false,
            keyboardType = KeyboardType.Password,
            imeAction = imeAction,
        ),
        visualTransformation = if (isPasswordVisible) {
            VisualTransformation.None
        } else {
            PasswordVisualTransformation()
        },
        trailingContent = {
            Box(
                modifier = Modifier
                    .size(AgrosoftDimens.TouchTarget)
                    .clickable(role = Role.Button, onClick = onToggleVisibility)
                    .padding(end = AgrosoftDimens.SpaceMd),
                contentAlignment = Alignment.CenterEnd,
            ) {
                Icon(
                    painter = painterResource(
                        if (isPasswordVisible) R.drawable.ic_eye_off else R.drawable.ic_eye
                    ),
                    contentDescription = stringResource(
                        if (isPasswordVisible) R.string.password_hide else R.string.password_show
                    ),
                    tint = Slate400,
                    modifier = Modifier.size(AgrosoftDimens.IconAction),
                )
            }
        },
    )
}
