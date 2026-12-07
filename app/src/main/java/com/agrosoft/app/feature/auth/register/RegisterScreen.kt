package com.agrosoft.app.feature.auth.register

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.agrosoft.app.core.di.LocalAppContainer
import com.agrosoft.app.core.ui.asString
import com.agrosoft.app.core.ui.components.ErrorMessage
import com.agrosoft.app.core.ui.components.AgrosoftAuthLayout
import com.agrosoft.app.core.ui.components.AgrosoftAvatarPicker
import com.agrosoft.app.core.ui.components.AgrosoftBackButton
import com.agrosoft.app.core.ui.components.AgrosoftButton
import com.agrosoft.app.core.ui.components.AgrosoftDropdownField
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
    onRegistered: (email: String, resendCode: Boolean, photoNotSaved: Boolean) -> Unit,
    viewModel: RegisterViewModel = viewModel(factory = RegisterViewModel.factory(LocalAppContainer.current)),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.emailToVerify) {
        uiState.emailToVerify?.let {
            viewModel.onVerificationNavigationHandled()
            onRegistered(it, uiState.resendOnVerify, uiState.photoNotSaved)
        }
    }

    // Selector de fotos del sistema: no pide permiso de galería.
    val pickPhoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { viewModel.onPhotoPicked(it.toString()) }
    }

    RegisterContent(
        uiState = uiState,
        onPickPhoto = { pickPhoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
        onRemovePhoto = viewModel::onRemovePhoto,
        onBackClick = onNavigateBack,
        onFirstNameChange = viewModel::onFirstNameChange,
        onLastNameChange = viewModel::onLastNameChange,
        onIdentificationChange = viewModel::onIdentificationChange,
        onPhoneChange = viewModel::onPhoneChange,
        onEmailChange = viewModel::onEmailChange,
        onProgramChange = viewModel::onProgramChange,
        onFichaChange = viewModel::onFichaChange,
        onPasswordChange = viewModel::onPasswordChange,
        onConfirmPasswordChange = viewModel::onConfirmPasswordChange,
        onTogglePasswordVisibility = viewModel::onTogglePasswordVisibility,
        onSubmit = viewModel::onSubmit,
    )
}

@Composable
private fun RegisterContent(
    uiState: RegisterUiState,
    onPickPhoto: () -> Unit,
    onRemovePhoto: () -> Unit,
    onBackClick: () -> Unit,
    onFirstNameChange: (String) -> Unit,
    onLastNameChange: (String) -> Unit,
    onIdentificationChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onProgramChange: (RegisterProgram) -> Unit,
    onFichaChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onSubmit: () -> Unit,
) {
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
            onClick = onPickPhoto,
            modifier = Modifier.align(Alignment.Start),
            photo = uiState.photo,
            photoDescription = stringResource(R.string.register_avatar_label),
            removeText = stringResource(R.string.register_avatar_change),
            onRemove = onRemovePhoto,
            isLoading = uiState.isProcessingPhoto,
        )
        if (uiState.photoError) {
            Spacer(Modifier.height(AgrosoftDimens.SpaceMd))
            ErrorMessage(message = stringResource(R.string.register_photo_failed))
        }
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
        Spacer(Modifier.height(AgrosoftDimens.SpaceLg))

        uiState.error?.let {
            ErrorMessage(message = it.asString())
            Spacer(Modifier.height(AgrosoftDimens.SpaceMd))
        }
        AgrosoftButton(
            text = stringResource(R.string.register_button),
            onClick = onSubmit,
            containerColor = Green800,
            isLoading = uiState.isLoading,
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 1400)
@Composable
private fun RegisterContentPreview() {
    AgrosoftTheme {
        RegisterContent(
            uiState = RegisterUiState(),
            onPickPhoto = {},
            onRemovePhoto = {},
            onBackClick = {},
            onFirstNameChange = {},
            onLastNameChange = {},
            onIdentificationChange = {},
            onPhoneChange = {},
            onEmailChange = {},
            onProgramChange = {},
            onFichaChange = {},
            onPasswordChange = {},
            onConfirmPasswordChange = {},
            onTogglePasswordVisibility = {},
            onSubmit = {},
        )
    }
}
