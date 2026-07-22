package com.timemate.ai.feature.calendar

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.timemate.ai.ui.components.TimeMatePlaceholderScreen

@Composable
fun CalendarRoute(
    viewModel: CalendarViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    CalendarScreen(uiState = uiState)
}

@Composable
fun CalendarScreen(uiState: CalendarUiState) {
    TimeMatePlaceholderScreen(
        title = uiState.title,
        message = uiState.message,
        icon = Icons.Outlined.CalendarMonth,
    )
}
