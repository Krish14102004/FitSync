package com.fitsync.app.domain.model

import java.time.DayOfWeek

data class GymReminderSettings(
    val isEnabled: Boolean = false,
    val hour: Int = DEFAULT_GYM_REMINDER_HOUR,
    val minute: Int = 0,
) {
    val isValid: Boolean
        get() = hour in 0..23 && minute in 0..59

    companion object {
        const val DEFAULT_GYM_REMINDER_HOUR = 8
    }
}

enum class GymReminderFailure {
    INVALID_USER,
    INVALID_SETTINGS,
    LOCAL_STORAGE,
    SCHEDULING,
}

sealed interface GymReminderResult<out T> {
    data class Success<T>(val value: T) : GymReminderResult<T>
    data class Failure(val reason: GymReminderFailure) : GymReminderResult<Nothing>
}

data class GymReminderSchedule(
    val isEnabled: Boolean,
    val hour: Int,
    val minute: Int,
    val workoutDays: Set<DayOfWeek>,
    val generation: String,
)
