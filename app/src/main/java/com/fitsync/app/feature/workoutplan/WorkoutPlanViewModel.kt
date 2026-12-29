package com.fitsync.app.feature.workoutplan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fitsync.app.domain.model.ExerciseCatalog
import com.fitsync.app.domain.model.MuscleGroup
import com.fitsync.app.domain.model.PlannedExercise
import com.fitsync.app.domain.model.WorkoutDayPlan
import com.fitsync.app.domain.model.WorkoutDayStatus
import com.fitsync.app.domain.model.WorkoutPlanFailure
import com.fitsync.app.domain.model.WorkoutPlanResult
import com.fitsync.app.domain.model.WorkoutPlanStatus
import com.fitsync.app.domain.usecase.GetCurrentWorkoutPlan
import com.fitsync.app.domain.usecase.SaveWorkoutPlanVersion
import com.fitsync.app.domain.usecase.UpdateWorkoutPlanStatus
import com.fitsync.app.domain.validation.WorkoutPlanValidationError
import com.fitsync.app.domain.validation.WorkoutPlanValidator
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.DayOfWeek

@HiltViewModel
class WorkoutPlanViewModel @Inject constructor(
    private val getCurrentWorkoutPlan: GetCurrentWorkoutPlan,
    private val saveWorkoutPlanVersion: SaveWorkoutPlanVersion,
    private val updateWorkoutPlanStatus: UpdateWorkoutPlanStatus,
) : ViewModel() {
    private val mutableUiState = MutableStateFlow(WorkoutPlanUiState(isLoading = true))
    val uiState = mutableUiState.asStateFlow()
    private var currentUid: String? = null

    fun load(uid: String) {
        if (currentUid == uid && !mutableUiState.value.isLoading &&
            mutableUiState.value.loadError == null
        ) {
            return
        }
        currentUid = uid
        mutableUiState.value = WorkoutPlanUiState(isLoading = true)
        viewModelScope.launch {
            when (val result = getCurrentWorkoutPlan(uid)) {
                is WorkoutPlanResult.Success -> {
                    val plan = result.value
                    mutableUiState.update {
                        it.copy(
                            isLoading = false,
                            currentPlan = plan,
                            days = plan?.weeklySchedule?.map(WorkoutDayPlan::toDraft)
                                ?: WorkoutPlanUiState().days,
                            expandedDay = plan?.weeklySchedule
                                ?.firstOrNull { day -> day.status == WorkoutDayStatus.WORKOUT }
                                ?.dayOfWeek
                                ?: plan?.weeklySchedule?.firstOrNull()?.dayOfWeek,
                            loadError = null,
                        )
                    }
                }
                is WorkoutPlanResult.Failure -> mutableUiState.update {
                    it.copy(
                        isLoading = false,
                        loadError = result.reason.toUiError(),
                    )
                }
            }
        }
    }

    fun retryLoad() {
        val uid = currentUid ?: return
        currentUid = null
        load(uid)
    }

    fun selectDay(dayOfWeek: DayOfWeek) {
        mutableUiState.update {
            it.copy(expandedDay = if (it.expandedDay == dayOfWeek) null else dayOfWeek)
        }
    }

    fun updateDayStatus(dayOfWeek: DayOfWeek, status: WorkoutDayStatus) {
        updateDays { days ->
            days.map { day ->
                if (day.dayOfWeek != dayOfWeek) {
                    day
                } else if (status == WorkoutDayStatus.WORKOUT) {
                    day.copy(
                        status = status,
                        muscleGroups = day.muscleGroups.ifEmpty { listOf(MuscleGroup.CHEST) },
                    )
                } else {
                    day.copy(
                        status = status,
                        muscleGroups = emptyList(),
                        exercises = emptyList(),
                    )
                }
            }
        }
    }

    fun toggleMuscleGroup(dayOfWeek: DayOfWeek, muscleGroup: MuscleGroup) {
        if (muscleGroup == MuscleGroup.REST) return
        val selectedGroups = mutableUiState.value.days
            .firstOrNull { it.dayOfWeek == dayOfWeek }
            ?.muscleGroups
            .orEmpty()
        if (muscleGroup !in selectedGroups && selectedGroups.size >= MAX_MUSCLE_GROUPS_PER_DAY) {
            return
        }
        updateDays { days ->
            days.map { day ->
                if (day.dayOfWeek == dayOfWeek) {
                    val updatedGroups = if (muscleGroup in day.muscleGroups) {
                        day.muscleGroups - muscleGroup
                    } else {
                        day.muscleGroups + muscleGroup
                    }
                    day.copy(
                        status = WorkoutDayStatus.WORKOUT,
                        muscleGroups = updatedGroups,
                        exercises = day.exercises.filter { exercise ->
                            ExerciseCatalog.starterExercises.any {
                                it.id == exercise.exerciseId &&
                                    it.primaryMuscleGroup in updatedGroups
                            }
                        },
                    )
                } else {
                    day
                }
            }
        }
    }

    fun toggleExercise(dayOfWeek: DayOfWeek, exerciseId: String) {
        val catalogExercise = ExerciseCatalog.starterExercises
            .firstOrNull { it.id == exerciseId } ?: return
        updateDays { days ->
            days.map { day ->
                if (day.dayOfWeek != dayOfWeek ||
                    day.status != WorkoutDayStatus.WORKOUT ||
                    catalogExercise.primaryMuscleGroup !in day.muscleGroups
                ) {
                    day
                } else {
                    val existing = day.exercises.firstOrNull { it.exerciseId == exerciseId }
                    day.copy(
                        exercises = if (existing == null) {
                            day.exercises + PlannedExerciseDraft(
                                exerciseId = catalogExercise.id,
                                nameSnapshot = catalogExercise.name,
                                targetSets = DEFAULT_TARGET_SETS.toString(),
                                targetReps = DEFAULT_TARGET_REPS.toString(),
                                targetWeightKg = "",
                            )
                        } else {
                            day.exercises.filterNot { it.exerciseId == exerciseId }
                        },
                    )
                }
            }
        }
    }

    fun updateExerciseTarget(
        dayOfWeek: DayOfWeek,
        exerciseId: String,
        field: ExerciseTargetField,
        value: String,
    ) {
        val allowed = when (field) {
            ExerciseTargetField.SETS,
            ExerciseTargetField.REPS,
            -> value.length <= MAX_INTEGER_TARGET_LENGTH && value.all(Char::isDigit)
            ExerciseTargetField.WEIGHT_KG ->
                value.length <= MAX_WEIGHT_TARGET_LENGTH &&
                    value.all { it.isDigit() || it == '.' } &&
                    value.count { it == '.' } <= 1
        }
        if (!allowed) return

        updateDays { days ->
            days.map { day ->
                if (day.dayOfWeek != dayOfWeek) {
                    day
                } else {
                    day.copy(
                        exercises = day.exercises.map { exercise ->
                            if (exercise.exerciseId != exerciseId) {
                                exercise
                            } else {
                                when (field) {
                                    ExerciseTargetField.SETS -> exercise.copy(targetSets = value)
                                    ExerciseTargetField.REPS -> exercise.copy(targetReps = value)
                                    ExerciseTargetField.WEIGHT_KG ->
                                        exercise.copy(targetWeightKg = value)
                                }
                            }
                        },
                    )
                }
            }
        }
    }

    fun save() {
        val uid = currentUid ?: return
        val state = mutableUiState.value
        if (state.isSaving || !state.isDirty) return
        val schedule = state.days.toWorkoutWeek()
        if (schedule == null) return
        val validationError = WorkoutPlanValidator.validate(schedule)
        if (validationError != null) {
            mutableUiState.update {
                it.copy(validationError = validationError, actionError = null)
            }
            return
        }

        viewModelScope.launch {
            mutableUiState.update {
                it.copy(isSaving = true, actionError = null, validationError = null)
            }
            when (val result = saveWorkoutPlanVersion(uid, schedule)) {
                is WorkoutPlanResult.Success -> {
                    val plan = result.value
                    mutableUiState.update {
                        it.copy(
                            isSaving = false,
                            currentPlan = plan,
                            days = plan.weeklySchedule.map(WorkoutDayPlan::toDraft),
                            isDirty = false,
                            savedVersion = plan.version,
                        )
                    }
                }
                is WorkoutPlanResult.Failure -> mutableUiState.update {
                    it.copy(
                        isSaving = false,
                        actionError = result.reason.toUiError(),
                    )
                }
            }
        }
    }

    fun togglePlanStatus() {
        val uid = currentUid ?: return
        val state = mutableUiState.value
        val plan = state.currentPlan ?: return
        if (state.isUpdatingStatus || state.isSaving || state.isDirty) return
        val updatedStatus = if (plan.status == WorkoutPlanStatus.ACTIVE) {
            WorkoutPlanStatus.PAUSED
        } else {
            WorkoutPlanStatus.ACTIVE
        }

        viewModelScope.launch {
            mutableUiState.update {
                it.copy(isUpdatingStatus = true, actionError = null)
            }
            when (val result = updateWorkoutPlanStatus(uid, updatedStatus)) {
                is WorkoutPlanResult.Success -> mutableUiState.update {
                    it.copy(
                        isUpdatingStatus = false,
                        currentPlan = it.currentPlan?.copy(status = updatedStatus),
                    )
                }
                is WorkoutPlanResult.Failure -> mutableUiState.update {
                    it.copy(
                        isUpdatingStatus = false,
                        actionError = result.reason.toUiError(),
                    )
                }
            }
        }
    }

    private fun updateDays(transform: (List<WorkoutDayDraft>) -> List<WorkoutDayDraft>) {
        val state = mutableUiState.value
        if (state.isSaving || state.isUpdatingStatus || state.isLoading) return
        val updatedDays = transform(state.days)
        if (updatedDays == state.days) return
        mutableUiState.update {
            it.copy(
                days = updatedDays,
                isDirty = true,
                actionError = null,
                validationError = null,
                savedVersion = null,
            )
        }
    }

    private fun List<WorkoutDayDraft>.toWorkoutWeek(): List<WorkoutDayPlan>? {
        val schedule = map { day ->
            val exercises = day.exercises.map { exercise ->
                val sets = exercise.targetSets.toIntOrNull()
                if (sets == null) {
                    setValidationError(WorkoutPlanValidationError.INVALID_TARGET_SETS)
                    return null
                }
                val reps = exercise.targetReps.toIntOrNull()
                if (reps == null) {
                    setValidationError(WorkoutPlanValidationError.INVALID_TARGET_REPS)
                    return null
                }
                val weight = exercise.targetWeightKg.toDoubleOrNull()
                if (exercise.targetWeightKg.isNotBlank() && weight == null) {
                    setValidationError(WorkoutPlanValidationError.INVALID_TARGET_WEIGHT)
                    return null
                }
                PlannedExercise(
                    exerciseId = exercise.exerciseId,
                    nameSnapshot = exercise.nameSnapshot,
                    targetSets = sets,
                    targetReps = reps,
                    targetWeightKg = weight,
                )
            }
            WorkoutDayPlan(
                dayOfWeek = day.dayOfWeek,
                status = day.status,
                muscleGroups = day.muscleGroups,
                exercises = exercises,
            )
        }
        return schedule
    }

    private fun setValidationError(error: WorkoutPlanValidationError) {
        mutableUiState.update { it.copy(validationError = error, actionError = null) }
    }

    private fun WorkoutPlanFailure.toUiError(): WorkoutPlanUiError =
        when (this) {
            WorkoutPlanFailure.NETWORK -> WorkoutPlanUiError.NETWORK
            WorkoutPlanFailure.PERMISSION_DENIED -> WorkoutPlanUiError.PERMISSION_DENIED
            WorkoutPlanFailure.INVALID_DATA -> WorkoutPlanUiError.INVALID_DATA
            WorkoutPlanFailure.NO_PLAN -> WorkoutPlanUiError.NO_PLAN
            WorkoutPlanFailure.UNKNOWN -> WorkoutPlanUiError.UNKNOWN
        }

    private companion object {
        const val DEFAULT_TARGET_SETS = 3
        const val DEFAULT_TARGET_REPS = 10
        const val MAX_MUSCLE_GROUPS_PER_DAY = 2
        const val MAX_INTEGER_TARGET_LENGTH = 3
        const val MAX_WEIGHT_TARGET_LENGTH = 7
    }
}

enum class ExerciseTargetField {
    SETS,
    REPS,
    WEIGHT_KG,
}
