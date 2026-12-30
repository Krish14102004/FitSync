package com.fitsync.app.domain.model

sealed interface FoodLogResult<out T> {
    data class Success<T>(val value: T) : FoodLogResult<T>
    data class Failure(val reason: FoodLogFailure) : FoodLogResult<Nothing>
}

enum class FoodLogFailure {
    NETWORK,
    PERMISSION_DENIED,
    INVALID_DATA,
    UNKNOWN,
}
