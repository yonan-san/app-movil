package com.agrosoft.app.feature.actividades.evidencia

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.layout.fillMaxWidth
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
import com.agrosoft.app.core.ui.components.AgrosoftBackButton
import com.agrosoft.app.core.ui.components.AgrosoftButton
import com.agrosoft.app.core.ui.components.AgrosoftInfoMessage
import com.agrosoft.app.core.ui.components.AgrosoftPhoto
import com.agrosoft.app.core.ui.components.AgrosoftScreenHeader
import com.agrosoft.app.core.ui.components.AgrosoftTextField
import com.agrosoft.app.core.ui.components.AgrosoftTextLink
import com.agrosoft.app.core.ui.components.ErrorMessage
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.AgrosoftTheme
import com.agrosoft.app.core.ui.theme.Slate500

/** Agrega una evidencia con fotos (cámara o galería) a la actividad [activityId]. */
@Composable
fun EvidenciaScreen(
    activityId: Long,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: EvidenciaViewModel = viewModel(
        key = "actividad-evidencia-$activityId",
        factory = EvidenciaViewModel.factory(LocalAppContainer.current, activityId),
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
        ActivityResultContracts.PickMultipleVisualMedia(EvidenciaUiState.MAX_PHOTOS),
    ) { uris -> viewModel.addPhotos(uris) }

    LaunchedEffect(uiState.saved) {
        if (uiState.saved) {
            CameraCapture.clear(context)
            onSaved()
        }
    }

    EvidenciaContent(
        uiState = uiState,
        onBack = onBack,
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
private fun EvidenciaContent(
    uiState: EvidenciaUiState,
    onBack: () -> Unit,
    onDescripcion: (String) -> Unit,
    onTakePhoto: () -> Unit,
    onPickPhotos: () -> Unit,
    onRemovePhoto: (Int) -> Unit,
    onSave: () -> Unit,
) {
    val photoLabel = stringResource(R.string.evidence_photo)
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(AgrosoftDimens.SpaceScreen),
        verticalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceField),
    ) {
        item { AgrosoftBackButton(text = stringResource(R.string.action_cancel), onClick = onBack) }
        item {
            AgrosoftScreenHeader(
                compact = true,
                title = stringResource(R.string.evidence_title),
                subtitle = stringResource(R.string.evidence_subtitle),
            )
        }
        item {
            AgrosoftTextField(
                value = uiState.descripcion,
                onValueChange = onDescripcion,
                label = stringResource(R.string.evidence_description),
                placeholder = stringResource(R.string.evidence_description_placeholder),
                leadingIcon = R.drawable.ic_pencil,
                singleLine = false,
                minLines = 3,
            )
        }
        item {
            Text(
                text = stringResource(R.string.evidence_photos_count, uiState.photos.size, EvidenciaUiState.MAX_PHOTOS),
                style = MaterialTheme.typography.labelMedium,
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
        item { AgrosoftInfoMessage(stringResource(R.string.evidence_offline_hint)) }
        uiState.error?.let { error -> item { ErrorMessage(error.asString()) } }
        item {
            AgrosoftButton(
                text = stringResource(R.string.evidence_save),
                onClick = onSave,
                isLoading = uiState.isSaving,
                enabled = !uiState.isSaving && !uiState.isProcessing,
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun EvidenciaContentPreview() {
    AgrosoftTheme {
        EvidenciaContent(
            uiState = EvidenciaUiState(descripcion = "Estado de las plantas"),
            onBack = {}, onDescripcion = {}, onTakePhoto = {}, onPickPhotos = {}, onRemovePhoto = {}, onSave = {},
        )
    }
}
