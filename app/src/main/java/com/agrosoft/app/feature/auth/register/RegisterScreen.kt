package com.agrosoft.app.feature.auth.register

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agrosoft.app.R
import com.agrosoft.app.core.ui.components.AgrosoftAuthLayout
import com.agrosoft.app.core.ui.components.AgrosoftAvatarPicker
import com.agrosoft.app.core.ui.components.AgrosoftBackButton
import com.agrosoft.app.core.ui.components.AgrosoftButton
import com.agrosoft.app.core.ui.components.AgrosoftDropdownField
import com.agrosoft.app.core.ui.components.AgrosoftInfoMessage
import com.agrosoft.app.core.ui.components.AgrosoftPasswordField
import com.agrosoft.app.core.ui.components.AgrosoftScreenHeader
import com.agrosoft.app.core.ui.components.AgrosoftTextField
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.AgrosoftTheme
import com.agrosoft.app.core.ui.theme.Emerald50
import com.agrosoft.app.core.ui.theme.Green800

@Composable
fun RegisterScreen(
    onNavigateBack: () -> Unit,
    onNavigateToVerify: (email: String) -> Unit,
    viewModel: RegisterViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    RegisterContent(
        uiState = uiState,
        onBackClick = onNavigateBack,
        onFirstNameChange = viewModel::onFirstNameChange,
        onLastNameChange = viewModel::onLastNameChange,
        onIdentificationChange = viewModel::onIdentificationChange,
        onPhoneChange = viewModel::onPhoneChange,
        onEmailChange = viewModel::onEmailChange,
        onRoleChange = viewModel::onRoleChange,
        onProgramChange = viewModel::onProgramChange,
        onFichaChange = viewModel::onFichaChange,
        onPasswordChange = viewModel::onPasswordChange,
        onConfirmPasswordChange = viewModel::onConfirmPasswordChange,
        onTogglePasswordVisibility = viewModel::onTogglePasswordVisibility,
        onSubmit = { onNavigateToVerify(uiState.email) },
    )
}

