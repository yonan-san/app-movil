package com.agrosoft.app.feature.actividades

import androidx.annotation.StringRes
import com.agrosoft.app.R
import com.agrosoft.app.core.ui.components.StatusTone
import com.agrosoft.app.data.actividades.ActividadEstado
import com.agrosoft.app.data.actividades.ResponsableActividad
import com.agrosoft.app.data.actividades.SyncState
import com.agrosoft.app.feature.territorio.statusLabel
import java.time.LocalDate
import java.time.format.DateTimeParseException

/** "en_progreso" a "En progreso". */
fun estadoLabel(estado: String): String = statusLabel(estado)

fun estadoTone(estado: String): StatusTone = when (estado) {
    ActividadEstado.COMPLETADA -> StatusTone.Positive
    ActividadEstado.EN_PROGRESO -> StatusTone.Neutral
    ActividadEstado.PENDIENTE -> StatusTone.Warning
    else -> StatusTone.Neutral
}

/** Texto de la marca que dice si lo hecho en el teléfono ya llegó al servidor. */
@StringRes
fun syncLabel(state: SyncState): Int = when (state) {
    SyncState.SYNCED -> R.string.sync_state_synced
    SyncState.PENDING -> R.string.sync_state_pending
    SyncState.REJECTED -> R.string.sync_state_rejected
}

fun syncTone(state: SyncState): StatusTone = when (state) {
    SyncState.SYNCED -> StatusTone.Positive
    SyncState.PENDING -> StatusTone.Warning
    SyncState.REJECTED -> StatusTone.Danger
}

fun responsablesText(items: List<ResponsableActividad>): String =
    items.map { it.nombre }.filter { it.isNotBlank() }.joinToString(", ")

/** La fecha del formulario va al backend a mediodía: así ninguna zona horaria la corre de día. */
fun toApiDate(date: LocalDate): String = "${date}T12:00:00"

fun parseApiDate(raw: String): LocalDate? = try {
    LocalDate.parse(raw.take(DATE_LENGTH))
} catch (_: DateTimeParseException) {
    null
}

private const val DATE_LENGTH = 10
