package com.fitsync.app.domain.usecase

import com.fitsync.app.domain.model.WorkoutDayPlan
import com.fitsync.app.domain.model.WorkoutPlan
import com.fitsync.app.domain.model.WorkoutPlanResult
import com.fitsync.app.domain.model.WorkoutPlanStatus
import com.fitsync.app.domain.repository.WorkoutPlanRepository
import javax.inject.Inject

class GetCurrentWorkoutPlan @Inject constructor(
    private val repository: WorkoutPlanRepository,
) {
    suspend operator fun invoke(uid: String): WorkoutPlanResult<WorkoutPlan?> =
        repository.getCurrentPlan(uid)
}

class SaveWorkoutPlanVersion @Inject constructor(
    private val repository: WorkoutPlanRepository,
) {
    suspend operator fun invoke(
        uid: String,
        weeklySchedule: List<WorkoutDayPlan>,
    ): WorkoutPlanResult<WorkoutPlan> =
        repository.saveNewVersion(uid, weeklySchedule)
}

class UpdateWorkoutPlanStatus @Inject constructor(
    private val repository: WorkoutPlanRepository,
) {
    suspend operator fun invoke(
        uid: String,
        status: WorkoutPlanStatus,
    ): WorkoutPlanResult<Unit> = repository.updateStatus(uid, status)
}
