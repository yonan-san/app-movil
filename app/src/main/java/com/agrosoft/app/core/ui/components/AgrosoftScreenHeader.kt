package com.agrosoft.app.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.Green800
import com.agrosoft.app.core.ui.theme.GreenDark
import com.agrosoft.app.core.ui.theme.ScreenSubtitleTextStyle
import com.agrosoft.app.core.ui.theme.ScreenTitleTextStyle
import com.agrosoft.app.core.ui.theme.Slate500
import com.agrosoft.app.core.ui.theme.Slate900

@Composable
fun AgrosoftScreenHeader(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    centered: Boolean = false,
    /** Tamaños de las pantallas del Encargado técnico: título de 24 sp. */
    compact: Boolean = false,
    /** Encabezado de una pantalla principal del técnico (`ScreenHeading`): título verde oscuro y subtítulo de 12,5 sp. */
    technicalScreen: Boolean = false,
) {
    AgrosoftScreenHeader(
        title = title,
        subtitle = AnnotatedString(subtitle),
        modifier = modifier,
        centered = centered,
        compact = compact,
        technicalScreen = technicalScreen,
    )
}

/** Versión con subtítulo con formato, por ejemplo con el correo en negrita. */
@Composable
fun AgrosoftScreenHeader(
    title: String,
    subtitle: AnnotatedString,
    modifier: Modifier = Modifier,
    centered: Boolean = false,
    compact: Boolean = false,
    technicalScreen: Boolean = false,
) {
    val textAlign = if (centered) TextAlign.Center else TextAlign.Start

    Column(
        modifier = modifier.fillMaxWidth().then(
            if (technicalScreen) Modifier.padding(bottom = AgrosoftDimens.SpaceScreenHeadingBottom) else Modifier,
        ),
        verticalArrangement = Arrangement.spacedBy(
            if (technicalScreen) AgrosoftDimens.SpaceScreenHeadingSubtitle else AgrosoftDimens.SpaceXs,
        ),
        horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start,
    ) {
        Text(
            text = title,
            style = when {
                technicalScreen -> ScreenTitleTextStyle
                compact -> MaterialTheme.typography.headlineSmall
                else -> MaterialTheme.typography.headlineMedium
            },
            color = if (technicalScreen) GreenDark else if (compact) Green800 else Slate900,
            textAlign = textAlign,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = subtitle,
            style = if (technicalScreen) ScreenSubtitleTextStyle else MaterialTheme.typography.bodyLarge,
            color = if (technicalScreen) Slate500 else MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = textAlign,
        )
    }
}
