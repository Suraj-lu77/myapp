package com.timemate.ai.di

import android.content.Context
import androidx.room.Room
import com.timemate.ai.data.local.TimeMateDatabase
import com.timemate.ai.data.local.dao.StreakDao
import com.timemate.ai.data.local.dao.TaskDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideTimeMateDatabase(
        @ApplicationContext context: Context,
    ): TimeMateDatabase =
        Room.databaseBuilder(
            context,
            TimeMateDatabase::class.java,
            TimeMateDatabase.DATABASE_NAME,
        )
        // WARNING: fallbackToDestructiveMigration() is a temporary development solution
        // to avoid database migration crashes when the schema changes.
        // TODO: Replace with proper Room migrations (Migration classes) before shipping to production
        // to prevent user data loss.
        .fallbackToDestructiveMigration()
        .build()

    @Provides
    fun provideTaskDao(database: TimeMateDatabase): TaskDao = database.taskDao()

    @Provides
    fun provideStreakDao(database: TimeMateDatabase): StreakDao = database.streakDao()
}
