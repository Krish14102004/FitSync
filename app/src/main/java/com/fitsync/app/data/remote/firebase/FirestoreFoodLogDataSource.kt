package com.fitsync.app.data.remote.firebase

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreFoodLogDataSource @Inject constructor(
    private val firestore: FirebaseFirestore,
) {
    internal suspend fun getLogsForDate(
        uid: String,
        date: LocalDate,
    ): List<FoodLogRemoteSnapshot> =
        foodLogCollection(uid)
            .whereEqualTo("consumedDate", date.toString())
            .get()
            .await()
            .documents
            .map { document ->
                FoodLogRemoteSnapshot(
                    id = document.id,
                    data = document.data,
                )
            }

    internal suspend fun saveLog(
        uid: String,
        foodLogId: String,
        data: Map<String, Any?>,
        isNew: Boolean,
    ) {
        val document = foodLogCollection(uid).document(foodLogId)
        val updatedData = data + ("updatedAt" to FieldValue.serverTimestamp())
        if (isNew) {
            document.set(
                updatedData + ("createdAt" to FieldValue.serverTimestamp()),
            ).await()
        } else {
            document.set(updatedData, SetOptions.merge()).await()
        }
    }

    internal suspend fun deleteLog(uid: String, foodLogId: String) {
        foodLogCollection(uid)
            .document(foodLogId)
            .delete()
            .await()
    }

    private fun foodLogCollection(uid: String) = firestore
        .collection("users")
        .document(uid)
        .collection("foodLogs")
}

internal data class FoodLogRemoteSnapshot(
    val id: String,
    val data: Map<String, Any?>?,
)
