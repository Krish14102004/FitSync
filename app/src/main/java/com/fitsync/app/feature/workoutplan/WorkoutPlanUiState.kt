package com.fitsync.app.feature.workoutplan

import com.fitsync.app.domain.model.PlannedExercise
import com.fitsync.app.domain.model.MuscleGroup
import com.fitsync.app.domain.model.WorkoutDayPlan
import com.fitsync.app.domain.model.WorkoutDayStatus
import com.fitsync.app.domain.model.WorkoutPlan
import com.fitsync.app.domain.model.emptyWorkoutWeek
import com.fitsync.app.domain.validation.WorkoutPlanValidationError
import java.time.DayOfWeek

data class WorkoutPlanUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isUpdatingStatus: Boolean = false,
    val currentPlan: WorkoutPlan? = null,
    val days: List<WorkoutDayDraft> = emptyWorkoutWeek().map(WorkoutDayPlan::toDraft),
    val expandedDay: DayOfWeek? = DayOfWeek.MONDAY,
    val isDirty: Boolean = false,
    val loadError: WorkoutPlanUiError? = null,
    val actionError: WorkoutPlanUiError? = null,
    val validationError: WorkoutPlanValidationError? = null,
    val savedVersion: Int? = null,
)

data class WorkoutDayDraft(
    val dayOfWeek: DayOfWeek,
    val status: WorkoutDayStatus,
    val muscleGroups: List<MuscleGroup>,
    val exercises: List<PlannedExerciseDraft>,
)

data class PlannedExerciseDraft(
    val exerciseId: String,
    val nameSnapshot: String,
    val targetSets: String,
    val targetReps: String,
    val targetWeightKg: String,
)

enum class WorkoutPlanUiError {
    NETWORK,
    PERMISSION_DENIED,
    INVALID_DATA,
    NO_PLAN,
    UNKNOWN,
}

internal fun WorkoutDayPlan.toDraft(): WorkoutDayDraft =
    WorkoutDayDraft(
        dayOfWeek = dayOfWeek,
        status = status,
        muscleGroups = muscleGroups,
        exercises = exercises.map(PlannedExercise::toDraft),
    )

private fun PlannedExercise.toDraft(): PlannedExerciseDraft =
    PlannedExerciseDraft(
        exerciseId = exerciseId,
        nameSnapshot = nameSnapshot,
        targetSets = targetSets.toString(),
        targetReps = targetReps.toString(),
        targetWeightKg = targetWeightKg?.toString().orEmpty(),
    )
