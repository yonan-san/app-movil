package com.agrosoft.app.core.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.agrosoft.app.R

val Inter = FontFamily(
    Font(R.font.inter_400, FontWeight.Normal),
    Font(R.font.inter_600, FontWeight.SemiBold),
    Font(R.font.inter_700, FontWeight.Bold),
)

val Outfit = FontFamily(
    Font(R.font.outfit_700, FontWeight.Bold),
    Font(R.font.outfit_800, FontWeight.ExtraBold),
)

private fun inter(size: Int, weight: FontWeight = FontWeight.Normal) = TextStyle(
    fontFamily = Inter,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = 1.5.em,
)

val AgrosoftTypography = Typography(
    // Título de pantalla.
    headlineMedium = TextStyle(
        fontFamily = Outfit,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 26.sp,
        lineHeight = 1.2.em,
        letterSpacing = (-0.02).em,
    ),
    // Texto del botón principal.
    titleSmall = TextStyle(
        fontFamily = Outfit,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 1.5.em,
        letterSpacing = (-0.01).em,
    ),
    // Subtítulo y texto escrito en los campos.
    bodyLarge = inter(14),
    // Textos secundarios.
    bodyMedium = inter(13),
    // Pie de página.
    bodySmall = inter(11),
    // Enlaces destacados.
    labelLarge = inter(13, FontWeight.Bold),
    // Enlaces.
    labelMedium = inter(13, FontWeight.SemiBold),
    // Etiqueta de los campos y separadores.
    labelSmall = inter(12, FontWeight.SemiBold),
)
