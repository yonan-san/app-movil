package com.agrosoft.app.feature.notificaciones

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.agrosoft.app.R
import com.agrosoft.app.core.ui.components.AgrosoftScreenHeader
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.AgrosoftTheme

/** Notificaciones: provisional hasta construir el módulo. */
@Composable
fun NotificacionesScreen() {
    Column(
        modifier = Modifier.fillMaxSize().padding(AgrosoftDimens.SpaceScreen),
        verticalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceLg),
    ) {
        AgrosoftScreenHeader(
                compact = true,
            title = stringResource(R.string.notifications_title),
            subtitle = stringResource(R.string.notifications_subtitle),
        )
        Text(
            text = stringResource(R.string.module_coming_soon),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun NotificacionesScreenPreview() {
    AgrosoftTheme { NotificacionesScreen() }
}
