package com.timemate.ai.feature.statistics

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.QueryStats
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.timemate.ai.ui.components.TimeMatePlaceholderScreen

@Composable
fun StatisticsRoute(
    viewModel: StatisticsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    StatisticsScreen(uiState = uiState)
}

@Composable
fun StatisticsScreen(uiState: StatisticsUiState) {
    TimeMatePlaceholderScreen(
        title = uiState.title,
        message = uiState.message,
        icon = Icons.Outlined.QueryStats,
    )
}
