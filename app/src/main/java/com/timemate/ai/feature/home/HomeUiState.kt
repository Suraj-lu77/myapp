package com.timemate.ai.feature.home

import androidx.compose.runtime.Immutable
import com.timemate.ai.domain.model.Task

@Immutable
data class HomeUiState(
    val isLoading: Boolean = true,
    val greeting: String = "",
    val currentDate: String = "",
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val todayCompletionPercent: Int = 0,
    val todayCompletedCount: Int = 0,
    val todayTotalCount: Int = 0,
    val motivationMessage: String = "",
    val nextUpcomingTask: Task? = null,
    val recentTasks: List<Task> = emptyList(),
    val todaysTasks: List<Task> = emptyList(),
    val remainingMinutes: Int = 0,
    val errorMessage: String? = null,
)
