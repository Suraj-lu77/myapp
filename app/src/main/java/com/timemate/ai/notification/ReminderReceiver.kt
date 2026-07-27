package com.timemate.ai.notification

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.net.Uri
import androidx.core.app.NotificationCompat
import com.timemate.ai.MainActivity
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
class ReminderReceiver : BroadcastReceiver() {

    @Inject
    lateinit var database: TimeMateDatabase

    @Inject
    lateinit var scheduler: ReminderScheduler

    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getStringExtra("TASK_ID") ?: return
        val taskTitle = intent.getStringExtra("TASK_TITLE") ?: "Task Reminder"
        val action = intent.action

        if (action == "ACTION_SNOOZE") {
            snoozeTask(context, taskId, taskTitle)
            return
        }

        if (action == "ACTION_COMPLETE") {
            completeTask(context, taskId)
            return
        }

        // Show reminder notification
        showNotification(context, taskId, taskTitle)
    }

    private fun showNotification(context: Context, taskId: String, taskTitle: String) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Tap action: Deep Link to Task Edit Screen
        val clickIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("timemate://task/$taskId"),
            context,
            MainActivity::class.java
        ).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val clickPendingIntent = PendingIntent.getActivity(
            context,
            taskId.hashCode(),
            clickIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Action action: Snooze (10 mins)
        val snoozeIntent = Intent(context, ReminderReceiver::class.java).apply {
            action = "ACTION_SNOOZE"
            putExtra("TASK_ID", taskId)
            putExtra("TASK_TITLE", taskTitle)
        }
        val snoozePendingIntent = PendingIntent.getBroadcast(
            context,
            taskId.hashCode() + 1,
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Action action: Mark as Complete
        val completeIntent = Intent(context, ReminderReceiver::class.java).apply {
            action = "ACTION_COMPLETE"
            putExtra("TASK_ID", taskId)
        }
        val completePendingIntent = PendingIntent.getBroadcast(
            context,
            taskId.hashCode() + 2,
            completeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val soundUri = Uri.parse(ContentResolver.SCHEME_ANDROID_RESOURCE + "://" + context.packageName + "/raw/reminder_sound")

        val builder = NotificationCompat.Builder(context, "task_reminders")
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("Task Reminder")
            .setContentText(taskTitle)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(clickPendingIntent)
            .setAutoCancel(true)
            .setSound(soundUri)
            .setVibrate(longArrayOf(0, 250, 250, 250))
            .addAction(android.R.drawable.ic_menu_recent_history, "Snooze (10m)", snoozePendingIntent)
            .addAction(android.R.drawable.ic_menu_save, "Complete", completePendingIntent)

        notificationManager.notify(taskId.hashCode(), builder.build())
    }

    private fun snoozeTask(context: Context, taskId: String, taskTitle: String) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.cancel(taskId.hashCode())

        val tenMinutesFuture = System.currentTimeMillis() + 10 * 60 * 1000
        val pendingIntentScope = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val taskDao = database.taskDao()
                val taskEntity = taskDao.getTaskById(taskId).firstOrNull()
                if (taskEntity != null) {
                    val updated = taskEntity.copy(reminderAt = tenMinutesFuture)
                    taskDao.updateTask(updated)
                    scheduler.scheduleReminder(updated.toDomainModel())
                }
            } finally {
                pendingIntentScope.finish()
            }
        }
    }

    private fun completeTask(context: Context, taskId: String) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.cancel(taskId.hashCode())

        val pendingIntentScope = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val taskDao = database.taskDao()
                val taskEntity = taskDao.getTaskById(taskId).firstOrNull()
                if (taskEntity != null) {
                    val updated = taskEntity.copy(completed = true, reminderAt = null)
                    taskDao.updateTask(updated)
                    scheduler.cancelReminder(taskId)
                }
            } finally {
                pendingIntentScope.finish()
            }
        }
    }
}

// Inline helper mapper for standard entity conversion inside background processes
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
