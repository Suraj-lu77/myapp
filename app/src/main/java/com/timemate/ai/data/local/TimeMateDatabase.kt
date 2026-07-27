package com.timemate.ai.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.timemate.ai.data.local.dao.TaskDao
import com.timemate.ai.data.local.entity.TaskEntity

import com.timemate.ai.data.local.dao.StreakDao
import com.timemate.ai.data.local.entity.StreakEntity

@Database(
    entities = [TaskEntity::class, StreakEntity::class],
    version = 4,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class TimeMateDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun streakDao(): StreakDao

    companion object {
        const val DATABASE_NAME = "timemate.db"
    }
}
