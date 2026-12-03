package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "habit_scorecard_prefs")

data class UserPreferences(
    val isDarkModeOverride: Boolean? = null,
    val isReminderSoundEnabled: Boolean = true,
    val notificationSoundUri: String? = null,
    val notificationSoundTitle: String = "Default Sistem",
    val hasSeededDefaults: Boolean = false
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val DARK_MODE_OVERRIDE = booleanPreferencesKey("dark_mode_override")
        val REMINDER_SOUND_ENABLED = booleanPreferencesKey("reminder_sound_enabled")
        val NOTIFICATION_SOUND_URI = stringPreferencesKey("notification_sound_uri")
        val NOTIFICATION_SOUND_TITLE = stringPreferencesKey("notification_sound_title")
        val HAS_SEEDED_DEFAULTS = booleanPreferencesKey("has_seeded_defaults")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            isDarkModeOverride = if (prefs.contains(Keys.DARK_MODE_OVERRIDE)) prefs[Keys.DARK_MODE_OVERRIDE] else null,
            isReminderSoundEnabled = prefs[Keys.REMINDER_SOUND_ENABLED] ?: true,
            notificationSoundUri = prefs[Keys.NOTIFICATION_SOUND_URI],
            notificationSoundTitle = prefs[Keys.NOTIFICATION_SOUND_TITLE] ?: "Default Sistem",
            hasSeededDefaults = prefs[Keys.HAS_SEEDED_DEFAULTS] ?: false
        )
    }

    suspend fun setDarkMode(isDark: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DARK_MODE_OVERRIDE] = isDark
        }
    }

    suspend fun setReminderSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.REMINDER_SOUND_ENABLED] = enabled
        }
    }

    suspend fun setNotificationSound(uriString: String?, title: String) {
        context.dataStore.edit { prefs ->
            if (uriString == null) {
                prefs.remove(Keys.NOTIFICATION_SOUND_URI)
            } else {
                prefs[Keys.NOTIFICATION_SOUND_URI] = uriString
            }
            prefs[Keys.NOTIFICATION_SOUND_TITLE] = title
        }
    }

    suspend fun getSoundSettings(): Pair<Boolean, String?> {
        val prefs = context.dataStore.data.first()
        val enabled = prefs[Keys.REMINDER_SOUND_ENABLED] ?: true
        val uri = prefs[Keys.NOTIFICATION_SOUND_URI]
        return Pair(enabled, uri)
    }

    suspend fun markDefaultsSeeded() {
        context.dataStore.edit { prefs ->
            prefs[Keys.HAS_SEEDED_DEFAULTS] = true
        }
    }

    suspend fun hasSeededDefaults(): Boolean {
        return context.dataStore.data.first()[Keys.HAS_SEEDED_DEFAULTS] ?: false
    }
}
