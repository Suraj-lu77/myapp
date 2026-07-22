package com.timemate.ai.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.timemate.ai.domain.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val taskRepository: TaskRepository,
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        taskRepository.getAllTasks(),
        taskRepository.getFocusTask(),
    ) { allTasks, focusTask ->
        val today = LocalDate.now()
        val todayString = today.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))

        val todaysTasks = allTasks
            .filter { it.dueDate == todayString }
            .sortedWith(compareBy(nullsLast()) { it.dueTime })
            .take(3)

        val completedToday = todaysTasks.count { it.completed }
        val totalToday = todaysTasks.size

        // Sum remaining estimated minutes from incomplete tasks due today
        val remainingMinutes = todaysTasks
            .filter { !it.completed }
            .sumOf { it.estimatedDuration }

        HomeUiState(
            isLoading = false,
            greeting = buildGreeting(),
            currentDate = today.format(
                DateTimeFormatter.ofPattern("EEEE, MMMM d", Locale.getDefault())
            ),
            focusTask = focusTask,
            todaysTasks = todaysTasks,
            completedTodayCount = completedToday,
            totalTodayCount = totalToday,
            remainingMinutes = remainingMinutes,
        )
    }.catch { error ->
        emit(
            HomeUiState(
                isLoading = false,
                errorMessage = error.message ?: "Unable to load dashboard.",
            )
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(),
    )

    private fun buildGreeting(): String {
        return when (LocalTime.now().hour) {
            in 0..11  -> "Good morning"
            in 12..16 -> "Good afternoon"
            else       -> "Good evening"
        }
    }
}
