package com.agrosoft.app.feature.ventas

import androidx.annotation.StringRes
import com.agrosoft.app.R
import com.agrosoft.app.core.ui.components.StatusTone
import com.agrosoft.app.feature.territorio.formatDate
import java.text.NumberFormat
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val LOCALE = Locale("es", "CO")
private val DATE_TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy · HH:mm")

/** Fecha y hora ISO de una venta a "23/10/2026 · 11:20" en la hora del teléfono; solo la fecha si no trae hora. */
fun formatSaleDateTime(iso: String, zone: ZoneId = ZoneId.systemDefault()): String =
    runCatching { OffsetDateTime.parse(iso).atZoneSameInstant(zone).format(DATE_TIME) }
        .getOrElse { formatDate(iso).orEmpty() }

/** "40 kg" o "2,5 kg". */
fun formatKg(kg: Double): String {
    val format = NumberFormat.getNumberInstance(LOCALE).apply { maximumFractionDigits = 2 }
    return "${format.format(kg)} kg"
}

/** Estado de la venta en el backend: lo calcula el servidor. */
@StringRes
fun saleStatusLabel(estado: String): Int = when (estado) {
    "pendiente_pago" -> R.string.sale_status_pending_payment
    "pago_parcial" -> R.string.sale_status_partial
    "pagada" -> R.string.sale_status_paid
    "anulada" -> R.string.sale_status_void
    else -> R.string.sale_status_pending_payment
}

/** Como en el diseño: lo pendiente en ámbar, lo pagado en verde y lo anulado en gris. */
fun saleStatusTone(estado: String): StatusTone = when (estado) {
    "pagada" -> StatusTone.Positive
    "anulada" -> StatusTone.Neutral
    else -> StatusTone.Warning
}

/** Cantidad y precio escritos por el técnico ("2,5" o "2.5") a número; nulo si no son un número. */
fun parseDecimal(raw: String): Double? = raw.trim().replace(',', '.').toDoubleOrNull()
