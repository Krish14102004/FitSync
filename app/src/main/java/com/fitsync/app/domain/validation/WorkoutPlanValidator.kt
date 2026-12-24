package com.fitsync.app.domain.validation

import com.fitsync.app.domain.model.ExerciseCatalog
import com.fitsync.app.domain.model.MuscleGroup
import com.fitsync.app.domain.model.WorkoutDayPlan
import com.fitsync.app.domain.model.WorkoutDayStatus
import java.time.DayOfWeek

enum class WorkoutPlanValidationError {
    INVALID_WEEK,
    INVALID_DAY_ASSIGNMENT,
    MUSCLE_GROUP_REQUIRED,
    EXERCISE_REQUIRED,
    EXERCISE_DOES_NOT_MATCH_MUSCLE_GROUP,
    INVALID_TARGET_SETS,
    INVALID_TARGET_REPS,
    INVALID_TARGET_WEIGHT,
}

object WorkoutPlanValidator {
    fun validate(weeklySchedule: List<WorkoutDayPlan>): WorkoutPlanValidationError? {
        if (weeklySchedule.map(WorkoutDayPlan::dayOfWeek) != DayOfWeek.entries) {
            return WorkoutPlanValidationError.INVALID_WEEK
        }

        for (day in weeklySchedule) {
            when (day.status) {
                WorkoutDayStatus.UNSCHEDULED,
                WorkoutDayStatus.REST,
                -> {
                    if (day.muscleGroup != null || day.exercises.isNotEmpty()) {
                        return WorkoutPlanValidationError.INVALID_DAY_ASSIGNMENT
                    }
                }
                WorkoutDayStatus.WORKOUT -> {
                    val muscleGroup = day.muscleGroup
                        ?: return WorkoutPlanValidationError.MUSCLE_GROUP_REQUIRED
                    if (muscleGroup == MuscleGroup.REST) {
                        return WorkoutPlanValidationError.INVALID_DAY_ASSIGNMENT
                    }
                    if (day.exercises.isEmpty()) {
                        return WorkoutPlanValidationError.EXERCISE_REQUIRED
                    }
                    if (day.exercises.map { it.exerciseId }.distinct().size != day.exercises.size) {
                        return WorkoutPlanValidationError.INVALID_DAY_ASSIGNMENT
                    }

                    for (exercise in day.exercises) {
                        val catalogExercise = ExerciseCatalog.starterExercises
                            .firstOrNull { it.id == exercise.exerciseId }
                            ?: return WorkoutPlanValidationError.EXERCISE_DOES_NOT_MATCH_MUSCLE_GROUP
                        if (catalogExercise.primaryMuscleGroup != muscleGroup ||
                            exercise.nameSnapshot.isBlank()
                        ) {
                            return WorkoutPlanValidationError.EXERCISE_DOES_NOT_MATCH_MUSCLE_GROUP
                        }
                        if (exercise.targetSets !in MIN_TARGET_SETS..MAX_TARGET_SETS) {
                            return WorkoutPlanValidationError.INVALID_TARGET_SETS
                        }
                        if (exercise.targetReps !in MIN_TARGET_REPS..MAX_TARGET_REPS) {
                            return WorkoutPlanValidationError.INVALID_TARGET_REPS
                        }
                        val weight = exercise.targetWeightKg
                        if (weight != null && (!weight.isFinite() || weight !in 0.0..MAX_TARGET_WEIGHT_KG)) {
                            return WorkoutPlanValidationError.INVALID_TARGET_WEIGHT
                        }
                    }
                }
            }
        }

        return null
    }

    private const val MIN_TARGET_SETS = 1
    private const val MAX_TARGET_SETS = 20
    private const val MIN_TARGET_REPS = 1
    private const val MAX_TARGET_REPS = 100
    private const val MAX_TARGET_WEIGHT_KG = 1000.0
}
