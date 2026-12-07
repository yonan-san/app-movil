package com.agrosoft.app.core.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.White

/** Hoja inferior que explica para qué se pide un acceso, antes de pedirlo. Cerrarla equivale a rechazar. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgrosoftPermissionSheet(
    @DrawableRes icon: Int,
    title: String,
    message: String,
    allowText: String,
    dismissText: String,
    onAllow: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = AgrosoftDimens.RadiusSheet, topEnd = AgrosoftDimens.RadiusSheet),
        containerColor = White,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AgrosoftDimens.SpaceVertical)
                .padding(bottom = AgrosoftDimens.SpaceVertical),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceMd),
        ) {
            AgrosoftIconBadge(icon)
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            AgrosoftButton(text = allowText, onClick = onAllow, large = true)
            AgrosoftOutlinedButton(text = dismissText, onClick = onDismiss, large = true, modifier = Modifier.fillMaxWidth())
        }
    }
}
