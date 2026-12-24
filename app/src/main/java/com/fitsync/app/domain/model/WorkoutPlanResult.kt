package com.fitsync.app.domain.model

sealed interface WorkoutPlanResult<out T> {
    data class Success<T>(val value: T) : WorkoutPlanResult<T>
    data class Failure(val reason: WorkoutPlanFailure) : WorkoutPlanResult<Nothing>
}

enum class WorkoutPlanFailure {
    NETWORK,
    PERMISSION_DENIED,
    INVALID_DATA,
    NO_PLAN,
    UNKNOWN,
}
