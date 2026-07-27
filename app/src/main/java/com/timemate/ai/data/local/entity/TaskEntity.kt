package com.timemate.ai.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.timemate.ai.domain.model.Priority
import com.timemate.ai.domain.model.RepeatType

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val category: String,
    val priority: Priority,
    val dueDate: String?,
    val dueTime: String?,
    val estimatedDuration: Int,
    val repeatType: RepeatType,
    val repeatEndDate: String?,   // ISO date: last day occurrences are generated
    val isTemplate: Boolean,      // true = master recurring task; never shown in UI task lists
    val parentTaskId: String?,    // null for templates & one-off tasks; templateId for occurrences
    val trackStreak: Boolean,
    val completed: Boolean,
    val createdAt: Long,
    val reminderAt: Long?,
)
