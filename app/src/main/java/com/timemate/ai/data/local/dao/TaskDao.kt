package com.timemate.ai.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.timemate.ai.data.local.entity.TaskEntity
import com.timemate.ai.domain.model.Priority
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity)

    /** Inserts only if no row with the same primary key exists. Used for idempotent occurrence insertion. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTaskIfNotExists(task: TaskEntity)

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Delete
    suspend fun deleteTask(task: TaskEntity)

    @Query("SELECT * FROM tasks ORDER BY createdAt DESC")
    fun getAllTasks(): Flow<List<TaskEntity>>

    @Query(
        """
        SELECT * FROM tasks
        WHERE id = :taskId
        LIMIT 1
        """
    )
    fun getTaskById(taskId: String): Flow<TaskEntity?>

    @Query(
        """
        SELECT * FROM tasks
        WHERE dueDate = :todayDate
        ORDER BY dueTime ASC, createdAt DESC
        """,
    )
    fun getTodaysTasks(todayDate: String): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE priority = :priority ORDER BY dueDate ASC, dueTime ASC")
    fun getTasksByPriority(priority: Priority): Flow<List<TaskEntity>>

    /** Returns all occurrence tasks that belong to the given template. */
    @Query("SELECT * FROM tasks WHERE parentTaskId = :parentTaskId ORDER BY dueDate ASC")
    suspend fun getOccurrencesByParentId(parentTaskId: String): List<TaskEntity>
}
