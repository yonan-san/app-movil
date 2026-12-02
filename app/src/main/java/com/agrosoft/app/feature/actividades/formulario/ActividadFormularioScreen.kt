package com.agrosoft.app.feature.actividades.formulario

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agrosoft.app.R
import com.agrosoft.app.core.di.LocalAppContainer
import com.agrosoft.app.core.ui.asString
import com.agrosoft.app.core.ui.components.AgrosoftBackButton
import com.agrosoft.app.core.ui.components.AgrosoftButton
import com.agrosoft.app.core.ui.components.AgrosoftDateField
import com.agrosoft.app.core.ui.components.AgrosoftDropdownField
import com.agrosoft.app.core.ui.components.AgrosoftScreenHeader
import com.agrosoft.app.core.ui.components.AgrosoftTextField
import com.agrosoft.app.core.ui.components.ErrorMessage
import com.agrosoft.app.core.ui.components.LoadingIndicator
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.AgrosoftTheme
import com.agrosoft.app.core.ui.theme.Green700
import com.agrosoft.app.data.actividades.ActividadEstado
import com.agrosoft.app.data.actividades.TIPOS_ACTIVIDAD
import com.agrosoft.app.feature.actividades.estadoLabel
import com.agrosoft.app.feature.territorio.formatDate

/** Formulario para registrar o editar una actividad del cultivo [cultivoId]. */
@Composable
fun ActividadFormularioScreen(
    cultivoId: Long,
    activityId: Long,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: ActividadFormularioViewModel = viewModel(
        key = "actividad-form-$cultivoId-$activityId",
        factory = ActividadFormularioViewModel.factory(LocalAppContainer.current, cultivoId, activityId),
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(uiState.saved) { if (uiState.saved) onSaved() }

    ActividadFormularioContent(
        uiState = uiState,
        onBack = onBack,
        onNombre = viewModel::onNombreChange,
        onTipo = viewModel::onTipoChange,
        onSubtipo = viewModel::onSubtipoChange,
        onEstado = viewModel::onEstadoChange,
        onFecha = viewModel::onFechaChange,
        onPlantas = viewModel::onPlantasChange,
        onDescripcion = viewModel::onDescripcionChange,
        onResponsable = viewModel::onResponsableChange,
        onSave = viewModel::save,
    )
}

@Composable
private fun ActividadFormularioContent(
    uiState: ActividadFormularioUiState,
    onBack: () -> Unit,
    onNombre: (String) -> Unit,
    onTipo: (String) -> Unit,
    onSubtipo: (String) -> Unit,
    onEstado: (String) -> Unit,
    onFecha: (java.time.LocalDate) -> Unit,
    onPlantas: (String) -> Unit,
    onDescripcion: (String) -> Unit,
    onResponsable: (ResponsableOption) -> Unit,
    onSave: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(AgrosoftDimens.SpaceScreen),
        verticalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceField),
    ) {
        item { AgrosoftBackButton(text = stringResource(R.string.action_cancel), onClick = onBack) }
        item {
            AgrosoftScreenHeader(
                title = stringResource(if (uiState.isEditing) R.string.activity_form_title_edit else R.string.activity_form_title_new),
                subtitle = stringResource(R.string.activity_form_subtitle),
            )
        }
        if (uiState.isLoading) {
            item { Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { LoadingIndicator(color = Green700) } }
            return@LazyColumn
        }
        item {
            AgrosoftTextField(
                value = uiState.nombre,
                onValueChange = onNombre,
                label = stringResource(R.string.activity_form_name),
                placeholder = stringResource(R.string.activity_form_name_placeholder),
                leadingIcon = R.drawable.ic_clipboard_list,
            )
        }
        item {
            AgrosoftDropdownField(
                label = stringResource(R.string.activity_form_type),
                leadingIcon = R.drawable.ic_hash,
                options = TIPOS_ACTIVIDAD,
                selectedOption = uiState.tipo,
                optionLabel = { it },
                onOptionSelected = onTipo,
            )
        }
        item {
            AgrosoftTextField(
                value = uiState.subtipo,
                onValueChange = onSubtipo,
                label = stringResource(R.string.activity_form_subtype),
                placeholder = stringResource(R.string.activity_form_subtype_placeholder),
                leadingIcon = R.drawable.ic_hash,
            )
        }
        item {
            AgrosoftDropdownField(
                label = stringResource(R.string.activity_form_status),
                leadingIcon = R.drawable.ic_circle_check,
                options = ActividadEstado.editables,
                selectedOption = uiState.estado,
                optionLabel = ::estadoLabel,
                onOptionSelected = onEstado,
                supportingText = stringResource(R.string.activity_form_status_hint),
            )
        }
        item {
            AgrosoftDateField(
                label = stringResource(R.string.activity_form_date),
                date = uiState.fecha,
                displayText = formatDate(uiState.fecha?.toString()).orEmpty(),
                placeholder = stringResource(R.string.activity_form_date_placeholder),
                leadingIcon = R.drawable.ic_calendar,
                onDateSelected = onFecha,
            )
        }
        item {
            AgrosoftTextField(
                value = uiState.plantas,
                onValueChange = onPlantas,
                label = stringResource(R.string.activity_form_plants),
                placeholder = stringResource(R.string.activity_form_plants_placeholder),
                leadingIcon = R.drawable.ic_hash,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
        }
        item {
            AgrosoftTextField(
                value = uiState.descripcion,
                onValueChange = onDescripcion,
                label = stringResource(R.string.activity_form_description),
                placeholder = stringResource(R.string.activity_form_description_placeholder),
                leadingIcon = R.drawable.ic_pencil,
                singleLine = false,
                minLines = 3,
            )
        }
        if (!uiState.isEditing) {
            item {
                AgrosoftDropdownField(
                    label = stringResource(R.string.activity_form_responsible),
                    leadingIcon = R.drawable.ic_user,
                    options = uiState.responsableOptions,
                    selectedOption = uiState.responsable,
                    optionLabel = { it.nombre },
                    onOptionSelected = onResponsable,
                    placeholder = stringResource(R.string.activity_form_responsible_placeholder),
                    supportingText = stringResource(R.string.activity_form_responsible_hint),
                )
            }
        }
        uiState.error?.let { error -> item { ErrorMessage(error.asString()) } }
        item {
            AgrosoftButton(
                text = stringResource(R.string.activity_form_save),
                onClick = onSave,
                isLoading = uiState.isSaving,
                enabled = !uiState.isSaving,
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 900)
@Composable
private fun ActividadFormularioContentPreview() {
    AgrosoftTheme {
        ActividadFormularioContent(
            uiState = ActividadFormularioUiState(nombre = "Poda de formación", responsable = ResponsableOption(1, "Carlos Prueba")),
            onBack = {}, onNombre = {}, onTipo = {}, onSubtipo = {}, onEstado = {}, onFecha = {},
            onPlantas = {}, onDescripcion = {}, onResponsable = {}, onSave = {},
        )
    }
}
