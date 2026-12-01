package com.agrosoft.app.feature.auth.verify

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agrosoft.app.R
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
    viewModel: VerifyViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    VerifyContent(
        uiState = uiState,
        onBackClick = onNavigateBack,
        onCodeChange = viewModel::onCodeChange,
    )
}

@Composable
private fun VerifyContent(
    uiState: VerifyUiState,
    onBackClick: () -> Unit,
    onCodeChange: (String) -> Unit,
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
            text = stringResource(R.string.verify_expires),
            style = MaterialTheme.typography.labelSmall,
            color = Slate500,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(AgrosoftDimens.SpaceLg))

        AgrosoftButton(
            text = stringResource(R.string.verify_button),
            onClick = {}, // Sin acción hasta conectar el backend.
            enabled = uiState.isCodeComplete,
        )

        AgrosoftTextLink(
            leadingText = stringResource(R.string.verify_no_code),
            text = stringResource(R.string.verify_resend),
            style = MaterialTheme.typography.labelSmall,
            onClick = {}, // Sin acción hasta conectar el backend.
        )
        Spacer(Modifier.height(AgrosoftDimens.SpaceField))

        AgrosoftFooter()
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 760)
@Composable
private fun VerifyContentPreview() {
    AgrosoftTheme {
        VerifyContent(
            uiState = VerifyUiState(maskedEmail = "•••••••@correo.com", code = "A7K"),
            onBackClick = {},
            onCodeChange = {},
        )
    }
}
