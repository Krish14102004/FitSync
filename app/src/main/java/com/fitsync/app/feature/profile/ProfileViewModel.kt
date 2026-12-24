package com.fitsync.app.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fitsync.app.domain.model.ProfileFailure
import com.fitsync.app.domain.model.ProfileResult
import com.fitsync.app.domain.model.UserProfile
import com.fitsync.app.domain.usecase.GetUserProfile
import com.fitsync.app.domain.usecase.SaveUserProfile
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val getUserProfile: GetUserProfile,
    private val saveUserProfile: SaveUserProfile,
) : ViewModel() {
    private val mutableUiState = MutableStateFlow(ProfileUiState())
    val uiState = mutableUiState.asStateFlow()
    private var currentUid: String? = null
    private var currentEmail: String? = null

    fun load(uid: String, email: String?) {
        if (currentUid == uid && !mutableUiState.value.isLoading) return
        currentUid = uid
        currentEmail = email
        mutableUiState.value = ProfileUiState(isLoading = true)
        viewModelScope.launch {
            applyProfileResult(getUserProfile(uid))
        }
    }

    fun resetForSignedOut() {
        currentUid = null
        currentEmail = null
        mutableUiState.value = ProfileUiState()
    }

    fun retryLoad() {
        val uid = currentUid ?: return
        currentUid = null
        load(uid, currentEmail)
    }

    fun onDisplayNameChanged(value: String) {
        mutableUiState.update { it.copy(displayName = value, inputError = null) }
    }

    fun onProteinTargetChanged(value: String) {
        if (value.all(Char::isDigit)) {
            mutableUiState.update { it.copy(proteinTarget = value, inputError = null) }
        }
    }

    fun save() {
        val state = mutableUiState.value
        val uid = currentUid ?: return
        val email = currentEmail
        if (email.isNullOrBlank() || state.isSaving) {
            mutableUiState.update { it.copy(error = ProfileUiError.UNKNOWN) }
            return
        }

        val inputError = ProfileInputValidator.validate(state.displayName, state.proteinTarget)
        if (inputError != null) {
            mutableUiState.update { it.copy(inputError = inputError) }
            return
        }

        viewModelScope.launch {
            mutableUiState.update { it.copy(isSaving = true, error = null, inputError = null) }
            val result = saveUserProfile(
                uid = uid,
                email = email,
                displayName = state.displayName.trim(),
                dailyProteinTargetGrams = state.proteinTarget.toInt(),
            )
            when (result) {
                is ProfileResult.Success -> mutableUiState.update {
                    it.copy(profile = result.value, isSaving = false, error = null)
                }
                is ProfileResult.Failure -> mutableUiState.update {
                    it.copy(isSaving = false, error = result.reason.toUiError())
                }
            }
        }
    }

    private fun applyProfileResult(result: ProfileResult<UserProfile?>) {
        when (result) {
            is ProfileResult.Success -> {
                val profile = result.value
                mutableUiState.update {
                    it.copy(
                        profile = profile,
                        displayName = profile?.displayName.orEmpty(),
                        proteinTarget = profile?.dailyProteinTargetGrams?.toString().orEmpty(),
                        isLoading = false,
                        error = null,
                    )
                }
            }
            is ProfileResult.Failure -> mutableUiState.update {
                it.copy(isLoading = false, error = result.reason.toUiError())
            }
        }
    }

    private fun ProfileFailure.toUiError(): ProfileUiError =
        when (this) {
            ProfileFailure.NETWORK -> ProfileUiError.NETWORK
            ProfileFailure.PERMISSION_DENIED -> ProfileUiError.PERMISSION_DENIED
            ProfileFailure.INVALID_DATA -> ProfileUiError.INVALID_DATA
            ProfileFailure.UNKNOWN -> ProfileUiError.UNKNOWN
        }
}
