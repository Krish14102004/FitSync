package com.fitsync.app.domain.validation

import com.fitsync.app.domain.model.WorkoutDayStatus
import com.fitsync.app.domain.model.WorkoutSession
import com.fitsync.app.domain.model.WorkoutSessionStatus
import com.fitsync.app.domain.model.emptyWorkoutWeek

object WorkoutSessionValidator {
    fun validate(session: WorkoutSession): WorkoutSessionValidationError? {
        if (session.id.isBlank() || '/' in session.id || session.planVersion < 1 ||
            session.planId != "v${session.planVersion}"
        ) {
            return WorkoutSessionValidationError.INVALID_PLAN_REFERENCE
        }
        if (session.scheduledDate.dayOfWeek != session.planSnapshot.dayOfWeek ||
            session.planSnapshot.status != WorkoutDayStatus.WORKOUT
        ) {
            return WorkoutSessionValidationError.INVALID_PLAN_SNAPSHOT
        }
        val snapshotWeek = emptyWorkoutWeek().map { day ->
            if (day.dayOfWeek == session.planSnapshot.dayOfWeek) session.planSnapshot else day
        }
        if (WorkoutPlanValidator.validate(snapshotWeek) != null) {
            return WorkoutSessionValidationError.INVALID_PLAN_SNAPSHOT
        }
        val isInProgress = session.status == WorkoutSessionStatus.IN_PROGRESS
        if (isInProgress != (session.completedAt == null) ||
            (session.completedAt != null && session.completedAt < session.startedAt)
        ) {
            return WorkoutSessionValidationError.INVALID_TIMESTAMPS
        }

        val plannedExerciseIds = session.planSnapshot.exercises.map { it.exerciseId }.toSet()
        val resultExerciseIds = session.exerciseResults.map { it.exerciseId }
        if (resultExerciseIds.size != resultExerciseIds.toSet().size ||
            resultExerciseIds.any { it !in plannedExerciseIds }
        ) {
            return WorkoutSessionValidationError.INVALID_EXERCISE_RESULTS
        }

        for (result in session.exerciseResults) {
            val setNumbers = result.sets.map { it.setNumber }
            if (setNumbers.any { it < 1 } ||
                setNumbers.size != setNumbers.toSet().size ||
                result.sets.any { set ->
                    set.repetitions?.let { it < 0 || it > MAX_REPETITIONS } == true ||
                        (set.isCompleted && set.repetitions == null) ||
                        set.weightKg?.let {
                            !it.isFinite() || it < 0.0 || it > MAX_WEIGHT_KG
                        } == true
                }
            ) {
                return WorkoutSessionValidationError.INVALID_SET_RESULTS
            }
        }

        return null
    }

    private const val MAX_REPETITIONS = 1_000
    private const val MAX_WEIGHT_KG = 1_000.0
}

enum class WorkoutSessionValidationError {
    INVALID_PLAN_REFERENCE,
    INVALID_PLAN_SNAPSHOT,
    INVALID_TIMESTAMPS,
    INVALID_EXERCISE_RESULTS,
    INVALID_SET_RESULTS,
}
