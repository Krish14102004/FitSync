package com.fitsync.app.feature.workoutplan

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.fitsync.app.R
import com.fitsync.app.domain.model.ExerciseCatalog
import com.fitsync.app.domain.model.MuscleGroup
import com.fitsync.app.domain.model.WorkoutDayStatus
import com.fitsync.app.domain.model.WorkoutPlanStatus
import com.fitsync.app.domain.validation.WorkoutPlanValidationError
import java.time.DayOfWeek
import java.time.format.TextStyle
import kotlinx.coroutines.launch

@Composable
internal fun WorkoutPlanEditorScreen(
    state: WorkoutPlanUiState,
    reminderContent: @Composable () -> Unit = {},
    onRetry: () -> Unit,
    onSelectDay: (DayOfWeek) -> Unit,
    onDayStatusChanged: (DayOfWeek, WorkoutDayStatus) -> Unit,
    onMuscleGroupToggled: (DayOfWeek, MuscleGroup) -> Unit,
    onExerciseToggled: (DayOfWeek, String) -> Unit,
    onExerciseTargetChanged: (DayOfWeek, String, ExerciseTargetField, String) -> Unit,
    onSave: () -> Unit,
    onTogglePlanStatus: () -> Unit,
) {
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val selectDay: (DayOfWeek) -> Unit = { day ->
        val shouldScrollToDay = state.expandedDay != day
        onSelectDay(day)
        if (shouldScrollToDay) {
            val dayIndex = DayOfWeek.entries.indexOf(day)
            coroutineScope.launch {
                listState.animateScrollToItem(FIRST_DAY_ITEM_INDEX + dayIndex)
            }
        }
    }

    when {
        state.isLoading -> CenteredWorkoutPlanContent {
            CircularProgressIndicator()
        }
        state.loadError != null -> Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = stringResource(state.loadError.toStringResource()),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyLarge,
            )
            Spacer(Modifier.height(12.dp))
            Button(onClick = onRetry) {
                Text(stringResource(R.string.workout_plan_retry))
            }
        }
        else -> Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding(),
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = stringResource(R.string.workout_plan_title),
                            style = MaterialTheme.typography.headlineSmall,
                        )
                        Text(
                            text = stringResource(R.string.workout_plan_description),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                item {
                    PlanStatusCard(
                        plan = state.currentPlan,
                        isUpdatingStatus = state.isUpdatingStatus,
                        canToggleStatus = !state.isDirty && !state.isSaving,
                        hasUnsavedChanges = state.isDirty && !state.isSaving,
                        onTogglePlanStatus = onTogglePlanStatus,
                    )
                }

                item {
                    reminderContent()
                }

                items(state.days, key = { it.dayOfWeek.name }) { day ->
                    WorkoutDayCard(
                        day = day,
                        isExpanded = state.expandedDay == day.dayOfWeek,
                        isEnabled = !state.isSaving && !state.isUpdatingStatus,
                        onSelectDay = selectDay,
                        onDayStatusChanged = onDayStatusChanged,
                        onMuscleGroupToggled = onMuscleGroupToggled,
                        onExerciseToggled = onExerciseToggled,
                        onExerciseTargetChanged = onExerciseTargetChanged,
                    )
                }

            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                tonalElevation = 2.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    state.validationError?.let { error ->
                        PlanMessage(
                            text = stringResource(error.toStringResource()),
                            isError = true,
                        )
                    }
                    state.actionError?.let { error ->
                        PlanMessage(
                            text = stringResource(error.toStringResource()),
                            isError = true,
                        )
                    }
                    state.savedVersion?.let { version ->
                        PlanMessage(
                            text = stringResource(R.string.workout_plan_saved, version),
                            isError = false,
                        )
                    }
                    if (!state.isDirty && !state.isSaving && state.savedVersion == null) {
                        Text(
                            text = stringResource(
                                if (state.currentPlan == null) {
                                    R.string.workout_plan_save_hint_new
                                } else {
                                    R.string.workout_plan_save_hint_existing
                                },
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (state.isDirty) {
                        Text(
                            text = stringResource(R.string.workout_plan_future_note),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Button(
                        onClick = onSave,
                        enabled = state.isDirty && !state.isSaving && !state.isUpdatingStatus,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        if (state.isSaving) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                )
                                Text(stringResource(R.string.workout_plan_saving))
                            }
                        } else {
                            Text(
                                stringResource(
                                    if (state.currentPlan == null) {
                                        R.string.workout_plan_save
                                    } else {
                                        R.string.workout_plan_save_version
                                    },
                                ),
                            )
                        }
                    }
                }
            }
        }
    }
}

