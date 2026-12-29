package com.fitsync.app.domain.model

sealed interface WorkoutSessionResult<out T> {
    data class Success<T>(val value: T) : WorkoutSessionResult<T>
    data class Failure(val reason: WorkoutSessionFailure) : WorkoutSessionResult<Nothing>
}

enum class WorkoutSessionFailure {
    NETWORK,
    PERMISSION_DENIED,
    INVALID_DATA,
    UNKNOWN,
}
