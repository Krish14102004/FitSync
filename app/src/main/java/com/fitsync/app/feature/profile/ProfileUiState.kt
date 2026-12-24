package com.fitsync.app.feature.profile

import com.fitsync.app.domain.model.UserProfile

data class ProfileUiState(
    val profile: UserProfile? = null,
    val displayName: String = "",
    val proteinTarget: String = "",
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val error: ProfileUiError? = null,
    val inputError: ProfileInputError? = null,
)

enum class ProfileUiError {
    NETWORK,
    PERMISSION_DENIED,
    INVALID_DATA,
    UNKNOWN,
}
