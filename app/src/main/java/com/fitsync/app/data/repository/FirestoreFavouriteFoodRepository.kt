package com.fitsync.app.data.repository

import com.fitsync.app.data.remote.firebase.FavouriteFoodRemoteSnapshot
import com.fitsync.app.data.remote.firebase.FirestoreFavouriteFoodDataSource
import com.fitsync.app.domain.model.FavouriteFood
import com.fitsync.app.domain.model.FavouriteFoodFailure
import com.fitsync.app.domain.model.FavouriteFoodResult
import com.fitsync.app.domain.model.FoodServingPreset
import com.fitsync.app.domain.repository.FavouriteFoodRepository
import com.fitsync.app.domain.validation.FavouriteFoodValidator
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreFavouriteFoodRepository @Inject constructor(
    private val dataSource: FirestoreFavouriteFoodDataSource,
) : FavouriteFoodRepository {
    override suspend fun getFavouriteFoods(uid: String): FavouriteFoodResult<List<FavouriteFood>> {
        if (uid.isBlank()) return FavouriteFoodResult.Failure(FavouriteFoodFailure.INVALID_DATA)
        return try {
            val foods = dataSource.getFavouriteFoods(uid).map { snapshot ->
                snapshot.toFavouriteFood()
                    ?: return FavouriteFoodResult.Failure(FavouriteFoodFailure.INVALID_DATA)
            }
            FavouriteFoodResult.Success(foods)
        } catch (exception: FirebaseNetworkException) {
            FavouriteFoodResult.Failure(FavouriteFoodFailure.NETWORK)
        } catch (exception: FirebaseFirestoreException) {
            exception.toFavouriteFoodFailure()
        }
    }

    override suspend fun saveFavouriteFood(
        uid: String,
        favouriteFood: FavouriteFood,
    ): FavouriteFoodResult<Unit> {
        if (uid.isBlank() || FavouriteFoodValidator.validate(favouriteFood) != null) {
            return FavouriteFoodResult.Failure(FavouriteFoodFailure.INVALID_DATA)
        }
        return try {
            dataSource.saveFavouriteFood(
                uid = uid,
                favouriteFoodId = favouriteFood.id,
                data = favouriteFood.toFirestoreData(),
                isNew = favouriteFood.createdAt == null,
            )
            FavouriteFoodResult.Success(Unit)
        } catch (exception: FirebaseNetworkException) {
            FavouriteFoodResult.Failure(FavouriteFoodFailure.NETWORK)
        } catch (exception: FirebaseFirestoreException) {
            exception.toFavouriteFoodFailure()
        }
    }

    override suspend fun deleteFavouriteFood(
        uid: String,
        favouriteFoodId: String,
    ): FavouriteFoodResult<Unit> {
        if (uid.isBlank() || favouriteFoodId.isBlank()) {
            return FavouriteFoodResult.Failure(FavouriteFoodFailure.INVALID_DATA)
        }
        return try {
            dataSource.deleteFavouriteFood(uid, favouriteFoodId)
            FavouriteFoodResult.Success(Unit)
        } catch (exception: FirebaseNetworkException) {
            FavouriteFoodResult.Failure(FavouriteFoodFailure.NETWORK)
        } catch (exception: FirebaseFirestoreException) {
            exception.toFavouriteFoodFailure()
        }
    }

    private fun FavouriteFood.toFirestoreData(): Map<String, Any?> = mapOf(
        "name" to name,
        "defaultQuantity" to defaultQuantity,
        "servingUnit" to servingUnit,
        "proteinPerServingGrams" to proteinPerServingGrams,
        "servingPresets" to servingPresets.map { preset ->
            mapOf(
                "id" to preset.id,
                "label" to preset.label,
                "quantity" to preset.quantity,
            )
        },
    )

    private fun FavouriteFoodRemoteSnapshot.toFavouriteFood(): FavouriteFood? {
        val data = data.asStringKeyedMap() ?: return null
        if (data.keys != setOf(
                "name",
                "defaultQuantity",
                "servingUnit",
                "proteinPerServingGrams",
                "servingPresets",
                "createdAt",
                "updatedAt",
            )
        ) {
            return null
        }
        if (data["createdAt"] !is Timestamp || data["updatedAt"] !is Timestamp) return null
        val name = data["name"] as? String ?: return null
        val defaultQuantity = data["defaultQuantity"].asFiniteDouble() ?: return null
        val servingUnit = data["servingUnit"] as? String ?: return null
        val proteinPerServing = data["proteinPerServingGrams"].asFiniteDouble() ?: return null
        val presets = data["servingPresets"].asListOfMaps()?.map { preset ->
            if (preset.keys != setOf("id", "label", "quantity")) return null
            FoodServingPreset(
                id = preset["id"] as? String ?: return null,
                label = preset["label"] as? String ?: return null,
                quantity = preset["quantity"].asFiniteDouble() ?: return null,
            )
        } ?: return null
        val createdAt = (data["createdAt"] as Timestamp).toDate().toInstant()
        return FavouriteFood(
            id = id,
            name = name,
            defaultQuantity = defaultQuantity,
            servingUnit = servingUnit,
            proteinPerServingGrams = proteinPerServing,
            servingPresets = presets,
            createdAt = createdAt,
        ).takeIf { FavouriteFoodValidator.validate(it) == null }
    }

    private fun Any?.asStringKeyedMap(): Map<String, Any?>? {
        val map = this as? Map<*, *> ?: return null
        if (map.keys.any { it !is String }) return null
        return map.entries.associate { (key, value) -> (key as String) to value }
    }

    private fun Any?.asListOfMaps(): List<Map<String, Any?>>? {
        val list = this as? List<*> ?: return null
        return list.map { it.asStringKeyedMap() ?: return null }
    }

    private fun Any?.asFiniteDouble(): Double? =
        (this as? Number)?.toDouble()?.takeIf(Double::isFinite)

    private fun FirebaseFirestoreException.toFavouriteFoodFailure(): FavouriteFoodResult.Failure =
        when (code) {
            FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                FavouriteFoodResult.Failure(FavouriteFoodFailure.PERMISSION_DENIED)
            FirebaseFirestoreException.Code.UNAVAILABLE,
            FirebaseFirestoreException.Code.DEADLINE_EXCEEDED,
            -> FavouriteFoodResult.Failure(FavouriteFoodFailure.NETWORK)
            else -> FavouriteFoodResult.Failure(FavouriteFoodFailure.UNKNOWN)
        }
}
