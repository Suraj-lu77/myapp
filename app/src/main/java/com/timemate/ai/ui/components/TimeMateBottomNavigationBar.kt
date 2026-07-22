package com.timemate.ai.ui.components

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.timemate.ai.navigation.TimeMateDestination

@Composable
fun TimeMateBottomNavigationBar(
    destinations: List<TimeMateDestination>,
    currentRoute: String?,
    onDestinationClick: (TimeMateDestination) -> Unit,
) {
    NavigationBar {
        destinations.forEach { destination ->
            NavigationBarItem(
                selected = currentRoute == destination.route,
                onClick = { onDestinationClick(destination) },
                icon = {
                    Icon(
                        imageVector = destination.icon,
                        contentDescription = null,
                    )
                },
                label = { Text(text = stringResource(destination.labelResId)) },
            )
        }
    }
}
