package com.fitsync.app.data.repository

import com.fitsync.app.data.remote.firebase.FirestoreWorkoutSessionDataSource
import com.fitsync.app.data.remote.firebase.WorkoutSessionRemoteSnapshot
import com.fitsync.app.domain.model.ExerciseCatalog
import com.fitsync.app.domain.model.MuscleGroup
import com.fitsync.app.domain.model.PlannedExercise
import com.fitsync.app.domain.model.WorkoutDayPlan
import com.fitsync.app.domain.model.WorkoutDayStatus
import com.fitsync.app.domain.model.WorkoutExerciseResult
import com.fitsync.app.domain.model.WorkoutSession
import com.fitsync.app.domain.model.WorkoutSessionFailure
import com.fitsync.app.domain.model.WorkoutSessionResult
import com.fitsync.app.domain.model.WorkoutSessionStatus
import com.fitsync.app.domain.model.WorkoutSetResult
import com.fitsync.app.domain.repository.WorkoutSessionRepository
import com.fitsync.app.domain.validation.WorkoutSessionValidator
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.format.DateTimeParseException
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreWorkoutSessionRepository @Inject constructor(
    private val dataSource: FirestoreWorkoutSessionDataSource,
) : WorkoutSessionRepository {
    override suspend fun saveSession(
        uid: String,
        session: WorkoutSession,
    ): WorkoutSessionResult<Unit> {
        if (WorkoutSessionValidator.validate(session) != null) {
            return WorkoutSessionResult.Failure(WorkoutSessionFailure.INVALID_DATA)
        }
        if (uid.isBlank() || session.id.isBlank()) {
            return WorkoutSessionResult.Failure(WorkoutSessionFailure.INVALID_DATA)
        }

        return try {
            dataSource.saveSession(uid, session.id, session.toFirestoreData())
            WorkoutSessionResult.Success(Unit)
        } catch (exception: FirebaseNetworkException) {
            WorkoutSessionResult.Failure(WorkoutSessionFailure.NETWORK)
        } catch (exception: FirebaseFirestoreException) {
            exception.toSessionFailure()
        }
    }

    override suspend fun getRecentSessions(
        uid: String,
    ): WorkoutSessionResult<List<WorkoutSession>> {
        if (uid.isBlank()) return WorkoutSessionResult.Failure(WorkoutSessionFailure.INVALID_DATA)

        return try {
            val sessions = dataSource.getRecentSessions(uid).map { snapshot ->
                snapshot.toWorkoutSession()
                    ?: return WorkoutSessionResult.Failure(WorkoutSessionFailure.INVALID_DATA)
            }
            WorkoutSessionResult.Success(sessions)
        } catch (exception: FirebaseNetworkException) {
            WorkoutSessionResult.Failure(WorkoutSessionFailure.NETWORK)
        } catch (exception: FirebaseFirestoreException) {
            exception.toSessionFailure()
        }
    }

    private fun WorkoutSession.toFirestoreData(): Map<String, Any?> = mapOf(
        "scheduledDate" to scheduledDate.toString(),
        "planId" to planId,
        "planVersion" to planVersion,
        "planSnapshot" to planSnapshot.toFirestoreMap(),
        "status" to status.name,
        "startedAt" to sessionTimestamp(startedAt),
        "completedAt" to completedAt?.let(::sessionTimestamp),
        "exerciseResults" to exerciseResults.map { exercise ->
            mapOf(
                "exerciseId" to exercise.exerciseId,
                "sets" to exercise.sets.map { set ->
                    mapOf(
                        "setNumber" to set.setNumber,
                        "repetitions" to set.repetitions,
                        "weightKg" to set.weightKg,
                        "isCompleted" to set.isCompleted,
                    )
                },
            )
        },
    )

    private fun WorkoutDayPlan.toFirestoreMap(): Map<String, Any?> =
        linkedMapOf<String, Any?>(
            "dayOfWeek" to dayOfWeek.name,
            "status" to status.name,
            "muscleGroup" to muscleGroups.firstOrNull()?.name,
            "exercises" to exercises.associate { exercise ->
                exercise.exerciseId to mapOf(
                    "nameSnapshot" to exercise.nameSnapshot,
                    "targetSets" to exercise.targetSets,
                    "targetReps" to exercise.targetReps,
                    "targetWeightKg" to exercise.targetWeightKg,
                )
            },
        ).apply {
            if (muscleGroups.size > 1) {
                put("additionalMuscleGroups", muscleGroups.drop(1).map { it.name })
            }
        }

    private fun WorkoutSessionRemoteSnapshot.toWorkoutSession(): WorkoutSession? {
        val data = data.asStringKeyedMap() ?: return null
        if (data.keys != setOf(
                "scheduledDate",
                "planId",
                "planVersion",
                "planSnapshot",
                "status",
                "startedAt",
                "completedAt",
                "exerciseResults",
                "createdAt",
                "updatedAt",
            )
        ) {
            return null
        }
        if (data["createdAt"] !is Timestamp || data["updatedAt"] !is Timestamp) return null
        val date = (data["scheduledDate"] as? String)?.let {
            try {
                LocalDate.parse(it)
            } catch (exception: DateTimeParseException) {
                return null
            }
        } ?: return null
        val planId = data["planId"] as? String ?: return null
        val planVersion = data["planVersion"].asExactInt() ?: return null
        val planSnapshot = data["planSnapshot"].toWorkoutDayPlan() ?: return null
        val status = (data["status"] as? String)?.let { value ->
            WorkoutSessionStatus.entries.firstOrNull { it.name == value }
        } ?: return null
        val startedAt = (data["startedAt"] as? Timestamp)?.toDate()?.toInstant() ?: return null
        val completedAt = when (val value = data["completedAt"]) {
            null -> null
            is Timestamp -> value.toDate().toInstant()
            else -> return null
        }
        val exerciseResults = data["exerciseResults"].asListOfMaps()?.map { result ->
            result.toWorkoutExerciseResult() ?: return null
        } ?: return null

        return WorkoutSession(
            id = id,
            scheduledDate = date,
            planId = planId,
            planVersion = planVersion,
            planSnapshot = planSnapshot,
            status = status,
            startedAt = startedAt,
            completedAt = completedAt,
            exerciseResults = exerciseResults,
        ).takeIf { WorkoutSessionValidator.validate(it) == null }
    }

    private fun Any?.toWorkoutDayPlan(): WorkoutDayPlan? {
        val data = asStringKeyedMap() ?: return null
        val legacyKeys = setOf("dayOfWeek", "status", "muscleGroup", "exercises")
        if (data.keys != legacyKeys &&
            data.keys != legacyKeys + "additionalMuscleGroups"
        ) {
            return null
        }
        val day = (data["dayOfWeek"] as? String)?.let { name ->
            DayOfWeek.entries.firstOrNull { it.name == name }
        } ?: return null
        if (data["status"] != WorkoutDayStatus.WORKOUT.name) return null
        val primaryMuscleGroup = (data["muscleGroup"] as? String)?.let { name ->
            MuscleGroup.entries.firstOrNull { it.name == name && it != MuscleGroup.REST }
        } ?: return null
        val additionalMuscleGroups = if ("additionalMuscleGroups" in data) {
            val names = data["additionalMuscleGroups"] as? List<*> ?: return null
            names.map { name ->
                val value = name as? String ?: return null
                MuscleGroup.entries.firstOrNull {
                    it.name == value && it != MuscleGroup.REST
                } ?: return null
            }
        } else {
            emptyList()
        }
        val muscleGroups = listOf(primaryMuscleGroup) + additionalMuscleGroups
        if (muscleGroups.distinct().size != muscleGroups.size) return null
        val targets = data["exercises"].asStringKeyedMap() ?: return null
        if (targets.isEmpty()) return null
        val exercises = targets.map { (exerciseId, rawTarget) ->
            val target = rawTarget.asStringKeyedMap() ?: return null
            if (target.keys != setOf(
                    "nameSnapshot",
                    "targetSets",
                    "targetReps",
                    "targetWeightKg",
                )
            ) {
                return null
            }
            val name = target["nameSnapshot"] as? String ?: return null
            val sets = target["targetSets"].asExactInt() ?: return null
            val reps = target["targetReps"].asExactInt() ?: return null
            val weight = when (val value = target["targetWeightKg"]) {
                null -> null
                is Number -> value.toDouble().takeIf(Double::isFinite) ?: return null
                else -> return null
            }
            PlannedExercise(
                exerciseId = exerciseId,
                nameSnapshot = name,
                targetSets = sets,
                targetReps = reps,
                targetWeightKg = weight,
            )
        }
        if (exercises.any { exercise ->
                ExerciseCatalog.starterExercises.none { it.id == exercise.exerciseId }
            }
        ) {
            return null
        }
        return WorkoutDayPlan(day, WorkoutDayStatus.WORKOUT, muscleGroups, exercises)
    }

    private fun Map<String, Any?>.toWorkoutExerciseResult(): WorkoutExerciseResult? {
        if (keys != setOf("exerciseId", "sets")) return null
        val exerciseId = this["exerciseId"] as? String ?: return null
        val sets = this["sets"].asListOfMaps()?.map { data ->
            if (data.keys != setOf("setNumber", "repetitions", "weightKg", "isCompleted")) {
                return null
            }
            val setNumber = data["setNumber"].asExactInt() ?: return null
            val repetitions = when (val value = data["repetitions"]) {
                null -> null
                else -> value.asExactInt() ?: return null
            }
            val weightKg = when (val value = data["weightKg"]) {
                null -> null
                is Number -> value.toDouble().takeIf(Double::isFinite) ?: return null
                else -> return null
            }
            val isCompleted = data["isCompleted"] as? Boolean ?: return null
            WorkoutSetResult(setNumber, repetitions, weightKg, isCompleted)
        } ?: return null
        return WorkoutExerciseResult(exerciseId, sets)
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

    private fun Any?.asExactInt(): Int? {
        val number = this as? Number ?: return null
        val longValue = number.toLong()
        if (longValue !in Int.MIN_VALUE..Int.MAX_VALUE ||
            number.toDouble() != longValue.toDouble()
        ) {
            return null
        }
        return longValue.toInt()
    }

    private fun sessionTimestamp(instant: Instant): Timestamp = Timestamp(Date.from(instant))

    private fun FirebaseFirestoreException.toSessionFailure(): WorkoutSessionResult.Failure =
        when (code) {
            FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                WorkoutSessionResult.Failure(WorkoutSessionFailure.PERMISSION_DENIED)
            FirebaseFirestoreException.Code.UNAVAILABLE,
            FirebaseFirestoreException.Code.DEADLINE_EXCEEDED,
            -> WorkoutSessionResult.Failure(WorkoutSessionFailure.NETWORK)
            else -> WorkoutSessionResult.Failure(WorkoutSessionFailure.UNKNOWN)
        }

}
