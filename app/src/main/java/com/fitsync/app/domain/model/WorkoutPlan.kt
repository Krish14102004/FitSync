package com.fitsync.app.domain.model

import java.time.DayOfWeek

enum class WorkoutDayStatus {
    UNSCHEDULED,
    REST,
    WORKOUT,
}

enum class WorkoutPlanStatus {
    ACTIVE,
    PAUSED,
}

data class PlannedExercise(
    val exerciseId: String,
    val nameSnapshot: String,
    val targetSets: Int,
    val targetReps: Int,
    val targetWeightKg: Double?,
)

data class WorkoutDayPlan(
    val dayOfWeek: DayOfWeek,
    val status: WorkoutDayStatus,
    val muscleGroups: List<MuscleGroup>,
    val exercises: List<PlannedExercise>,
)

data class WorkoutPlan(
    val id: String,
    val version: Int,
    val status: WorkoutPlanStatus,
    val weeklySchedule: List<WorkoutDayPlan>,
)

fun emptyWorkoutWeek(): List<WorkoutDayPlan> =
    DayOfWeek.entries.map { day ->
        WorkoutDayPlan(
            dayOfWeek = day,
            status = WorkoutDayStatus.UNSCHEDULED,
            muscleGroups = emptyList(),
            exercises = emptyList(),
        )
    }
