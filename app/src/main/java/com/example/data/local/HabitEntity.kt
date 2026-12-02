package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.example.data.model.HabitType

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val time: String,
    val title: String,
    val type: HabitType,
    val isCompleted: Boolean = false,
    val isReminderEnabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

class HabitConverters {
    @TypeConverter
    fun fromHabitType(type: HabitType): String = type.name

    @TypeConverter
    fun toHabitType(value: String): HabitType =
        runCatching { HabitType.valueOf(value) }.getOrDefault(HabitType.NEUTRAL)
}
