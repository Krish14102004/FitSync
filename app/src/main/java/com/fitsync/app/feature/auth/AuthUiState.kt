package com.fitsync.app.feature.auth

import com.fitsync.app.domain.model.AuthUser

data class AuthUiState(
    val user: AuthUser? = null,
    val isSessionLoading: Boolean = true,
    val isSubmitting: Boolean = false,
    val isSendingPasswordReset: Boolean = false,
    val isRegistration: Boolean = false,
    val isPasswordResetMode: Boolean = false,
    val passwordResetSent: Boolean = false,
    val email: String = "",
    val password: String = "",
    val confirmation: String = "",
    val error: AuthUiError? = null,
)
