package com.fitsync.app.domain.validation

import com.fitsync.app.domain.model.MuscleGroup
import com.fitsync.app.domain.model.PlannedExercise
import com.fitsync.app.domain.model.WorkoutDayStatus
import com.fitsync.app.domain.model.emptyWorkoutWeek
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.DayOfWeek

class WorkoutPlanValidatorTest {
    @Test
    fun acceptsAWeekWithAnAssignedWorkoutAndExplicitRestDays() {
        val schedule = emptyWorkoutWeek().map { day ->
            when (day.dayOfWeek) {
                DayOfWeek.MONDAY -> day.copy(
                    status = WorkoutDayStatus.WORKOUT,
                    muscleGroups = listOf(MuscleGroup.CHEST),
                    exercises = listOf(
                        PlannedExercise(
                            exerciseId = "push-up",
                            nameSnapshot = "Push-up",
                            targetSets = 3,
                            targetReps = 10,
                            targetWeightKg = null,
                        ),
                    ),
                )
                DayOfWeek.SUNDAY -> day.copy(status = WorkoutDayStatus.REST)
                else -> day
            }
        }

        assertNull(WorkoutPlanValidator.validate(schedule))
    }

    @Test
    fun rejectsExerciseFromDifferentMuscleGroup() {
        val schedule = emptyWorkoutWeek().map { day ->
            if (day.dayOfWeek == DayOfWeek.MONDAY) {
                day.copy(
                    status = WorkoutDayStatus.WORKOUT,
                    muscleGroups = listOf(MuscleGroup.CHEST, MuscleGroup.ARMS),
                    exercises = listOf(
                        PlannedExercise(
                            exerciseId = "lat-pulldown",
                            nameSnapshot = "Lat pulldown",
                            targetSets = 3,
                            targetReps = 10,
                            targetWeightKg = null,
                        ),
                    ),
                )
            } else {
                day
            }
        }

        assertEquals(
            WorkoutPlanValidationError.EXERCISE_DOES_NOT_MATCH_MUSCLE_GROUP,
            WorkoutPlanValidator.validate(schedule),
        )
    }

    @Test
    fun acceptsMultipleMuscleGroupsWithMatchingExercises() {
        val schedule = emptyWorkoutWeek().map { day ->
            if (day.dayOfWeek == DayOfWeek.MONDAY) {
                day.copy(
                    status = WorkoutDayStatus.WORKOUT,
                    muscleGroups = listOf(MuscleGroup.CHEST, MuscleGroup.ARMS),
                    exercises = listOf(
                        PlannedExercise("push-up", "Push-up", 3, 10, null),
                        PlannedExercise("biceps-curl", "Dumbbell biceps curl", 3, 10, null),
                    ),
                )
            } else {
                day
            }
        }

        assertNull(WorkoutPlanValidator.validate(schedule))
    }

    @Test
    fun rejectsMoreThanTwoMuscleGroupsForOneWorkoutDay() {
        val schedule = emptyWorkoutWeek().map { day ->
            if (day.dayOfWeek == DayOfWeek.MONDAY) {
                day.copy(
                    status = WorkoutDayStatus.WORKOUT,
                    muscleGroups = listOf(
                        MuscleGroup.CHEST,
                        MuscleGroup.ARMS,
                        MuscleGroup.BACK,
                    ),
                    exercises = listOf(
                        PlannedExercise("push-up", "Push-up", 3, 10, null),
                        PlannedExercise("biceps-curl", "Dumbbell biceps curl", 3, 10, null),
                        PlannedExercise("lat-pulldown", "Lat pulldown", 3, 10, null),
                    ),
                )
            } else {
                day
            }
        }

        assertEquals(
            WorkoutPlanValidationError.INVALID_DAY_ASSIGNMENT,
            WorkoutPlanValidator.validate(schedule),
        )
    }

    @Test
    fun rejectsInvalidSetRepAndWeightTargets() {
        val validExercise = PlannedExercise(
            exerciseId = "push-up",
            nameSnapshot = "Push-up",
            targetSets = 3,
            targetReps = 10,
            targetWeightKg = null,
        )
        val scheduleWithExercise = emptyWorkoutWeek().map { day ->
            if (day.dayOfWeek == DayOfWeek.MONDAY) {
                day.copy(
                    status = WorkoutDayStatus.WORKOUT,
                    muscleGroups = listOf(MuscleGroup.CHEST),
                    exercises = listOf(validExercise),
                )
            } else {
                day
            }
        }

        assertEquals(
            WorkoutPlanValidationError.INVALID_TARGET_SETS,
            WorkoutPlanValidator.validate(
                scheduleWithExercise.map { day ->
                    if (day.dayOfWeek == DayOfWeek.MONDAY) {
                        day.copy(exercises = listOf(validExercise.copy(targetSets = 0)))
                    } else {
                        day
                    }
                },
            ),
        )
        assertEquals(
            WorkoutPlanValidationError.INVALID_TARGET_REPS,
            WorkoutPlanValidator.validate(
                scheduleWithExercise.map { day ->
                    if (day.dayOfWeek == DayOfWeek.MONDAY) {
                        day.copy(exercises = listOf(validExercise.copy(targetReps = 101)))
                    } else {
                        day
                    }
                },
            ),
        )
        assertEquals(
            WorkoutPlanValidationError.INVALID_TARGET_WEIGHT,
            WorkoutPlanValidator.validate(
                scheduleWithExercise.map { day ->
                    if (day.dayOfWeek == DayOfWeek.MONDAY) {
                        day.copy(
                            exercises = listOf(validExercise.copy(targetWeightKg = 1000.1)),
                        )
                    } else {
                        day
                    }
                },
            ),
        )
    }
}
