package com.fitsync.app.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate

class WorkoutSessionFactoryTest {
    @Test
    fun startsSessionWithPlanSnapshotAndBlankActualSets() {
        val session = WorkoutSessionFactory.startForDate(
            plan = plan(),
            date = LocalDate.parse("2026-12-21"),
            startedAt = Instant.parse("2026-12-21T09:00:00Z"),
        )

        requireNotNull(session)
        assertEquals("v3", session.planId)
        assertEquals(3, session.planVersion)
        assertEquals(listOf(MuscleGroup.CHEST), session.planSnapshot.muscleGroups)
        assertEquals(3, session.planSnapshot.exercises.single().targetSets)
        assertEquals(3, session.exerciseResults.single().sets.size)
        assertTrue(session.exerciseResults.single().sets.all { !it.isCompleted })
        assertTrue(session.exerciseResults.single().sets.all { it.repetitions == null })
        assertFalse(session.planSnapshot.exercises.isEmpty())
    }

    @Test
    fun doesNotStartForPausedRestOrUnscheduledDays() {
        val date = LocalDate.parse("2026-12-21")
        assertNull(
            WorkoutSessionFactory.startForDate(
                plan().copy(status = WorkoutPlanStatus.PAUSED),
                date,
                Instant.parse("2026-12-21T09:00:00Z"),
            ),
        )
        assertNull(
            WorkoutSessionFactory.startForDate(
                plan(scheduleStatus = WorkoutDayStatus.REST),
                date,
                Instant.parse("2026-12-21T09:00:00Z"),
            ),
        )
        assertNull(
            WorkoutSessionFactory.startForDate(
                plan(scheduleStatus = WorkoutDayStatus.UNSCHEDULED),
                date,
                Instant.parse("2026-12-21T09:00:00Z"),
            ),
        )
    }

    @Test
    fun keepsPairedMuscleGroupsAndTheirExercisesInTheSessionSnapshot() {
        val originalPlan = plan()
        val pairedDay = originalPlan.weeklySchedule.first { it.dayOfWeek == DayOfWeek.MONDAY }
            .copy(
                muscleGroups = listOf(MuscleGroup.CHEST, MuscleGroup.ARMS),
                exercises = originalPlan.weeklySchedule.first {
                    it.dayOfWeek == DayOfWeek.MONDAY
                }.exercises + PlannedExercise(
                    exerciseId = "biceps-curl",
                    nameSnapshot = "Dumbbell biceps curl",
                    targetSets = 2,
                    targetReps = 12,
                    targetWeightKg = 8.0,
                ),
            )
        val pairedPlan = originalPlan.copy(
            weeklySchedule = originalPlan.weeklySchedule.map { day ->
                if (day.dayOfWeek == DayOfWeek.MONDAY) pairedDay else day
            },
        )

        val session = WorkoutSessionFactory.startForDate(
            pairedPlan,
            LocalDate.parse("2026-12-21"),
            Instant.parse("2026-12-21T09:00:00Z"),
        )

        requireNotNull(session)
        assertEquals(listOf(MuscleGroup.CHEST, MuscleGroup.ARMS), session.planSnapshot.muscleGroups)
        assertEquals(setOf("push-up", "biceps-curl"), session.exerciseResults.map { it.exerciseId }.toSet())
    }

    private fun plan(
        status: WorkoutPlanStatus = WorkoutPlanStatus.ACTIVE,
        scheduleStatus: WorkoutDayStatus = WorkoutDayStatus.WORKOUT,
    ): WorkoutPlan = WorkoutPlan(
        id = "v3",
        version = 3,
        status = status,
        weeklySchedule = emptyWorkoutWeek().map { day ->
            if (day.dayOfWeek == DayOfWeek.MONDAY) {
                day.copy(
                    status = scheduleStatus,
                    muscleGroups = if (scheduleStatus == WorkoutDayStatus.WORKOUT) {
                        listOf(MuscleGroup.CHEST)
                    } else {
                        emptyList()
                    },
                    exercises = if (scheduleStatus == WorkoutDayStatus.WORKOUT) {
                        listOf(
                            PlannedExercise(
                                exerciseId = "push-up",
                                nameSnapshot = "Push-up",
                                targetSets = 3,
                                targetReps = 10,
                                targetWeightKg = null,
                            ),
                        )
                    } else {
                        emptyList()
                    },
                )
            } else {
                day
            }
        },
    )
}
