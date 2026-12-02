package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.local.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class NotificationActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val habitId = intent.getLongExtra(HabitNotificationHelper.EXTRA_HABIT_ID, -1L)
        if (habitId <= 0L) return

        val action = intent.action ?: return
        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val appContext = context.applicationContext
                val dao = AppDatabase.getInstance(appContext).habitDao()
                val habit = dao.getHabitById(habitId)

                when (action) {
                    HabitNotificationHelper.ACTION_COMPLETE -> {
                        if (habit != null) {
                            dao.setHabitCompleted(habitId, true)
                            if (habit.isReminderEnabled) {
                                HabitReminderScheduler.scheduleHabitReminder(
                                    context = appContext,
                                    habit = habit.copy(isCompleted = true),
                                    forceTomorrow = true
                                )
                            }
                        }
                        HabitNotificationHelper.cancelNotification(appContext, habitId)
                    }

                    HabitNotificationHelper.ACTION_SNOOZE -> {
                        val snoozeAtMillis = HabitReminderScheduler.scheduleSnoozeFiveMinutes(
                            context = appContext,
                            habitId = habitId
                        )
                        if (habit != null) {
                            val newTime = SimpleDateFormat("HH:mm", Locale.getDefault())
                                .format(Date(snoozeAtMillis))
                            dao.updateReminderSchedule(
                                id = habitId,
                                time = newTime,
                                reminderEnabled = true
                            )
                        }
                        HabitNotificationHelper.cancelNotification(appContext, habitId)
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
