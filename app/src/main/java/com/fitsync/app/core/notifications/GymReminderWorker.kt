package com.fitsync.app.core.notifications

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.fitsync.app.data.local.datastore.gymReminderDataStore
import com.fitsync.app.data.local.datastore.gymReminderSchedule
import com.fitsync.app.domain.validation.GymReminderScheduleCalculator
import java.io.IOException
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale
import kotlinx.coroutines.flow.first

class GymReminderWorker(
    appContext: Context,
    workerParameters: WorkerParameters,
) : CoroutineWorker(appContext, workerParameters) {
    override suspend fun doWork(): Result {
        val uid = inputData.getString(KEY_UID) ?: return Result.failure()
        val dayName = inputData.getString(KEY_DAY_NAME) ?: return Result.failure()
        val generation = inputData.getString(KEY_GENERATION) ?: return Result.failure()
        val expectedDate = try {
            LocalDate.parse(inputData.getString(KEY_EXPECTED_DATE) ?: return Result.failure())
        } catch (exception: java.time.format.DateTimeParseException) {
            return Result.failure()
        }
        val day = DayOfWeek.entries.firstOrNull { it.name == dayName } ?: return Result.failure()

        val stored = try {
            applicationContext.gymReminderDataStore.data.first()
                .gymReminderSchedule(uid)
        } catch (exception: IOException) {
            Log.e(LOG_TAG, "Unable to read reminder settings.", exception)
            return Result.retry()
        }
        if (!stored.enabled || stored.generation != generation ||
            day.name !in stored.workoutDays
        ) {
            return Result.success()
        }

        val zoneId = ZoneId.systemDefault()
        if (LocalDate.now(zoneId) == expectedDate &&
            applicationContext.canPostGymReminderNotifications()
        ) {
            showGymReminderNotification(
                context = applicationContext,
                uid = uid,
                dayName = day.getDisplayName(TextStyle.FULL, Locale.getDefault()),
                expectedDate = expectedDate.toString(),
            )
        }

        return try {
            val nextOccurrence = GymReminderScheduleCalculator.nextOccurrence(
                dayOfWeek = day,
                time = LocalTime.of(stored.hour, stored.minute),
                now = Instant.now(),
                zoneId = zoneId,
            )
            GymReminderWorkScheduler.enqueueNextOccurrence(
                context = applicationContext,
                uid = uid,
                dayName = day.name,
                generation = generation,
                expectedDate = nextOccurrence.atZone(zoneId).toLocalDate(),
                triggerAt = nextOccurrence,
            )
            Result.success()
        } catch (exception: java.util.concurrent.ExecutionException) {
            Log.e(LOG_TAG, "Unable to schedule the next reminder.", exception)
            Result.retry()
        } catch (exception: InterruptedException) {
            Thread.currentThread().interrupt()
            Log.e(LOG_TAG, "Scheduling the next reminder was interrupted.", exception)
            Result.retry()
        }
    }

    companion object {
        private const val LOG_TAG = "FitSyncReminderWorker"
        const val KEY_UID = "uid"
        const val KEY_DAY_NAME = "day_name"
        const val KEY_GENERATION = "generation"
        const val KEY_EXPECTED_DATE = "expected_date"
    }
}
