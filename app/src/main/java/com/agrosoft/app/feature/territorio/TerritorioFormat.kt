package com.agrosoft.app.feature.territorio

import com.agrosoft.app.core.ui.components.StatusTone
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val LOCALE = Locale.forLanguageTag("es-CO")

/** "1,82 ha". */
fun formatHectares(hectares: Double): String =
    String.format(LOCALE, "%.2f ha", hectares)

/** "$ 150.000", sin decimales. */
fun formatMoney(amount: Double): String {
    val format = NumberFormat.getIntegerInstance(LOCALE)
    return "$ " + format.format(Math.round(amount))
}

/** "2026-09-01" (o "2026-09-01T00:00:00Z") a "01/09/2026"; nulo si no tiene el formato esperado. */
fun formatDate(raw: String?): String? {
    val parts = raw?.take(DATE_LENGTH)?.split("-") ?: return null
    if (parts.size != DATE_PARTS || parts.any { it.toIntOrNull() == null }) return null
    return "${parts[2]}/${parts[1]}/${parts[0]}"
}

/** Fecha y hora de la última actualización: "01/12/2026 08:30". */
fun formatDateTime(millis: Long): String =
    SimpleDateFormat("dd/MM/yyyy HH:mm", LOCALE).format(Date(millis))

/** "en_desarrollo" a "En desarrollo". */
fun statusLabel(status: String): String =
    status.replace('_', ' ').trim().replaceFirstChar { it.uppercase() }

/** Color de la etiqueta según el estado de la unidad o del cultivo (los valores que usa la web). */
fun statusTone(status: String): StatusTone = when (status.lowercase()) {
    "activa", "activo", "en_desarrollo" -> StatusTone.Positive
    "en_seguimiento" -> StatusTone.Warning
    "en_riesgo", "cancelado" -> StatusTone.Danger
    else -> StatusTone.Neutral
}

private const val DATE_LENGTH = 10
private const val DATE_PARTS = 3

/**
 * Costo escrito como en el diseño ("412.500,00": punto de miles y coma decimal) a número. También acepta
 * "$ 412.500" o "412500". Nulo si está vacío o no es un número.
 */
fun parseCostoTotal(raw: String): Double? {
    val cleaned = raw.trim().removePrefix("$").trim().replace(".", "").replace(',', '.')
    return cleaned.toDoubleOrNull()?.takeIf { it >= 0 }
}
