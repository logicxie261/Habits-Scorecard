package com.example.data.local

import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.example.data.model.HabitType
import com.example.data.model.RepeatFrequency

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val time: String,
    val title: String,
    val type: HabitType,
    val isCompleted: Boolean = false,
    val isReminderEnabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val durationMinutes: Int = 0,
    val timerEndAtMillis: Long? = null,
    val repeatFrequency: RepeatFrequency = RepeatFrequency.DAILY
) {
    @get:Ignore
    val isDurationTimer: Boolean
        get() = durationMinutes > 0
}

class HabitConverters {
    @TypeConverter
    fun fromHabitType(type: HabitType): String = type.name

    @TypeConverter
    fun toHabitType(value: String): HabitType =
        runCatching { HabitType.valueOf(value) }.getOrDefault(HabitType.NEUTRAL)

    @TypeConverter
    fun fromRepeatFrequency(freq: RepeatFrequency): String = freq.name

    @TypeConverter
    fun toRepeatFrequency(value: String): RepeatFrequency =
        runCatching { RepeatFrequency.valueOf(value) }.getOrDefault(RepeatFrequency.DAILY)
}
