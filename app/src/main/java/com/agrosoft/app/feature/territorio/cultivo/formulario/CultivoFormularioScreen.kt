package com.agrosoft.app.feature.territorio.cultivo.formulario

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agrosoft.app.R
import com.agrosoft.app.core.di.LocalAppContainer
import com.agrosoft.app.core.ui.asString
import com.agrosoft.app.core.ui.components.AgrosoftButton
import com.agrosoft.app.core.ui.components.AgrosoftCard
import com.agrosoft.app.core.ui.components.AgrosoftDateField
import com.agrosoft.app.core.ui.components.AgrosoftDropdownField
import com.agrosoft.app.core.ui.components.AgrosoftOutlinedButton
import com.agrosoft.app.core.ui.components.AgrosoftScreenHeader
import com.agrosoft.app.core.ui.components.AgrosoftTextField
import com.agrosoft.app.core.ui.components.ErrorMessage
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.AgrosoftTheme
import com.agrosoft.app.core.ui.theme.Slate200
import com.agrosoft.app.core.ui.theme.Slate600
import com.agrosoft.app.data.territorio.UbicacionOpcion
import com.agrosoft.app.feature.territorio.formatDate
import java.time.LocalDate

/** Contenido de la ventana "Agregar cultivo" de la unidad [unitId]; la ruta de navegación es un diálogo, como en el diseño. */
@Composable
fun CultivoFormularioScreen(
    unitId: Long,
    onCancel: () -> Unit,
    onSaved: () -> Unit,
    viewModel: CultivoFormularioViewModel = viewModel(
        key = "cultivo-form-$unitId",
        factory = CultivoFormularioViewModel.factory(LocalAppContainer.current, unitId),
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(uiState.saved) { if (uiState.saved) onSaved() }

    CultivoFormularioContent(
        uiState = uiState,
        onCancel = onCancel,
        onNombre = viewModel::onNombreChange,
        onCategoria = viewModel::onCategoriaChange,
        onUbicacion = viewModel::onUbicacionChange,
        onFecha = viewModel::onFechaChange,
        onEncargado = viewModel::onEncargadoChange,
        onCosto = viewModel::onCostoChange,
        onSave = viewModel::save,
    )
}

@Composable
private fun CultivoFormularioContent(
    uiState: CultivoFormularioUiState,
    onCancel: () -> Unit,
    onNombre: (String) -> Unit,
    onCategoria: (String) -> Unit,
    onUbicacion: (UbicacionOpcion) -> Unit,
    onFecha: (LocalDate) -> Unit,
    onEncargado: (EncargadoOpcion) -> Unit,
    onCosto: (String) -> Unit,
    onSave: () -> Unit,
) {
    Box(modifier = Modifier.fillMaxWidth().padding(AgrosoftDimens.SpaceScreen), contentAlignment = Alignment.Center) {
        AgrosoftCard(
            modifier = Modifier
                .widthIn(max = FORM_MAX_WIDTH)
                .heightIn(max = FORM_MAX_HEIGHT)
                .verticalScroll(rememberScrollState()),
        ) {
            AgrosoftScreenHeader(
                compact = true,
                title = stringResource(R.string.crop_form_title),
                subtitle = stringResource(R.string.crop_form_subtitle, uiState.unidad),
            )
            AgrosoftTextField(
                value = uiState.nombre,
                onValueChange = onNombre,
                label = stringResource(R.string.crop_form_name),
                leadingIcon = R.drawable.ic_sprout,
            )
            AgrosoftTextField(
                value = uiState.categoria,
                onValueChange = onCategoria,
                label = stringResource(R.string.crop_form_category),
                leadingIcon = R.drawable.ic_clipboard_list,
            )
            AgrosoftDropdownField(
                label = stringResource(R.string.crop_form_location),
                leadingIcon = R.drawable.ic_map_pinned,
                options = uiState.ubicaciones,
                selectedOption = uiState.ubicacion,
                optionLabel = { it.etiqueta },
                onOptionSelected = onUbicacion,
                placeholder = stringResource(R.string.crop_form_location_placeholder),
            )
            AgrosoftDateField(
                label = stringResource(R.string.crop_form_planting),
                date = uiState.fechaSiembra,
                displayText = formatDate(uiState.fechaSiembra.toString()).orEmpty(),
                placeholder = "",
                leadingIcon = R.drawable.ic_calendar,
                onDateSelected = onFecha,
            )
            AgrosoftDropdownField(
                label = stringResource(R.string.crop_form_manager),
                leadingIcon = R.drawable.ic_user,
                options = uiState.encargados,
                selectedOption = uiState.encargado,
                optionLabel = { it.nombre },
                onOptionSelected = onEncargado,
            )
            AgrosoftTextField(
                value = uiState.costoTotal,
                onValueChange = onCosto,
                label = stringResource(R.string.crop_form_cost),
                placeholder = stringResource(R.string.crop_form_cost_placeholder),
                leadingIcon = R.drawable.ic_hash,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
            uiState.error?.let { ErrorMessage(it.asString()) }
            // "Cancelar" y "Guardar cultivo" en una fila, con la proporción del diseño (1 a 1,25).
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceSm)) {
                AgrosoftOutlinedButton(
                    text = stringResource(R.string.action_cancel),
                    onClick = onCancel,
                    contentColor = Slate600,
                    borderColor = Slate200,
                    modifier = Modifier.weight(1f),
                )
                AgrosoftButton(
                    text = stringResource(R.string.crop_form_save),
                    onClick = onSave,
                    isLoading = uiState.isSaving,
                    enabled = !uiState.isSaving,
                    modifier = Modifier.weight(1.25f),
                )
            }
        }
    }
}

private val FORM_MAX_WIDTH = 430.dp
private val FORM_MAX_HEIGHT = 640.dp

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun CultivoFormularioContentPreview() {
    AgrosoftTheme {
        CultivoFormularioContent(
            uiState = CultivoFormularioUiState(unidad = "Pancoger", nombre = "Fríjol"),
            onCancel = {}, onNombre = {}, onCategoria = {}, onUbicacion = {}, onFecha = {},
            onEncargado = {}, onCosto = {}, onSave = {},
        )
    }
}
