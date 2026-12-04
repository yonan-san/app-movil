package com.agrosoft.app.feature.auth.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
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
import com.agrosoft.app.core.ui.components.AgrosoftGlassAuthLayout
import com.agrosoft.app.core.ui.components.AgrosoftInfoMessage
import com.agrosoft.app.core.ui.components.ErrorMessage
import com.agrosoft.app.core.ui.components.AgrosoftButton
import com.agrosoft.app.core.ui.components.AgrosoftCheckbox
import com.agrosoft.app.core.ui.components.AgrosoftFooter
import com.agrosoft.app.core.ui.components.AgrosoftPasswordField
import com.agrosoft.app.core.ui.components.AgrosoftScreenHeader
import com.agrosoft.app.core.ui.components.AgrosoftTextDivider
import com.agrosoft.app.core.ui.components.AgrosoftTextField
import com.agrosoft.app.core.ui.components.AgrosoftTextLink
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.AgrosoftTheme

@Composable
fun LoginScreen(
    onNavigateToRegister: () -> Unit,
    onNavigateToRecover: () -> Unit,
    onNeedsVerification: (email: String) -> Unit,
    viewModel: LoginViewModel = viewModel(factory = LoginViewModel.factory(LocalAppContainer.current)),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.emailToVerify) {
        uiState.emailToVerify?.let {
            viewModel.onVerificationNavigationHandled()
            onNeedsVerification(it)
        }
    }

    LoginContent(
        uiState = uiState,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onTogglePasswordVisibility = viewModel::onTogglePasswordVisibility,
        onRememberMeChange = viewModel::onRememberMeChange,
        onForgotPasswordClick = onNavigateToRecover,
        onRegisterClick = onNavigateToRegister,
        onSubmit = viewModel::onSubmit,
    )
}

@Composable
private fun LoginContent(
    uiState: LoginUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onRememberMeChange: (Boolean) -> Unit,
    onForgotPasswordClick: () -> Unit,
    onRegisterClick: () -> Unit,
    onSubmit: () -> Unit,
) {
    AgrosoftGlassAuthLayout(background = R.drawable.fondo_login) {
        AgrosoftScreenHeader(
            title = stringResource(R.string.login_title),
            subtitle = stringResource(R.string.login_subtitle),
        )
        Spacer(Modifier.height(AgrosoftDimens.SpaceXxl))

        AgrosoftTextField(
            value = uiState.email,
            onValueChange = onEmailChange,
            label = stringResource(R.string.email_label),
            placeholder = stringResource(R.string.email_placeholder),
            leadingIcon = R.drawable.ic_mail,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.None,
                autoCorrectEnabled = false,
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next,
            ),
        )
        Spacer(Modifier.height(AgrosoftDimens.SpaceField))

        AgrosoftPasswordField(
            value = uiState.password,
            onValueChange = onPasswordChange,
            label = stringResource(R.string.password_label),
            placeholder = stringResource(R.string.password_placeholder),
            isPasswordVisible = uiState.isPasswordVisible,
            onToggleVisibility = onTogglePasswordVisibility,
        )

        // Esta fila y los enlaces miden 48 dp, así que ya aportan separación.
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceSm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AgrosoftCheckbox(
                checked = uiState.rememberMe,
                onCheckedChange = onRememberMeChange,
                label = stringResource(R.string.login_remember_me),
            )
            Spacer(Modifier.weight(1f))
            AgrosoftTextLink(
                text = stringResource(R.string.login_forgot_password),
                onClick = onForgotPasswordClick,
            )
        }
        Spacer(Modifier.height(AgrosoftDimens.SpaceXs))

        uiState.notice?.let {
            AgrosoftInfoMessage(text = it.asString())
            Spacer(Modifier.height(AgrosoftDimens.SpaceMd))
        }
        uiState.error?.let {
            ErrorMessage(message = it.asString())
            Spacer(Modifier.height(AgrosoftDimens.SpaceMd))
        }
        AgrosoftButton(
            text = stringResource(R.string.login_button),
            onClick = onSubmit,
            trailingIcon = R.drawable.ic_chevron_right,
            isLoading = uiState.isLoading,
        )
        Spacer(Modifier.height(AgrosoftDimens.SpaceLg))

        AgrosoftTextDivider(text = stringResource(R.string.login_divider))
        Spacer(Modifier.height(AgrosoftDimens.SpaceXs))

        AgrosoftTextLink(
            leadingText = stringResource(R.string.login_no_account),
            text = stringResource(R.string.login_register),
            style = MaterialTheme.typography.labelLarge,
            onClick = onRegisterClick,
        )
        Spacer(Modifier.height(AgrosoftDimens.SpaceField))

        AgrosoftFooter()
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 760)
@Composable
private fun LoginContentPreview() {
    AgrosoftTheme {
        LoginContent(
            uiState = LoginUiState(),
            onEmailChange = {},
            onPasswordChange = {},
            onTogglePasswordVisibility = {},
            onRememberMeChange = {},
            onForgotPasswordClick = {},
            onRegisterClick = {},
            onSubmit = {},
        )
    }
}
