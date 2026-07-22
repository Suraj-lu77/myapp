package com.timemate.ai.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.QueryStats
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import com.timemate.ai.R

enum class TimeMateDestination(
    val route: String,
    @StringRes val labelResId: Int,
    val icon: ImageVector,
) {
    Home(
        route = "home",
        labelResId = R.string.destination_home,
        icon = Icons.Outlined.Home,
    ),
    Tasks(
        route = "tasks",
        labelResId = R.string.destination_tasks,
        icon = Icons.Outlined.CheckCircle,
    ),
    Calendar(
        route = "calendar",
        labelResId = R.string.destination_calendar,
        icon = Icons.Outlined.CalendarMonth,
    ),
    Statistics(
        route = "statistics",
        labelResId = R.string.destination_statistics,
        icon = Icons.Outlined.QueryStats,
    ),
    Settings(
        route = "settings",
        labelResId = R.string.destination_settings,
        icon = Icons.Outlined.Settings,
    ),
    Ai(
        route = "ai",
        labelResId = R.string.destination_ai,
        icon = Icons.Outlined.AutoAwesome,
    ),
}
