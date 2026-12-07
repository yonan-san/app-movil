package com.agrosoft.app.core.ui.theme

import androidx.compose.ui.graphics.Color

// Colores tomados del diseño de Figma (escalas green y slate).

val Green800 = Color(0xFF15733E)

/** Verde oscuro de los títulos de las pantallas y tarjetas del técnico (`greenDark` en el diseño). */
val GreenDark = Color(0xFF166534)
val Green700 = Color(0xFF15803D)

/** Inicio del degradado de "Guardar contingencia". */
val GreenGradientDark = Color(0xFF17703F)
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

val Amber50 = Color(0xFFFFFBEB)
val Amber300 = Color(0xFFFCD34D)
val Amber800 = Color(0xFF92400E)

/** Colores de aviso de las notificaciones (ámbar y rojo del diseño) y su fecha. */
val Amber500 = Color(0xFFF59E0B)

// Aviso de sincronización del Aprendiz (naranja) y aviso gris "Última actualización"
val Orange50 = Color(0xFFFFF7ED)
val Orange200 = Color(0xFFFED7AA)
val Orange800 = Color(0xFF9A3412)
val ListNoticeBackground = Color(0xFFF8FAF9)
val ListNoticeBorder = Color(0xFFD9E2DC)
val Red600 = Color(0xFFDC2626)
/** Azul de la tarjeta de Actividades en Inicio. */
val Blue600 = Color(0xFF2563EB)
val NoticeDate = Color(0xFF8A9790)

/** Fondo de la pestaña seleccionada en la barra inferior. */
val Mint100 = Color(0xFFE3F6EA)

/** Borde de la tarjeta de sección seleccionada. */
val Mint300 = Color(0xFFABD8BB)

/** Etiqueta en mayúsculas sobre un dato ("ENCARGADO") en las tarjetas del técnico. */
val Eyebrow = Color(0xFF7A8A81)

/** Gris verdoso del nombre del responsable en las tarjetas de unidad. */
val ResponsibleName = Color(0xFF445149)

/** Texto de las pestañas sin seleccionar de la barra inferior. */
val Sage500 = Color(0xFF6B7A72)

val White = Color(0xFFFFFFFF)
val Transparent = Color.Transparent

/** Opacidades del diseño. */
object AgrosoftAlpha {
    /** Sombra suave de las tarjetas del técnico (`rgba(15, 23, 42, 0.04)` en el diseño). */
    const val CardShadow = 0.04f

    /** Relleno blanco de la tarjeta de vidrio del Login (con el desenfoque de Android 12+ detrás). */
    const val GlassFill = 0.55f

    /** Borde blanco fino de la tarjeta de vidrio. */
    const val GlassBorder = 0.7f

    /** Controles desactivados, por ejemplo el botón "Verificar" con el código incompleto. */
    const val Disabled = 0.58f

    /** Elementos que siguen activos pero no se ven, como el campo real del código. */
    const val Invisible = 0f
}
