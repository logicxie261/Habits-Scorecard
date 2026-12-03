package com.example.data.repository

import com.example.data.local.HabitDao
import com.example.data.local.HabitEntity
import com.example.data.model.HabitType
import com.example.data.model.RepeatFrequency
import com.example.data.preferences.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow

class HabitRepository(
    private val habitDao: HabitDao,
    private val preferencesRepository: UserPreferencesRepository
) {
    val allHabits: Flow<List<HabitEntity>> = habitDao.observeAllHabits()

    suspend fun ensureDefaultHabitsSeeded(): List<HabitEntity> {
        val alreadySeeded = preferencesRepository.hasSeededDefaults()
        if (!alreadySeeded && habitDao.getHabitCount() == 0) {
            habitDao.insertAll(DEFAULT_HABITS)
            preferencesRepository.markDefaultsSeeded()
        } else if (!alreadySeeded) {
            preferencesRepository.markDefaultsSeeded()
        }
        return habitDao.getAllHabitsOnce()
    }

    suspend fun getAllHabitsOnce(): List<HabitEntity> = habitDao.getAllHabitsOnce()

    suspend fun getHabitById(id: Long): HabitEntity? = habitDao.getHabitById(id)

    suspend fun addHabit(
        title: String,
        time: String,
        type: HabitType,
        isReminderEnabled: Boolean,
        durationMinutes: Int = 0,
        timerEndAtMillis: Long? = null,
        repeatFrequency: RepeatFrequency = RepeatFrequency.DAILY
    ): HabitEntity {
        val entity = HabitEntity(
            time = time,
            title = title,
            type = type,
            isCompleted = false,
            isReminderEnabled = isReminderEnabled,
            durationMinutes = durationMinutes,
            timerEndAtMillis = timerEndAtMillis,
            repeatFrequency = repeatFrequency
        )
        val generatedId = habitDao.insertHabit(entity)
        return entity.copy(id = generatedId)
    }

    suspend fun updateHabit(habit: HabitEntity) {
        habitDao.updateHabit(habit)
    }

    suspend fun setHabitCompleted(id: Long, completed: Boolean) {
        habitDao.setHabitCompleted(id, completed)
    }

    suspend fun updateReminderSchedule(id: Long, time: String, reminderEnabled: Boolean) {
        habitDao.updateReminderSchedule(id, time, reminderEnabled)
    }

    suspend fun updateDurationTimer(id: Long, timerEndAtMillis: Long?, reminderEnabled: Boolean) {
        habitDao.updateDurationTimer(id, timerEndAtMillis, reminderEnabled)
    }

    suspend fun deleteHabit(id: Long) {
        habitDao.deleteHabitById(id)
    }

    suspend fun resetAllCompleted() {
        habitDao.resetAllCompleted()
    }

    companion object {
        val DEFAULT_HABITS = listOf(
            HabitEntity(
                time = "06:00",
                title = "Bangun tidur & minum segelas air putih",
                type = HabitType.POSITIVE,
                isCompleted = true,
                isReminderEnabled = true,
                repeatFrequency = RepeatFrequency.DAILY
            ),
            HabitEntity(
                time = "06:15",
                title = "Cek notifikasi media sosial di kasur",
                type = HabitType.NEGATIVE,
                isCompleted = true,
                isReminderEnabled = false,
                repeatFrequency = RepeatFrequency.DAILY
            ),
            HabitEntity(
                time = "06:45",
                title = "Mandi pagi & berpakaian rapi",
                type = HabitType.NEUTRAL,
                isCompleted = true,
                isReminderEnabled = true,
                repeatFrequency = RepeatFrequency.DAILY
            ),
            HabitEntity(
                time = "07:15",
                title = "Sarapan bergizi tanpa sambil main HP",
                type = HabitType.POSITIVE,
                isCompleted = false,
                isReminderEnabled = true,
                repeatFrequency = RepeatFrequency.DAILY
            ),
            HabitEntity(
                time = "13:00",
                title = "Jalan kaki santai 10 menit setelah makan siang",
                type = HabitType.POSITIVE,
                isCompleted = false,
                isReminderEnabled = true,
                repeatFrequency = RepeatFrequency.EVERY_2_DAYS
            ),
            HabitEntity(
                time = "22:30",
                title = "Begadang menonton video pendek",
                type = HabitType.NEGATIVE,
                isCompleted = false,
                isReminderEnabled = true,
                repeatFrequency = RepeatFrequency.DAILY
            )
        )
    }
}
