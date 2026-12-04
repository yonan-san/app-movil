package com.agrosoft.app.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.agrosoft.app.R
import com.agrosoft.app.core.ui.theme.AgrosoftDimens

/**
 * "Reintentar envío" y "Descartar" de un registro que el servidor rechazó. Solo se debe mostrar con el registro
 * rechazado. Descartar borra lo guardado en el teléfono, así que antes pide confirmación.
 */
@Composable
fun AgrosoftRejectedActions(onRetry: () -> Unit, onDiscard: () -> Unit, modifier: Modifier = Modifier) {
    var confirming by rememberSaveable { mutableStateOf(false) }
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceScreen)) {
        AgrosoftTextLink(text = stringResource(R.string.activity_retry_send), onClick = onRetry)
        AgrosoftTextLink(text = stringResource(R.string.activity_discard), onClick = { confirming = true })
    }
    if (confirming) {
        AlertDialog(
            onDismissRequest = { confirming = false },
            title = { Text(stringResource(R.string.discard_confirm_title)) },
            text = { Text(stringResource(R.string.discard_confirm_message)) },
            confirmButton = {
                TextButton(onClick = { confirming = false; onDiscard() }) { Text(stringResource(R.string.activity_discard)) }
            },
            dismissButton = {
                TextButton(onClick = { confirming = false }) { Text(stringResource(R.string.action_cancel)) }
            },
        )
    }
}
