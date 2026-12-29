package com.fitsync.app.feature.workoutsession

import com.fitsync.app.domain.model.WorkoutDayPlan
import com.fitsync.app.domain.model.WorkoutPlan
import com.fitsync.app.domain.model.WorkoutSession
import com.fitsync.app.domain.model.WorkoutSessionResult
import com.fitsync.app.domain.model.WorkoutSessionStatus
import com.fitsync.app.domain.model.WorkoutSetResult
import java.time.LocalDate
import com.fitsync.app.R

data class WorkoutSessionUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isDirty: Boolean = false,
    val today: LocalDate = LocalDate.now(),
    val plan: WorkoutPlan? = null,
    val todayWorkout: WorkoutDayPlan? = null,
    val session: WorkoutSession? = null,
    val setDrafts: List<WorkoutSetDraft> = emptyList(),
    val recentSessions: List<WorkoutSession> = emptyList(),
    val previousPerformance: Map<String, List<WorkoutSetResult>> = emptyMap(),
    val loadError: WorkoutSessionUiError? = null,
    val actionError: WorkoutSessionUiError? = null,
)

data class WorkoutSetDraft(
    val exerciseId: String,
    val setNumber: Int,
    val repetitions: String,
    val weightKg: String,
    val isCompleted: Boolean,
)

enum class WorkoutSessionUiError {
    NETWORK,
    PERMISSION_DENIED,
    INVALID_DATA,
    INVALID_SET_INPUT,
    UNKNOWN,
}

internal fun WorkoutSessionResult.Failure.toUiError(): WorkoutSessionUiError =
    when (reason) {
        com.fitsync.app.domain.model.WorkoutSessionFailure.NETWORK ->
            WorkoutSessionUiError.NETWORK
        com.fitsync.app.domain.model.WorkoutSessionFailure.PERMISSION_DENIED ->
            WorkoutSessionUiError.PERMISSION_DENIED
        com.fitsync.app.domain.model.WorkoutSessionFailure.INVALID_DATA ->
            WorkoutSessionUiError.INVALID_DATA
        com.fitsync.app.domain.model.WorkoutSessionFailure.UNKNOWN ->
            WorkoutSessionUiError.UNKNOWN
    }

internal fun WorkoutSessionStatus.toUiStringResource(): Int =
    when (this) {
        WorkoutSessionStatus.IN_PROGRESS -> com.fitsync.app.R.string.workout_session_status_in_progress
        WorkoutSessionStatus.COMPLETED -> com.fitsync.app.R.string.workout_session_status_completed
        WorkoutSessionStatus.PARTIAL -> com.fitsync.app.R.string.workout_session_status_partial
        WorkoutSessionStatus.SKIPPED -> com.fitsync.app.R.string.workout_session_status_skipped
    }

internal fun WorkoutSessionUiError.toUiStringResource(): Int =
    when (this) {
        WorkoutSessionUiError.NETWORK -> R.string.workout_session_error_network
        WorkoutSessionUiError.PERMISSION_DENIED -> R.string.workout_session_error_permission
        WorkoutSessionUiError.INVALID_DATA -> R.string.workout_session_error_invalid_data
        WorkoutSessionUiError.INVALID_SET_INPUT -> R.string.workout_session_error_invalid_input
        WorkoutSessionUiError.UNKNOWN -> R.string.workout_session_error_unknown
    }
