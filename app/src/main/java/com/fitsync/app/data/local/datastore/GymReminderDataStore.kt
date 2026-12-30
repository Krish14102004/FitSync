package com.fitsync.app.data.local.datastore

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore

internal val Context.gymReminderDataStore by preferencesDataStore(
    name = "gym_reminder_settings",
)

internal object GymReminderPreferenceKeys {
    fun enabled(uid: String) = booleanPreferencesKey("enabled_$uid")
    fun hour(uid: String) = intPreferencesKey("hour_$uid")
    fun minute(uid: String) = intPreferencesKey("minute_$uid")
    fun workoutDays(uid: String) = stringSetPreferencesKey("workout_days_$uid")
    fun generation(uid: String) = stringPreferencesKey("generation_$uid")
}

internal fun Preferences.gymReminderSchedule(uid: String): GymReminderStoredSchedule =
    GymReminderStoredSchedule(
        enabled = this[GymReminderPreferenceKeys.enabled(uid)] ?: false,
        hour = this[GymReminderPreferenceKeys.hour(uid)]
            ?: com.fitsync.app.domain.model.GymReminderSettings.DEFAULT_GYM_REMINDER_HOUR,
        minute = this[GymReminderPreferenceKeys.minute(uid)] ?: 0,
        workoutDays = this[GymReminderPreferenceKeys.workoutDays(uid)].orEmpty(),
        generation = this[GymReminderPreferenceKeys.generation(uid)].orEmpty(),
    )

internal data class GymReminderStoredSchedule(
    val enabled: Boolean,
    val hour: Int,
    val minute: Int,
    val workoutDays: Set<String>,
    val generation: String,
)
