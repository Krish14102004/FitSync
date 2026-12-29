package com.fitsync.app.domain.model

import com.fitsync.app.domain.validation.WorkoutSessionValidator
import java.time.Instant
import java.time.LocalDate

object WorkoutSessionFactory {
    fun startForDate(
        plan: WorkoutPlan,
        date: LocalDate,
        startedAt: Instant,
    ): WorkoutSession? {
        if (plan.status != WorkoutPlanStatus.ACTIVE) return null
        val day = plan.weeklySchedule.firstOrNull { it.dayOfWeek == date.dayOfWeek }
            ?.takeIf { it.status == WorkoutDayStatus.WORKOUT }
            ?: return null

        val session = WorkoutSession(
            id = "session-$date",
            scheduledDate = date,
            planId = plan.id,
            planVersion = plan.version,
            planSnapshot = day.copy(exercises = day.exercises.toList()),
            status = WorkoutSessionStatus.IN_PROGRESS,
            startedAt = startedAt,
            completedAt = null,
            exerciseResults = day.exercises.map { exercise ->
                WorkoutExerciseResult(
                    exerciseId = exercise.exerciseId,
                    sets = (1..exercise.targetSets).map { setNumber ->
                        WorkoutSetResult(
                            setNumber = setNumber,
                            repetitions = null,
                            weightKg = null,
                            isCompleted = false,
                        )
                    },
                )
            },
        )
        return session.takeIf { WorkoutSessionValidator.validate(it) == null }
    }
}
