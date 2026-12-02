package com.agrosoft.app.feature.actividades.detalle

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agrosoft.app.R
import com.agrosoft.app.core.di.LocalAppContainer
import com.agrosoft.app.core.ui.components.AgrosoftBackButton
import com.agrosoft.app.core.ui.components.AgrosoftButton
import com.agrosoft.app.core.ui.components.AgrosoftCard
import com.agrosoft.app.core.ui.components.AgrosoftDatum
import com.agrosoft.app.core.ui.components.AgrosoftEmptyState
import com.agrosoft.app.core.ui.components.AgrosoftInfoMessage
import com.agrosoft.app.core.ui.components.AgrosoftPhoto
import com.agrosoft.app.core.ui.components.AgrosoftStatusChip
import com.agrosoft.app.core.ui.components.AgrosoftTextLink
import com.agrosoft.app.core.ui.components.ErrorMessage
import com.agrosoft.app.core.ui.components.LoadingIndicator
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.AgrosoftTheme
import com.agrosoft.app.core.ui.theme.Green700
import com.agrosoft.app.core.ui.theme.Red700
import com.agrosoft.app.core.ui.theme.Slate500
import com.agrosoft.app.core.ui.theme.Slate900
import com.agrosoft.app.core.ui.theme.White
import com.agrosoft.app.data.actividades.ActividadResumen
import com.agrosoft.app.data.actividades.EvidenciaResumen
import com.agrosoft.app.data.actividades.ResponsableActividad
import com.agrosoft.app.data.actividades.SyncState
import com.agrosoft.app.feature.actividades.SyncChip
import com.agrosoft.app.feature.actividades.estadoLabel
import com.agrosoft.app.feature.actividades.estadoTone
import com.agrosoft.app.feature.territorio.formatDate
import com.agrosoft.app.feature.territorio.formatMoney

/**
 * Detalle de una actividad. Los botones salen de los permisos: [canEdit] (`actividades.editar`) habilita
 * editar, completar y agregar evidencias; sin él la pantalla es solo de consulta.
 */
@Composable
fun ActividadDetalleScreen(
    activityId: Long,
    canEdit: Boolean,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onAddEvidence: () -> Unit,
    viewModel: ActividadDetalleViewModel = viewModel(
        key = "actividad-detalle-$activityId",
        factory = ActividadDetalleViewModel.factory(LocalAppContainer.current, activityId),
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    // El aviso de rechazo llega como notificación: en Android 13+ se pide el permiso la primera vez que se completa.
    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    var confirmComplete by remember { mutableStateOf(false) }

    ActividadDetalleContent(
        uiState = uiState,
        canEdit = canEdit,
        onBack = onBack,
        onEdit = onEdit,
        onAddEvidence = onAddEvidence,
        onComplete = { confirmComplete = true },
        onRetry = viewModel::retry,
        onDismiss = viewModel::dismissRejection,
        onDiscard = { viewModel.discard(onBack) },
        onDiscardEvidence = viewModel::discardEvidence,
        loadPhoto = viewModel::photo,
    )

    if (confirmComplete) {
        AlertDialog(
            onDismissRequest = { confirmComplete = false },
            title = { Text(stringResource(R.string.activity_complete_title)) },
            text = { Text(stringResource(R.string.activity_complete_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmComplete = false
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                        ) {
                            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        viewModel.complete()
                    },
                ) { Text(stringResource(R.string.activity_complete_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmComplete = false }) { Text(stringResource(R.string.action_cancel)) }
            },
        )
    }
}

@Composable
private fun ActividadDetalleContent(
    uiState: ActividadDetalleUiState,
    canEdit: Boolean,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onAddEvidence: () -> Unit,
    onComplete: () -> Unit,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
    onDiscard: () -> Unit,
    onDiscardEvidence: (Long) -> Unit,
    loadPhoto: (String) -> ByteArray?,
) {
    val activity = uiState.activity
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(AgrosoftDimens.SpaceScreen),
        verticalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceMd),
    ) {
        item { AgrosoftBackButton(text = stringResource(R.string.activity_back), onClick = onBack) }
        when {
            uiState.isLoading -> item {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { LoadingIndicator(color = Green700) }
            }
            activity == null -> item { AgrosoftEmptyState(stringResource(R.string.activity_not_found)) }
            else -> {
                item { ActivityData(activity) }
                item {
                    SyncSection(
                        activity = activity,
                        onRetry = onRetry,
                        onDismiss = onDismiss,
                        onDiscard = onDiscard,
                    )
                }
                if (canEdit && !activity.isCompleted) {
                    item {
                        AgrosoftButton(text = stringResource(R.string.activity_complete), onClick = onComplete, trailingIcon = R.drawable.ic_check)
                    }
                    item {
                        AgrosoftButton(
                            text = stringResource(R.string.activity_edit),
                            onClick = onEdit,
                            trailingIcon = R.drawable.ic_pencil,
                            containerColor = Slate500,
                        )
                    }
                }
                item {
                    Text(
                        text = stringResource(R.string.activity_evidences_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = Slate900,
                    )
                }
                if (canEdit) {
                    item {
                        AgrosoftButton(
                            text = stringResource(R.string.activity_add_evidence),
                            onClick = onAddEvidence,
                            trailingIcon = R.drawable.ic_camera,
                            containerColor = Slate500,
                        )
                    }
                }
                if (uiState.evidences.isEmpty()) {
                    item { AgrosoftEmptyState(stringResource(R.string.activity_evidences_empty)) }
                } else {
                    items(uiState.evidences, key = { it.id }) { evidence ->
                        EvidenceCard(evidence, onDiscard = { onDiscardEvidence(evidence.id) }, loadPhoto = loadPhoto)
                    }
                }
            }
        }
    }
}

@Composable
private fun ActivityData(activity: ActividadResumen) {
    val missing = stringResource(R.string.value_missing)
    AgrosoftCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceSm),
        ) {
            Text(
                text = activity.nombre,
                style = MaterialTheme.typography.headlineMedium,
                color = Slate900,
                modifier = Modifier.weight(1f),
            )
            AgrosoftStatusChip(label = estadoLabel(activity.estado), tone = estadoTone(activity.estado))
        }
        SyncChip(activity.syncState)
        AgrosoftDatum(
            label = stringResource(R.string.activity_type),
            value = listOf(activity.tipo, activity.subtipo).filter { it.isNotBlank() }.joinToString(" · ").ifBlank { missing },
        )
        AgrosoftDatum(label = stringResource(R.string.activity_date), value = formatDate(activity.fecha) ?: missing)
        AgrosoftDatum(label = stringResource(R.string.activity_plants), value = activity.plantas?.toString() ?: missing)
        if (activity.descripcion.isNotBlank()) {
            AgrosoftDatum(label = stringResource(R.string.activity_description), value = activity.descripcion)
        }
        if (activity.responsables.isNotEmpty()) {
            AgrosoftDatum(
                label = stringResource(R.string.activity_responsibles),
                value = activity.responsables.joinToString("\n") { it.nombre },
            )
            AgrosoftDatum(label = stringResource(R.string.activity_labor_cost), value = formatMoney(activity.costoManoObra))
        }
    }
}

