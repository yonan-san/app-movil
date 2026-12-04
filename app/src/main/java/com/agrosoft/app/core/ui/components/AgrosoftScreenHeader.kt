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
    /** Título de las pantallas del Encargado técnico (`ScreenTitleTextStyle`: Outfit 24 sp, peso normal). */
    compact: Boolean = false,
    /** Encabezado de una pantalla principal del técnico (`ScreenHeading`): como `compact` y además deja el margen inferior de 16. */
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
    // Las pantallas del técnico (`ScreenHeading` del diseño): `compact` toma el mismo color y subtítulo.
    val technical = technicalScreen || compact

    Column(
        modifier = modifier.fillMaxWidth().then(
            if (technicalScreen) Modifier.padding(bottom = AgrosoftDimens.SpaceScreenHeadingBottom) else Modifier,
        ),
        verticalArrangement = Arrangement.spacedBy(
            if (technical) AgrosoftDimens.SpaceScreenHeadingSubtitle else AgrosoftDimens.SpaceXs,
        ),
        horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start,
    ) {
        Text(
            text = title,
            style = if (technical) ScreenTitleTextStyle else MaterialTheme.typography.headlineMedium,
            color = if (technical) GreenDark else Slate900,
            textAlign = textAlign,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = subtitle,
            style = if (technical) ScreenSubtitleTextStyle else MaterialTheme.typography.bodyLarge,
            color = if (technical) Slate500 else MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = textAlign,
        )
    }
}
