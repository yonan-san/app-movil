package com.agrosoft.app.core.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.agrosoft.app.R
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.Slate400
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/**
 * Campo que muestra una fecha y abre un calendario al tocarlo. La fecha va como [LocalDate]
 * y el texto visible ([displayText]) lo da quien lo usa.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgrosoftDateField(
    label: String,
    date: LocalDate?,
    displayText: String,
    placeholder: String,
    @DrawableRes leadingIcon: Int?,
    onDateSelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showPicker by remember { mutableStateOf(false) }

    AgrosoftFieldContainer(label = label, modifier = modifier, onClick = { showPicker = true }) {
        if (leadingIcon != null) {
            Icon(
                painter = painterResource(leadingIcon),
                contentDescription = null,
                tint = Slate400,
                modifier = Modifier.size(AgrosoftDimens.IconField),
            )
            Spacer(Modifier.width(AgrosoftDimens.SpaceSm))
        }
        Text(
            text = if (date != null) displayText else placeholder,
            style = MaterialTheme.typography.bodyLarge,
            color = if (date != null) MaterialTheme.colorScheme.onSurface else Slate400,
        )
    }

    if (showPicker) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = (date ?: LocalDate.now()).atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli(),
        )
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        state.selectedDateMillis?.let {
                            onDateSelected(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate())
                        }
                        showPicker = false
                    },
                ) { Text(stringResource(R.string.action_accept)) }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) { Text(stringResource(R.string.action_cancel)) }
            },
        ) {
            DatePicker(state = state)
        }
    }
}
