package com.fitsync.app.feature.reminders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fitsync.app.domain.model.GymReminderFailure
import com.fitsync.app.domain.model.GymReminderResult
import com.fitsync.app.domain.model.GymReminderSettings
import com.fitsync.app.domain.model.WorkoutDayStatus
import com.fitsync.app.domain.model.WorkoutPlan
import com.fitsync.app.domain.model.WorkoutPlanStatus
import com.fitsync.app.domain.usecase.GetGymReminderSettings
import com.fitsync.app.domain.usecase.SaveGymReminderSettings
import com.fitsync.app.domain.usecase.SyncGymReminderSchedule
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class GymReminderViewModel @Inject constructor(
    private val getSettings: GetGymReminderSettings,
    private val saveSettings: SaveGymReminderSettings,
    private val syncSchedule: SyncGymReminderSchedule,
) : ViewModel() {
    private val mutableUiState = MutableStateFlow(GymReminderUiState())
    val uiState = mutableUiState.asStateFlow()
    private var currentUid: String? = null
    private var currentPlan: WorkoutPlan? = null

    fun load(uid: String) {
        if (currentUid == uid && !mutableUiState.value.isLoading) return
        currentUid = uid
        currentPlan = null
        mutableUiState.value = GymReminderUiState()
        viewModelScope.launch {
            when (val result = getSettings(uid)) {
                is GymReminderResult.Success -> {
                    if (currentUid == uid) mutableUiState.update {
                        it.copy(isLoading = false, settings = result.value, error = null)
                    }
                }
                is GymReminderResult.Failure -> {
                    if (currentUid == uid) mutableUiState.update {
                        it.copy(isLoading = false, error = result.reason.toUiError())
                    }
                }
            }
        }
    }

    fun syncWithPlan(uid: String, plan: WorkoutPlan?) {
        if (currentUid != uid) return
        currentPlan = plan
        val hasWorkoutDays = plan?.let {
            it.status == WorkoutPlanStatus.ACTIVE &&
                it.weeklySchedule.any { day -> day.status == WorkoutDayStatus.WORKOUT }
        } ?: false
        mutableUiState.update { it.copy(hasWorkoutDays = hasWorkoutDays) }
        viewModelScope.launch {
            when (val result = syncSchedule(uid, plan)) {
                is GymReminderResult.Success -> {
                    if (currentUid == uid) mutableUiState.update { it.copy(error = null) }
                }
                is GymReminderResult.Failure -> {
                    if (currentUid == uid) {
                        mutableUiState.update { it.copy(error = result.reason.toUiError()) }
                    }
                }
            }
        }
    }

    fun setEnabled(enabled: Boolean) {
        if (enabled) mutableUiState.update { it.copy(permissionDenied = false) }
        updateSettings(mutableUiState.value.settings.copy(isEnabled = enabled))
    }

    fun setTime(hour: Int, minute: Int) {
        updateSettings(mutableUiState.value.settings.copy(hour = hour, minute = minute))
    }

    fun onPermissionDenied() {
        mutableUiState.update { it.copy(permissionDenied = true) }
    }

    fun onNotificationPermissionAvailable() {
        mutableUiState.update { it.copy(permissionDenied = false) }
    }

    private fun updateSettings(settings: GymReminderSettings) {
        val uid = currentUid ?: return
        if (mutableUiState.value.isSaving) return
        val plan = currentPlan
        mutableUiState.update { it.copy(isSaving = true, error = null) }
        viewModelScope.launch {
            when (val result = saveSettings(uid, settings, plan)) {
                is GymReminderResult.Success -> {
                    if (currentUid == uid) mutableUiState.update {
                        it.copy(
                            isSaving = false,
                            settings = settings,
                            permissionDenied = false,
                            error = null,
                        )
                    }
                }
                is GymReminderResult.Failure -> {
                    if (currentUid == uid) mutableUiState.update {
                        it.copy(isSaving = false, error = result.reason.toUiError())
                    }
                }
            }
        }
    }
}

private fun GymReminderFailure.toUiError(): GymReminderUiError =
    when (this) {
        GymReminderFailure.LOCAL_STORAGE -> GymReminderUiError.LOCAL_STORAGE
        GymReminderFailure.SCHEDULING -> GymReminderUiError.SCHEDULING
        GymReminderFailure.INVALID_SETTINGS,
        GymReminderFailure.INVALID_USER,
        -> GymReminderUiError.UNKNOWN
    }
