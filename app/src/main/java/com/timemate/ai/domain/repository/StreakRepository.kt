package com.timemate.ai.domain.repository

import com.timemate.ai.data.local.entity.StreakEntity
import com.timemate.ai.domain.model.Task
import kotlinx.coroutines.flow.Flow

interface StreakRepository {
    fun getStreak(): Flow<StreakEntity?>
    suspend fun recalculateStreak(allTasks: List<Task>)
}
