package com.agrosoft.app.feature.auth.recover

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
import com.agrosoft.app.core.ui.components.AgrosoftBackButton
import com.agrosoft.app.core.ui.components.AgrosoftButton
import com.agrosoft.app.core.ui.components.AgrosoftFooter
import com.agrosoft.app.core.ui.components.AgrosoftScreenHeader
import com.agrosoft.app.core.ui.components.AgrosoftTextField
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.AgrosoftTheme

@Composable
fun RecoverScreen(
    onNavigateBack: () -> Unit,
    onEmailSent: (email: String) -> Unit,
    viewModel: RecoverViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    RecoverContent(
        uiState = uiState,
        onBackClick = onNavigateBack,
        onEmailChange = viewModel::onEmailChange,
        onSubmit = { onEmailSent(uiState.email) },
    )
}

@Composable
private fun RecoverContent(
    uiState: RecoverUiState,
    onBackClick: () -> Unit,
    onEmailChange: (String) -> Unit,
    onSubmit: () -> Unit,
) {
    AgrosoftAuthLayout {
        AgrosoftBackButton(
            text = stringResource(R.string.recover_back),
            onClick = onBackClick,
            modifier = Modifier.align(Alignment.Start),
        )
        AgrosoftScreenHeader(
            title = stringResource(R.string.recover_title),
            subtitle = stringResource(R.string.recover_subtitle),
        )
        Spacer(Modifier.height(AgrosoftDimens.SpaceXl))

        AgrosoftTextField(
            value = uiState.email,
            onValueChange = onEmailChange,
            label = stringResource(R.string.email_label),
            placeholder = stringResource(R.string.email_placeholder),
            leadingIcon = R.drawable.ic_mail,
            supportingText = stringResource(R.string.recover_spam_hint),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.None,
                autoCorrectEnabled = false,
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Done,
            ),
        )
        Spacer(Modifier.height(AgrosoftDimens.SpaceLg))

        AgrosoftButton(
            text = stringResource(R.string.recover_button),
            onClick = onSubmit,
        )
        Spacer(Modifier.height(AgrosoftDimens.SpaceXl))

        AgrosoftFooter()
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 760)
@Composable
private fun RecoverContentPreview() {
    AgrosoftTheme {
        RecoverContent(
            uiState = RecoverUiState(),
            onBackClick = {},
            onEmailChange = {},
            onSubmit = {},
        )
    }
}
