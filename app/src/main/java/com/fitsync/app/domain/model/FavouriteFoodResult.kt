package com.fitsync.app.domain.model

sealed interface FavouriteFoodResult<out T> {
    data class Success<T>(val value: T) : FavouriteFoodResult<T>
    data class Failure(val reason: FavouriteFoodFailure) : FavouriteFoodResult<Nothing>
}

enum class FavouriteFoodFailure {
    NETWORK,
    PERMISSION_DENIED,
    INVALID_DATA,
    UNKNOWN,
}
