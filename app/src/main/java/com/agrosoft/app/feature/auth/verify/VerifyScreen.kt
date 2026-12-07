package com.agrosoft.app.feature.auth.verify

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agrosoft.app.R
import com.agrosoft.app.core.di.LocalAppContainer
import com.agrosoft.app.core.ui.asString
import com.agrosoft.app.core.ui.components.AgrosoftInfoMessage
import com.agrosoft.app.core.ui.components.ErrorMessage
import com.agrosoft.app.core.ui.components.AgrosoftAuthLayout
import com.agrosoft.app.core.ui.components.AgrosoftBackButton
import com.agrosoft.app.core.ui.components.AgrosoftButton
import com.agrosoft.app.core.ui.components.AgrosoftCodeInput
import com.agrosoft.app.core.ui.components.AgrosoftFooter
import com.agrosoft.app.core.ui.components.AgrosoftIconBadge
import com.agrosoft.app.core.ui.components.AgrosoftScreenHeader
import com.agrosoft.app.core.ui.components.AgrosoftTextLink
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.AgrosoftTheme
import com.agrosoft.app.core.ui.theme.Slate500
import com.agrosoft.app.core.ui.theme.emphasizedText

@Composable
fun VerifyScreen(
    onNavigateBack: () -> Unit,
    onVerified: () -> Unit,
    viewModel: VerifyViewModel = viewModel(factory = VerifyViewModel.factory(LocalAppContainer.current)),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.verified) {
        if (uiState.verified) {
            viewModel.onVerifiedHandled()
            onVerified()
        }
    }

    VerifyContent(
        uiState = uiState,
        onBackClick = onNavigateBack,
        onCodeChange = viewModel::onCodeChange,
        onSubmit = viewModel::onSubmit,
        onResend = viewModel::onResend,
    )
}

@Composable
private fun VerifyContent(
    uiState: VerifyUiState,
    onBackClick: () -> Unit,
    onCodeChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onResend: () -> Unit,
) {
    val subtitle = emphasizedText(
        prefix = stringResource(R.string.verify_subtitle_prefix),
        emphasis = uiState.maskedEmail,
        suffix = stringResource(R.string.verify_subtitle_suffix),
    )

    AgrosoftAuthLayout {
        AgrosoftBackButton(
            text = stringResource(R.string.verify_back),
            onClick = onBackClick,
            modifier = Modifier.align(Alignment.Start),
        )
        AgrosoftIconBadge(icon = R.drawable.ic_mail)
        Spacer(Modifier.height(AgrosoftDimens.SpaceLg))

        AgrosoftScreenHeader(
            title = stringResource(R.string.verify_title),
            subtitle = subtitle,
            centered = true,
        )
        Spacer(Modifier.height(AgrosoftDimens.SpaceVertical))

        AgrosoftCodeInput(
            value = uiState.code,
            onValueChange = onCodeChange,
        )
        Spacer(Modifier.height(AgrosoftDimens.SpaceScreen))

        Text(
            text = if (uiState.isExpired) {
                stringResource(R.string.verify_expired)
            } else {
                stringResource(R.string.verify_expires, formatCountdown(uiState.secondsLeft))
            },
            style = MaterialTheme.typography.labelSmall,
            color = if (uiState.isExpired) MaterialTheme.colorScheme.error else Slate500,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(AgrosoftDimens.SpaceLg))

        if (uiState.photoNotSaved) {
            ErrorMessage(message = stringResource(R.string.verify_photo_not_saved))
            Spacer(Modifier.height(AgrosoftDimens.SpaceMd))
        }
        uiState.notice?.let {
            AgrosoftInfoMessage(text = it.asString())
            Spacer(Modifier.height(AgrosoftDimens.SpaceMd))
        }
        uiState.error?.let {
            ErrorMessage(message = it.asString())
            Spacer(Modifier.height(AgrosoftDimens.SpaceMd))
        }
        AgrosoftButton(
            text = stringResource(R.string.verify_button),
            onClick = onSubmit,
            enabled = uiState.canSubmit,
            isLoading = uiState.isLoading,
        )

        AgrosoftTextLink(
            leadingText = stringResource(R.string.verify_no_code),
            text = stringResource(R.string.verify_resend),
            style = MaterialTheme.typography.labelSmall,
            onClick = onResend,
        )
        Spacer(Modifier.height(AgrosoftDimens.SpaceField))

        AgrosoftFooter()
    }
}

/** "10" al inicio y "m:ss" después, como en la web. */
private fun formatCountdown(seconds: Int): String =
    if (seconds >= CODE_LIFETIME_SECONDS) {
        "${CODE_LIFETIME_SECONDS / SECONDS_PER_MINUTE}"
    } else {
        "${seconds / SECONDS_PER_MINUTE}:${(seconds % SECONDS_PER_MINUTE).toString().padStart(2, '0')}"
    }

private const val SECONDS_PER_MINUTE = 60

@Preview(showBackground = true, widthDp = 360, heightDp = 760)
@Composable
private fun VerifyContentPreview() {
    AgrosoftTheme {
        VerifyContent(
            uiState = VerifyUiState(maskedEmail = "•••••••@correo.com", code = "A7K"),
            onBackClick = {},
            onCodeChange = {},
            onSubmit = {},
            onResend = {},
        )
    }
}
