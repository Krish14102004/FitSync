package com.fitsync.app.domain.repository

import com.fitsync.app.domain.model.WorkoutDayPlan
import com.fitsync.app.domain.model.WorkoutPlan
import com.fitsync.app.domain.model.WorkoutPlanResult
import com.fitsync.app.domain.model.WorkoutPlanStatus

interface WorkoutPlanRepository {
    suspend fun getCurrentPlan(uid: String): WorkoutPlanResult<WorkoutPlan?>

    suspend fun saveNewVersion(
        uid: String,
        weeklySchedule: List<WorkoutDayPlan>,
    ): WorkoutPlanResult<WorkoutPlan>

    suspend fun updateStatus(
        uid: String,
        status: WorkoutPlanStatus,
    ): WorkoutPlanResult<Unit>
}
