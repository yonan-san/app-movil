package com.agrosoft.app.feature.fitosanitario.formulario

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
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
import com.agrosoft.app.core.ui.components.AgrosoftPermissionSheet
import com.agrosoft.app.core.ui.components.AgrosoftPermissionWarning
import com.agrosoft.app.core.ui.components.AgrosoftPhotoGrid
import com.agrosoft.app.core.ui.components.AgrosoftScreenHeader
import com.agrosoft.app.core.ui.components.AgrosoftTextField
import com.agrosoft.app.core.ui.components.ErrorMessage
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.AgrosoftTheme
import com.agrosoft.app.core.ui.theme.EvidenceTitleTextStyle
import com.agrosoft.app.core.ui.theme.GreenGradientDark
import com.agrosoft.app.core.ui.theme.Slate200
import com.agrosoft.app.core.ui.theme.Slate500
import com.agrosoft.app.core.ui.theme.Slate600
import com.agrosoft.app.core.ui.theme.Slate700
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
    var captureUri by rememberSaveable { mutableStateOf<Uri?>(null) }

    val takePicture = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { taken ->
        captureUri?.takeIf { taken }?.let { viewModel.addPhotos(listOf(it)) }
    }
    val openCamera = {
        val uri = CameraCapture.newUri(context)
        captureUri = uri
        takePicture.launch(uri)
    }
    val requestCamera = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        viewModel.onCameraPermission(granted)
        if (granted) openCamera()
    }
    val pickPhotos = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(MAX_FOTOS_CONTINGENCIA),
    ) { uris -> viewModel.addPhotos(uris) }
    val openGallery = { pickPhotos.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }

    // Si el usuario activa la cámara en los ajustes y vuelve, el aviso ámbar desaparece.
    LifecycleResumeEffect(Unit) {
        if (context.hasCameraPermission()) viewModel.onCameraPermission(true)
        onPauseOrDispose {}
    }

    uiState.permissionSheet?.let { source ->
        val camera = source == PhotoSource.CAMERA
        AgrosoftPermissionSheet(
            icon = if (camera) R.drawable.ic_camera else R.drawable.ic_image,
            title = stringResource(if (camera) R.string.camera_sheet_title else R.string.gallery_sheet_title),
            message = stringResource(if (camera) R.string.camera_sheet_message else R.string.gallery_sheet_message),
            allowText = stringResource(R.string.permission_allow),
            dismissText = stringResource(R.string.permission_not_now),
            onAllow = {
                if (camera) {
                    viewModel.dismissPermissionSheet()
                    requestCamera.launch(Manifest.permission.CAMERA)
                } else {
                    viewModel.acceptGallery()
                    openGallery()
                }
            },
            onDismiss = viewModel::dismissPermissionSheet,
        )
    }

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
            if (context.hasCameraPermission()) openCamera() else viewModel.showPermissionSheet(PhotoSource.CAMERA)
        },
        onPickPhotos = { if (viewModel.onPickPhotosClick()) openGallery() },
        onCameraHelp = { context.openAppSettings() },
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
    onCameraHelp: () -> Unit,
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
            Column(verticalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceMd)) {
                Text(
                    text = stringResource(R.string.contingency_evidences),
                    style = EvidenceTitleTextStyle,
                    color = Slate600,
                )
                AgrosoftButton(
                    text = stringResource(R.string.evidence_take_photo),
                    onClick = onTakePhoto,
                    trailingIcon = R.drawable.ic_camera,
                    containerColor = Slate500,
                    enabled = uiState.canAddMore && !uiState.isProcessing,
                    isLoading = uiState.isProcessing,
                    large = true,
                )
                AgrosoftButton(
                    text = stringResource(R.string.evidence_pick_photos),
                    onClick = onPickPhotos,
                    trailingIcon = R.drawable.ic_image_plus,
                    containerColor = Slate500,
                    enabled = uiState.canAddMore && !uiState.isProcessing,
                    large = true,
                )
                if (uiState.cameraDenied) {
                    AgrosoftPermissionWarning(
                        text = stringResource(R.string.camera_denied),
                        linkText = stringResource(R.string.permission_how_to),
                        onLinkClick = onCameraHelp,
                    )
                }
                if (uiState.photos.isNotEmpty()) {
                    AgrosoftPhotoGrid(
                        photos = uiState.photos,
                        photoDescription = photoLabel,
                        removeDescription = stringResource(R.string.evidence_remove_photo),
                        onRemove = onRemovePhoto,
                    )
                    Text(
                        text = stringResource(R.string.contingency_evidences_count, uiState.photos.size, MAX_FOTOS_CONTINGENCIA),
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate500,
                    )
                }
            }
        }
        uiState.error?.let { error -> item { ErrorMessage(error.asString()) } }
        item {
            // "Cancelar" y "Guardar contingencia" en una fila, con la proporción del diseño (2 a 3).
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceMd)) {
                AgrosoftOutlinedButton(
                    text = stringResource(R.string.action_cancel),
                    onClick = onCancel,
                    contentColor = Slate700,
                    borderColor = Slate200,
                    large = true,
                    modifier = Modifier.weight(2f),
                )
                AgrosoftButton(
                    text = stringResource(R.string.contingency_save),
                    onClick = onSave,
                    isLoading = uiState.isSaving,
                    enabled = !uiState.isSaving && !uiState.isProcessing,
                    large = true,
                    gradientStart = GreenGradientDark,
                    modifier = Modifier.weight(3f),
                )
            }
        }
    }
}

private fun Context.hasCameraPermission() =
    ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

/** Abre los ajustes de la app en el sistema, donde se activan los permisos. */
private fun Context.openAppSettings() =
    startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null)))

@Preview(showBackground = true, widthDp = 360, heightDp = 1000)
@Composable
private fun ContingenciaFormularioContentPreview() {
    AgrosoftTheme {
        ContingenciaFormularioContent(
            uiState = ContingenciaFormularioUiState(
                unidad = "Pancoger", cultivo = "Fríjol", lote = "Lote 1", sublote = "Sublote 1A", epa = "Áfidos",
            ),
            onCancel = {}, onEpa = {}, onGravedad = {}, onEstado = {}, onDescripcion = {},
            onTakePhoto = {}, onPickPhotos = {}, onCameraHelp = {}, onRemovePhoto = {}, onSave = {},
        )
    }
}
