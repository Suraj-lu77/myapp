package com.timemate.ai.domain.repository

import com.timemate.ai.domain.model.Priority
import com.timemate.ai.domain.model.Task
import kotlinx.coroutines.flow.Flow

interface TaskRepository {
    fun getAllTasks(): Flow<List<Task>>

    fun getTaskById(taskId: String): Flow<Task?>

    fun getTodaysTasks(todayDate: String): Flow<List<Task>>

    fun getFocusTask(): Flow<Task?>

    fun getTasksByPriority(priority: Priority): Flow<List<Task>>

    suspend fun insertTask(task: Task)

    suspend fun updateTask(task: Task)

    suspend fun deleteTask(task: Task)

    suspend fun clearFocusFromOtherTasks(excludeTaskId: String)
}
