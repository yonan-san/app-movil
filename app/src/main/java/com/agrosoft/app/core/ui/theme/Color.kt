package com.agrosoft.app.core.ui.theme

import androidx.compose.ui.graphics.Color

// Colores tomados del diseño de Figma (escalas green y slate).

val Green800 = Color(0xFF15733E)
val Green700 = Color(0xFF15803D)
val Green600 = Color(0xFF16A34A)
val Green200 = Color(0xFFBBF7D0)
val Green100 = Color(0xFFDCFCE7)
val Green50 = Color(0xFFF0FDF4)
val Emerald500 = Color(0xFF10B981)
val Emerald50 = Color(0xFFECFDF5)

val Slate900 = Color(0xFF0F172A)
val Slate800 = Color(0xFF1E293B)
val Slate700 = Color(0xFF334155)
val Slate600 = Color(0xFF475569)
val Slate500 = Color(0xFF64748B)
val Slate400 = Color(0xFF94A3B8)
val Slate200 = Color(0xFFE2E8F0)
val Slate50 = Color(0xFFF8FAFC)

val Red700 = Color(0xFFB91C1C)
val Red200 = Color(0xFFFECACA)
val Red50 = Color(0xFFFEF2F2)

val White = Color(0xFFFFFFFF)
val Transparent = Color.Transparent

/** Opacidades del diseño. */
object AgrosoftAlpha {
    /** Controles desactivados, por ejemplo el botón "Verificar" con el código incompleto. */
    const val Disabled = 0.58f

    /** Elementos que siguen activos pero no se ven, como el campo real del código. */
    const val Invisible = 0f
}
