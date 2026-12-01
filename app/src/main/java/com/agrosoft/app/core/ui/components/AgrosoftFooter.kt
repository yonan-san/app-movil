package com.agrosoft.app.core.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.agrosoft.app.R
import com.agrosoft.app.core.ui.theme.FooterTextStyle
import com.agrosoft.app.core.ui.theme.Slate500

@Composable
fun AgrosoftFooter(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(R.string.footer_copyright),
        style = FooterTextStyle,
        color = Slate500,
        textAlign = TextAlign.Center,
        modifier = modifier.fillMaxWidth(),
    )
}
