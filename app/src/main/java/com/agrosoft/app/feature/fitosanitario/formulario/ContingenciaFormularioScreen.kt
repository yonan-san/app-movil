package com.agrosoft.app.feature.fitosanitario.formulario

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agrosoft.app.R
import com.agrosoft.app.core.di.LocalAppContainer
import com.agrosoft.app.core.media.CameraCapture
import com.agrosoft.app.core.ui.asString
import com.agrosoft.app.core.ui.components.AgrosoftButton
import com.agrosoft.app.core.ui.components.AgrosoftContextCard
import com.agrosoft.app.core.ui.components.AgrosoftDropdownField
import com.agrosoft.app.core.ui.components.AgrosoftOutlinedButton
import com.agrosoft.app.core.ui.components.AgrosoftPhoto
import com.agrosoft.app.core.ui.components.AgrosoftScreenHeader
import com.agrosoft.app.core.ui.components.AgrosoftTextField
import com.agrosoft.app.core.ui.components.AgrosoftTextLink
import com.agrosoft.app.core.ui.components.ErrorMessage
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.AgrosoftTheme
import com.agrosoft.app.core.ui.theme.Slate200
import com.agrosoft.app.core.ui.theme.Slate500
import com.agrosoft.app.core.ui.theme.Slate600
import com.agrosoft.app.data.fitosanitario.EstadoContingencia
import com.agrosoft.app.data.fitosanitario.Gravedad
import com.agrosoft.app.data.fitosanitario.MAX_FOTOS_CONTINGENCIA
import com.agrosoft.app.feature.fitosanitario.estadoLabel
import com.agrosoft.app.feature.fitosanitario.gravedadLabel

