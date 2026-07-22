package com.timemate.ai.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.timemate.ai.feature.ai.AiPlaceholderRoute
import com.timemate.ai.feature.calendar.CalendarRoute
import com.timemate.ai.feature.home.HomeRoute
import com.timemate.ai.feature.settings.SettingsRoute
import com.timemate.ai.feature.statistics.StatisticsRoute
import com.timemate.ai.feature.tasks.AddEditTaskRoute
import com.timemate.ai.feature.tasks.TasksRoute

@Composable
fun TimeMateNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    startDestination: String = TimeMateDestination.Home.route,
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
    ) {
        composable(TimeMateDestination.Home.route) {
            HomeRoute(
                onAddTaskClick = { navController.navigate("add_edit_task") },
                onViewTaskClick = { taskId -> navController.navigate("add_edit_task?taskId=$taskId") },
            )
        }
        composable(TimeMateDestination.Tasks.route) {
            TasksRoute(
                onAddTaskClick = { navController.navigate("add_edit_task") },
                onEditTaskClick = { taskId -> navController.navigate("add_edit_task?taskId=$taskId") }
            )
        }
        composable(TimeMateDestination.Calendar.route) {
            CalendarRoute()
        }
        composable(TimeMateDestination.Statistics.route) {
            StatisticsRoute()
        }
        composable(TimeMateDestination.Settings.route) {
            SettingsRoute()
        }
        composable(TimeMateDestination.Ai.route) {
            AiPlaceholderRoute()
        }
        composable(
            route = "add_edit_task?taskId={taskId}",
            arguments = listOf(
                navArgument("taskId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getString("taskId")
            AddEditTaskRoute(
                taskId = taskId,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
