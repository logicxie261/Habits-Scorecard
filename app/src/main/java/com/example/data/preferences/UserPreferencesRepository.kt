package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "habit_scorecard_prefs")

data class UserPreferences(
    val isDarkModeOverride: Boolean? = null,
    val isReminderSoundEnabled: Boolean = true,
    val hasSeededDefaults: Boolean = false
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val DARK_MODE_OVERRIDE = booleanPreferencesKey("dark_mode_override")
        val REMINDER_SOUND_ENABLED = booleanPreferencesKey("reminder_sound_enabled")
        val HAS_SEEDED_DEFAULTS = booleanPreferencesKey("has_seeded_defaults")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            isDarkModeOverride = if (prefs.contains(Keys.DARK_MODE_OVERRIDE)) prefs[Keys.DARK_MODE_OVERRIDE] else null,
            isReminderSoundEnabled = prefs[Keys.REMINDER_SOUND_ENABLED] ?: true,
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

    suspend fun isReminderSoundEnabled(): Boolean {
        return context.dataStore.data.first()[Keys.REMINDER_SOUND_ENABLED] ?: true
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
