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
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.HabitEntity

object HabitNotificationHelper {

    const val CHANNEL_PREFIX = "habit_reminders_"
    const val CHANNEL_SILENT_ID = "habit_reminders_silent"

    const val ACTION_COMPLETE = "com.logicxie.habitscorecard.ACTION_COMPLETE_HABIT"
    const val ACTION_SNOOZE = "com.logicxie.habitscorecard.ACTION_SNOOZE_HABIT"
    const val EXTRA_HABIT_ID = "extra_habit_id"
    const val EXTRA_IS_SNOOZE_ALARM = "extra_is_snooze_alarm"

    fun resolveChannelId(soundEnabled: Boolean, soundUriString: String?): String {
        if (!soundEnabled || soundUriString == "silent") return CHANNEL_SILENT_ID
        val hash = (soundUriString ?: "default").hashCode().toUInt().toString(16)
        return "$CHANNEL_PREFIX$hash"
    }

    fun ensureChannelExists(
        context: Context,
        soundEnabled: Boolean = true,
        soundUriString: String? = null
    ): String {
        val channelId = resolveChannelId(soundEnabled, soundUriString)
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return channelId

        val manager = context.getSystemService(NotificationManager::class.java) ?: return channelId
        if (manager.getNotificationChannel(channelId) != null) return channelId

        val channel = if (channelId == CHANNEL_SILENT_ID) {
            NotificationChannel(
                CHANNEL_SILENT_ID,
                "${context.getString(R.string.notification_channel_name)} (Senyap)",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.notification_channel_desc)
                enableVibration(true)
                setSound(null, null)
            }
        } else {
            val soundUri = resolveSoundUri(soundUriString)
            val audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            NotificationChannel(
                channelId,
                context.getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.notification_channel_desc)
                enableVibration(true)
                setSound(soundUri, audioAttributes)
            }
        }

        manager.createNotificationChannel(channel)
        return channelId
    }

    fun resolveSoundUri(soundUriString: String?): Uri? {
        return when (soundUriString) {
            "silent" -> null
            "alarm" -> RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            "ringtone" -> RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            null, "default" -> RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            else -> runCatching { Uri.parse(soundUriString) }.getOrNull()
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        }
    }

    fun resolveSoundTitle(context: Context, uri: Uri?): String {
        if (uri == null) return context.getString(R.string.sound_preset_silent)
        return runCatching {
            RingtoneManager.getRingtone(context, uri)?.getTitle(context)
        }.getOrNull()?.takeIf { it.isNotBlank() } ?: context.getString(R.string.sound_preset_default)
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
        soundEnabled: Boolean,
        soundUriString: String? = null
    ) {
        val channelId = ensureChannelExists(context, soundEnabled, soundUriString)
        if (!hasNotificationPermission(context)) return

        val notifId = habit.id.toInt().coerceAtLeast(1)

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

        val isTimer = habit.isDurationTimer
        val title = if (isTimer) {
            context.getString(R.string.reminder_timer_stop_title, habit.title)
        } else {
            context.getString(R.string.notification_title_format, habit.time)
        }
        val body = if (isTimer) {
            context.getString(R.string.reminder_timer_stop_body, habit.time, habit.durationMinutes)
        } else {
            "${habit.title} • ${context.getString(habit.type.labelRes)}"
        }
        val snoozeLabel = context.getString(
            if (isTimer) R.string.action_extend_5m else R.string.action_snooze_5m
        )
        val completeLabel = context.getString(
            if (isTimer) R.string.action_stop_done else R.string.action_complete
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notif_habit)
            .setColor(0xFF5B9DF0.toInt())
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(if (isTimer) NotificationCompat.CATEGORY_ALARM else NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .addAction(0, snoozeLabel, snoozePendingIntent)
            .addAction(0, completeLabel, completePendingIntent)

        val soundUri = if (soundEnabled) resolveSoundUri(soundUriString) else null
        if (soundUri == null) {
            builder.setSilent(true)
        } else {
            builder.setSound(soundUri)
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

    fun playChimeSound(context: Context, soundUriString: String? = null) {
        val uri = resolveSoundUri(soundUriString) ?: return
        runCatching {
            val ringtone = RingtoneManager.getRingtone(context, uri)
            ringtone?.play()
        }
    }
}
