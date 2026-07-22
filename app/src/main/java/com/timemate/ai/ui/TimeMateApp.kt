package com.timemate.ai.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.timemate.ai.navigation.TimeMateDestination
import com.timemate.ai.navigation.TimeMateNavGraph
import com.timemate.ai.ui.components.TimeMateBottomNavigationBar

@Composable
fun TimeMateApp(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val destinations = TimeMateDestination.entries.toList()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: TimeMateDestination.Home.route

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            TimeMateBottomNavigationBar(
                destinations = destinations,
                currentRoute = currentRoute,
                onDestinationClick = { destination ->
                    if (currentRoute != destination.route) {
                        navController.navigate(destination.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
            )
        },
    ) { innerPadding ->
        TimeMateNavGraph(
            navController = navController,
            modifier = Modifier.padding(innerPadding),
        )
    }
}
