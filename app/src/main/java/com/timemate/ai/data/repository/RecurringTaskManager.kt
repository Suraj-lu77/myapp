package com.timemate.ai.data.repository

import com.timemate.ai.domain.model.Task
import com.timemate.ai.domain.recurring.RecurringTaskScheduler
import com.timemate.ai.domain.repository.TaskRepository
import com.timemate.ai.notification.ReminderScheduler
import java.time.LocalDate
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.firstOrNull

/**
 * Orchestrates recurring task occurrence generation and reminder rescheduling.
 *
 * Called:
 * 1. Once at app startup (via TimeMateApplication) to catch up on any missed occurrences.
 * 2. After a recurring occurrence is completed (via HomeViewModel / TaskViewModel).
 *
 * This class intentionally does NOT subscribe to a Flow or live-update — it runs
 * imperatively to avoid triggering on every ViewModel emission.
 */
@Singleton
class RecurringTaskManager @Inject constructor(
    private val taskRepository: TaskRepository,
    private val reminderScheduler: ReminderScheduler,
) {

    private val hasRunStartup = AtomicBoolean(false)

    /**
     * Scans all template tasks and inserts today's occurrence if scheduled and missing.
     *
     * This is the startup one-shot call. It uses an AtomicBoolean to guarantee it only runs
     * once per application process lifetime, avoiding redundant DB queries and triggers.
     */
    suspend fun ensureOccurrencesExist() {
        if (!hasRunStartup.compareAndSet(false, true)) return

        val allTasks = taskRepository.getAllTasks().firstOrNull() ?: return
        val today = LocalDate.now()
        val newOccurrences = RecurringTaskScheduler.generatePendingOccurrences(allTasks, today)

        for (occurrence in newOccurrences) {
            taskRepository.insertTaskIfNotExists(occurrence)

            // Schedule reminder if the template had one, adjusted to the occurrence's date
            val template = allTasks.firstOrNull { it.id == occurrence.parentTaskId }
            scheduleOccurrenceReminder(occurrence, template)
        }
    }

    /**
     * Called immediately after a recurring occurrence is marked complete.
     *
     * Computes and inserts the next occurrence for the completed task's series,
     * then schedules its reminder if applicable.
     *
     * @param completedTask The occurrence task that was just marked complete.
     */
    suspend fun onOccurrenceCompleted(completedTask: Task) {
        val parentId = completedTask.parentTaskId ?: return  // Not a recurring occurrence
        val allTasks = taskRepository.getAllTasks().firstOrNull() ?: return
        val template = allTasks.firstOrNull { it.id == parentId } ?: return

        val nextDateStr = RecurringTaskScheduler.computeNextOccurrenceDateAfterCompletion(
            completedTask = completedTask,
            template = template,
        ) ?: return  // Past end date or no next date

        val nextDate = java.time.LocalDate.parse(nextDateStr)
        val occurrence = RecurringTaskScheduler.buildOccurrence(template, nextDate)

        taskRepository.insertTaskIfNotExists(occurrence)
        scheduleOccurrenceReminder(occurrence, template)
    }

    // ─── Private ─────────────────────────────────────────────────────────────

    /**
     * Schedules a reminder for an occurrence if the template had a reminder configured.
     *
     * The reminder time offset (minutes before due time) is preserved from the template's
     * original reminderAt vs its dueDate. If no such calculation is possible, no reminder
     * is scheduled.
     */
    private fun scheduleOccurrenceReminder(occurrence: Task, template: Task?) {
        if (template?.reminderAt == null) return
        val templateDueDateStr = template.dueDate ?: return
        val occurrenceDueDateStr = occurrence.dueDate ?: return

        try {
            val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
            val templateDueMs = sdf.parse(templateDueDateStr)?.time ?: return
            val occurrenceDueMs = sdf.parse(occurrenceDueDateStr)?.time ?: return

            // Calculate the offset between template's reminderAt and template's start-of-day
            val offsetMs = template.reminderAt - templateDueMs
            val newReminderAt = occurrenceDueMs + offsetMs

            // Only schedule if still in the future
            if (newReminderAt > System.currentTimeMillis()) {
                val occurrenceWithReminder = occurrence.copy(reminderAt = newReminderAt)
                reminderScheduler.scheduleReminder(occurrenceWithReminder)
            }
        } catch (_: Exception) {
            // Silently ignore reminder scheduling failures — task still inserted
        }
    }
}
