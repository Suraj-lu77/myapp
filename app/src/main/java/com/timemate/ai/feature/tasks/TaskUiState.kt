package com.timemate.ai.feature.tasks

import androidx.compose.runtime.Immutable
import com.timemate.ai.domain.model.Task

@Immutable
data class TaskUiState(
    val tasks: List<Task> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val searchQuery: String = "",
    val selectedFilter: TaskFilter = TaskFilter.ALL,
    val selectedSort: TaskSort = TaskSort.NEWEST,
)

enum class TaskFilter {
    ALL, PENDING, COMPLETED, HIGH_PRIORITY, MEDIUM_PRIORITY, LOW_PRIORITY
}

enum class TaskSort {
    DUE_DATE, PRIORITY, NEWEST, OLDEST
}
