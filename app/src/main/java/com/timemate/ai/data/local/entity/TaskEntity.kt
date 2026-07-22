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
    val focusTask: Boolean,
    val dueDate: String?,
    val dueTime: String?,
    val estimatedDuration: Int,
    val repeatType: RepeatType,
    val trackStreak: Boolean,
    val completed: Boolean,
    val createdAt: Long,
    val reminderEnabled: Boolean,
)
