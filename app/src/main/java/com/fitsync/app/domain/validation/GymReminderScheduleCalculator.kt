package com.fitsync.app.domain.validation

import com.fitsync.app.domain.model.WorkoutDayStatus
import com.fitsync.app.domain.model.WorkoutPlan
import com.fitsync.app.domain.model.WorkoutPlanStatus
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

object GymReminderScheduleCalculator {
    fun activeWorkoutDays(plan: WorkoutPlan?): Set<DayOfWeek> =
        if (plan?.status == WorkoutPlanStatus.ACTIVE) {
            plan.weeklySchedule
                .filter { it.status == WorkoutDayStatus.WORKOUT }
                .map { it.dayOfWeek }
                .toSet()
        } else {
            emptySet()
        }

    fun nextOccurrence(
        dayOfWeek: DayOfWeek,
        time: LocalTime,
        now: Instant,
        zoneId: ZoneId,
    ): Instant {
        var date: LocalDate = now.atZone(zoneId).toLocalDate()
        var occurrence = date.atTime(time).atZone(zoneId).toInstant()
        while (date.dayOfWeek != dayOfWeek || occurrence <= now) {
            date = date.plusDays(1)
            occurrence = date.atTime(time).atZone(zoneId).toInstant()
        }
        return occurrence
    }
}
