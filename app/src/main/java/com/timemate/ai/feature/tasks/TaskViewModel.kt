package com.timemate.ai.feature.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.timemate.ai.domain.model.Priority
import com.timemate.ai.domain.model.Task
import com.timemate.ai.domain.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class TaskViewModel @Inject constructor(
    private val taskRepository: TaskRepository,
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedFilter = MutableStateFlow(TaskFilter.ALL)
    private val _selectedSort = MutableStateFlow(TaskSort.NEWEST)

    val uiState: StateFlow<TaskUiState> = combine(
        taskRepository.getAllTasks(),
        _searchQuery,
        _selectedFilter,
        _selectedSort
    ) { allTasks, query, filter, sort ->
        // 1. Filter by Search Query
        var filteredTasks = if (query.isBlank()) {
            allTasks
        } else {
            allTasks.filter { it.title.contains(query, ignoreCase = true) }
        }

        // 2. Filter by Category / Status / Priority
        filteredTasks = when (filter) {
            TaskFilter.ALL -> filteredTasks
            TaskFilter.PENDING -> filteredTasks.filter { !it.completed }
            TaskFilter.COMPLETED -> filteredTasks.filter { it.completed }
            TaskFilter.HIGH_PRIORITY -> filteredTasks.filter { it.priority == Priority.HIGH }
            TaskFilter.MEDIUM_PRIORITY -> filteredTasks.filter { it.priority == Priority.MEDIUM }
            TaskFilter.LOW_PRIORITY -> filteredTasks.filter { it.priority == Priority.LOW }
        }

        // 3. Sort
        val sortedTasks = when (sort) {
            TaskSort.NEWEST -> filteredTasks.sortedByDescending { it.createdAt }
            TaskSort.OLDEST -> filteredTasks.sortedBy { it.createdAt }
            TaskSort.PRIORITY -> filteredTasks.sortedByDescending { it.priority }
            TaskSort.DUE_DATE -> filteredTasks.sortedWith { t1, t2 ->
                val d1 = t1.dueDate
                val d2 = t2.dueDate
                if (d1 == null && d2 == null) 0
                else if (d1 == null) 1
                else if (d2 == null) -1
                else {
                    val dateComparison = d1.compareTo(d2)
                    if (dateComparison != 0) dateComparison
                    else {
                        val time1 = t1.dueTime ?: ""
                        val time2 = t2.dueTime ?: ""
                        time1.compareTo(time2)
                    }
                }
            }
        }

        TaskUiState(
            tasks = sortedTasks,
            isLoading = false,
            searchQuery = query,
            selectedFilter = filter,
            selectedSort = sort,
        )
    }.catch { error ->
        emit(
            TaskUiState(
                isLoading = false,
                errorMessage = error.message ?: "Unable to load tasks.",
            )
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TaskUiState(),
    )

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onFilterSelect(filter: TaskFilter) {
        _selectedFilter.value = filter
    }

    fun onSortSelect(sort: TaskSort) {
        _selectedSort.value = sort
    }

    fun toggleTaskCompletion(task: Task) {
        viewModelScope.launch {
            taskRepository.updateTask(task.copy(completed = !task.completed))
        }
    }

    fun toggleTaskFocus(task: Task) {
        viewModelScope.launch {
            val newFocus = !task.focusTask
            if (newFocus) {
                taskRepository.clearFocusFromOtherTasks(task.id)
            }
            taskRepository.updateTask(task.copy(focusTask = newFocus))
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            taskRepository.deleteTask(task)
        }
    }
}
