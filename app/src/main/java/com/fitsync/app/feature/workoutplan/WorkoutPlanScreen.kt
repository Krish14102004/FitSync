package com.fitsync.app.feature.workoutplan

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fitsync.app.R
import com.fitsync.app.core.notifications.canPostGymReminderNotifications
import com.fitsync.app.core.notifications.openGymReminderNotificationSettings
import com.fitsync.app.feature.exerciselibrary.ExerciseLibraryScreen
import com.fitsync.app.feature.reminders.GymReminderSettingsCard
import com.fitsync.app.feature.reminders.GymReminderViewModel
import java.time.LocalTime

@Composable
fun WorkoutPlanScreen(
    uid: String,
    viewModel: WorkoutPlanViewModel = hiltViewModel(),
    reminderViewModel: GymReminderViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val reminderState by reminderViewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var notificationsAvailable by remember(context) {
        mutableStateOf(context.canPostGymReminderNotifications())
    }
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    DisposableEffect(context, lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                notificationsAvailable = context.canPostGymReminderNotifications()
                if (notificationsAvailable) {
                    reminderViewModel.onNotificationPermissionAvailable()
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted && context.canPostGymReminderNotifications()) {
            reminderViewModel.setEnabled(true)
        } else {
            reminderViewModel.onPermissionDenied()
        }
    }

    LaunchedEffect(uid) {
        viewModel.load(uid)
        reminderViewModel.load(uid)
    }

    LaunchedEffect(uid, state.isLoading, state.loadError, state.currentPlan) {
        if (!state.isLoading && state.loadError == null) {
            reminderViewModel.syncWithPlan(uid, state.currentPlan)
        }
    }

    val enableReminder: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else if (context.canPostGymReminderNotifications()) {
            reminderViewModel.setEnabled(true)
        } else {
            reminderViewModel.onPermissionDenied()
        }
    }

    val onReminderToggle: (Boolean) -> Unit = { enabled ->
        if (enabled) enableReminder() else reminderViewModel.setEnabled(false)
    }

    val onReminderTimeSelected: () -> Unit = {
        val selectedTime = LocalTime.of(
            reminderState.settings.hour,
            reminderState.settings.minute,
        )
        android.app.TimePickerDialog(
            context,
            { _, hour, minute -> reminderViewModel.setTime(hour, minute) },
            selectedTime.hour,
            selectedTime.minute,
            android.text.format.DateFormat.is24HourFormat(context),
        ).show()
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
                reminderContent = {
                    GymReminderSettingsCard(
                        state = reminderState,
                        notificationsAvailable = notificationsAvailable,
                        onEnabledChanged = onReminderToggle,
                        onTimeSelected = onReminderTimeSelected,
                        onOpenNotificationSettings = context::openGymReminderNotificationSettings,
                    )
                },
                onRetry = viewModel::retryLoad,
                onSelectDay = viewModel::selectDay,
                onDayStatusChanged = viewModel::updateDayStatus,
                onMuscleGroupToggled = viewModel::toggleMuscleGroup,
                onExerciseToggled = viewModel::toggleExercise,
                onExerciseTargetChanged = viewModel::updateExerciseTarget,
                onSave = viewModel::save,
                onTogglePlanStatus = viewModel::togglePlanStatus,
            )
            else -> ExerciseLibraryScreen()
        }
    }
}
