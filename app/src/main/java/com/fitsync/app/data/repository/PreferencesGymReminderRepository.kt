package com.fitsync.app.data.repository

import android.content.Context
import android.util.Log
import androidx.datastore.preferences.core.edit
import com.fitsync.app.core.notifications.GymReminderWorkScheduler
import com.fitsync.app.data.local.datastore.GymReminderPreferenceKeys
import com.fitsync.app.data.local.datastore.gymReminderDataStore
import com.fitsync.app.data.local.datastore.gymReminderSchedule
import com.fitsync.app.domain.model.GymReminderFailure
import com.fitsync.app.domain.model.GymReminderResult
import com.fitsync.app.domain.model.GymReminderSchedule
import com.fitsync.app.domain.model.GymReminderSettings
import com.fitsync.app.domain.model.WorkoutPlan
import com.fitsync.app.domain.repository.GymReminderRepository
import com.fitsync.app.domain.validation.GymReminderScheduleCalculator
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import java.util.UUID
import java.util.concurrent.ExecutionException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@Singleton
class PreferencesGymReminderRepository @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : GymReminderRepository {
    private val mutex = Mutex()

    override suspend fun getSettings(uid: String): GymReminderResult<GymReminderSettings> {
        if (uid.isBlank()) return GymReminderResult.Failure(GymReminderFailure.INVALID_USER)
        return try {
            val stored = context.gymReminderDataStore.data.first().gymReminderSchedule(uid)
            GymReminderResult.Success(
                GymReminderSettings(
                    isEnabled = stored.enabled,
                    hour = stored.hour,
                    minute = stored.minute,
                ),
            )
        } catch (exception: IOException) {
            Log.e(LOG_TAG, "Unable to load reminder settings.", exception)
            GymReminderResult.Failure(GymReminderFailure.LOCAL_STORAGE)
        }
    }

    override suspend fun saveSettings(
        uid: String,
        settings: GymReminderSettings,
        plan: WorkoutPlan?,
    ): GymReminderResult<Unit> {
        if (uid.isBlank()) return GymReminderResult.Failure(GymReminderFailure.INVALID_USER)
        if (!settings.isValid) return GymReminderResult.Failure(GymReminderFailure.INVALID_SETTINGS)

        return mutex.withLock {
            val schedule = scheduleFor(settings, plan)
            try {
                persistSchedule(uid, schedule)
                GymReminderWorkScheduler.replaceSchedule(context, uid, schedule)
                GymReminderResult.Success(Unit)
            } catch (exception: IOException) {
                Log.e(LOG_TAG, "Unable to save reminder settings.", exception)
                GymReminderResult.Failure(GymReminderFailure.LOCAL_STORAGE)
            } catch (exception: ExecutionException) {
                Log.e(LOG_TAG, "Unable to schedule reminders.", exception)
                GymReminderResult.Failure(GymReminderFailure.SCHEDULING)
            } catch (exception: InterruptedException) {
                Thread.currentThread().interrupt()
                Log.e(LOG_TAG, "Reminder scheduling was interrupted.", exception)
                GymReminderResult.Failure(GymReminderFailure.SCHEDULING)
            }
        }
    }

    override suspend fun syncSchedule(
        uid: String,
        plan: WorkoutPlan?,
    ): GymReminderResult<Unit> {
        if (uid.isBlank()) return GymReminderResult.Failure(GymReminderFailure.INVALID_USER)

        return mutex.withLock {
            try {
                val current = context.gymReminderDataStore.data.first().gymReminderSchedule(uid)
                val settings = GymReminderSettings(
                    isEnabled = current.enabled,
                    hour = current.hour,
                    minute = current.minute,
                )
                if (!settings.isValid) {
                    return@withLock GymReminderResult.Failure(
                        GymReminderFailure.INVALID_SETTINGS,
                    )
                }
                val schedule = scheduleFor(settings, plan)
                persistSchedule(uid, schedule)
                GymReminderWorkScheduler.replaceSchedule(context, uid, schedule)
                GymReminderResult.Success(Unit)
            } catch (exception: IOException) {
                Log.e(LOG_TAG, "Unable to synchronize reminder settings.", exception)
                GymReminderResult.Failure(GymReminderFailure.LOCAL_STORAGE)
            } catch (exception: ExecutionException) {
                Log.e(LOG_TAG, "Unable to synchronize reminder work.", exception)
                GymReminderResult.Failure(GymReminderFailure.SCHEDULING)
            } catch (exception: InterruptedException) {
                Thread.currentThread().interrupt()
                Log.e(LOG_TAG, "Reminder synchronization was interrupted.", exception)
                GymReminderResult.Failure(GymReminderFailure.SCHEDULING)
            }
        }
    }

    private suspend fun persistSchedule(uid: String, schedule: GymReminderSchedule) {
        context.gymReminderDataStore.edit { preferences ->
            preferences[GymReminderPreferenceKeys.enabled(uid)] = schedule.isEnabled
            preferences[GymReminderPreferenceKeys.hour(uid)] = schedule.hour
            preferences[GymReminderPreferenceKeys.minute(uid)] = schedule.minute
            preferences[GymReminderPreferenceKeys.workoutDays(uid)] =
                schedule.workoutDays.map { it.name }.toSet()
            preferences[GymReminderPreferenceKeys.generation(uid)] = schedule.generation
        }
    }

    private fun scheduleFor(
        settings: GymReminderSettings,
        plan: WorkoutPlan?,
    ): GymReminderSchedule =
        GymReminderSchedule(
            isEnabled = settings.isEnabled,
            hour = settings.hour,
            minute = settings.minute,
            workoutDays = GymReminderScheduleCalculator.activeWorkoutDays(plan),
            generation = UUID.randomUUID().toString(),
        )

    private companion object {
        const val LOG_TAG = "FitSyncReminderRepo"
    }
}
