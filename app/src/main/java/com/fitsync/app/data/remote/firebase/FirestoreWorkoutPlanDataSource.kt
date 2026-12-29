package com.fitsync.app.data.remote.firebase

import com.fitsync.app.domain.model.WorkoutDayPlan
import com.fitsync.app.domain.model.WorkoutPlanStatus
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreWorkoutPlanDataSource @Inject constructor(
    private val firestore: FirebaseFirestore,
) {
    internal suspend fun getCurrentPlan(uid: String): WorkoutPlanRemoteSnapshot? {
        val userDocument = userDocument(uid)
        val userData = userDocument.get().await().data ?: return null
        val planId = userData["activeWorkoutPlanId"] as? String
        val status = userData["workoutPlanStatus"] as? String
        if (planId == null && status == null) return null

        val planData = planId?.let { planDocument(uid, it).get().await().data }
        return WorkoutPlanRemoteSnapshot(
            id = planId,
            status = status,
            data = planData,
        )
    }

    internal suspend fun saveNewVersion(
        uid: String,
        weeklySchedule: List<WorkoutDayPlan>,
    ): WorkoutPlanSaveReceipt = firestore.runTransaction { transaction ->
        val userDocument = userDocument(uid)
        val userSnapshot = transaction.get(userDocument)
        val currentPlanId = userSnapshot.getString("activeWorkoutPlanId")
        val currentVersion = if (currentPlanId == null) {
            if (userSnapshot.getString("workoutPlanStatus") != null) {
                throw InvalidWorkoutPlanDataException()
            }
            0
        } else {
            val currentPlan = transaction.get(planDocument(uid, currentPlanId))
            val versionNumber = currentPlan.getLong("version")
                ?: throw InvalidWorkoutPlanDataException()
            if (versionNumber < 1 || versionNumber >= Int.MAX_VALUE) {
                throw InvalidWorkoutPlanDataException()
            }
            versionNumber.toInt()
        }
        val nextVersion = currentVersion + 1
        val nextPlanId = "v$nextVersion"
        val nextPlanDocument = planDocument(uid, nextPlanId)

        transaction.set(
            nextPlanDocument,
            mapOf(
                "version" to nextVersion,
                "weeklySchedule" to weeklySchedule.toFirestoreMap(),
                "createdAt" to FieldValue.serverTimestamp(),
            ),
        )
        transaction.update(
            userDocument,
            mapOf(
                "activeWorkoutPlanId" to nextPlanId,
                "workoutPlanStatus" to WorkoutPlanStatus.ACTIVE.name,
                "updatedAt" to FieldValue.serverTimestamp(),
            ),
        )

        WorkoutPlanSaveReceipt(id = nextPlanId, version = nextVersion)
    }.await()

    internal suspend fun updateStatus(uid: String, status: WorkoutPlanStatus) {
        firestore.runTransaction { transaction ->
            val userDocument = userDocument(uid)
            val userSnapshot = transaction.get(userDocument)
            if (userSnapshot.getString("activeWorkoutPlanId") == null) {
                throw NoActiveWorkoutPlanException()
            }
            transaction.update(
                userDocument,
                mapOf(
                    "workoutPlanStatus" to status.name,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
        }.await()
    }

    private fun List<WorkoutDayPlan>.toFirestoreMap(): Map<String, Any> =
        associate { day ->
            val dayData = linkedMapOf<String, Any?>(
                "dayOfWeek" to day.dayOfWeek.name,
                "status" to day.status.name,
                "muscleGroup" to day.muscleGroups.firstOrNull()?.name,
                "exercises" to day.exercises.associate { exercise ->
                    exercise.exerciseId to mapOf(
                        "nameSnapshot" to exercise.nameSnapshot,
                        "targetSets" to exercise.targetSets,
                        "targetReps" to exercise.targetReps,
                        "targetWeightKg" to exercise.targetWeightKg,
                    )
                },
            )
            if (day.muscleGroups.size > 1) {
                dayData["additionalMuscleGroups"] = day.muscleGroups
                    .drop(1)
                    .map { it.name }
            }
            day.dayOfWeek.name to dayData
        }

    private fun userDocument(uid: String) = firestore
        .collection("users")
        .document(uid)

    private fun planDocument(uid: String, planId: String) = firestore
        .collection("users")
        .document(uid)
        .collection("workoutPlans")
        .document(planId)
}

internal data class WorkoutPlanRemoteSnapshot(
    val id: String?,
    val status: String?,
    val data: Map<String, Any?>?,
)

internal data class WorkoutPlanSaveReceipt(
    val id: String,
    val version: Int,
)

internal class InvalidWorkoutPlanDataException : Exception()

internal class NoActiveWorkoutPlanException : Exception()
