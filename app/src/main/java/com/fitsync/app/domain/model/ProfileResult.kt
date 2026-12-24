package com.fitsync.app.domain.model

sealed interface ProfileResult<out T> {
    data class Success<T>(val value: T) : ProfileResult<T>
    data class Failure(val reason: ProfileFailure) : ProfileResult<Nothing>
}

enum class ProfileFailure {
    NETWORK,
    PERMISSION_DENIED,
    INVALID_DATA,
    UNKNOWN,
}
