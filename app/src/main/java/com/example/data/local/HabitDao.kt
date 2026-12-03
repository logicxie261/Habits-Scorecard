package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits ORDER BY time ASC, createdAt ASC")
    fun observeAllHabits(): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habits ORDER BY time ASC, createdAt ASC")
    suspend fun getAllHabitsOnce(): List<HabitEntity>

    @Query("SELECT * FROM habits WHERE id = :id LIMIT 1")
    suspend fun getHabitById(id: Long): HabitEntity?

    @Query("SELECT COUNT(*) FROM habits")
    suspend fun getHabitCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: HabitEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(habits: List<HabitEntity>): List<Long>

    @Update
    suspend fun updateHabit(habit: HabitEntity)

    @Query("DELETE FROM habits WHERE id = :id")
    suspend fun deleteHabitById(id: Long)

    @Query("UPDATE habits SET isCompleted = 0, timerEndAtMillis = NULL")
    suspend fun resetAllCompleted()

    @Query("UPDATE habits SET isCompleted = :completed, timerEndAtMillis = CASE WHEN :completed = 1 THEN NULL ELSE timerEndAtMillis END WHERE id = :id")
    suspend fun setHabitCompleted(id: Long, completed: Boolean)

    @Query("UPDATE habits SET time = :time, isReminderEnabled = :reminderEnabled WHERE id = :id")
    suspend fun updateReminderSchedule(id: Long, time: String, reminderEnabled: Boolean)

    @Query("UPDATE habits SET timerEndAtMillis = :timerEndAtMillis, isReminderEnabled = :reminderEnabled, isCompleted = 0 WHERE id = :id")
    suspend fun updateDurationTimer(id: Long, timerEndAtMillis: Long?, reminderEnabled: Boolean)
}