/** Formulario "Registrar contingencia" del cultivo [cultivoId]. */
@Composable
fun ContingenciaFormularioScreen(
    cultivoId: Long,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: ContingenciaFormularioViewModel = viewModel(
        key = "contingencia-form-$cultivoId",
        factory = ContingenciaFormularioViewModel.factory(LocalAppContainer.current, cultivoId),
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var captureUri by remember { mutableStateOf<Uri?>(null) }

    // La cámara escribe en un archivo temporal compartido por FileProvider; no hace falta permiso de cámara.
    val takePicture = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { taken ->
        captureUri?.takeIf { taken }?.let { viewModel.addPhotos(listOf(it)) }
    }
    val pickPhotos = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(MAX_FOTOS_CONTINGENCIA),
    ) { uris -> viewModel.addPhotos(uris) }

    LaunchedEffect(uiState.saved) {
        if (uiState.saved) {
            CameraCapture.clear(context)
            onSaved()
        }
    }

    ContingenciaFormularioContent(
        uiState = uiState,
        onCancel = onBack,
        onEpa = viewModel::onEpaChange,
        onGravedad = viewModel::onGravedadChange,
        onEstado = viewModel::onEstadoChange,
        onDescripcion = viewModel::onDescripcionChange,
        onTakePhoto = {
            val uri = CameraCapture.newUri(context)
            captureUri = uri
            takePicture.launch(uri)
        },
        onPickPhotos = { pickPhotos.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
        onRemovePhoto = viewModel::removePhoto,
        onSave = viewModel::save,
    )
}

@Composable
private fun ContingenciaFormularioContent(
    uiState: ContingenciaFormularioUiState,
    onCancel: () -> Unit,
    onEpa: (String) -> Unit,
    onGravedad: (String) -> Unit,
    onEstado: (String) -> Unit,
    onDescripcion: (String) -> Unit,
    onTakePhoto: () -> Unit,
    onPickPhotos: () -> Unit,
    onRemovePhoto: (Int) -> Unit,
    onSave: () -> Unit,
) {
    val photoLabel = stringResource(R.string.contingency_photo)
    val severityLabels = Gravedad.opciones.associateWith { stringResource(gravedadLabel(it)) }
    val statusLabels = EstadoContingencia.opciones.associateWith { stringResource(estadoLabel(it)) }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(AgrosoftDimens.SpaceScreen),
        verticalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceField),
    ) {
        item {
            AgrosoftScreenHeader(
                compact = true,
                title = stringResource(R.string.contingencies_new),
                subtitle = stringResource(R.string.contingency_form_subtitle),
            )
        }
        item {
            AgrosoftContextCard(
                title = stringResource(R.string.contingency_context_title),
                items = listOf(
                    stringResource(R.string.contingency_unit) to uiState.unidad,
                    stringResource(R.string.contingency_crop) to uiState.cultivo,
                    stringResource(R.string.contingency_lot) to uiState.lote,
                    stringResource(R.string.contingency_sublot) to uiState.sublote.ifBlank { stringResource(R.string.contingency_no_sublot) },
                ),
            )
        }
        item {
            AgrosoftTextField(
                value = uiState.epa,
                onValueChange = onEpa,
                label = stringResource(R.string.contingency_epa),
                leadingIcon = R.drawable.ic_clipboard_list,
            )
        }
        item {
            AgrosoftDropdownField(
                label = stringResource(R.string.contingency_severity),
                leadingIcon = R.drawable.ic_hash,
                options = Gravedad.opciones,
                selectedOption = uiState.gravedad,
                optionLabel = { severityLabels.getValue(it) },
                onOptionSelected = onGravedad,
                placeholder = stringResource(R.string.contingency_severity_placeholder),
            )
        }
        item {
            AgrosoftDropdownField(
                label = stringResource(R.string.contingency_status),
                leadingIcon = R.drawable.ic_circle_check,
                options = EstadoContingencia.opciones,
                selectedOption = uiState.estado,
                optionLabel = { statusLabels.getValue(it) },
                onOptionSelected = onEstado,
                placeholder = stringResource(R.string.contingency_status_placeholder),
            )
        }
        item {
            AgrosoftTextField(
                value = uiState.descripcion,
                onValueChange = onDescripcion,
                label = stringResource(R.string.contingency_description),
                leadingIcon = R.drawable.ic_pencil,
                singleLine = false,
                minLines = 3,
            )
        }
        item {
            Text(
                text = stringResource(R.string.contingency_evidences),
                style = MaterialTheme.typography.labelLarge,
                color = Slate500,
            )
        }
        if (uiState.photos.isNotEmpty()) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceSm)) {
                    uiState.photos.forEachIndexed { index, bytes ->
                        Column(verticalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceXxs)) {
                            AgrosoftPhoto(key = bytes, contentDescription = photoLabel) { bytes }
                            AgrosoftTextLink(text = stringResource(R.string.evidence_remove_photo), onClick = { onRemovePhoto(index) })
                        }
                    }
                }
            }
        }
        if (uiState.canAddMore) {
            item {
                AgrosoftButton(
                    text = stringResource(R.string.evidence_take_photo),
                    onClick = onTakePhoto,
                    trailingIcon = R.drawable.ic_camera,
                    containerColor = Slate500,
                    enabled = !uiState.isProcessing,
                    isLoading = uiState.isProcessing,
                )
            }
            item {
                AgrosoftButton(
                    text = stringResource(R.string.evidence_pick_photos),
                    onClick = onPickPhotos,
                    trailingIcon = R.drawable.ic_image_plus,
                    containerColor = Slate500,
                    enabled = !uiState.isProcessing,
                )
            }
        }
        uiState.error?.let { error -> item { ErrorMessage(error.asString()) } }
        item {
            // "Cancelar" y "Guardar contingencia" en una fila, con la proporción del diseño (1 a 1,35).
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceSm)) {
                AgrosoftOutlinedButton(
                    text = stringResource(R.string.action_cancel),
                    onClick = onCancel,
                    contentColor = Slate600,
                    borderColor = Slate200,
                    modifier = Modifier.weight(1f),
                )
                AgrosoftButton(
                    text = stringResource(R.string.contingency_save),
                    onClick = onSave,
                    isLoading = uiState.isSaving,
                    enabled = !uiState.isSaving && !uiState.isProcessing,
                    modifier = Modifier.weight(1.35f),
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 1000)
@Composable
private fun ContingenciaFormularioContentPreview() {
    AgrosoftTheme {
        ContingenciaFormularioContent(
            uiState = ContingenciaFormularioUiState(
                unidad = "Pancoger", cultivo = "Fríjol", lote = "Lote 1", sublote = "Sublote 1A", epa = "Áfidos",
            ),
            onCancel = {}, onEpa = {}, onGravedad = {}, onEstado = {}, onDescripcion = {},
            onTakePhoto = {}, onPickPhotos = {}, onRemovePhoto = {}, onSave = {},
        )
    }
}
