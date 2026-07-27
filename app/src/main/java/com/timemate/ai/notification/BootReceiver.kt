package com.timemate.ai.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.timemate.ai.data.local.TimeMateDatabase
import com.timemate.ai.data.local.entity.TaskEntity
import com.timemate.ai.domain.model.Task
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class BootReceiver : BroadcastReceiver() {

    @Inject
    lateinit var database: TimeMateDatabase

    @Inject
    lateinit var scheduler: ReminderScheduler

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        if (action == Intent.ACTION_BOOT_COMPLETED || action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            val pendingResult = goAsync()

            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val taskDao = database.taskDao()
                    val tasks = taskDao.getAllTasks().firstOrNull()
                    if (tasks != null) {
                        val now = System.currentTimeMillis()
                        tasks.forEach { taskEntity ->
                            val reminder = taskEntity.reminderAt
                            if (!taskEntity.completed && reminder != null && reminder > now) {
                                scheduler.scheduleReminder(taskEntity.toDomainModel())
                            }
                        }
                    }
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}

private fun TaskEntity.toDomainModel(): Task =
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
