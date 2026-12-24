package com.fitsync.app.feature.workoutplan

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fitsync.app.R
import com.fitsync.app.feature.exerciselibrary.ExerciseLibraryScreen

@Composable
fun WorkoutPlanScreen(
    uid: String,
    viewModel: WorkoutPlanViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    LaunchedEffect(uid) {
        viewModel.load(uid)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        PrimaryTabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text(stringResource(R.string.workout_plan_tab)) },
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text(stringResource(R.string.workout_exercises_tab)) },
            )
        }

        when (selectedTab) {
            0 -> WorkoutPlanEditorScreen(
                state = state,
                onRetry = viewModel::retryLoad,
                onSelectDay = viewModel::selectDay,
                onDayStatusChanged = viewModel::updateDayStatus,
                onMuscleGroupSelected = viewModel::selectMuscleGroup,
                onExerciseToggled = viewModel::toggleExercise,
                onExerciseTargetChanged = viewModel::updateExerciseTarget,
                onSave = viewModel::save,
                onTogglePlanStatus = viewModel::togglePlanStatus,
            )
            else -> ExerciseLibraryScreen()
        }
    }
}
