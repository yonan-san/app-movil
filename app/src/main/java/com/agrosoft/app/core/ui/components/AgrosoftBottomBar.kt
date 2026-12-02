package com.agrosoft.app.core.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.Green800
import com.agrosoft.app.core.ui.theme.Mint100
import com.agrosoft.app.core.ui.theme.Red700
import com.agrosoft.app.core.ui.theme.Sage500
import com.agrosoft.app.core.ui.theme.Slate200
import com.agrosoft.app.core.ui.theme.White

/** Una pestaña de [AgrosoftBottomBar]. [badge] mayor que 0 muestra el contador. */
data class BottomBarItem(
    val route: String,
    val label: String,
    @DrawableRes val icon: Int,
    val badge: Int = 0,
)

/** Barra inferior de pestañas, como en el diseño: la elegida se pinta entera de verde claro. Solo recibe las pestañas visibles. */
@Composable
fun AgrosoftBottomBar(
    items: List<BottomBarItem>,
    selectedRoute: String?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(White)
            .border(AgrosoftDimens.BorderThin, Slate200)
            .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(AgrosoftDimens.BottomBarHeight)
                .padding(AgrosoftDimens.SpaceXxs),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEach { item ->
                val selected = item.route == selectedRoute
                val color = if (selected) Green800 else Sage500
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(AgrosoftDimens.RadiusTab))
                        .background(if (selected) Mint100 else White)
                        .clickable(role = Role.Tab, onClick = { onSelect(item.route) }),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceXxs, Alignment.CenterVertically),
                ) {
                    Box {
                        Icon(
                            painter = painterResource(item.icon),
                            contentDescription = null,
                            tint = color,
                            modifier = Modifier.size(AgrosoftDimens.IconBottomBar),
                        )
                        if (item.badge > 0) {
                            Text(
                                text = item.badge.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = White,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(start = AgrosoftDimens.SpaceMd)
                                    .background(Red700, CircleShape)
                                    .padding(horizontal = AgrosoftDimens.SpaceXs),
                            )
                        }
                    }
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                        color = color,
                    )
                }
            }
        }
    }
}
