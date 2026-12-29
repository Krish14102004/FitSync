package com.fitsync.app.feature.workoutsession

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fitsync.app.R
import com.fitsync.app.domain.model.MuscleGroup
import com.fitsync.app.domain.model.WorkoutDayStatus
import com.fitsync.app.domain.model.WorkoutPlanStatus
import com.fitsync.app.domain.model.WorkoutSession
import com.fitsync.app.domain.model.WorkoutSessionStatus
import com.fitsync.app.domain.model.WorkoutSetResult
import java.time.format.DateTimeFormatter

@Composable
fun WorkoutExecutionScreen(
    uid: String,
    viewModel: WorkoutSessionViewModel = hiltViewModel(),
) {
    val state = viewModel.uiState.collectAsStateWithLifecycle().value
    LaunchedEffect(uid) {
        viewModel.load(uid, forceRefresh = true)
    }
    WorkoutExecutionContent(
        state = state,
        onRetry = viewModel::retryLoad,
        onStart = viewModel::startWorkout,
        onUpdateRepetitions = viewModel::updateSetRepetitions,
        onUpdateWeight = viewModel::updateSetWeight,
        onUpdateCompletion = viewModel::updateSetCompletion,
        onSaveProgress = viewModel::saveProgress,
        onFinish = viewModel::finishWorkout,
        onSkip = viewModel::skipWorkout,
    )
}

@Composable
internal fun WorkoutExecutionContent(
    state: WorkoutSessionUiState,
    onRetry: () -> Unit,
    onStart: () -> Unit,
    onUpdateRepetitions: (String, Int, String) -> Unit,
    onUpdateWeight: (String, Int, String) -> Unit,
    onUpdateCompletion: (String, Int, Boolean) -> Unit,
    onSaveProgress: () -> Unit,
    onFinish: () -> Unit,
    onSkip: () -> Unit,
) {
    when {
        state.isLoading -> CenteredWorkoutSessionContent {
            CircularProgressIndicator()
        }
        state.loadError != null -> CenteredWorkoutSessionContent {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(24.dp),
            ) {
                Text(
                    text = stringResource(state.loadError.toUiStringResource()),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyLarge,
                )
                Button(onClick = onRetry) {
                    Text(stringResource(R.string.workout_session_retry))
                }
            }
        }
        else -> WorkoutSessionContent(
            state = state,
            onStart = onStart,
            onUpdateRepetitions = onUpdateRepetitions,
            onUpdateWeight = onUpdateWeight,
            onUpdateCompletion = onUpdateCompletion,
            onSaveProgress = onSaveProgress,
            onFinish = onFinish,
            onSkip = onSkip,
        )
    }
}

@Composable
private fun WorkoutSessionContent(
    state: WorkoutSessionUiState,
    onStart: () -> Unit,
    onUpdateRepetitions: (String, Int, String) -> Unit,
    onUpdateWeight: (String, Int, String) -> Unit,
    onUpdateCompletion: (String, Int, Boolean) -> Unit,
    onSaveProgress: () -> Unit,
    onFinish: () -> Unit,
    onSkip: () -> Unit,
) {
    val locale = LocalLocale.current.platformLocale
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.workout_session_title),
                    style = MaterialTheme.typography.headlineSmall,
                )
                Text(
                    text = state.today.format(
                        DateTimeFormatter.ofPattern("EEEE, MMM d", locale),
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item {
            TodayWorkoutCard(
                state = state,
                onStart = onStart,
                onSkip = onSkip,
            )
        }

        state.session?.let { session ->
            item {
                SessionDetailsCard(
                    state = state,
                    session = session,
                    onUpdateRepetitions = onUpdateRepetitions,
                    onUpdateWeight = onUpdateWeight,
                    onUpdateCompletion = onUpdateCompletion,
                    onSaveProgress = onSaveProgress,
                    onFinish = onFinish,
                    onSkip = onSkip,
                )
            }
        }

        item {
            Text(
                text = stringResource(R.string.workout_session_history_title),
                style = MaterialTheme.typography.titleLarge,
            )
        }

        val history = state.recentSessions.filterNot { it.id == state.session?.id }
        if (history.isEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.workout_session_history_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            items(history, key = { it.id }) { session ->
                WorkoutHistoryCard(session)
            }
        }
    }
}

