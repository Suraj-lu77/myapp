package com.timemate.ai.data.local

import androidx.room.TypeConverter
import com.timemate.ai.domain.model.Priority
import com.timemate.ai.domain.model.RepeatType

class Converters {
    @TypeConverter
    fun fromPriority(priority: Priority): String {
        return priority.name
    }

    @TypeConverter
    fun toPriority(value: String): Priority {
        return try {
            Priority.valueOf(value)
        } catch (e: IllegalArgumentException) {
            Priority.LOW
        }
    }

    @TypeConverter
    fun fromRepeatType(repeatType: RepeatType): String {
        return repeatType.name
    }

    @TypeConverter
    fun toRepeatType(value: String): RepeatType {
        return try {
            RepeatType.valueOf(value)
        } catch (e: IllegalArgumentException) {
            RepeatType.NONE
        }
    }
}
