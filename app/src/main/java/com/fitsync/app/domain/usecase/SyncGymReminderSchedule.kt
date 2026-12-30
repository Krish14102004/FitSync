package com.fitsync.app.domain.usecase

import com.fitsync.app.domain.model.WorkoutPlan
import com.fitsync.app.domain.repository.GymReminderRepository
import javax.inject.Inject

class SyncGymReminderSchedule @Inject constructor(
    private val repository: GymReminderRepository,
) {
    suspend operator fun invoke(uid: String, plan: WorkoutPlan?) =
        repository.syncSchedule(uid, plan)
}
