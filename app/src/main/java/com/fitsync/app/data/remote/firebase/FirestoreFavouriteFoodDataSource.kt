package com.fitsync.app.data.remote.firebase

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreFavouriteFoodDataSource @Inject constructor(
    private val firestore: FirebaseFirestore,
) {
    internal suspend fun getFavouriteFoods(uid: String): List<FavouriteFoodRemoteSnapshot> =
        favouriteFoodCollection(uid)
            .orderBy("name", Query.Direction.ASCENDING)
            .get()
            .await()
            .documents
            .map { document ->
                FavouriteFoodRemoteSnapshot(
                    id = document.id,
                    data = document.data,
                )
            }

    internal suspend fun saveFavouriteFood(
        uid: String,
        favouriteFoodId: String,
        data: Map<String, Any?>,
        isNew: Boolean,
    ) {
        val document = favouriteFoodCollection(uid).document(favouriteFoodId)
        val updatedData = data + ("updatedAt" to FieldValue.serverTimestamp())
        if (isNew) {
            document.set(
                updatedData + ("createdAt" to FieldValue.serverTimestamp()),
            ).await()
        } else {
            document.update(updatedData).await()
        }
    }

    internal suspend fun deleteFavouriteFood(uid: String, favouriteFoodId: String) {
        favouriteFoodCollection(uid).document(favouriteFoodId).delete().await()
    }

    private fun favouriteFoodCollection(uid: String) = firestore
        .collection("users")
        .document(uid)
        .collection("favouriteFoods")
}

internal data class FavouriteFoodRemoteSnapshot(
    val id: String,
    val data: Map<String, Any?>?,
)
