package com.fitsync.app.domain.validation

import com.fitsync.app.domain.model.MuscleGroup
import com.fitsync.app.domain.model.PlannedExercise
import com.fitsync.app.domain.model.WorkoutDayPlan
import com.fitsync.app.domain.model.WorkoutDayStatus
import com.fitsync.app.domain.model.WorkoutExerciseResult
import com.fitsync.app.domain.model.WorkoutSession
import com.fitsync.app.domain.model.WorkoutSessionStatus
import com.fitsync.app.domain.model.WorkoutSetResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate

class WorkoutSessionValidatorTest {
    @Test
    fun acceptsActualSetsAlongsideAnUnchangedPlanSnapshot() {
        val session = validSession()

        assertNull(WorkoutSessionValidator.validate(session))
        assertEquals(3, session.planSnapshot.exercises.single().targetSets)
        assertEquals(10, session.planSnapshot.exercises.single().targetReps)
        assertEquals(2, session.exerciseResults.single().sets.size)
        assertEquals(8, session.exerciseResults.single().sets.last().repetitions)
        assertEquals(25.0, session.exerciseResults.single().sets.last().weightKg)
    }

    @Test
    fun rejectsPlanReferenceOrDateThatDoesNotMatchItsSnapshot() {
        assertEquals(
            WorkoutSessionValidationError.INVALID_PLAN_REFERENCE,
            WorkoutSessionValidator.validate(validSession().copy(planId = "v2")),
        )
        assertEquals(
            WorkoutSessionValidationError.INVALID_PLAN_REFERENCE,
            WorkoutSessionValidator.validate(validSession().copy(id = "bad/session-id")),
        )
        assertEquals(
            WorkoutSessionValidationError.INVALID_PLAN_SNAPSHOT,
            WorkoutSessionValidator.validate(
                validSession().copy(scheduledDate = LocalDate.parse("2026-12-22")),
            ),
        )
        assertEquals(
            WorkoutSessionValidationError.INVALID_PLAN_SNAPSHOT,
            WorkoutSessionValidator.validate(
                validSession().copy(
                    planSnapshot = validSession().planSnapshot.copy(
                        exercises = emptyList(),
                    ),
                ),
            ),
        )
    }

    @Test
    fun rejectsResultsForUnplannedOrDuplicateExercises() {
        val session = validSession()
        val result = session.exerciseResults.single()

        assertEquals(
            WorkoutSessionValidationError.INVALID_EXERCISE_RESULTS,
            WorkoutSessionValidator.validate(
                session.copy(exerciseResults = listOf(result.copy(exerciseId = "unknown"))),
            ),
        )
        assertEquals(
            WorkoutSessionValidationError.INVALID_EXERCISE_RESULTS,
            WorkoutSessionValidator.validate(session.copy(exerciseResults = listOf(result, result))),
        )
    }

    @Test
    fun rejectsInvalidSetValuesAndCompletionTime() {
        val session = validSession()
        val exerciseResult = session.exerciseResults.single()

        assertEquals(
            WorkoutSessionValidationError.INVALID_SET_RESULTS,
            WorkoutSessionValidator.validate(
                session.copy(
                    exerciseResults = listOf(
                        exerciseResult.copy(
                            sets = listOf(
                                exerciseResult.sets.first().copy(weightKg = Double.NaN),
                            ),
                        ),
                    ),
                ),
            ),
        )
        assertEquals(
            WorkoutSessionValidationError.INVALID_SET_RESULTS,
            WorkoutSessionValidator.validate(
                session.copy(
                    exerciseResults = listOf(
                        exerciseResult.copy(
                            sets = listOf(
                                exerciseResult.sets.first().copy(
                                    repetitions = null,
                                    isCompleted = true,
                                ),
                            ),
                        ),
                    ),
                ),
            ),
        )
        assertEquals(
            WorkoutSessionValidationError.INVALID_TIMESTAMPS,
            WorkoutSessionValidator.validate(
                session.copy(completedAt = Instant.parse("2026-12-21T08:59:00Z")),
            ),
        )
        assertEquals(
            WorkoutSessionValidationError.INVALID_TIMESTAMPS,
            WorkoutSessionValidator.validate(
                session.copy(
                    status = WorkoutSessionStatus.COMPLETED,
                    completedAt = null,
                ),
            ),
        )
    }

    private fun validSession() = WorkoutSession(
        id = "session-1",
        scheduledDate = LocalDate.parse("2026-12-21"),
        planId = "v1",
        planVersion = 1,
        planSnapshot = WorkoutDayPlan(
            dayOfWeek = DayOfWeek.MONDAY,
            status = WorkoutDayStatus.WORKOUT,
            muscleGroups = listOf(MuscleGroup.CHEST),
            exercises = listOf(
                PlannedExercise(
                    exerciseId = "push-up",
                    nameSnapshot = "Push-up",
                    targetSets = 3,
                    targetReps = 10,
                    targetWeightKg = 20.0,
                ),
            ),
        ),
        status = WorkoutSessionStatus.IN_PROGRESS,
        startedAt = Instant.parse("2026-12-21T09:00:00Z"),
        completedAt = null,
        exerciseResults = listOf(
            WorkoutExerciseResult(
                exerciseId = "push-up",
                sets = listOf(
                    WorkoutSetResult(
                        setNumber = 1,
                        repetitions = 10,
                        weightKg = 25.0,
                        isCompleted = true,
                    ),
                    WorkoutSetResult(
                        setNumber = 2,
                        repetitions = 8,
                        weightKg = 25.0,
                        isCompleted = true,
                    ),
                ),
            ),
        ),
    )
}