@Composable
private fun RegisterContent(
    uiState: RegisterUiState,
    onBackClick: () -> Unit,
    onFirstNameChange: (String) -> Unit,
    onLastNameChange: (String) -> Unit,
    onIdentificationChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onRoleChange: (RegisterRole) -> Unit,
    onProgramChange: (RegisterProgram) -> Unit,
    onFichaChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onSubmit: () -> Unit,
) {
    val roleNames = mapOf(
        RegisterRole.APPRENTICE to stringResource(R.string.register_role_apprentice),
        RegisterRole.TECHNICIAN to stringResource(R.string.register_role_technician),
    )
    val programNames = mapOf(
        RegisterProgram.ADSO to stringResource(R.string.register_program_adso),
        RegisterProgram.FARMERS to stringResource(R.string.register_program_farmers),
    )
    val fieldGap = AgrosoftDimens.SpaceField

    fun textOptions(
        keyboardType: KeyboardType = KeyboardType.Text,
        capitalization: KeyboardCapitalization = KeyboardCapitalization.None,
    ) = KeyboardOptions(
        capitalization = capitalization,
        autoCorrectEnabled = false,
        keyboardType = keyboardType,
        imeAction = ImeAction.Next,
    )

    AgrosoftAuthLayout(backgroundColor = Emerald50, asCard = true) {
        AgrosoftBackButton(
            text = stringResource(R.string.register_back),
            onClick = onBackClick,
            modifier = Modifier.align(Alignment.Start),
        )
        AgrosoftScreenHeader(
            title = stringResource(R.string.register_title),
            subtitle = stringResource(R.string.register_subtitle),
        )
        Spacer(Modifier.height(AgrosoftDimens.SpaceXl))

        AgrosoftAvatarPicker(
            label = stringResource(R.string.register_avatar_label),
            hint = stringResource(R.string.register_avatar_hint),
            onClick = {}, // Sin acción por ahora.
            modifier = Modifier.align(Alignment.Start),
        )
        Spacer(Modifier.height(AgrosoftDimens.SpaceLg))

        AgrosoftTextField(
            value = uiState.firstName,
            onValueChange = onFirstNameChange,
            label = stringResource(R.string.register_first_name_label),
            placeholder = stringResource(R.string.register_first_name_placeholder),
            leadingIcon = R.drawable.ic_user,
            keyboardOptions = textOptions(capitalization = KeyboardCapitalization.Words),
        )
        Spacer(Modifier.height(fieldGap))

        AgrosoftTextField(
            value = uiState.lastName,
            onValueChange = onLastNameChange,
            label = stringResource(R.string.register_last_name_label),
            placeholder = stringResource(R.string.register_last_name_placeholder),
            leadingIcon = R.drawable.ic_user,
            keyboardOptions = textOptions(capitalization = KeyboardCapitalization.Words),
        )
        Spacer(Modifier.height(fieldGap))

        AgrosoftTextField(
            value = uiState.identification,
            onValueChange = onIdentificationChange,
            label = stringResource(R.string.register_id_label),
            placeholder = stringResource(R.string.register_id_placeholder),
            leadingIcon = R.drawable.ic_shield,
            keyboardOptions = textOptions(KeyboardType.Number),
        )
        Spacer(Modifier.height(fieldGap))

        AgrosoftTextField(
            value = uiState.phone,
            onValueChange = onPhoneChange,
            label = stringResource(R.string.register_phone_label),
            placeholder = stringResource(R.string.register_phone_placeholder),
            leadingIcon = R.drawable.ic_phone,
            keyboardOptions = textOptions(KeyboardType.Phone),
        )
        Spacer(Modifier.height(fieldGap))

        AgrosoftTextField(
            value = uiState.email,
            onValueChange = onEmailChange,
            label = stringResource(R.string.email_label),
            placeholder = stringResource(R.string.register_email_placeholder),
            leadingIcon = R.drawable.ic_mail,
            keyboardOptions = textOptions(KeyboardType.Email),
        )
        Spacer(Modifier.height(fieldGap))

        AgrosoftDropdownField(
            label = stringResource(R.string.register_role_label),
            leadingIcon = R.drawable.ic_shield,
            options = roleNames.keys.toList(),
            selectedOption = uiState.role,
            optionLabel = { roleNames.getValue(it) },
            onOptionSelected = onRoleChange,
        )
        Spacer(Modifier.height(fieldGap))

        AgrosoftDropdownField(
            label = stringResource(R.string.register_program_label),
            placeholder = stringResource(R.string.register_program_placeholder),
            leadingIcon = R.drawable.ic_book_open,
            options = programNames.keys.toList(),
            selectedOption = uiState.program,
            optionLabel = { programNames.getValue(it) },
            onOptionSelected = onProgramChange,
        )
        Spacer(Modifier.height(fieldGap))

        AgrosoftTextField(
            value = uiState.ficha,
            onValueChange = onFichaChange,
            label = stringResource(R.string.register_ficha_label),
            placeholder = stringResource(R.string.register_ficha_placeholder),
            leadingIcon = R.drawable.ic_hash,
            keyboardOptions = textOptions(KeyboardType.Number),
        )
        Spacer(Modifier.height(fieldGap))

        AgrosoftPasswordField(
            value = uiState.password,
            onValueChange = onPasswordChange,
            label = stringResource(R.string.password_label),
            placeholder = stringResource(R.string.register_password_placeholder),
            isPasswordVisible = uiState.isPasswordVisible,
            onToggleVisibility = onTogglePasswordVisibility,
            imeAction = ImeAction.Next,
        )
        Spacer(Modifier.height(fieldGap))

        AgrosoftPasswordField(
            value = uiState.confirmPassword,
            onValueChange = onConfirmPasswordChange,
            label = stringResource(R.string.register_confirm_password_label),
            placeholder = stringResource(R.string.register_confirm_password_placeholder),
        )
        Spacer(Modifier.height(fieldGap))

        AgrosoftInfoMessage(text = stringResource(R.string.register_review_notice))
        Spacer(Modifier.height(AgrosoftDimens.SpaceScreen))

        AgrosoftButton(
            text = stringResource(R.string.register_button),
            onClick = onSubmit,
            containerColor = Green800,
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 1400)
@Composable
private fun RegisterContentPreview() {
    AgrosoftTheme {
        RegisterContent(
            uiState = RegisterUiState(),
            onBackClick = {},
            onFirstNameChange = {},
            onLastNameChange = {},
            onIdentificationChange = {},
            onPhoneChange = {},
            onEmailChange = {},
            onRoleChange = {},
            onProgramChange = {},
            onFichaChange = {},
            onPasswordChange = {},
            onConfirmPasswordChange = {},
            onTogglePasswordVisibility = {},
            onSubmit = {},
        )
    }
}
