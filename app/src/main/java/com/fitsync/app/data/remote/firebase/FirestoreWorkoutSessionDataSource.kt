package com.fitsync.app.data.remote.firebase

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreWorkoutSessionDataSource @Inject constructor(
    private val firestore: FirebaseFirestore,
) {
    internal suspend fun saveSession(
        uid: String,
        sessionId: String,
        sessionData: Map<String, Any?>,
    ) {
        firestore.runTransaction { transaction ->
            val reference = sessionDocument(uid, sessionId)
            val existing = transaction.get(reference)
            val createdAt = existing.get("createdAt") ?: FieldValue.serverTimestamp()
            transaction.set(
                reference,
                sessionData + mapOf(
                    "createdAt" to createdAt,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
        }.await()
    }

    internal suspend fun getRecentSessions(uid: String): List<WorkoutSessionRemoteSnapshot> =
        sessionCollection(uid)
            .orderBy("scheduledDate", Query.Direction.DESCENDING)
            .limit(SESSION_HISTORY_LIMIT)
            .get()
            .await()
            .documents
            .map { document ->
                WorkoutSessionRemoteSnapshot(
                    id = document.id,
                    data = document.data,
                )
            }

    private fun sessionDocument(uid: String, sessionId: String) =
        sessionCollection(uid).document(sessionId)

    private fun sessionCollection(uid: String) = firestore
        .collection("users")
        .document(uid)
        .collection("workoutSessions")

    private companion object {
        const val SESSION_HISTORY_LIMIT = 100L
    }
}

internal data class WorkoutSessionRemoteSnapshot(
    val id: String,
    val data: Map<String, Any?>?,
)
