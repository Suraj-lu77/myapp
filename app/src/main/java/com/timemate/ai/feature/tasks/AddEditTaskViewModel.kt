package com.timemate.ai.feature.tasks

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.timemate.ai.domain.model.Priority
import com.timemate.ai.domain.model.RepeatType
import com.timemate.ai.domain.model.Task
import com.timemate.ai.domain.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

@HiltViewModel
class AddEditTaskViewModel @Inject constructor(
    private val taskRepository: TaskRepository,
) : ViewModel() {

    var title by mutableStateOf("")
        private set

    var description by mutableStateOf("")
        private set

    var category by mutableStateOf("")
        private set

    var priority by mutableStateOf(Priority.MEDIUM)
        private set

    var estimatedDuration by mutableStateOf("")
        private set

    var dueDate by mutableStateOf<String?>(null)
        private set

    var dueTime by mutableStateOf<String?>(null)
        private set

    var repeatType by mutableStateOf(RepeatType.NONE)
        private set

    var reminderEnabled by mutableStateOf(false)
        private set

    var trackStreak by mutableStateOf(false)
        private set

    var focusTask by mutableStateOf(false)
        private set

    var isEditMode by mutableStateOf(false)
        private set

    var titleError by mutableStateOf<String?>(null)
        private set

    private var currentTaskId: String? = null
    private var isCompleted: Boolean = false
    private var createdAt: Long = System.currentTimeMillis()

    private val _eventFlow = MutableSharedFlow<UiEvent>()
    val eventFlow = _eventFlow.asSharedFlow()

    sealed interface UiEvent {
        object SaveSuccess : UiEvent
        data class ShowError(val message: String) : UiEvent
    }

    fun loadTask(taskId: String?) {
        if (taskId == null) return
        currentTaskId = taskId
        isEditMode = true
        viewModelScope.launch {
            val task = taskRepository.getTaskById(taskId).firstOrNull()
            if (task != null) {
                title = task.title
                description = task.description
                category = task.category
                priority = task.priority
                estimatedDuration = if (task.estimatedDuration > 0) task.estimatedDuration.toString() else ""
                dueDate = task.dueDate
                dueTime = task.dueTime
                repeatType = task.repeatType
                reminderEnabled = task.reminderEnabled
                trackStreak = task.trackStreak
                focusTask = task.focusTask
                isCompleted = task.completed
                createdAt = task.createdAt
            }
        }
    }

    fun onTitleChange(newTitle: String) {
        title = newTitle
        if (newTitle.isNotBlank()) {
            titleError = null
        }
    }

    fun onDescriptionChange(newDescription: String) {
        description = newDescription
    }

    fun onCategoryChange(newCategory: String) {
        category = newCategory
    }

    fun onPriorityChange(newPriority: Priority) {
        priority = newPriority
    }

    fun onEstimatedDurationChange(newDuration: String) {
        // Only allow numeric input
        if (newDuration.all { it.isDigit() }) {
            estimatedDuration = newDuration
        }
    }

    fun onDueDateChange(newDate: String?) {
        dueDate = newDate
    }

    fun onDueTimeChange(newTime: String?) {
        dueTime = newTime
    }

    fun onRepeatTypeChange(newRepeat: RepeatType) {
        repeatType = newRepeat
    }

    fun onReminderToggle(newVal: Boolean) {
        reminderEnabled = newVal
    }

    fun onTrackStreakToggle(newVal: Boolean) {
        trackStreak = newVal
    }

    fun onFocusTaskToggle(newVal: Boolean) {
        focusTask = newVal
    }

    fun saveTask() {
        if (title.isBlank()) {
            titleError = "Title cannot be empty"
            return
        }

        viewModelScope.launch {
            try {
                val taskId = currentTaskId ?: UUID.randomUUID().toString()
                val durationInt = estimatedDuration.toIntOrNull() ?: 0

                val task = Task(
                    id = taskId,
                    title = title.trim(),
                    description = description.trim(),
                    category = category.trim(),
                    priority = priority,
                    focusTask = focusTask,
                    dueDate = dueDate,
                    dueTime = dueTime,
                    estimatedDuration = durationInt,
                    repeatType = repeatType,
                    trackStreak = trackStreak,
                    completed = isCompleted,
                    createdAt = if (isEditMode) createdAt else System.currentTimeMillis(),
                    reminderEnabled = reminderEnabled,
                )

                if (focusTask) {
                    taskRepository.clearFocusFromOtherTasks(taskId)
                }

                if (isEditMode) {
                    taskRepository.updateTask(task)
                } else {
                    taskRepository.insertTask(task)
                }

                _eventFlow.emit(UiEvent.SaveSuccess)
            } catch (e: Exception) {
                _eventFlow.emit(UiEvent.ShowError(e.message ?: "Could not save task"))
            }
        }
    }
}
