package com.timemate.ai.ui.components

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.timemate.ai.navigation.TimeMateDestination

private val navDestinations = listOf(
    TimeMateDestination.Home,
    TimeMateDestination.Tasks,
)

@Composable
fun TimeMateBottomNavigationBar(
    currentRoute: String?,
    onDestinationClick: (TimeMateDestination) -> Unit,
) {
    NavigationBar {
        navDestinations.forEach { destination ->
            val selected = currentRoute == destination.route
            NavigationBarItem(
                selected = selected,
                onClick = { onDestinationClick(destination) },
                icon = {
                    Icon(
                        imageVector = destination.icon,
                        contentDescription = stringResource(destination.labelResId),
                    )
                },
                label = {
                    Text(
                        text = stringResource(destination.labelResId),
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    )
                },
                alwaysShowLabel = true,
            )
        }
    }
}
