package com.fitsync.app.feature.workoutsession

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fitsync.app.domain.model.WorkoutExerciseResult
import com.fitsync.app.domain.model.WorkoutPlanResult
import com.fitsync.app.domain.model.WorkoutSession
import com.fitsync.app.domain.model.WorkoutSessionFactory
import com.fitsync.app.domain.model.WorkoutSessionResult
import com.fitsync.app.domain.model.WorkoutSessionStatus
import com.fitsync.app.domain.model.WorkoutSetResult
import com.fitsync.app.domain.usecase.GetCurrentWorkoutPlan
import com.fitsync.app.domain.usecase.GetRecentWorkoutSessions
import com.fitsync.app.domain.usecase.SaveWorkoutSession
import com.fitsync.app.domain.validation.WorkoutSessionValidator
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Instant
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class WorkoutSessionViewModel @Inject constructor(
    private val getCurrentWorkoutPlan: GetCurrentWorkoutPlan,
    private val getRecentWorkoutSessions: GetRecentWorkoutSessions,
    private val saveWorkoutSession: SaveWorkoutSession,
) : ViewModel() {
    private val mutableUiState = MutableStateFlow(WorkoutSessionUiState())
    val uiState = mutableUiState.asStateFlow()
    private var currentUid: String? = null

    fun load(uid: String, forceRefresh: Boolean = false) {
        if (uid.isBlank()) return
        if (!forceRefresh && currentUid == uid &&
            !mutableUiState.value.isLoading && mutableUiState.value.loadError == null
        ) {
            return
        }
        currentUid = uid
        val today = LocalDate.now()
        mutableUiState.value = WorkoutSessionUiState(isLoading = true, today = today)
        viewModelScope.launch {
            val plan = when (val result = getCurrentWorkoutPlan(uid)) {
                is WorkoutPlanResult.Success -> result.value
                is WorkoutPlanResult.Failure -> {
                    mutableUiState.update {
                        it.copy(isLoading = false, loadError = result.toUiError())
                    }
                    return@launch
                }
            }
            val sessions = when (val result = getRecentWorkoutSessions(uid)) {
                is WorkoutSessionResult.Success -> result.value
                is WorkoutSessionResult.Failure -> {
                    mutableUiState.update {
                        it.copy(isLoading = false, loadError = result.toUiError())
                    }
                    return@launch
                }
            }
            val day = plan?.weeklySchedule?.firstOrNull { it.dayOfWeek == today.dayOfWeek }
            val session = sessions.firstOrNull { it.scheduledDate == today }
            mutableUiState.update {
                it.copy(
                    isLoading = false,
                    plan = plan,
                    todayWorkout = session?.planSnapshot ?: day,
                    session = session,
                    setDrafts = session?.toDrafts().orEmpty(),
                    recentSessions = sessions.sortedByDescending { item -> item.scheduledDate },
                    previousPerformance = sessions.previousPerformance(today),
                    loadError = null,
                )
            }
        }
    }

    fun retryLoad() {
        val uid = currentUid ?: return
        currentUid = null
        load(uid, forceRefresh = true)
    }

    fun startWorkout() {
        val state = mutableUiState.value
        val plan = state.plan ?: return
        if (state.isSaving || state.session != null) return
        val session = WorkoutSessionFactory.startForDate(
            plan = plan,
            date = state.today,
            startedAt = Instant.now(),
        ) ?: return
        persist(session)
    }

    fun updateSetRepetitions(exerciseId: String, setNumber: Int, value: String) {
        if (value.length > INTEGER_INPUT_LIMIT || value.any { !it.isDigit() }) return
        updateSet(exerciseId, setNumber) { it.copy(repetitions = value) }
    }

    fun updateSetWeight(exerciseId: String, setNumber: Int, value: String) {
        if (value.length > WEIGHT_INPUT_LIMIT ||
            value.any { !it.isDigit() && it != '.' } ||
            value.count { it == '.' } > 1
        ) {
            return
        }
        updateSet(exerciseId, setNumber) { it.copy(weightKg = value) }
    }

    fun updateSetCompletion(exerciseId: String, setNumber: Int, isCompleted: Boolean) {
        updateSet(exerciseId, setNumber) { it.copy(isCompleted = isCompleted) }
    }

    fun saveProgress() {
        val session = mutableUiState.value.session ?: return
        if (session.status != WorkoutSessionStatus.IN_PROGRESS) return
        persist(session.withDraftResults() ?: return)
    }

    fun finishWorkout() {
        val session = mutableUiState.value.session ?: return
        if (session.status != WorkoutSessionStatus.IN_PROGRESS) return
        val updated = session.withDraftResults() ?: return
        val allSetsComplete = updated.planSnapshot.exercises.all { planned ->
            updated.exerciseResults
                .firstOrNull { it.exerciseId == planned.exerciseId }
                ?.sets
                ?.all { it.isCompleted } == true
        }
        persist(
            updated.copy(
                status = if (allSetsComplete) {
                    WorkoutSessionStatus.COMPLETED
                } else {
                    WorkoutSessionStatus.PARTIAL
                },
                completedAt = Instant.now(),
            ),
        )
    }

    fun skipWorkout() {
        val state = mutableUiState.value
        val existingSession = state.session
        if (state.isSaving ||
            (existingSession != null && existingSession.status != WorkoutSessionStatus.IN_PROGRESS)
        ) {
            return
        }
        val current = existingSession ?: state.plan?.let { plan ->
            WorkoutSessionFactory.startForDate(plan, state.today, Instant.now())
        } ?: return
        val withDrafts = if (existingSession == null) current else {
            current.withDraftResults() ?: return
        }
        val updated = withDrafts.copy(
            status = WorkoutSessionStatus.SKIPPED,
            completedAt = Instant.now(),
        )
        persist(updated)
    }

    private fun updateSet(
        exerciseId: String,
        setNumber: Int,
        transform: (WorkoutSetDraft) -> WorkoutSetDraft,
    ) {
        val state = mutableUiState.value
        if (state.isSaving || state.session?.status != WorkoutSessionStatus.IN_PROGRESS) return
        val updated = state.setDrafts.map { draft ->
            if (draft.exerciseId == exerciseId && draft.setNumber == setNumber) {
                transform(draft)
            } else {
                draft
            }
        }
        if (updated == state.setDrafts) return
        mutableUiState.update {
            it.copy(setDrafts = updated, isDirty = true, actionError = null)
        }
    }

    private fun WorkoutSession.withDraftResults(): WorkoutSession? {
        val drafts = mutableUiState.value.setDrafts
        val exerciseResults = planSnapshot.exercises.map { planned ->
            val sets = drafts
                .filter { it.exerciseId == planned.exerciseId }
                .sortedBy { it.setNumber }
                .map { draft ->
                    val repetitions = draft.repetitions.toIntOrNull()
                    if (draft.repetitions.isNotBlank() && repetitions == null) {
                        reportInvalidSetInput()
                        return null
                    }
                    val weight = draft.weightKg.toDoubleOrNull()
                    if (draft.weightKg.isNotBlank() && weight == null) {
                        reportInvalidSetInput()
                        return null
                    }
                    WorkoutSetResult(
                        setNumber = draft.setNumber,
                        repetitions = repetitions,
                        weightKg = weight,
                        isCompleted = draft.isCompleted,
                    )
                }
            WorkoutExerciseResult(planned.exerciseId, sets)
        }
        val updated = copy(exerciseResults = exerciseResults)
        if (WorkoutSessionValidator.validate(updated) != null) {
            reportInvalidSetInput()
            return null
        }
        return updated
    }

    private fun reportInvalidSetInput() {
        mutableUiState.update {
            it.copy(actionError = WorkoutSessionUiError.INVALID_SET_INPUT)
        }
    }

    private fun persist(session: WorkoutSession) {
        val uid = currentUid ?: return
        val state = mutableUiState.value
        if (state.isSaving) return
        if (WorkoutSessionValidator.validate(session) != null) {
            mutableUiState.update { it.copy(actionError = WorkoutSessionUiError.INVALID_SET_INPUT) }
            return
        }
        viewModelScope.launch {
            mutableUiState.update { it.copy(isSaving = true, actionError = null) }
            when (val result = saveWorkoutSession(uid, session)) {
                is WorkoutSessionResult.Success -> {
                    mutableUiState.update { current ->
                        val history = (current.recentSessions.filterNot { it.id == session.id } + session)
                            .sortedByDescending { it.scheduledDate }
                            .take(100)
                        current.copy(
                            isSaving = false,
                            isDirty = false,
                            session = session,
                            todayWorkout = session.planSnapshot,
                            setDrafts = session.toDrafts(),
                            recentSessions = history,
                            previousPerformance = history.previousPerformance(current.today),
                        )
                    }
                }
                is WorkoutSessionResult.Failure -> mutableUiState.update {
                    it.copy(isSaving = false, actionError = result.toUiError())
                }
            }
        }
    }

    private fun List<WorkoutSession>.previousPerformance(
        today: LocalDate,
    ): Map<String, List<WorkoutSetResult>> =
        asSequence()
            .filter {
                it.scheduledDate < today &&
                    it.status in setOf(WorkoutSessionStatus.COMPLETED, WorkoutSessionStatus.PARTIAL)
            }
            .sortedByDescending { it.scheduledDate }
            .flatMap { it.exerciseResults.asSequence() }
            .filter { result -> result.sets.any { it.isCompleted } }
            .distinctBy { it.exerciseId }
            .associate { it.exerciseId to it.sets }

    private fun WorkoutSession.toDrafts(): List<WorkoutSetDraft> =
        planSnapshot.exercises.flatMap { planned ->
            val existingSets = exerciseResults
                .firstOrNull { it.exerciseId == planned.exerciseId }
                ?.sets
                .orEmpty()
                .associateBy { it.setNumber }
            val setCount = maxOf(planned.targetSets, existingSets.keys.maxOrNull() ?: 0)
            (1..setCount).map { number ->
                val result = existingSets[number]
                WorkoutSetDraft(
                    exerciseId = planned.exerciseId,
                    setNumber = number,
                    repetitions = result?.repetitions?.toString().orEmpty(),
                    weightKg = result?.weightKg?.toString().orEmpty(),
                    isCompleted = result?.isCompleted ?: false,
                )
            }
        }

    private fun WorkoutPlanResult.Failure.toUiError(): WorkoutSessionUiError =
        when (reason) {
            com.fitsync.app.domain.model.WorkoutPlanFailure.NETWORK ->
                WorkoutSessionUiError.NETWORK
            com.fitsync.app.domain.model.WorkoutPlanFailure.PERMISSION_DENIED ->
                WorkoutSessionUiError.PERMISSION_DENIED
            com.fitsync.app.domain.model.WorkoutPlanFailure.INVALID_DATA ->
                WorkoutSessionUiError.INVALID_DATA
            com.fitsync.app.domain.model.WorkoutPlanFailure.NO_PLAN,
            com.fitsync.app.domain.model.WorkoutPlanFailure.UNKNOWN,
            -> WorkoutSessionUiError.UNKNOWN
        }

    private companion object {
        const val INTEGER_INPUT_LIMIT = 4
        const val WEIGHT_INPUT_LIMIT = 7
    }
}
