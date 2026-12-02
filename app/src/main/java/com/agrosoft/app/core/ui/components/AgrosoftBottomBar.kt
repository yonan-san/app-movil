package com.agrosoft.app.core.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.Green700
import com.agrosoft.app.core.ui.theme.Mint100
import com.agrosoft.app.core.ui.theme.Slate500
import com.agrosoft.app.core.ui.theme.White

/** Una pestaña de [AgrosoftBottomBar]. [badge] mayor que 0 muestra el contador. */
data class BottomBarItem(
    val route: String,
    val label: String,
    @DrawableRes val icon: Int,
    val badge: Int = 0,
)

/** Barra inferior de pestañas. Solo recibe las pestañas que el usuario puede ver. */
@Composable
fun AgrosoftBottomBar(
    items: List<BottomBarItem>,
    selectedRoute: String?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    NavigationBar(
        modifier = modifier.height(AgrosoftDimens.BottomBarHeight),
        containerColor = White,
        tonalElevation = AgrosoftDimens.BorderThin,
    ) {
        items.forEach { item ->
            val selected = item.route == selectedRoute
            NavigationBarItem(
                selected = selected,
                onClick = { onSelect(item.route) },
                icon = {
                    BadgedBox(badge = { if (item.badge > 0) Badge { Text(item.badge.toString()) } }) {
                        Icon(
                            painter = painterResource(item.icon),
                            contentDescription = null,
                            modifier = Modifier.size(AgrosoftDimens.IconBottomBar),
                        )
                    }
                },
                label = {
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Green700,
                    selectedTextColor = Green700,
                    indicatorColor = Mint100,
                    unselectedIconColor = Slate500,
                    unselectedTextColor = Slate500,
                ),
            )
        }
    }
}
