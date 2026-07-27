package com.timemate.ai.data.repository

import com.timemate.ai.data.local.dao.StreakDao
import com.timemate.ai.data.local.entity.StreakEntity
import com.timemate.ai.domain.model.Task
import com.timemate.ai.domain.repository.StreakRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

class StreakRepositoryImpl @Inject constructor(
    private val streakDao: StreakDao
) : StreakRepository {

    override fun getStreak(): Flow<StreakEntity?> = streakDao.getStreak()

    override suspend fun recalculateStreak(allTasks: List<Task>) {
        val today = LocalDate.now()
        val todayStr = today.format(DateTimeFormatter.ISO_LOCAL_DATE)

        // Filter tasks that have a valid due date
        val tasksWithDueDate = allTasks.filter { it.dueDate != null }

        // Group tasks by due date
        val tasksByDate = tasksWithDueDate.groupBy { it.dueDate!! }

        // Determine success or failure for each date that has tasks
        // A day is success if completed / total >= 0.8
        val daySuccessMap = tasksByDate.mapValues { (_, dayTasks) ->
            val total = dayTasks.size
            if (total == 0) null else {
                val completed = dayTasks.count { it.completed }
                (completed.toFloat() / total.toFloat()) >= 0.8f
            }
        }.filterValues { it != null }.mapValues { it.value!! }

        // Sort all unique days that have tasks chronologically
        val sortedDaysWithTasks = daySuccessMap.keys.sorted().map { LocalDate.parse(it) }

        // 1. Calculate Longest Streak
        var maxStreak = 0
        var currentRunningStreak = 0
        for (date in sortedDaysWithTasks) {
            val isSuccess = daySuccessMap[date.format(DateTimeFormatter.ISO_LOCAL_DATE)] ?: false
            if (isSuccess) {
                currentRunningStreak++
                if (currentRunningStreak > maxStreak) {
                    maxStreak = currentRunningStreak
                }
            } else {
                currentRunningStreak = 0
            }
        }

        // 2. Calculate Current Streak (working backwards from today)
        var currentStreak = 0
        var checkDate = today

        // If today has tasks, check if today is already successful
        val todayHasTasks = daySuccessMap.containsKey(todayStr)
        val todayIsSuccess = daySuccessMap[todayStr] ?: false

        if (todayHasTasks) {
            if (todayIsSuccess) {
                currentStreak = 1
                checkDate = today.minusDays(1)
            } else {
                // Today has tasks but is not yet successful.
                // It does NOT break the streak yet, so we continue checking backwards starting yesterday.
                currentStreak = 0
                checkDate = today.minusDays(1)
            }
        } else {
            // Today has no tasks. Start checking from yesterday.
            currentStreak = 0
            checkDate = today.minusDays(1)
        }

        // Keep going backwards
        var keepGoing = sortedDaysWithTasks.isNotEmpty()
        while (keepGoing) {
            val dateStr = checkDate.format(DateTimeFormatter.ISO_LOCAL_DATE)
            if (daySuccessMap.containsKey(dateStr)) {
                val isSuccess = daySuccessMap[dateStr] ?: false
                if (isSuccess) {
                    currentStreak++
                    checkDate = checkDate.minusDays(1)
                } else {
                    // Encountered a failed day that had tasks. The streak breaks here.
                    keepGoing = false
                }
            } else {
                // This date had no tasks. We skip it without breaking the streak.
                // To prevent infinite loop if we are past the oldest task, check if checkDate is before the oldest task date
                if (checkDate.isBefore(sortedDaysWithTasks.first())) {
                    keepGoing = false
                } else {
                    checkDate = checkDate.minusDays(1)
                }
            }
        }

        // Fetch existing record to retain longestStreak if it was higher
        val existing = streakDao.getStreak().firstOrNull()
        val finalLongestStreak = maxOf(maxStreak, existing?.longestStreak ?: 0)

        val newStreakRecord = StreakEntity(
            id = 1,
            currentStreak = currentStreak,
            longestStreak = finalLongestStreak,
            lastSuccessfulDay = sortedDaysWithTasks.lastOrNull { daySuccessMap[it.format(DateTimeFormatter.ISO_LOCAL_DATE)] == true }?.format(DateTimeFormatter.ISO_LOCAL_DATE),
            lastCalculatedAt = System.currentTimeMillis()
        )
        streakDao.upsertStreak(newStreakRecord)
    }
}
