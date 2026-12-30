package com.fitsync.app.data.repository

import com.fitsync.app.data.remote.firebase.FirestoreFoodLogDataSource
import com.fitsync.app.data.remote.firebase.FoodLogRemoteSnapshot
import com.fitsync.app.domain.model.FoodLog
import com.fitsync.app.domain.model.FoodLogFailure
import com.fitsync.app.domain.model.FoodLogResult
import com.fitsync.app.domain.model.ProteinSummary
import com.fitsync.app.domain.repository.FoodLogRepository
import com.fitsync.app.domain.validation.FoodLogValidator
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import java.time.LocalDate
import java.time.format.DateTimeParseException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreFoodLogRepository @Inject constructor(
    private val dataSource: FirestoreFoodLogDataSource,
) : FoodLogRepository {
    override suspend fun getLogsForDate(
        uid: String,
        date: LocalDate,
    ): FoodLogResult<List<FoodLog>> {
        if (uid.isBlank()) return FoodLogResult.Failure(FoodLogFailure.INVALID_DATA)
        return try {
            val logs = dataSource.getLogsForDate(uid, date).map { snapshot ->
                snapshot.toFoodLog()
                    ?: return FoodLogResult.Failure(FoodLogFailure.INVALID_DATA)
            }
            FoodLogResult.Success(logs.sortedByDescending { it.createdAt })
        } catch (exception: FirebaseNetworkException) {
            FoodLogResult.Failure(FoodLogFailure.NETWORK)
        } catch (exception: FirebaseFirestoreException) {
            exception.toFoodLogFailure()
        }
    }

    override suspend fun saveLog(
        uid: String,
        foodLog: FoodLog,
    ): FoodLogResult<Unit> {
        if (uid.isBlank() || FoodLogValidator.validate(foodLog) != null) {
            return FoodLogResult.Failure(FoodLogFailure.INVALID_DATA)
        }
        return try {
            dataSource.saveLog(
                uid = uid,
                foodLogId = foodLog.id,
                data = foodLog.toFirestoreData(),
                isNew = foodLog.createdAt == null,
            )
            FoodLogResult.Success(Unit)
        } catch (exception: FirebaseNetworkException) {
            FoodLogResult.Failure(FoodLogFailure.NETWORK)
        } catch (exception: FirebaseFirestoreException) {
            exception.toFoodLogFailure()
        }
    }

    override suspend fun deleteLog(
        uid: String,
        logId: String,
    ): FoodLogResult<Unit> {
        if (uid.isBlank() || logId.isBlank()) {
            return FoodLogResult.Failure(FoodLogFailure.INVALID_DATA)
        }
        return try {
            dataSource.deleteLog(uid, logId)
            FoodLogResult.Success(Unit)
        } catch (exception: FirebaseNetworkException) {
            FoodLogResult.Failure(FoodLogFailure.NETWORK)
        } catch (exception: FirebaseFirestoreException) {
            exception.toFoodLogFailure()
        }
    }

    private fun FoodLog.toFirestoreData(): Map<String, Any?> = mapOf(
        "consumedDate" to consumedDate.toString(),
        "foodNameSnapshot" to foodNameSnapshot,
        "quantity" to quantity,
        "servingUnitSnapshot" to servingUnitSnapshot,
        "proteinPerServingGramsSnapshot" to proteinPerServingGramsSnapshot,
        "proteinGramsSnapshot" to proteinGramsSnapshot,
        "sourceFavouriteId" to sourceFavouriteId,
    )

    private fun FoodLogRemoteSnapshot.toFoodLog(): FoodLog? {
        val data = data.asStringKeyedMap() ?: return null
        if (data.keys != setOf(
                "consumedDate",
                "foodNameSnapshot",
                "quantity",
                "servingUnitSnapshot",
                "proteinPerServingGramsSnapshot",
                "proteinGramsSnapshot",
                "sourceFavouriteId",
                "createdAt",
                "updatedAt",
            )
        ) {
            return null
        }
        if (data["updatedAt"] !is Timestamp) return null
        val date = (data["consumedDate"] as? String)?.let {
            try {
                LocalDate.parse(it)
            } catch (exception: DateTimeParseException) {
                return null
            }
        } ?: return null
        val name = data["foodNameSnapshot"] as? String ?: return null
        val quantity = data["quantity"].asFiniteDouble() ?: return null
        val unit = data["servingUnitSnapshot"] as? String ?: return null
        val proteinPerServing = data["proteinPerServingGramsSnapshot"].asFiniteDouble()
            ?: return null
        val protein = data["proteinGramsSnapshot"].asFiniteDouble() ?: return null
        val sourceFavouriteId = when (val value = data["sourceFavouriteId"]) {
            null -> null
            is String -> value
            else -> return null
        }
        val createdAt = (data["createdAt"] as? Timestamp)?.toDate()?.toInstant() ?: return null

        return FoodLog(
            id = id,
            consumedDate = date,
            foodNameSnapshot = name,
            quantity = quantity,
            servingUnitSnapshot = unit,
            proteinPerServingGramsSnapshot = proteinPerServing,
            proteinGramsSnapshot = protein,
            sourceFavouriteId = sourceFavouriteId,
            createdAt = createdAt,
        ).takeIf { FoodLogValidator.validate(it) == null }
    }

    private fun Any?.asStringKeyedMap(): Map<String, Any?>? {
        val map = this as? Map<*, *> ?: return null
        if (map.keys.any { it !is String }) return null
        return map.entries.associate { (key, value) -> (key as String) to value }
    }

    private fun Any?.asFiniteDouble(): Double? =
        (this as? Number)?.toDouble()?.takeIf(Double::isFinite)

    private fun FirebaseFirestoreException.toFoodLogFailure(): FoodLogResult.Failure =
        when (code) {
            FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                FoodLogResult.Failure(FoodLogFailure.PERMISSION_DENIED)
            FirebaseFirestoreException.Code.UNAVAILABLE,
            FirebaseFirestoreException.Code.DEADLINE_EXCEEDED,
            -> FoodLogResult.Failure(FoodLogFailure.NETWORK)
            else -> FoodLogResult.Failure(FoodLogFailure.UNKNOWN)
        }
}
