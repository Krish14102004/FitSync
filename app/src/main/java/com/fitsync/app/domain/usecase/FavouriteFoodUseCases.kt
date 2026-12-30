package com.fitsync.app.domain.usecase

import com.fitsync.app.domain.model.FavouriteFood
import com.fitsync.app.domain.model.FavouriteFoodResult
import com.fitsync.app.domain.repository.FavouriteFoodRepository
import javax.inject.Inject

class GetFavouriteFoods @Inject constructor(
    private val repository: FavouriteFoodRepository,
) {
    suspend operator fun invoke(uid: String): FavouriteFoodResult<List<FavouriteFood>> =
        repository.getFavouriteFoods(uid)
}

class SaveFavouriteFood @Inject constructor(
    private val repository: FavouriteFoodRepository,
) {
    suspend operator fun invoke(
        uid: String,
        favouriteFood: FavouriteFood,
    ): FavouriteFoodResult<Unit> = repository.saveFavouriteFood(uid, favouriteFood)
}

class DeleteFavouriteFood @Inject constructor(
    private val repository: FavouriteFoodRepository,
) {
    suspend operator fun invoke(
        uid: String,
        favouriteFoodId: String,
    ): FavouriteFoodResult<Unit> = repository.deleteFavouriteFood(uid, favouriteFoodId)
}
