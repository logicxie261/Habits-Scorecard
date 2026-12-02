package com.example.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.data.local.HabitEntity
import java.util.Calendar

object HabitReminderScheduler {

    fun scheduleHabitReminder(
        context: Context,
        habit: HabitEntity,
        forceTomorrow: Boolean = false
    ) {
        if (!habit.isReminderEnabled || habit.id <= 0L) {
            cancelHabitReminder(context, habit.id)
            return
        }

        val triggerAtMillis = computeNextTriggerMillis(
            timeHHmm = habit.time,
            forceTomorrow = forceTomorrow || habit.isCompleted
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
        val pendingIntent = buildAlarmPendingIntent(context, habitId, isSnooze = false)
        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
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

    private fun scheduleAtMillis(
        context: Context,
        habitId: Long,
        triggerAtMillis: Long,
        isSnooze: Boolean
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pendingIntent = buildAlarmPendingIntent(context, habitId, isSnooze)

        if (canScheduleExactAlarms(context)) {
            runCatching {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }.onFailure {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
        } else {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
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
        forceTomorrow: Boolean,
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

        if (forceTomorrow || cal.timeInMillis <= nowMillis) {
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return cal.timeInMillis
    }
}
