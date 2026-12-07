package com.agrosoft.app.core.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.agrosoft.app.R

val Inter = FontFamily(
    Font(R.font.inter_400, FontWeight.Normal),
    Font(R.font.inter_600, FontWeight.SemiBold),
    Font(R.font.inter_700, FontWeight.Bold),
)

val Outfit = FontFamily(
    Font(R.font.outfit_400, FontWeight.Normal),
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
    // Nombre de la app en la barra superior.
    titleMedium = TextStyle(
        fontFamily = Outfit,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 17.sp,
        lineHeight = 1.1.em,
    ),
    // Título de las pantallas del Encargado técnico (24 sp en el diseño).
    headlineSmall = TextStyle(
        fontFamily = Outfit,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 24.sp,
        lineHeight = 1.2.em,
    ),
    // Código de verificación.
    titleLarge = TextStyle(
        fontFamily = Outfit,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 20.sp,
        lineHeight = 1.2.em,
    ),
    // Subtítulo y texto escrito en los campos.
    bodyLarge = inter(14),
    // Textos secundarios.
    bodyMedium = inter(13),
    // Textos de apoyo, avisos y separadores.
    bodySmall = inter(12),
    // Enlaces destacados.
    labelLarge = inter(13, FontWeight.Bold),
    // Enlaces.
    labelMedium = inter(13, FontWeight.SemiBold),
    // Etiqueta de los campos y separadores.
    labelSmall = inter(12, FontWeight.SemiBold),
)

/** Etiqueta de las tarjetas de sección del cultivo (10 sp en el diseño). */
val SectionCardLabelStyle = TextStyle(
    fontFamily = Inter,
    fontWeight = FontWeight.ExtraBold,
    fontSize = 10.sp,
    lineHeight = 1.2.em,
)

/** Título de la sección "Evidencias" (18 sp, seminegrita). */
val EvidenceTitleTextStyle = inter(18, FontWeight.SemiBold)

/** Texto de "Cancelar" en un botón grande (14 sp, seminegrita). */
val LargeSecondaryButtonTextStyle = inter(14, FontWeight.SemiBold)

/** Estilo del dato destacado dentro de una frase, por ejemplo el correo. */
val EmphasisSpanStyle = SpanStyle(fontWeight = FontWeight.Bold, color = Slate700)

/** Frase con [emphasis] destacado entre [prefix] y [suffix]. */
fun emphasizedText(prefix: String, emphasis: String, suffix: String): AnnotatedString =
    buildAnnotatedString {
        append(prefix)
        withStyle(EmphasisSpanStyle) { append(emphasis) }
        append(suffix)
    }

/** Pie de página: más pequeño que el resto de textos de apoyo. */
val FooterTextStyle = inter(11)

/** Etiqueta en mayúsculas sobre un dato (9,5 sp, extranegrita y espaciada en el diseño). */
val EyebrowTextStyle = TextStyle(
    fontFamily = Inter,
    fontWeight = FontWeight.ExtraBold,
    fontSize = 9.5.sp,
    lineHeight = 1.4.em,
    letterSpacing = 0.08.em,
)

/** Dato de las tarjetas compactas (11,5 sp, negrita) y su línea de contexto. */
val CompactValueTextStyle = TextStyle(
    fontFamily = Inter,
    fontWeight = FontWeight.Bold,
    fontSize = 11.5.sp,
    lineHeight = 1.4.em,
)
val CompactSubtitleTextStyle = TextStyle(
    fontFamily = Inter,
    fontWeight = FontWeight.Normal,
    fontSize = 11.5.sp,
    lineHeight = 1.4.em,
)

/** Título del aviso (13,5 sp, negrita). */
val NoticeTitleTextStyle = TextStyle(
    fontFamily = Inter,
    fontWeight = FontWeight.Bold,
    fontSize = 13.5.sp,
)

/** Mensaje del aviso (11,5 sp, interlineado 1,5). */
val NoticeDetailTextStyle = TextStyle(
    fontFamily = Inter,
    fontWeight = FontWeight.Normal,
    fontSize = 11.5.sp,
    lineHeight = 1.5.em,
)

/** Fecha del aviso (10,5 sp). */
val NoticeDateTextStyle = TextStyle(
    fontFamily = Inter,
    fontWeight = FontWeight.Normal,
    fontSize = 10.5.sp,
)

