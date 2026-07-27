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
import com.timemate.ai.notification.ReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

@HiltViewModel
class AddEditTaskViewModel @Inject constructor(
    private val taskRepository: TaskRepository,
    private val reminderScheduler: ReminderScheduler,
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

    /** End date for recurring tasks. Null means the series never ends (until manually deleted). */
    var repeatEndDate by mutableStateOf<String?>(null)
        private set

    var reminderEnabled by mutableStateOf(false)
        private set

    var reminderDate by mutableStateOf<String?>(null)
        private set

    var reminderTime by mutableStateOf<String?>(null)
        private set

    var trackStreak by mutableStateOf(false)
        private set

    var isEditMode by mutableStateOf(false)
        private set

    var titleError by mutableStateOf<String?>(null)
        private set

    var reminderError by mutableStateOf<String?>(null)
        private set

    private var currentTaskId: String? = null
    private var isCompleted: Boolean = false
    private var createdAt: Long = System.currentTimeMillis()
    private var existingIsTemplate: Boolean = false
    private var existingParentTaskId: String? = null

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
                repeatEndDate = task.repeatEndDate
                trackStreak = task.trackStreak
                isCompleted = task.completed
                createdAt = task.createdAt
                existingIsTemplate = task.isTemplate
                existingParentTaskId = task.parentTaskId

                val remAt = task.reminderAt
                if (remAt != null) {
                    reminderEnabled = true
                    val sdfDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    val sdfTime = SimpleDateFormat("HH:mm", Locale.getDefault())
                    val dateObj = Date(remAt)
                    reminderDate = sdfDate.format(dateObj)
                    reminderTime = sdfTime.format(dateObj)
                } else {
                    reminderEnabled = false
                    reminderDate = null
                    reminderTime = null
                }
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
        // Clear repeat end date when switching back to NONE
        if (newRepeat == RepeatType.NONE) {
            repeatEndDate = null
        }
    }

    fun onRepeatEndDateChange(newDate: String?) {
        repeatEndDate = newDate
    }

    fun onReminderToggle(newVal: Boolean) {
        reminderEnabled = newVal
        if (newVal) {
            // Set defaults to current date and time if empty
            val cal = Calendar.getInstance()
            val sdfDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val sdfTime = SimpleDateFormat("HH:mm", Locale.getDefault())
            if (reminderDate == null) {
                reminderDate = sdfDate.format(cal.time)
            }
            if (reminderTime == null) {
                // Default to +30 minutes in future to prevent past reminder error initially
                cal.add(Calendar.MINUTE, 30)
                reminderTime = sdfTime.format(cal.time)
            }
        } else {
            reminderError = null
        }
    }

    fun onReminderDateChange(newDate: String?) {
        reminderDate = newDate
        validateReminder()
    }

    fun onReminderTimeChange(newTime: String?) {
        reminderTime = newTime
        validateReminder()
    }

    fun onTrackStreakToggle(newVal: Boolean) {
        trackStreak = newVal
    }

    private fun validateReminder(): Long? {
        if (!reminderEnabled) {
            reminderError = null
            return null
        }
        val rDate = reminderDate
        val rTime = reminderTime
        if (rDate == null || rTime == null) {
            reminderError = "Please select reminder date and time"
            return null
        }
        try {
            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
            val dateObj = sdf.parse("$rDate $rTime")
            if (dateObj != null) {
                if (dateObj.time <= System.currentTimeMillis()) {
                    reminderError = "Reminder cannot be set in the past"
                    return null
                }
                reminderError = null
                return dateObj.time
            }
        } catch (e: Exception) {
            reminderError = "Invalid date or time format"
        }
        return null
    }

    fun saveTask() {
        if (title.isBlank()) {
            titleError = "Title cannot be empty"
            return
        }

        val parsedReminderAt = validateReminder()
        if (reminderEnabled && parsedReminderAt == null) {
            return // Prevent saving if reminder validation failed
        }

        viewModelScope.launch {
            try {
                val taskId = currentTaskId ?: UUID.randomUUID().toString()
                val durationInt = estimatedDuration.toIntOrNull() ?: 0

                // A task is a template when it has a repeat type and is not already an occurrence
                val taskIsTemplate = repeatType != RepeatType.NONE && existingParentTaskId == null

                val task = Task(
                    id = taskId,
                    title = title.trim(),
                    description = description.trim(),
                    category = category.trim(),
                    priority = priority,
                    dueDate = dueDate,
                    dueTime = dueTime,
                    estimatedDuration = durationInt,
                    repeatType = repeatType,
                    repeatEndDate = if (taskIsTemplate) repeatEndDate else null,
                    isTemplate = taskIsTemplate,
                    parentTaskId = existingParentTaskId,
                    trackStreak = trackStreak,
                    completed = isCompleted,
                    createdAt = if (isEditMode) createdAt else System.currentTimeMillis(),
                    reminderAt = parsedReminderAt,
                )

                if (isEditMode) {
                    taskRepository.updateTask(task)
                } else {
                    taskRepository.insertTask(task)
                }

                // Handle system reminder alarms setup
                if (task.reminderAt != null && !task.completed) {
                    reminderScheduler.scheduleReminder(task)
                } else {
                    reminderScheduler.cancelReminder(task.id)
                }

                _eventFlow.emit(UiEvent.SaveSuccess)
            } catch (e: Exception) {
                _eventFlow.emit(UiEvent.ShowError(e.message ?: "Could not save task"))
            }
        }
    }
}
