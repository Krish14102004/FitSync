package com.fitsync.app.domain.model

enum class AuthFailure {
    INVALID_EMAIL,
    EMAIL_ALREADY_EXISTS,
    WEAK_PASSWORD,
    INVALID_CREDENTIALS,
    USER_DISABLED,
    NETWORK,
    UNKNOWN,
}

sealed interface AuthOperationResult {
    data class Success(val user: AuthUser) : AuthOperationResult
    data class Failure(val reason: AuthFailure) : AuthOperationResult
}

sealed interface AuthActionResult {
    data object Success : AuthActionResult
    data class Failure(val reason: AuthFailure) : AuthActionResult
}
