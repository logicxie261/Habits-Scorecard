package com.example.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.data.local.HabitEntity
import com.example.data.model.RepeatFrequency
import java.util.Calendar

object HabitReminderScheduler {

    fun scheduleHabitReminder(
        context: Context,
        habit: HabitEntity,
        forceNextCycle: Boolean = false
    ) {
        if (!habit.isReminderEnabled || habit.id <= 0L) {
            cancelHabitReminder(context, habit.id)
            return
        }

        if (habit.isDurationTimer) {
            val endAt = habit.timerEndAtMillis
            if (habit.isCompleted || endAt == null) {
                cancelHabitReminder(context, habit.id)
                return
            }
            scheduleAtMillis(
                context = context,
                habitId = habit.id,
                triggerAtMillis = endAt,
                isSnooze = false
            )
            return
        }

        if (forceNextCycle && habit.repeatFrequency == RepeatFrequency.ONCE) {
            cancelHabitReminder(context, habit.id)
            return
        }

        val triggerAtMillis = computeNextTriggerMillis(
            timeHHmm = habit.time,
            forceNextCycle = forceNextCycle || habit.isCompleted,
            repeatFrequency = habit.repeatFrequency
        ) ?: return

        scheduleAtMillis(
            context = context,
            habitId = habit.id,
            triggerAtMillis = triggerAtMillis,
            isSnooze = false
        )
    }

    fun scheduleSnoozeFiveMinutes(context: Context, habitId: Long): Long {
        val triggerAtMillis = System.currentTimeMillis() + 5 * 60_000L
        scheduleAtMillis(
            context = context,
            habitId = habitId,
            triggerAtMillis = triggerAtMillis,
            isSnooze = true
        )
        return triggerAtMillis
    }

    fun cancelHabitReminder(context: Context, habitId: Long) {
        if (habitId <= 0L) return
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        listOf(false, true).forEach { isSnooze ->
            val pendingIntent = buildAlarmPendingIntent(context, habitId, isSnooze = isSnooze)
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }

    fun rescheduleAll(context: Context, habits: List<HabitEntity>) {
        habits.forEach { habit ->
            if (habit.isReminderEnabled) {
                scheduleHabitReminder(context, habit)
            } else {
                cancelHabitReminder(context, habit.id)
            }
        }
    }

    fun canScheduleExactAlarms(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return false
        return alarmManager.canScheduleExactAlarms()
    }

    fun computeTimerEndMillis(
        durationMinutes: Int,
        startMillis: Long = System.currentTimeMillis()
    ): Long? {
        if (durationMinutes <= 0) return null
        return startMillis + durationMinutes * 60_000L
    }

    private fun scheduleAtMillis(
        context: Context,
        habitId: Long,
        triggerAtMillis: Long,
        isSnooze: Boolean
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pendingIntent = buildAlarmPendingIntent(context, habitId, isSnooze)
        val safeTrigger = triggerAtMillis.coerceAtLeast(System.currentTimeMillis() + 500L)

        if (canScheduleExactAlarms(context)) {
            runCatching {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    safeTrigger,
                    pendingIntent
                )
            }.onFailure {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    safeTrigger,
                    pendingIntent
                )
            }
        } else {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                safeTrigger,
                pendingIntent
            )
        }
    }

    private fun buildAlarmPendingIntent(
        context: Context,
        habitId: Long,
        isSnooze: Boolean
    ): PendingIntent {
        val intent = Intent(context, HabitReminderReceiver::class.java).apply {
            putExtra(HabitNotificationHelper.EXTRA_HABIT_ID, habitId)
            putExtra(HabitNotificationHelper.EXTRA_IS_SNOOZE_ALARM, isSnooze)
        }
        val requestCode = (habitId.toInt().coerceAtLeast(1) * 100) + if (isSnooze) 1 else 0
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    internal fun computeNextTriggerMillis(
        timeHHmm: String,
        forceNextCycle: Boolean,
        repeatFrequency: RepeatFrequency = RepeatFrequency.DAILY,
        nowMillis: Long = System.currentTimeMillis()
    ): Long? {
        val parts = timeHHmm.split(":")
        if (parts.size != 2) return null
        val hour = parts[0].toIntOrNull()?.coerceIn(0, 23) ?: return null
        val minute = parts[1].toIntOrNull()?.coerceIn(0, 59) ?: return null

        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        if (forceNextCycle || cal.timeInMillis <= nowMillis) {
            val daysToAdd = if (forceNextCycle && repeatFrequency == RepeatFrequency.EVERY_2_DAYS) 2 else 1
            cal.add(Calendar.DAY_OF_YEAR, daysToAdd)
        }

        if (repeatFrequency == RepeatFrequency.WEEKDAYS) {
            while (cal.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY ||
                cal.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY
            ) {
                cal.add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        return cal.timeInMillis
    }
}
