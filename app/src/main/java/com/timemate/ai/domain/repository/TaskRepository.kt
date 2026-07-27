package com.timemate.ai.domain.repository

import com.timemate.ai.domain.model.Priority
import com.timemate.ai.domain.model.Task
import kotlinx.coroutines.flow.Flow

interface TaskRepository {
    fun getAllTasks(): Flow<List<Task>>

    fun getTaskById(taskId: String): Flow<Task?>

    fun getTodaysTasks(todayDate: String): Flow<List<Task>>

    fun getTasksByPriority(priority: Priority): Flow<List<Task>>

    suspend fun insertTask(task: Task)

    /** Inserts the task only if no row with the same ID exists. Safe for idempotent occurrence generation. */
    suspend fun insertTaskIfNotExists(task: Task)

    suspend fun updateTask(task: Task)

    suspend fun deleteTask(task: Task)

    /** Returns all occurrence tasks that belong to the given template task ID. */
    suspend fun getOccurrencesByParentId(parentTaskId: String): List<Task>
}
