package com.timemate.ai.domain.model

enum class Priority {
    LOW, MEDIUM, HIGH
}

enum class RepeatType {
    NONE, DAILY, WEEKLY, MONTHLY
}

data class Task(
    val id: String,
    val title: String,
    val description: String,
    val category: String,
    val priority: Priority,
    val dueDate: String?,
    val dueTime: String?,
    val estimatedDuration: Int,
    val repeatType: RepeatType,
    val repeatEndDate: String?,       // ISO date: last day to generate occurrences (null = no end)
    val isTemplate: Boolean,          // true = master recurring task; never shown in UI task lists
    val parentTaskId: String?,        // null for templates & one-off tasks; templateId for occurrences
    val trackStreak: Boolean,
    val completed: Boolean,
    val createdAt: Long,
    val reminderAt: Long?,
)
