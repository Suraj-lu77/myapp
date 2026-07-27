package com.timemate.ai.domain.recurring

import com.timemate.ai.domain.model.RepeatType
import com.timemate.ai.domain.model.Task
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Pure Kotlin domain logic for recurring task occurrence generation.
 *
 * This object has zero Android dependencies and can be unit-tested in isolation.
 *
 * Terminology:
 * - Template task: isTemplate == true. Defines the recurrence configuration.
 * - Occurrence:    isTemplate == false, parentTaskId != null. A concrete day-to-day task.
 */
object RecurringTaskScheduler {

    private val isoFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    /**
     * Given the full list of tasks in the database, returns AT MOST ONE new occurrence per
     * template — the occurrence for [today] — if all of the following are true:
     *
     * 1. The template's start date is on or before today.
     * 2. Today is on or before the template's repeatEndDate (if set).
     * 3. Today falls on a scheduled day for the repeat type (daily = always;
     *    weekly = same weekday as start; monthly = same day-of-month as start).
     * 4. No occurrence with the deterministic ID "${templateId}_${today}" already exists.
     *
     * Deliberately generates ONLY today's occurrence — never a batch of historical
     * catch-up rows. Historical occurrences are not needed for the UI and bulk inserts
     * would trigger a cascade of Flow emissions causing memory pressure.
     *
     * @param allTasks  Complete snapshot of the database (templates + occurrences).
     * @param today     The date to check. Pass [LocalDate.now()].
     * @return          List of new occurrence tasks to insert (0 or 1 per template).
     */
    fun generatePendingOccurrences(allTasks: List<Task>, today: LocalDate): List<Task> {
        val templates = allTasks.filter { it.isTemplate && it.repeatType != RepeatType.NONE }
        if (templates.isEmpty()) return emptyList()

        // Build a set of already-existing IDs for O(1) duplicate check
        val existingIds = allTasks.mapTo(mutableSetOf()) { it.id }

        val result = mutableListOf<Task>()
        val todayStr = today.format(isoFormatter)

        for (template in templates) {
            val startDate = template.dueDate?.let { LocalDate.parse(it, isoFormatter) }
                ?: continue  // Template has no start date — skip

            // Don't generate before the series starts
            if (today.isBefore(startDate)) continue

            // Don't generate after the series ends
            val endDate = template.repeatEndDate?.let { LocalDate.parse(it, isoFormatter) }
            if (endDate != null && today.isAfter(endDate)) continue

            // For weekly/monthly: only generate if today matches the scheduled day
            if (!isScheduledForDate(template.repeatType, startDate, today)) continue

            // Only insert if today's occurrence doesn't already exist
            val todayOccurrenceId = "${template.id}_${todayStr}"
            if (todayOccurrenceId in existingIds) continue

            result += buildOccurrence(template, today)
        }
        return result
    }

    /**
     * Computes the single next occurrence date after a completed occurrence,
     * for use in the post-completion scheduling flow.
     *
     * @param completedTask The just-completed occurrence.
     * @param template      The master template task.
     * @return              ISO date string of the next occurrence, or null if past end date.
     */
    fun computeNextOccurrenceDateAfterCompletion(completedTask: Task, template: Task): String? {
        val baseDateStr = completedTask.dueDate ?: return null
        val baseDate = LocalDate.parse(baseDateStr, isoFormatter)
        val nextDate = computeNextDate(baseDate, template.repeatType) ?: return null
        val endDate = template.repeatEndDate?.let { LocalDate.parse(it, isoFormatter) }
        if (endDate != null && nextDate.isAfter(endDate)) return null
        return nextDate.format(isoFormatter)
    }

    /**
     * Builds a new occurrence [Task] from a template for the given [dueDate].
     *
     * The occurrence inherits all properties from the template except:
     * - id             = deterministic "${templateId}_${dueDate}"
     * - isTemplate     = false
     * - parentTaskId   = template.id
     * - completed      = false
     * - createdAt      = now
     * - reminderAt     = null (re-scheduled separately by RecurringTaskManager)
     */
    fun buildOccurrence(template: Task, dueDate: LocalDate): Task {
        val dueDateStr = dueDate.format(isoFormatter)
        return template.copy(
            id = "${template.id}_${dueDateStr}",
            dueDate = dueDateStr,
            isTemplate = false,
            parentTaskId = template.id,
            completed = false,
            createdAt = System.currentTimeMillis(),
            reminderAt = null,
        )
    }

    // ─── Private Helpers ─────────────────────────────────────────────────────

    /**
     * Returns true if [date] is a valid scheduled day for the given [repeatType],
     * starting from [startDate].
     *
     * - DAILY:   always true
     * - WEEKLY:  true when date falls on the same day of the week as startDate
     * - MONTHLY: true when date falls on the same day of the month as startDate
     */
    private fun isScheduledForDate(
        repeatType: RepeatType,
        startDate: LocalDate,
        date: LocalDate,
    ): Boolean = when (repeatType) {
        RepeatType.DAILY   -> true
        RepeatType.WEEKLY  -> startDate.dayOfWeek == date.dayOfWeek
        RepeatType.MONTHLY -> startDate.dayOfMonth == date.dayOfMonth
        RepeatType.NONE    -> false
    }

    /** Always advances the date — never returns the same or an earlier date. */
    private fun computeNextDate(after: LocalDate, repeatType: RepeatType): LocalDate? =
        when (repeatType) {
            RepeatType.DAILY   -> after.plusDays(1)
            RepeatType.WEEKLY  -> after.plusWeeks(1)
            RepeatType.MONTHLY -> after.plusMonths(1)
            RepeatType.NONE    -> null
        }
}
