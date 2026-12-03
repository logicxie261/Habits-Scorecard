package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.local.AppDatabase
import com.example.data.preferences.UserPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class HabitReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val habitId = intent.getLongExtra(HabitNotificationHelper.EXTRA_HABIT_ID, -1L)
        if (habitId <= 0L) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val appContext = context.applicationContext
                val dao = AppDatabase.getInstance(appContext).habitDao()
                val prefsRepo = UserPreferencesRepository(appContext)
                val habit = dao.getHabitById(habitId) ?: return@launch

                if (habit.isReminderEnabled) {
                    if (!habit.isCompleted) {
                        val (soundEnabled, soundUri) = prefsRepo.getSoundSettings()
                        HabitNotificationHelper.showHabitNotification(
                            context = appContext,
                            habit = habit,
                            soundEnabled = soundEnabled,
                            soundUriString = soundUri
                        )
                    }
                    if (!habit.isDurationTimer) {
                        HabitReminderScheduler.scheduleHabitReminder(
                            context = appContext,
                            habit = habit,
                            forceNextCycle = true
                        )
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
