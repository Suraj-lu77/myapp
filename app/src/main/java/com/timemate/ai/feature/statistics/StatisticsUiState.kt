package com.timemate.ai.feature.statistics

import androidx.compose.runtime.Immutable

@Immutable
data class StatisticsUiState(
    val title: String = "Statistics",
    val message: String = "Progress insights will be added in a later phase.",
)