private const val FIRST_DAY_ITEM_INDEX = 3
private const val MAX_MUSCLE_GROUPS_PER_DAY = 2

@Composable
private fun CenteredWorkoutPlanContent(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        content()
    }
}

@Composable
private fun PlanStatusCard(
    plan: com.fitsync.app.domain.model.WorkoutPlan?,
    isUpdatingStatus: Boolean,
    canToggleStatus: Boolean,
    hasUnsavedChanges: Boolean,
    onTogglePlanStatus: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(
                    if (plan == null) R.string.workout_plan_not_saved
                    else R.string.workout_plan_repeats,
                ),
                style = MaterialTheme.typography.titleMedium,
            )
            if (plan == null) {
                Text(
                    text = stringResource(R.string.workout_plan_empty_help),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = stringResource(
                                if (plan.status == WorkoutPlanStatus.ACTIVE) {
                                    R.string.workout_plan_active_version
                                } else {
                                    R.string.workout_plan_paused_version
                                },
                                plan.version,
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (plan.status == WorkoutPlanStatus.ACTIVE) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                        Text(
                            text = stringResource(R.string.workout_plan_version_history_note),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    OutlinedButton(
                        onClick = onTogglePlanStatus,
                        enabled = canToggleStatus && !isUpdatingStatus,
                    ) {
                        if (isUpdatingStatus) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Text(
                                stringResource(
                                    if (plan.status == WorkoutPlanStatus.ACTIVE) {
                                        R.string.workout_plan_pause
                                    } else {
                                        R.string.workout_plan_resume
                                    },
                                ),
                            )
                        }
                    }
                }
                if (hasUnsavedChanges) {
                    Text(
                        text = stringResource(R.string.workout_plan_save_before_status_change),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun WorkoutDayCard(
    day: WorkoutDayDraft,
    isExpanded: Boolean,
    isEnabled: Boolean,
    onSelectDay: (DayOfWeek) -> Unit,
    onDayStatusChanged: (DayOfWeek, WorkoutDayStatus) -> Unit,
    onMuscleGroupToggled: (DayOfWeek, MuscleGroup) -> Unit,
    onExerciseToggled: (DayOfWeek, String) -> Unit,
    onExerciseTargetChanged: (DayOfWeek, String, ExerciseTargetField, String) -> Unit,
) {
    val locale = LocalLocale.current.platformLocale
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = isEnabled) { onSelectDay(day.dayOfWeek) }
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = day.dayOfWeek.getDisplayName(TextStyle.FULL, locale),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = day.summaryText(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                TextButton(
                    onClick = { onSelectDay(day.dayOfWeek) },
                    enabled = isEnabled,
                ) {
                    Text(
                        stringResource(
                            if (isExpanded) R.string.workout_plan_collapse_day
                            else R.string.workout_plan_edit_day,
                        ),
                    )
                }
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(0.dp),
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.workout_day_status_label),
                            style = MaterialTheme.typography.titleSmall,
                        )
                        FlowRow(
                            maxItemsInEachRow = 3,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            WorkoutDayStatus.entries.forEach { status ->
                                FilterChip(
                                    selected = day.status == status,
                                    onClick = { onDayStatusChanged(day.dayOfWeek, status) },
                                    enabled = isEnabled,
                                    label = { Text(stringResource(status.toStringResource())) },
                                )
                            }
                        }

                        AnimatedVisibility(
                            visible = day.status == WorkoutDayStatus.WORKOUT,
                            enter = fadeIn(),
                            exit = fadeOut(),
                        ) {
                            WorkoutDayExerciseEditor(
                                day = day,
                                isEnabled = isEnabled,
                                onMuscleGroupToggled = onMuscleGroupToggled,
                                onExerciseToggled = onExerciseToggled,
                                onExerciseTargetChanged = onExerciseTargetChanged,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkoutDayExerciseEditor(
    day: WorkoutDayDraft,
    isEnabled: Boolean,
    onMuscleGroupToggled: (DayOfWeek, MuscleGroup) -> Unit,
    onExerciseToggled: (DayOfWeek, String) -> Unit,
    onExerciseTargetChanged: (DayOfWeek, String, ExerciseTargetField, String) -> Unit,
) {
    Column(
        modifier = Modifier.animateContentSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = stringResource(R.string.workout_day_muscle_groups_label),
            style = MaterialTheme.typography.titleSmall,
        )
        Text(
            text = stringResource(R.string.workout_day_muscle_groups_help),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(
            maxItemsInEachRow = 3,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            MuscleGroup.entries.filterNot { it == MuscleGroup.REST }.forEach { group ->
                FilterChip(
                    selected = group in day.muscleGroups,
                    onClick = { onMuscleGroupToggled(day.dayOfWeek, group) },
                    enabled = isEnabled &&
                        (group in day.muscleGroups || day.muscleGroups.size < MAX_MUSCLE_GROUPS_PER_DAY),
                    label = { Text(stringResource(group.toStringResource())) },
                )
            }
        }

        if (day.muscleGroups.isNotEmpty()) {
            Text(
                text = stringResource(R.string.workout_day_exercises_label),
                style = MaterialTheme.typography.titleSmall,
            )
            day.muscleGroups.forEach { group ->
                Text(
                    text = stringResource(group.toStringResource()),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                ExerciseCatalog.forMuscleGroup(group).forEach { exercise ->
                    val isSelected = day.exercises.any { it.exerciseId == exercise.id }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .toggleable(
                                value = isSelected,
                                enabled = isEnabled,
                                role = Role.Checkbox,
                                onValueChange = { onExerciseToggled(day.dayOfWeek, exercise.id) },
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(
                            checked = isSelected,
                            onCheckedChange = null,
                            enabled = isEnabled,
                        )
                        Text(
                            text = exercise.name,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }

            if (day.exercises.isEmpty()) {
                Text(
                    text = stringResource(R.string.workout_day_choose_exercise),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Text(
                    text = stringResource(R.string.workout_day_targets_label),
                    style = MaterialTheme.typography.titleSmall,
                )
                day.exercises.forEach { exercise ->
                    ExerciseTargetEditor(
                        exercise = exercise,
                        isEnabled = isEnabled,
                        onTargetChanged = { field, value ->
                            onExerciseTargetChanged(
                                day.dayOfWeek,
                                exercise.exerciseId,
                                field,
                                value,
                            )
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun ExerciseTargetEditor(
    exercise: PlannedExerciseDraft,
    isEnabled: Boolean,
    onTargetChanged: (ExerciseTargetField, String) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = exercise.nameSnapshot,
                style = MaterialTheme.typography.titleSmall,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TargetField(
                    value = exercise.targetSets,
                    label = stringResource(R.string.workout_target_sets),
                    keyboardType = KeyboardType.Number,
                    enabled = isEnabled,
                    modifier = Modifier.weight(1f),
                    onValueChange = { onTargetChanged(ExerciseTargetField.SETS, it) },
                )
                TargetField(
                    value = exercise.targetReps,
                    label = stringResource(R.string.workout_target_reps),
                    keyboardType = KeyboardType.Number,
                    enabled = isEnabled,
                    modifier = Modifier.weight(1f),
                    onValueChange = { onTargetChanged(ExerciseTargetField.REPS, it) },
                )
                TargetField(
                    value = exercise.targetWeightKg,
                    label = stringResource(R.string.workout_target_weight_kg),
                    keyboardType = KeyboardType.Decimal,
                    enabled = isEnabled,
                    modifier = Modifier.weight(1f),
                    onValueChange = { onTargetChanged(ExerciseTargetField.WEIGHT_KG, it) },
                )
            }
        }
    }
}

@Composable
private fun TargetField(
    value: String,
    label: String,
    keyboardType: KeyboardType,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onValueChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        singleLine = true,
        enabled = enabled,
    )
}

@Composable
private fun WorkoutDayDraft.summaryText(): String = when (status) {
    WorkoutDayStatus.UNSCHEDULED -> stringResource(R.string.workout_day_unscheduled)
    WorkoutDayStatus.REST -> stringResource(R.string.workout_day_rest)
    WorkoutDayStatus.WORKOUT -> stringResource(
        R.string.workout_day_summary,
        muscleGroups.map { group -> stringResource(group.toStringResource()) }
            .joinToString(", ")
            .ifEmpty { stringResource(R.string.workout_day_muscle_groups_label) },
        exercises.size,
    )
}

@Composable
private fun WorkoutDayStatus.toStringResource(): Int = when (this) {
    WorkoutDayStatus.UNSCHEDULED -> R.string.workout_day_unscheduled
    WorkoutDayStatus.REST -> R.string.workout_day_rest
    WorkoutDayStatus.WORKOUT -> R.string.workout_day_workout
}

@Composable
private fun MuscleGroup.toStringResource(): Int = when (this) {
    MuscleGroup.CHEST -> R.string.muscle_chest
    MuscleGroup.BACK -> R.string.muscle_back
    MuscleGroup.SHOULDERS -> R.string.muscle_shoulders
    MuscleGroup.ARMS -> R.string.muscle_arms
    MuscleGroup.LEGS -> R.string.muscle_legs
    MuscleGroup.CORE -> R.string.muscle_core
    MuscleGroup.REST -> R.string.muscle_rest
}

@Composable
private fun WorkoutPlanUiError.toStringResource(): Int = when (this) {
    WorkoutPlanUiError.NETWORK -> R.string.workout_plan_error_network
    WorkoutPlanUiError.PERMISSION_DENIED -> R.string.workout_plan_error_permission
    WorkoutPlanUiError.INVALID_DATA -> R.string.workout_plan_error_invalid_data
    WorkoutPlanUiError.NO_PLAN -> R.string.workout_plan_error_no_plan
    WorkoutPlanUiError.UNKNOWN -> R.string.workout_plan_error_unknown
}

@Composable
private fun WorkoutPlanValidationError.toStringResource(): Int = when (this) {
    WorkoutPlanValidationError.INVALID_WEEK -> R.string.workout_plan_error_invalid_week
    WorkoutPlanValidationError.INVALID_DAY_ASSIGNMENT -> R.string.workout_plan_error_invalid_day
    WorkoutPlanValidationError.MUSCLE_GROUP_REQUIRED -> R.string.workout_plan_error_group_required
    WorkoutPlanValidationError.EXERCISE_REQUIRED -> R.string.workout_plan_error_exercise_required
    WorkoutPlanValidationError.EXERCISE_DOES_NOT_MATCH_MUSCLE_GROUP ->
        R.string.workout_plan_error_exercise_group_mismatch
    WorkoutPlanValidationError.INVALID_TARGET_SETS -> R.string.workout_plan_error_sets
    WorkoutPlanValidationError.INVALID_TARGET_REPS -> R.string.workout_plan_error_reps
    WorkoutPlanValidationError.INVALID_TARGET_WEIGHT -> R.string.workout_plan_error_weight
}

@Composable
private fun PlanMessage(
    text: String,
    isError: Boolean,
) {
    Text(
        text = text,
        color = if (isError) MaterialTheme.colorScheme.error
        else MaterialTheme.colorScheme.primary,
        style = MaterialTheme.typography.bodyMedium,
    )
}
