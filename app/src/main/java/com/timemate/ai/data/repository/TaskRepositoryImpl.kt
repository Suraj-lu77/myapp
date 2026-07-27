package com.timemate.ai.data.repository

import com.timemate.ai.data.local.dao.TaskDao
import com.timemate.ai.data.local.entity.TaskEntity
import com.timemate.ai.domain.model.Priority
import com.timemate.ai.domain.model.Task
import com.timemate.ai.domain.repository.TaskRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TaskRepositoryImpl @Inject constructor(
    private val taskDao: TaskDao,
) : TaskRepository {
    override fun getAllTasks(): Flow<List<Task>> =
        taskDao.getAllTasks().map { tasks -> tasks.map(TaskEntity::toDomain) }

    override fun getTaskById(taskId: String): Flow<Task?> =
        taskDao.getTaskById(taskId).map { it?.toDomain() }

    override fun getTodaysTasks(todayDate: String): Flow<List<Task>> =
        taskDao.getTodaysTasks(todayDate).map { tasks -> tasks.map(TaskEntity::toDomain) }

    override fun getTasksByPriority(priority: Priority): Flow<List<Task>> =
        taskDao.getTasksByPriority(priority).map { tasks -> tasks.map(TaskEntity::toDomain) }

    override suspend fun insertTask(task: Task) =
        taskDao.insertTask(task.toEntity())

    override suspend fun insertTaskIfNotExists(task: Task) =
        taskDao.insertTaskIfNotExists(task.toEntity())

    override suspend fun updateTask(task: Task) =
        taskDao.updateTask(task.toEntity())

    override suspend fun deleteTask(task: Task) =
        taskDao.deleteTask(task.toEntity())

    override suspend fun getOccurrencesByParentId(parentTaskId: String): List<Task> =
        taskDao.getOccurrencesByParentId(parentTaskId).map(TaskEntity::toDomain)
}

private fun TaskEntity.toDomain(): Task =
    Task(
        id = id,
        title = title,
        description = description,
        category = category,
        priority = priority,
        dueDate = dueDate,
        dueTime = dueTime,
        estimatedDuration = estimatedDuration,
        repeatType = repeatType,
        repeatEndDate = repeatEndDate,
        isTemplate = isTemplate,
        parentTaskId = parentTaskId,
        trackStreak = trackStreak,
        completed = completed,
        createdAt = createdAt,
        reminderAt = reminderAt,
    )

private fun Task.toEntity(): TaskEntity =
    TaskEntity(
        id = id,
        title = title.trim(),
        description = description.trim(),
        category = category.trim(),
        priority = priority,
        dueDate = dueDate,
        dueTime = dueTime,
        estimatedDuration = estimatedDuration,
        repeatType = repeatType,
        repeatEndDate = repeatEndDate,
        isTemplate = isTemplate,
        parentTaskId = parentTaskId,
        trackStreak = trackStreak,
        completed = completed,
        createdAt = createdAt,
        reminderAt = reminderAt,
    )
