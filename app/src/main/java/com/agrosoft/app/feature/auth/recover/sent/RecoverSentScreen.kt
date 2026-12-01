package com.agrosoft.app.feature.auth.recover.sent

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agrosoft.app.R
import com.agrosoft.app.core.ui.components.AgrosoftAuthLayout
import com.agrosoft.app.core.ui.components.AgrosoftButton
import com.agrosoft.app.core.ui.components.AgrosoftFooter
import com.agrosoft.app.core.ui.components.AgrosoftIconBadge
import com.agrosoft.app.core.ui.components.AgrosoftScreenHeader
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.AgrosoftTheme
import com.agrosoft.app.core.ui.theme.emphasizedText

@Composable
fun RecoverSentScreen(
    onBackToLogin: () -> Unit,
    viewModel: RecoverSentViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    RecoverSentContent(uiState = uiState, onBackToLoginClick = onBackToLogin)
}

@Composable
private fun RecoverSentContent(
    uiState: RecoverSentUiState,
    onBackToLoginClick: () -> Unit,
) {
    val subtitle = emphasizedText(
        prefix = stringResource(R.string.recover_sent_subtitle_prefix),
        emphasis = uiState.email,
        suffix = stringResource(R.string.recover_sent_subtitle_suffix),
    )

    AgrosoftAuthLayout {
        AgrosoftIconBadge(icon = R.drawable.ic_circle_check)
        Spacer(Modifier.height(AgrosoftDimens.SpaceLg))

        AgrosoftScreenHeader(
            title = stringResource(R.string.recover_sent_title),
            subtitle = subtitle,
            centered = true,
        )
        Spacer(Modifier.height(AgrosoftDimens.SpaceXl))

        AgrosoftButton(
            text = stringResource(R.string.recover_sent_button),
            onClick = onBackToLoginClick,
        )
        Spacer(Modifier.height(AgrosoftDimens.SpaceXl))

        AgrosoftFooter()
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 760)
@Composable
private fun RecoverSentContentPreview() {
    AgrosoftTheme {
        RecoverSentContent(
            uiState = RecoverSentUiState(email = "ana@correo.com"),
            onBackToLoginClick = {},
        )
    }
}
