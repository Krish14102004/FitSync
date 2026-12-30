package com.fitsync.app.domain.repository

import com.fitsync.app.domain.model.FavouriteFood
import com.fitsync.app.domain.model.FavouriteFoodResult

interface FavouriteFoodRepository {
    suspend fun getFavouriteFoods(uid: String): FavouriteFoodResult<List<FavouriteFood>>

    suspend fun saveFavouriteFood(
        uid: String,
        favouriteFood: FavouriteFood,
    ): FavouriteFoodResult<Unit>

    suspend fun deleteFavouriteFood(
        uid: String,
        favouriteFoodId: String,
    ): FavouriteFoodResult<Unit>
}
