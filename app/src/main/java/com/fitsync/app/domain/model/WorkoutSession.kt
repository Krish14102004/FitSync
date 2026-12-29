package com.fitsync.app.domain.model

import java.time.Instant
import java.time.LocalDate

enum class WorkoutSessionStatus {
    IN_PROGRESS,
    COMPLETED,
    PARTIAL,
    SKIPPED,
}

data class WorkoutSession(
    val id: String,
    val scheduledDate: LocalDate,
    val planId: String,
    val planVersion: Int,
    val planSnapshot: WorkoutDayPlan,
    val status: WorkoutSessionStatus,
    val startedAt: Instant,
    val completedAt: Instant?,
    val exerciseResults: List<WorkoutExerciseResult>,
)

data class WorkoutExerciseResult(
    val exerciseId: String,
    val sets: List<WorkoutSetResult>,
)

data class WorkoutSetResult(
    val setNumber: Int,
    val repetitions: Int?,
    val weightKg: Double?,
    val isCompleted: Boolean,
)
