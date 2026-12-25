package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminders ORDER BY CASE WHEN status = 'UPCOMING' THEN 0 WHEN status = 'PAUSED' THEN 1 ELSE 2 END, COALESCE(snoozeUntilMillis, nextTriggerMillis) ASC")
    fun observeAllReminders(): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders")
    suspend fun getAllRemindersOnce(): List<ReminderEntity>

    @Query("SELECT * FROM reminders WHERE id = :id LIMIT 1")
    suspend fun getReminderById(id: Long): ReminderEntity?

    @Query("SELECT * FROM reminders WHERE id = :id LIMIT 1")
    fun observeReminderById(id: Long): Flow<ReminderEntity?>

    @Query("SELECT * FROM reminders WHERE status = 'UPCOMING'")
    suspend fun getActiveRemindersOnce(): List<ReminderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: ReminderEntity): Long

    @Update
    suspend fun updateReminder(reminder: ReminderEntity)

    @Query("DELETE FROM reminders WHERE id = :id")
    suspend fun deleteReminderById(id: Long)

    @Query("DELETE FROM reminders")
    suspend fun deleteAllReminders()

    @Query("SELECT * FROM reminder_history ORDER BY occurredAtMillis DESC LIMIT 200")
    fun observeHistory(): Flow<List<ReminderHistoryEntity>>

    @Query("SELECT * FROM reminder_history ORDER BY occurredAtMillis DESC")
    suspend fun getAllHistoryOnce(): List<ReminderHistoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(entry: ReminderHistoryEntity)

    @Query("DELETE FROM reminder_history")
    suspend fun deleteAllHistory()

    @Query("SELECT * FROM custom_tasks ORDER BY createdAtMillis ASC")
    fun observeCustomTasks(): Flow<List<CustomTaskEntity>>

    @Query("SELECT * FROM custom_tasks")
    suspend fun getAllCustomTasksOnce(): List<CustomTaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomTask(task: CustomTaskEntity)

    @Query("DELETE FROM custom_tasks WHERE taskKey = :taskKey")
    suspend fun deleteCustomTask(taskKey: String)

    @Query("DELETE FROM custom_tasks")
    suspend fun deleteAllCustomTasks()
}