/** Avisos de sincronización: qué falta enviar y, si el servidor rechazó algo, el motivo y cómo corregirlo. */
@Composable
private fun SyncSection(
    activity: ActividadResumen,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
    onDiscard: () -> Unit,
) {
    when (activity.syncState) {
        SyncState.SYNCED -> Unit
        SyncState.PENDING -> AgrosoftInfoMessage(
            stringResource(if (activity.isCompleted) R.string.activity_pending_completed else R.string.activity_pending_saved)
        )
        SyncState.REJECTED -> AgrosoftCard {
            ErrorMessage(stringResource(R.string.activity_rejected_reason, activity.syncError.orEmpty()))
            if (activity.isLocal) {
                Text(
                    text = stringResource(R.string.activity_rejected_local_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate500,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceScreen)) {
                    AgrosoftTextLink(text = stringResource(R.string.activity_retry_send), onClick = onRetry)
                    AgrosoftTextLink(text = stringResource(R.string.activity_discard), onClick = onDiscard)
                }
            } else {
                Text(
                    text = stringResource(R.string.activity_rejected_reverted_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate500,
                )
                AgrosoftTextLink(text = stringResource(R.string.activity_rejected_understood), onClick = onDismiss)
            }
        }
    }
}

@Composable
private fun EvidenceCard(evidence: EvidenciaResumen, onDiscard: () -> Unit, loadPhoto: (String) -> ByteArray?) {
    val photoLabel = stringResource(R.string.evidence_photo)
    AgrosoftCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceSm),
        ) {
            Text(
                text = evidence.descripcion,
                style = MaterialTheme.typography.bodyMedium,
                color = Slate900,
                modifier = Modifier.weight(1f),
            )
            SyncChip(evidence.syncState)
        }
        formatDate(evidence.fecha)?.let { Text(text = it, style = MaterialTheme.typography.bodySmall, color = Slate500) }
        if (evidence.fotos.isNotEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceSm)) {
                evidence.fotos.forEach { name ->
                    AgrosoftPhoto(key = name, contentDescription = photoLabel) { loadPhoto(name) }
                }
            }
        }
        if (evidence.syncState == SyncState.REJECTED) {
            Text(
                text = stringResource(R.string.activity_rejected_reason, evidence.syncError.orEmpty()),
                style = MaterialTheme.typography.bodySmall,
                color = Red700,
            )
            AgrosoftTextLink(text = stringResource(R.string.activity_discard), onClick = onDiscard)
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800, backgroundColor = 0xFFFFFFFF)
@Composable
private fun ActividadDetalleContentPreview() {
    AgrosoftTheme {
        ActividadDetalleContent(
            uiState = ActividadDetalleUiState(
                isLoading = false,
                activity = ActividadResumen(
                    1, 1, "Poda de formación", "Mantenimiento", "Poda", "completada", "2026-12-01T12:00:00",
                    "Poda de ramas bajas", 120, 0.0, 0.0, listOf(ResponsableActividad(20, "Carlos Prueba")),
                    SyncState.PENDING, null,
                ),
                evidences = listOf(EvidenciaResumen(-1, "Estado de las plantas", emptyList(), null, SyncState.PENDING, null)),
            ),
            canEdit = true, onBack = {}, onEdit = {}, onAddEvidence = {}, onComplete = {}, onRetry = {},
            onDismiss = {}, onDiscard = {}, onDiscardEvidence = {}, loadPhoto = { null },
        )
    }
}
