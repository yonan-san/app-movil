package com.agrosoft.app.feature.territorio

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.agrosoft.app.R
import com.agrosoft.app.core.ui.components.AgrosoftCard
import com.agrosoft.app.core.ui.components.AgrosoftDatum
import com.agrosoft.app.core.ui.components.AgrosoftStatusChip
import com.agrosoft.app.core.ui.components.AgrosoftTextLink
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.Slate900
import com.agrosoft.app.data.territorio.CultivoResumen

/** Resumen de un cultivo dentro de la lista de una unidad. Solo combina componentes compartidos. */
@Composable
fun CultivoCard(crop: CultivoResumen, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    val missing = stringResource(R.string.value_missing)
    AgrosoftCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceSm),
        ) {
            Text(
                text = crop.nombre,
                style = MaterialTheme.typography.titleSmall,
                color = Slate900,
                modifier = Modifier.weight(1f),
            )
            AgrosoftStatusChip(label = statusLabel(crop.estado), tone = statusTone(crop.estado))
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceMd)) {
            AgrosoftDatum(
                label = stringResource(R.string.crop_location),
                value = crop.ubicacion.ifBlank { missing },
                modifier = Modifier.weight(1f),
            )
            AgrosoftDatum(
                label = stringResource(R.string.crop_planting),
                value = formatDate(crop.siembra) ?: missing,
                modifier = Modifier.weight(1f),
            )
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceMd)) {
            AgrosoftDatum(
                label = stringResource(R.string.crop_manager),
                value = crop.encargado ?: missing,
                modifier = Modifier.weight(1f),
            )
            AgrosoftDatum(
                label = stringResource(R.string.crop_total_cost),
                value = crop.costoTotal?.let(::formatMoney) ?: missing,
                modifier = Modifier.weight(1f),
            )
        }
        AgrosoftTextLink(text = stringResource(R.string.crop_view_detail), onClick = onOpen)
    }
}
