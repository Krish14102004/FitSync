package com.fitsync.app.data.remote.firebase

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreProfileDataSource @Inject constructor(
    private val firestore: FirebaseFirestore,
) {
    suspend fun getProfile(uid: String): Map<String, Any?>? =
        userDocument(uid).get().await().data

    suspend fun saveProfile(
        uid: String,
        email: String,
        displayName: String,
        dailyProteinTargetGrams: Int,
    ) {
        val document = userDocument(uid)
        firestore.runTransaction { transaction ->
            val existing = transaction.get(document)
            val profile = mapOf(
                "email" to email,
                "displayName" to displayName,
                "dailyProteinTargetGrams" to dailyProteinTargetGrams,
                "createdAt" to (existing.get("createdAt") ?: FieldValue.serverTimestamp()),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            transaction.set(document, profile, SetOptions.merge())
        }.await()
    }

    private fun userDocument(uid: String) = firestore
        .collection("users")
        .document(uid)
}
