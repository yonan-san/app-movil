package com.agrosoft.app.feature.actividades.formulario

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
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
import com.agrosoft.app.core.ui.components.AgrosoftFormHeading
import com.agrosoft.app.core.ui.components.AgrosoftFormSection
import com.agrosoft.app.core.ui.components.AgrosoftOutlinedButton
import com.agrosoft.app.core.ui.components.AgrosoftButton
import com.agrosoft.app.core.ui.components.AgrosoftDateField
import com.agrosoft.app.core.ui.components.AgrosoftDropdownField
import com.agrosoft.app.core.ui.components.AgrosoftTextField
import com.agrosoft.app.core.ui.components.ErrorMessage
import com.agrosoft.app.core.ui.components.LoadingIndicator
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.AgrosoftTheme
import com.agrosoft.app.core.ui.theme.Green700
import com.agrosoft.app.core.ui.theme.Slate200
import com.agrosoft.app.core.ui.theme.Slate600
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
        item {
            AgrosoftFormHeading(
                title = stringResource(if (uiState.isEditing) R.string.activity_form_title_edit else R.string.activity_form_title_new),
            )
        }
        if (uiState.isLoading) {
            item { Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { LoadingIndicator(color = Green700) } }
            return@LazyColumn
        }
        item {
            AgrosoftFormSection(title = stringResource(R.string.activity_form_general_data)) {
                AgrosoftTextField(
                    value = uiState.nombre,
                    onValueChange = onNombre,
                    label = stringResource(R.string.activity_form_name),
                    leadingIcon = R.drawable.ic_clipboard_list,
                )
                AgrosoftDropdownField(
                    label = stringResource(R.string.activity_form_type),
                    leadingIcon = R.drawable.ic_hash,
                    options = TIPOS_ACTIVIDAD,
                    selectedOption = uiState.tipo.takeIf { it.isNotBlank() },
                    optionLabel = { it },
                    onOptionSelected = onTipo,
                    placeholder = stringResource(R.string.activity_form_type_placeholder),
                )
                AgrosoftTextField(
                    value = uiState.subtipo,
                    onValueChange = onSubtipo,
                    label = stringResource(R.string.activity_form_subtype),
                    leadingIcon = R.drawable.ic_hash,
                )
                AgrosoftDropdownField(
                    label = stringResource(R.string.activity_form_status),
                    leadingIcon = R.drawable.ic_circle_check,
                    options = ActividadEstado.editables,
                    selectedOption = uiState.estado.takeIf { it.isNotBlank() },
                    optionLabel = ::estadoLabel,
                    onOptionSelected = onEstado,
                    placeholder = stringResource(R.string.activity_form_status_placeholder),
                )
                AgrosoftDateField(
                    label = stringResource(R.string.activity_form_date),
                    date = uiState.fecha,
                    displayText = formatDate(uiState.fecha?.toString()).orEmpty(),
                    placeholder = "",
                    leadingIcon = R.drawable.ic_calendar,
                    onDateSelected = onFecha,
                )
                AgrosoftTextField(
                    value = uiState.plantas,
                    onValueChange = onPlantas,
                    label = stringResource(R.string.activity_form_plants),
                    leadingIcon = R.drawable.ic_hash,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
                AgrosoftTextField(
                    value = uiState.descripcion,
                    onValueChange = onDescripcion,
                    label = stringResource(R.string.activity_form_description),
                    leadingIcon = R.drawable.ic_pencil,
                    singleLine = false,
                    minLines = 4,
                )
            }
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
                )
            }
        }
        uiState.error?.let { error -> item { ErrorMessage(error.asString()) } }
        item {
            // "Cancelar" y el botón principal en una fila, con la proporción del diseño (0,8 a 1,2).
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceSm)) {
                AgrosoftOutlinedButton(
                    text = stringResource(R.string.action_cancel),
                    onClick = onBack,
                    contentColor = Slate600,
                    borderColor = Slate200,
                    modifier = Modifier.weight(0.8f),
                )
                AgrosoftButton(
                    text = stringResource(R.string.activity_form_save),
                    onClick = onSave,
                    isLoading = uiState.isSaving,
                    enabled = !uiState.isSaving,
                    modifier = Modifier.weight(1.2f),
                )
            }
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
