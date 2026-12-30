package com.fitsync.app.domain.validation

import com.fitsync.app.domain.model.WorkoutDayStatus
import com.fitsync.app.domain.model.WorkoutPlan
import com.fitsync.app.domain.model.WorkoutPlanStatus
import com.fitsync.app.domain.model.emptyWorkoutWeek
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test

class GymReminderScheduleCalculatorTest {
    private val utc = ZoneId.of("UTC")

    @Test
    fun usesOnlyWorkoutDaysFromAnActivePlan() {
        val plan = WorkoutPlan(
            id = "v1",
            version = 1,
            status = WorkoutPlanStatus.ACTIVE,
            weeklySchedule = emptyWorkoutWeek().map { day ->
                when (day.dayOfWeek) {
                    DayOfWeek.MONDAY, DayOfWeek.THURSDAY ->
                        day.copy(status = WorkoutDayStatus.WORKOUT)
                    DayOfWeek.SUNDAY -> day.copy(status = WorkoutDayStatus.REST)
                    else -> day
                }
            },
        )

        assertEquals(
            setOf(DayOfWeek.MONDAY, DayOfWeek.THURSDAY),
            GymReminderScheduleCalculator.activeWorkoutDays(plan),
        )
        assertEquals(
            emptySet<DayOfWeek>(),
            GymReminderScheduleCalculator.activeWorkoutDays(
                plan.copy(status = WorkoutPlanStatus.PAUSED),
            ),
        )
    }

    @Test
    fun schedulesTodayWhenWorkoutTimeIsStillAhead() {
        val actual = GymReminderScheduleCalculator.nextOccurrence(
            dayOfWeek = DayOfWeek.MONDAY,
            time = LocalTime.of(18, 30),
            now = Instant.parse("2026-03-02T17:00:00Z"),
            zoneId = utc,
        )

        assertEquals(Instant.parse("2026-03-02T18:30:00Z"), actual)
    }

    @Test
    fun skipsToFollowingWeekWhenTheWorkoutTimeHasPassed() {
        val actual = GymReminderScheduleCalculator.nextOccurrence(
            dayOfWeek = DayOfWeek.MONDAY,
            time = LocalTime.of(18, 30),
            now = Instant.parse("2026-03-02T18:30:00Z"),
            zoneId = utc,
        )

        assertEquals(Instant.parse("2026-03-09T18:30:00Z"), actual)
    }
}
