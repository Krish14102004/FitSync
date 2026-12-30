package com.fitsync.app.feature.reminders

import com.fitsync.app.domain.model.GymReminderSettings

data class GymReminderUiState(
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val settings: GymReminderSettings = GymReminderSettings(),
    val hasWorkoutDays: Boolean = false,
    val permissionDenied: Boolean = false,
    val error: GymReminderUiError? = null,
)

enum class GymReminderUiError {
    LOCAL_STORAGE,
    SCHEDULING,
    UNKNOWN,
}
