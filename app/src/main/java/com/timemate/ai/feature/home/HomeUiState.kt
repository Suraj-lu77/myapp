package com.timemate.ai.feature.home

import androidx.compose.runtime.Immutable
import com.timemate.ai.domain.model.Task

@Immutable
data class HomeUiState(
    val isLoading: Boolean = true,
    val greeting: String = "",
    val currentDate: String = "",
    val focusTask: Task? = null,
    val todaysTasks: List<Task> = emptyList(),
    val completedTodayCount: Int = 0,
    val totalTodayCount: Int = 0,
    val remainingMinutes: Int = 0,
    val errorMessage: String? = null,
)
