package com.fitsync.app.core.notifications

import android.content.Context
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Operation
import com.fitsync.app.domain.model.GymReminderSchedule
import com.fitsync.app.domain.validation.GymReminderScheduleCalculator
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object GymReminderWorkScheduler {
    suspend fun replaceSchedule(
        context: Context,
        uid: String,
        schedule: GymReminderSchedule,
    ) {
        val workManager = WorkManager.getInstance(context)
        workManager.cancelAllWorkByTag(tagFor(uid)).awaitCompletion()
        if (!schedule.isEnabled) return

        val time = LocalTime.of(schedule.hour, schedule.minute)
        val zoneId = ZoneId.systemDefault()
        schedule.workoutDays.sortedBy { it.value }.forEach { day ->
            val nextOccurrence = GymReminderScheduleCalculator.nextOccurrence(
                dayOfWeek = day,
                time = time,
                now = Instant.now(),
                zoneId = zoneId,
            )
            enqueue(
                workManager = workManager,
                uid = uid,
                dayName = day.name,
                generation = schedule.generation,
                expectedDate = nextOccurrence.atZone(zoneId).toLocalDate(),
                triggerAt = nextOccurrence,
                policy = ExistingWorkPolicy.REPLACE,
            )
        }
    }

    suspend fun enqueueNextOccurrence(
        context: Context,
        uid: String,
        dayName: String,
        generation: String,
        expectedDate: LocalDate,
        triggerAt: Instant,
    ) {
        enqueue(
            workManager = WorkManager.getInstance(context),
            uid = uid,
            dayName = dayName,
            generation = generation,
            expectedDate = expectedDate,
            triggerAt = triggerAt,
            policy = ExistingWorkPolicy.APPEND_OR_REPLACE,
        )
    }

    private suspend fun enqueue(
        workManager: WorkManager,
        uid: String,
        dayName: String,
        generation: String,
        expectedDate: LocalDate,
        triggerAt: Instant,
        policy: ExistingWorkPolicy,
    ) {
        val initialDelay = (triggerAt.toEpochMilli() - System.currentTimeMillis())
            .coerceAtLeast(0L)
        val input = Data.Builder()
            .putString(GymReminderWorker.KEY_UID, uid)
            .putString(GymReminderWorker.KEY_DAY_NAME, dayName)
            .putString(GymReminderWorker.KEY_GENERATION, generation)
            .putString(GymReminderWorker.KEY_EXPECTED_DATE, expectedDate.toString())
            .build()
        val request = OneTimeWorkRequestBuilder<GymReminderWorker>()
            .setInputData(input)
            .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
            .addTag(tagFor(uid))
            .build()
        workManager.enqueueUniqueWork(
            uniqueName(uid, dayName),
            policy,
            request,
        ).awaitCompletion()
    }

    private suspend fun Operation.awaitCompletion() {
        withContext(Dispatchers.IO) {
            result.get()
        }
    }

    private fun tagFor(uid: String) = "fitsync_gym_reminder_$uid"
    private fun uniqueName(uid: String, dayName: String) = "${tagFor(uid)}_$dayName"
}
