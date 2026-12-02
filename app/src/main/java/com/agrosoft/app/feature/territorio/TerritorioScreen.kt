package com.agrosoft.app.feature.territorio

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

/** Territorio: provisional hasta construir el módulo (unidades, lotes, sublotes y cultivos). */
@Composable
fun TerritorioScreen() {
    Column(
        modifier = Modifier.fillMaxSize().padding(AgrosoftDimens.SpaceScreen),
        verticalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceLg),
    ) {
        AgrosoftScreenHeader(
            title = stringResource(R.string.territory_title),
            subtitle = stringResource(R.string.territory_subtitle),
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
private fun TerritorioScreenPreview() {
    AgrosoftTheme { TerritorioScreen() }
}
