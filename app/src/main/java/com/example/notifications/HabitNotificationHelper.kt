package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.HabitEntity

object HabitNotificationHelper {

    const val CHANNEL_SOUND_ID = "habit_reminders_sound"
    const val CHANNEL_SILENT_ID = "habit_reminders_silent"

    const val ACTION_COMPLETE = "com.example.ACTION_COMPLETE_HABIT"
    const val ACTION_SNOOZE = "com.example.ACTION_SNOOZE_HABIT"
    const val EXTRA_HABIT_ID = "extra_habit_id"
    const val EXTRA_IS_SNOOZE_ALARM = "extra_is_snooze_alarm"

    fun ensureChannelsExist(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return

        val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val soundChannel = NotificationChannel(
            CHANNEL_SOUND_ID,
            context.getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.notification_channel_desc)
            enableVibration(true)
            setSound(soundUri, audioAttributes)
        }

        val silentChannel = NotificationChannel(
            CHANNEL_SILENT_ID,
            "${context.getString(R.string.notification_channel_name)} (Senyap)",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.notification_channel_desc)
            enableVibration(true)
            setSound(null, null)
        }

        manager.createNotificationChannel(soundChannel)
        manager.createNotificationChannel(silentChannel)
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showHabitNotification(
        context: Context,
        habit: HabitEntity,
        soundEnabled: Boolean
    ) {
        ensureChannelsExist(context)
        if (!hasNotificationPermission(context)) return

        val notifId = habit.id.toInt().coerceAtLeast(1)
        val channelId = if (soundEnabled) CHANNEL_SOUND_ID else CHANNEL_SILENT_ID

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            notifId,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val snoozeIntent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = ACTION_SNOOZE
            putExtra(EXTRA_HABIT_ID, habit.id)
        }
        val snoozePendingIntent = PendingIntent.getBroadcast(
            context,
            notifId * 10 + 1,
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val completeIntent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = ACTION_COMPLETE
            putExtra(EXTRA_HABIT_ID, habit.id)
        }
        val completePendingIntent = PendingIntent.getBroadcast(
            context,
            notifId * 10 + 2,
            completeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val typeLabel = context.getString(habit.type.labelRes)
        val title = context.getString(R.string.notification_title_format, habit.time)
        val body = "${habit.title} • $typeLabel"

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notif_habit)
            .setColor(0xFF0381FE.toInt())
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .addAction(
                0,
                context.getString(R.string.action_snooze_5m),
                snoozePendingIntent
            )
            .addAction(
                0,
                context.getString(R.string.action_complete),
                completePendingIntent
            )

        if (!soundEnabled) {
            builder.setSilent(true)
        }

        try {
            NotificationManagerCompat.from(context).notify(notifId, builder.build())
        } catch (_: SecurityException) {
            // Permission may have been revoked externally
        }
    }

    fun cancelNotification(context: Context, habitId: Long) {
        val notifId = habitId.toInt().coerceAtLeast(1)
        NotificationManagerCompat.from(context).cancel(notifId)
    }

    fun playChimeSound(context: Context) {
        runCatching {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val ringtone = RingtoneManager.getRingtone(context, uri)
            ringtone?.play()
        }
    }
}
