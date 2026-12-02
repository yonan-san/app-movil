package com.agrosoft.app.feature.fitosanitario

import androidx.annotation.StringRes
import com.agrosoft.app.R
import com.agrosoft.app.core.ui.components.StatusTone
import com.agrosoft.app.data.fitosanitario.EstadoContingencia
import com.agrosoft.app.data.fitosanitario.Gravedad

/** Texto de la gravedad. Un valor que el diseño no ofrece pero el backend acepta (`critica`) también se muestra. */
@StringRes
fun gravedadLabel(gravedad: String): Int = when (gravedad) {
    Gravedad.ALTA -> R.string.severity_alta
    Gravedad.MEDIA -> R.string.severity_media
    Gravedad.CRITICA -> R.string.severity_critica
    else -> R.string.severity_baja
}

fun gravedadTone(gravedad: String): StatusTone = when (gravedad) {
    Gravedad.ALTA, Gravedad.CRITICA -> StatusTone.Danger
    Gravedad.MEDIA -> StatusTone.Warning
    else -> StatusTone.Positive
}

/** El diseño solo conoce "Abierta" y "Resuelta": `activa` y `en_seguimiento` se muestran como abiertas. */
@StringRes
fun estadoLabel(estado: String): Int = when (estado) {
    EstadoContingencia.RESUELTA -> R.string.contingency_status_resolved
    EstadoContingencia.CERRADA -> R.string.contingency_status_closed
    else -> R.string.contingency_status_open
}

fun estadoTone(estado: String): StatusTone =
    if (estado == EstadoContingencia.CERRADA) StatusTone.Neutral else StatusTone.Positive
