package com.fitsync.app.domain.usecase

import com.fitsync.app.domain.model.GymReminderSettings
import com.fitsync.app.domain.model.WorkoutPlan
import com.fitsync.app.domain.repository.GymReminderRepository
import javax.inject.Inject

class SaveGymReminderSettings @Inject constructor(
    private val repository: GymReminderRepository,
) {
    suspend operator fun invoke(
        uid: String,
        settings: GymReminderSettings,
        plan: WorkoutPlan?,
    ) = repository.saveSettings(uid, settings, plan)
}