@Composable
private fun TodayWorkoutCard(
    state: WorkoutSessionUiState,
    onStart: () -> Unit,
    onSkip: () -> Unit,
) {
    val workout = state.todayWorkout
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(24.dp),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            when {
                state.session != null -> {
                    Text(
                        text = stringResource(
                            state.session.status.toUiStringResource(),
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = workout?.muscleGroups?.displayName() ?: stringResource(
                            R.string.workout_session_title,
                        ),
                        style = MaterialTheme.typography.headlineSmall,
                    )
                }
                state.plan == null -> {
                    Text(
                        text = stringResource(R.string.workout_session_no_plan),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = stringResource(R.string.workout_session_no_plan_help),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                state.plan.status == WorkoutPlanStatus.PAUSED -> {
                    Text(
                        text = stringResource(R.string.workout_session_plan_paused),
                        style = MaterialTheme.typography.titleLarge,
                    )
                }
                workout?.status == WorkoutDayStatus.REST -> {
                    Text(
                        text = stringResource(R.string.workout_session_rest_day),
                        style = MaterialTheme.typography.titleLarge,
                    )
                }
                workout?.status != WorkoutDayStatus.WORKOUT -> {
                    Text(
                        text = stringResource(R.string.workout_session_not_scheduled),
                        style = MaterialTheme.typography.titleLarge,
                    )
                }
                else -> {
                    Text(
                        text = workout.muscleGroups.displayName(),
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    Text(
                        text = pluralStringResource(
                            R.plurals.workout_session_planned_exercises,
                            workout.exercises.size,
                            workout.exercises.size,
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    workout.exercises.forEach { exercise ->
                        Text(
                            text = pluralStringResource(
                                R.plurals.workout_session_target_summary,
                                exercise.targetSets,
                                exercise.nameSnapshot,
                                exercise.targetSets,
                                exercise.targetReps,
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                    if (state.plan.status == WorkoutPlanStatus.ACTIVE) {
                        Button(
                            onClick = onStart,
                            enabled = !state.isSaving,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(stringResource(R.string.workout_session_start))
                        }
                        OutlinedButton(
                            onClick = onSkip,
                            enabled = !state.isSaving,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(stringResource(R.string.workout_session_skip))
                        }
                    }
                }
            }
            if (state.isSaving) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    Text(stringResource(R.string.workout_session_saving))
                }
            }
            if (state.session == null) {
                state.actionError?.let { error ->
                    Text(
                        text = stringResource(error.toUiStringResource()),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
    }
}

@Composable
private fun SessionDetailsCard(
    state: WorkoutSessionUiState,
    session: WorkoutSession,
    onUpdateRepetitions: (String, Int, String) -> Unit,
    onUpdateWeight: (String, Int, String) -> Unit,
    onUpdateCompletion: (String, Int, Boolean) -> Unit,
    onSaveProgress: () -> Unit,
    onFinish: () -> Unit,
    onSkip: () -> Unit,
) {
    val isEditable = session.status == WorkoutSessionStatus.IN_PROGRESS && !state.isSaving
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(24.dp),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = stringResource(R.string.workout_session_actual_title),
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                text = stringResource(R.string.workout_session_plan_version, session.planVersion),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            session.planSnapshot.exercises.forEach { planned ->
                val sets = state.setDrafts.filter { it.exerciseId == planned.exerciseId }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(planned.nameSnapshot, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = pluralStringResource(
                            R.plurals.workout_session_target_summary,
                            planned.targetSets,
                            planned.nameSnapshot,
                            planned.targetSets,
                            planned.targetReps,
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    state.previousPerformance[planned.exerciseId]?.let { previous ->
                        Text(
                            text = stringResource(
                                R.string.workout_session_previous_performance,
                                previous.actualSummary(),
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    sets.forEach { set ->
                        WorkoutSetRow(
                            set = set,
                            isEditable = isEditable,
                            onRepetitionsChanged = {
                                onUpdateRepetitions(set.exerciseId, set.setNumber, it)
                            },
                            onWeightChanged = {
                                onUpdateWeight(set.exerciseId, set.setNumber, it)
                            },
                            onCompletionChanged = {
                                onUpdateCompletion(set.exerciseId, set.setNumber, it)
                            },
                        )
                    }
                }
            }

            if (state.isDirty) {
                Text(
                    text = stringResource(R.string.workout_session_unsaved_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.tertiary,
                )
            }
            state.actionError?.let { error ->
                Text(
                    text = stringResource(error.toUiStringResource()),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            if (session.status == WorkoutSessionStatus.IN_PROGRESS) {
                Button(
                    onClick = onSaveProgress,
                    enabled = state.isDirty && !state.isSaving,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.workout_session_save_progress))
                }
                Button(
                    onClick = onFinish,
                    enabled = !state.isSaving,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.workout_session_finish))
                }
                OutlinedButton(
                    onClick = onSkip,
                    enabled = !state.isSaving,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.workout_session_skip))
                }
            }
        }
    }
}

@Composable
private fun WorkoutSetRow(
    set: WorkoutSetDraft,
    isEditable: Boolean,
    onRepetitionsChanged: (String) -> Unit,
    onWeightChanged: (String) -> Unit,
    onCompletionChanged: (Boolean) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = stringResource(R.string.workout_session_set_label, set.setNumber),
            style = MaterialTheme.typography.labelLarge,
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = set.repetitions,
                onValueChange = onRepetitionsChanged,
                enabled = isEditable,
                label = { Text(stringResource(R.string.workout_session_reps)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = set.weightKg,
                onValueChange = onWeightChanged,
                enabled = isEditable,
                label = { Text(stringResource(R.string.workout_session_weight)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
            Checkbox(
                checked = set.isCompleted,
                onCheckedChange = onCompletionChanged,
                enabled = isEditable,
            )
            Text(
                text = stringResource(R.string.workout_session_done),
                style = MaterialTheme.typography.labelSmall,
            )
        }
    }
}

@Composable
private fun WorkoutHistoryCard(session: WorkoutSession) {
    val locale = LocalLocale.current.platformLocale
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(20.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = session.scheduledDate.format(
                        DateTimeFormatter.ofPattern("MMM d, yyyy", locale),
                    ),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = stringResource(session.status.toUiStringResource()),
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
            Text(
                text = session.planSnapshot.muscleGroups.displayName(),
                style = MaterialTheme.typography.bodyMedium,
            )
            session.planSnapshot.exercises.forEach { exercise ->
                val result = session.exerciseResults.firstOrNull { it.exerciseId == exercise.exerciseId }
                val actual = result?.sets.orEmpty().filter { it.isCompleted }.actualSummary()
                if (actual.isNotBlank()) {
                    Text(
                        text = stringResource(
                            R.string.workout_session_history_exercise,
                            exercise.nameSnapshot,
                            actual,
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun CenteredWorkoutSessionContent(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        content()
    }
}

@Composable
private fun List<MuscleGroup>.displayName(): String =
    map { group ->
        stringResource(
            when (group) {
                MuscleGroup.CHEST -> R.string.muscle_chest
                MuscleGroup.BACK -> R.string.muscle_back
                MuscleGroup.SHOULDERS -> R.string.muscle_shoulders
                MuscleGroup.ARMS -> R.string.muscle_arms
                MuscleGroup.LEGS -> R.string.muscle_legs
                MuscleGroup.CORE -> R.string.muscle_core
                MuscleGroup.REST -> R.string.muscle_rest
            },
        )
    }.joinToString(", ")

@Composable
private fun List<WorkoutSetResult>.actualSummary(): String {
    val locale = LocalLocale.current.platformLocale
    val repsFormat = stringResource(R.string.workout_session_actual_reps)
    val repsWeightFormat = stringResource(R.string.workout_session_actual_reps_weight)
    return filter { it.isCompleted }.joinToString(separator = " · ") { set ->
        val reps = set.repetitions?.toString().orEmpty()
        val weight = set.weightKg?.toString()
        if (weight == null) {
            String.format(locale, repsFormat, reps)
        } else {
            String.format(locale, repsWeightFormat, reps, weight)
        }
    }
}
