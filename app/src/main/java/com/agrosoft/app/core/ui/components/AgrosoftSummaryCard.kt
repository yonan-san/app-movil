package com.agrosoft.app.core.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.agrosoft.app.R
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.AgrosoftTheme
import com.agrosoft.app.core.ui.theme.Blue600
import com.agrosoft.app.core.ui.theme.Green800
import com.agrosoft.app.core.ui.theme.Red600
import com.agrosoft.app.core.ui.theme.Slate500
import com.agrosoft.app.core.ui.theme.Slate800
import com.agrosoft.app.core.ui.theme.SummaryDetailTextStyle
import com.agrosoft.app.core.ui.theme.SummaryLabelTextStyle
import com.agrosoft.app.core.ui.theme.SummaryValueTextStyle

/**
 * Tarjeta de resumen de Inicio: ícono y número del mismo [color], etiqueta y un detalle de una línea.
 * Es solo informativa: no se toca. Con [compact] es la variante del Aprendiz (tres por fila): esquinas de 12, sin
 * sombra, sin alto mínimo y con menos margen interior.
 */
@Composable
fun AgrosoftSummaryCard(
    @DrawableRes icon: Int,
    color: Color,
    value: String,
    label: String,
    detail: String,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    AgrosoftCard(
        modifier = if (compact) modifier else modifier.heightIn(min = AgrosoftDimens.SummaryCardMinHeight),
        contentPadding = if (compact) AgrosoftDimens.NoPadding else AgrosoftDimens.SummaryCardPadding,
        cornerRadius = if (compact) AgrosoftDimens.RadiusCompactCard else AgrosoftDimens.RadiusTechnicalCard,
        softShadow = !compact,
    ) {
        Column(
            modifier = if (compact) {
                Modifier.padding(
                    horizontal = AgrosoftDimens.SummaryCompactPaddingHorizontal,
                    vertical = AgrosoftDimens.SummaryCompactPaddingVertical,
                )
            } else Modifier,
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(AgrosoftDimens.IconSummary),
            )
            Text(
                text = value,
                style = SummaryValueTextStyle,
                color = color,
                modifier = Modifier.padding(top = AgrosoftDimens.SummaryValueTop),
            )
            Text(text = label, style = SummaryLabelTextStyle, color = Slate800)
            Text(
                text = detail,
                style = SummaryDetailTextStyle,
                color = Slate500,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = AgrosoftDimens.SummaryDetailTop),
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF8FAFC, widthDp = 170)
@Composable
private fun AgrosoftSummaryCardPreview() {
    AgrosoftTheme {
        Column(modifier = Modifier.padding(AgrosoftDimens.SpaceScreen)) {
            AgrosoftSummaryCard(R.drawable.ic_map_pinned, Green800, "3", "Territorio", "unidades activas")
            AgrosoftSummaryCard(R.drawable.ic_clipboard_list, Blue600, "5", "Actividades", "2 pendientes")
            AgrosoftSummaryCard(R.drawable.ic_triangle_alert, Red600, "1", "Contingencias", "Prioridad alta")
        }
    }
}
