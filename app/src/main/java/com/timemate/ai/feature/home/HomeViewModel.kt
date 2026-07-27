package com.timemate.ai.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.timemate.ai.data.repository.RecurringTaskManager
import com.timemate.ai.domain.model.Task
import com.timemate.ai.domain.repository.StreakRepository
import com.timemate.ai.domain.repository.TaskRepository
import com.timemate.ai.notification.ReminderScheduler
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
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val taskRepository: TaskRepository,
    private val streakRepository: StreakRepository,
    private val reminderScheduler: ReminderScheduler,
    private val recurringTaskManager: RecurringTaskManager,
) : ViewModel() {

    init {
        // ─── Streak recalculation ──────────────────────────────────────────────
        // IMPORTANT: recalculateStreak() is called here in a SEPARATE coroutine,
        // NOT inside the combine() transformer below.
        //
        // If recalculateStreak() were called inside combine(), it would:
        //   1. Write to the StreakEntity via streakDao.upsertStreak()
        //   2. That write would cause getStreak() to emit a new value
        //   3. getStreak() is one of combine()'s upstream flows
        //   4. combine() fires again → recalculateStreak() again → infinite loop
        //
        // By keeping it here with distinctUntilChanged(), it only reruns when the
        // actual task list content changes, and its DB write never feeds back
        // into this collector's trigger condition.
        viewModelScope.launch {
            taskRepository.getAllTasks()
                .distinctUntilChanged()
                .collect { tasks ->
                    streakRepository.recalculateStreak(tasks)
                }
        }
    }

    val uiState: StateFlow<HomeUiState> = combine(
        taskRepository.getAllTasks(),
        streakRepository.getStreak(),
    ) { allTasks, streakRecord ->
        val today = LocalDate.now()
        val todayStr = today.format(DateTimeFormatter.ISO_LOCAL_DATE)

        // Exclude template tasks from all UI lists — they are configuration rows only
        val visibleTasks = allTasks.filter { !it.isTemplate }

        // Today's tasks (due today, non-template)
        val todaysTasks = visibleTasks.filter { it.dueDate == todayStr }
        val completedTodayCount = todaysTasks.count { it.completed }
        val totalTodayCount = todaysTasks.size
        val completionPercent = if (totalTodayCount > 0) {
            ((completedTodayCount.toFloat() / totalTodayCount.toFloat()) * 100).toInt()
        } else {
            0
        }

        // Remaining work time for today's incomplete tasks
        val remainingMinutes = todaysTasks
            .filter { !it.completed }
            .sumOf { it.estimatedDuration }

        // Next Upcoming Task: First incomplete non-template task due today or in the future
        val nextUpcomingTask = visibleTasks
            .filter { !it.completed && it.dueDate != null }
            .sortedWith { t1, t2 ->
                val d1 = t1.dueDate!!
                val d2 = t2.dueDate!!
                val dateComparison = d1.compareTo(d2)
                if (dateComparison != 0) dateComparison
                else {
                    val time1 = t1.dueTime ?: "23:59"
                    val time2 = t2.dueTime ?: "23:59"
                    time1.compareTo(time2)
                }
            }
            .firstOrNull()

        // Recent Tasks: The 3 most recently created non-template tasks
        val recentTasks = visibleTasks
            .sortedByDescending { it.createdAt }
            .take(3)

        val currentStreak = streakRecord?.currentStreak ?: 0
        val longestStreak = streakRecord?.longestStreak ?: 0

        HomeUiState(
            isLoading = false,
            greeting = buildGreeting(),
            currentDate = today.format(
                DateTimeFormatter.ofPattern("EEEE, MMMM d", Locale.getDefault())
            ),
            currentStreak = currentStreak,
            longestStreak = longestStreak,
            todayCompletionPercent = completionPercent,
            todayCompletedCount = completedTodayCount,
            todayTotalCount = totalTodayCount,
            motivationMessage = buildMotivationMessage(currentStreak, longestStreak),
            nextUpcomingTask = nextUpcomingTask,
            recentTasks = recentTasks,
            todaysTasks = todaysTasks,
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

    fun toggleTaskCompletion(task: Task) {
        viewModelScope.launch {
            val updatedTask = task.copy(completed = !task.completed)
            taskRepository.updateTask(updatedTask)

            if (updatedTask.completed) {
                reminderScheduler.cancelReminder(task.id)
                // If it's a recurring occurrence, schedule the next one
                if (task.parentTaskId != null) {
                    recurringTaskManager.onOccurrenceCompleted(updatedTask)
                }
            } else {
                if (updatedTask.reminderAt != null && updatedTask.reminderAt > System.currentTimeMillis()) {
                    reminderScheduler.scheduleReminder(updatedTask)
                }
            }
        }
    }

    private fun buildGreeting(): String {
        return when (LocalTime.now().hour) {
            in 0..11  -> "Good morning"
            in 12..16 -> "Good afternoon"
            else      -> "Good evening"
        }
    }

    private fun buildMotivationMessage(current: Int, longest: Int): String {
        return when {
            current == 0 -> "💪 Add tasks and start a streak today!"
            current == longest && longest > 0 -> "🎉 New Personal Best! You're unstoppable!"
            current >= 5 -> "🔥 Amazing! Keep going!"
            current >= 3 -> "🚀 You're on a roll!"
            else -> "✨ Keep pushing to beat your record!"
        }
    }
}
