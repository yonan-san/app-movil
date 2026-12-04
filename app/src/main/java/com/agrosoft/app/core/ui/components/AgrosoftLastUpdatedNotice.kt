package com.agrosoft.app.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.agrosoft.app.R
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.ListNoticeBackground
import com.agrosoft.app.core.ui.theme.ListNoticeBorder
import com.agrosoft.app.core.ui.theme.ListNoticeTextStyle
import com.agrosoft.app.core.ui.theme.Slate500
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Aviso gris con la fecha de la última actualización de una lista guardada en el dispositivo. */
@Composable
fun AgrosoftLastUpdatedNotice(text: String, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(AgrosoftDimens.RadiusLastUpdatedNotice)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(ListNoticeBackground, shape)
            .border(AgrosoftDimens.BorderThin, ListNoticeBorder, shape)
            .heightIn(min = AgrosoftDimens.ListNoticeMinHeight)
            .padding(horizontal = AgrosoftDimens.ListNoticePaddingHorizontal, vertical = AgrosoftDimens.SpaceSm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceSm),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_cloud_off),
            contentDescription = null,
            tint = Slate500,
            modifier = Modifier.size(AgrosoftDimens.ListNoticeIcon),
        )
        Text(text = text, style = ListNoticeTextStyle, color = Slate500)
    }
}

/** "Última actualización: 01/12/2026 08:30", con la hora (en ms) de la última descarga guardada. */
@Composable
fun AgrosoftLastUpdatedNotice(millis: Long, modifier: Modifier = Modifier) {
    val formatted = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.forLanguageTag("es-CO")).format(Date(millis))
    AgrosoftLastUpdatedNotice(text = stringResource(R.string.last_updated, formatted), modifier = modifier)
}