/** Subtítulo de las pantallas del técnico (12,5 sp, interlineado 1,55). */
val ScreenSubtitleTextStyle = TextStyle(
    fontFamily = Inter,
    fontWeight = FontWeight.Normal,
    fontSize = 12.5.sp,
    lineHeight = 1.55.em,
)

/**
 * Título de las pantallas del técnico (`screenTitle` del diseño: Outfit 24 sp, interlineado 1,2). El diseño no
 * fija el peso y el CSS base (Tailwind) deja los `h1` en peso normal (400), por eso se ve delgado.
 */
val ScreenTitleTextStyle = TextStyle(
    fontFamily = Outfit,
    fontWeight = FontWeight.Normal,
    fontSize = 24.sp,
    lineHeight = 1.2.em,
)

/** Enlace al pie de una tarjeta ("Ver cultivos"): 11,5 sp, extranegrita. */
val CardLinkTextStyle = TextStyle(
    fontFamily = Inter,
    fontWeight = FontWeight.ExtraBold,
    fontSize = 11.5.sp,
)

/** Nombre de una unidad en su tarjeta (`h2` del diseño: Outfit 17 sp, peso normal). */
val CardTitleTextStyle = TextStyle(
    fontFamily = Outfit,
    fontWeight = FontWeight.Normal,
    fontSize = 17.sp,
)

/** Cifra de una tarjeta de métrica de la unidad (`strong` del diseño: Outfit 19 sp, negrita). */
val MetricValueTextStyle = TextStyle(
    fontFamily = Outfit,
    fontWeight = FontWeight.Bold,
    fontSize = 19.sp,
)

/** Texto corrido de las tarjetas del técnico (12,5 sp, interlineado 1,55): descripción de una unidad. */
val CardDescriptionTextStyle = ScreenSubtitleTextStyle

/** Número de una tarjeta de resumen (Outfit 23 sp, extranegrita). */
val SummaryValueTextStyle = TextStyle(
    fontFamily = Outfit,
    fontWeight = FontWeight.ExtraBold,
    fontSize = 23.sp,
)

/** Etiqueta de una tarjeta de resumen (11 sp, negrita). */
val SummaryLabelTextStyle = TextStyle(
    fontFamily = Inter,
    fontWeight = FontWeight.Bold,
    fontSize = 11.sp,
)

/** Detalle de una tarjeta de resumen (9,5 sp). */
val SummaryDetailTextStyle = TextStyle(
    fontFamily = Inter,
    fontWeight = FontWeight.Normal,
    fontSize = 9.5.sp,
)

/** Fecha del saludo de Inicio (13 sp). */
val HomeDateTextStyle = TextStyle(
    fontFamily = Inter,
    fontWeight = FontWeight.Normal,
    fontSize = 13.sp,
)

/** Saludo de Inicio "Hola, nombre" (`h1` del diseño: Outfit 23 sp, peso normal). */
val HomeGreetingTextStyle = TextStyle(
    fontFamily = Outfit,
    fontWeight = FontWeight.Normal,
    fontSize = 23.sp,
)

/** Título de sección de Inicio "Resumen del día" (`h2` del diseño: Outfit 15 sp, peso normal). */
val HomeSectionTextStyle = TextStyle(
    fontFamily = Outfit,
    fontWeight = FontWeight.Normal,
    fontSize = 15.sp,
)

/** Texto de una lista vacía (12 sp). */
val EmptyStateTextStyle = TextStyle(
    fontFamily = Inter,
    fontWeight = FontWeight.Normal,
    fontSize = 12.sp,
)

/** Texto de una lista vacía con ícono y botón (14 sp, negrita). */
val EmptyStateTitleTextStyle = TextStyle(
    fontFamily = Inter,
    fontWeight = FontWeight.Bold,
    fontSize = 14.sp,
)

/** Aviso gris "Última actualización" (10,5 sp, negrita). */
val ListNoticeTextStyle = TextStyle(
    fontFamily = Inter,
    fontWeight = FontWeight.Bold,
    fontSize = 10.5.sp,
)

/** Texto de un acceso rápido de Inicio (14 sp, peso 750 del diseño: negrita). */
val ShortcutLabelTextStyle = TextStyle(
    fontFamily = Inter,
    fontWeight = FontWeight.Bold,
    fontSize = 14.sp,
)
