package com.fitsync.app.domain.repository

import com.fitsync.app.domain.model.GymReminderResult
import com.fitsync.app.domain.model.GymReminderSettings
import com.fitsync.app.domain.model.WorkoutPlan

interface GymReminderRepository {
    suspend fun getSettings(uid: String): GymReminderResult<GymReminderSettings>

    suspend fun saveSettings(
        uid: String,
        settings: GymReminderSettings,
        plan: WorkoutPlan?,
    ): GymReminderResult<Unit>

    suspend fun syncSchedule(
        uid: String,
        plan: WorkoutPlan?,
    ): GymReminderResult<Unit>
}
