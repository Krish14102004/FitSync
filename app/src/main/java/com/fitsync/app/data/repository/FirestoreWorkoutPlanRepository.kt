package com.fitsync.app.data.repository

import com.fitsync.app.data.remote.firebase.FirestoreWorkoutPlanDataSource
import com.fitsync.app.data.remote.firebase.InvalidWorkoutPlanDataException
import com.fitsync.app.data.remote.firebase.NoActiveWorkoutPlanException
import com.fitsync.app.data.remote.firebase.WorkoutPlanRemoteSnapshot
import com.fitsync.app.domain.model.ExerciseCatalog
import com.fitsync.app.domain.model.MuscleGroup
import com.fitsync.app.domain.model.PlannedExercise
import com.fitsync.app.domain.model.WorkoutDayPlan
import com.fitsync.app.domain.model.WorkoutDayStatus
import com.fitsync.app.domain.model.WorkoutPlan
import com.fitsync.app.domain.model.WorkoutPlanFailure
import com.fitsync.app.domain.model.WorkoutPlanResult
import com.fitsync.app.domain.model.WorkoutPlanStatus
import com.fitsync.app.domain.repository.WorkoutPlanRepository
import com.fitsync.app.domain.validation.WorkoutPlanValidator
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.Timestamp
import javax.inject.Inject
import javax.inject.Singleton
import java.time.DayOfWeek

@Singleton
class FirestoreWorkoutPlanRepository @Inject constructor(
    private val dataSource: FirestoreWorkoutPlanDataSource,
) : WorkoutPlanRepository {
    override suspend fun getCurrentPlan(uid: String): WorkoutPlanResult<WorkoutPlan?> =
        try {
            val snapshot = dataSource.getCurrentPlan(uid)
            if (snapshot == null) {
                WorkoutPlanResult.Success(null)
            } else {
                snapshot.toWorkoutPlan()?.let { WorkoutPlanResult.Success(it) }
                    ?: WorkoutPlanResult.Failure(WorkoutPlanFailure.INVALID_DATA)
            }
        } catch (exception: FirebaseNetworkException) {
            WorkoutPlanResult.Failure(WorkoutPlanFailure.NETWORK)
        } catch (exception: FirebaseFirestoreException) {
            exception.toWorkoutPlanFailure()
        }

    override suspend fun saveNewVersion(
        uid: String,
        weeklySchedule: List<WorkoutDayPlan>,
    ): WorkoutPlanResult<WorkoutPlan> {
        if (WorkoutPlanValidator.validate(weeklySchedule) != null) {
            return WorkoutPlanResult.Failure(WorkoutPlanFailure.INVALID_DATA)
        }

        return try {
            val receipt = dataSource.saveNewVersion(uid, weeklySchedule)
            WorkoutPlanResult.Success(
                WorkoutPlan(
                    id = receipt.id,
                    version = receipt.version,
                    status = WorkoutPlanStatus.ACTIVE,
                    weeklySchedule = weeklySchedule,
                ),
            )
        } catch (exception: FirebaseNetworkException) {
            WorkoutPlanResult.Failure(WorkoutPlanFailure.NETWORK)
        } catch (exception: FirebaseFirestoreException) {
            exception.toWorkoutPlanFailure()
        } catch (exception: InvalidWorkoutPlanDataException) {
            WorkoutPlanResult.Failure(WorkoutPlanFailure.INVALID_DATA)
        }
    }

    override suspend fun updateStatus(
        uid: String,
        status: WorkoutPlanStatus,
    ): WorkoutPlanResult<Unit> =
        try {
            dataSource.updateStatus(uid, status)
            WorkoutPlanResult.Success(Unit)
        } catch (exception: FirebaseNetworkException) {
            WorkoutPlanResult.Failure(WorkoutPlanFailure.NETWORK)
        } catch (exception: FirebaseFirestoreException) {
            exception.toWorkoutPlanFailure()
        } catch (exception: NoActiveWorkoutPlanException) {
            WorkoutPlanResult.Failure(WorkoutPlanFailure.NO_PLAN)
        }

    private fun WorkoutPlanRemoteSnapshot.toWorkoutPlan(): WorkoutPlan? {
        val planId = id ?: return null
        val planStatus = status?.let { value ->
            WorkoutPlanStatus.entries.firstOrNull { it.name == value }
        } ?: return null
        val planData = data ?: return null
        if (planData.keys != setOf("version", "weeklySchedule", "createdAt")) return null
        if (planData["createdAt"] !is Timestamp) return null
        val rawVersion = planData["version"] as? Number ?: return null
        val versionLong = rawVersion.toLong()
        if (versionLong < 1 ||
            versionLong > Int.MAX_VALUE.toLong() ||
            rawVersion.toDouble() != versionLong.toDouble()
        ) {
            return null
        }
        val versionNumber = versionLong.toInt()
        if (planId != "v$versionNumber") return null

        val weeklyScheduleMap = planData["weeklySchedule"].asStringKeyedMap() ?: return null
        if (weeklyScheduleMap.keys != DayOfWeek.entries.map(DayOfWeek::name).toSet()) {
            return null
        }
        val weeklySchedule = DayOfWeek.entries.map { day ->
            weeklyScheduleMap[day.name].toWorkoutDay(day) ?: return null
        }
        if (WorkoutPlanValidator.validate(weeklySchedule) != null) return null

        return WorkoutPlan(
            id = planId,
            version = versionNumber,
            status = planStatus,
            weeklySchedule = weeklySchedule,
        )
    }

    private fun Any?.toWorkoutDay(expectedDay: DayOfWeek): WorkoutDayPlan? {
        val data = asStringKeyedMap() ?: return null
        val legacyKeys = setOf("dayOfWeek", "status", "muscleGroup", "exercises")
        if (data.keys != legacyKeys &&
            data.keys != legacyKeys + "additionalMuscleGroups"
        ) {
            return null
        }
        if (data["dayOfWeek"] != expectedDay.name) return null
        val status = (data["status"] as? String)?.let { value ->
            WorkoutDayStatus.entries.firstOrNull { it.name == value }
        } ?: return null
        val primaryMuscleGroup = when (val value = data["muscleGroup"]) {
            null -> null
            is String -> MuscleGroup.entries.firstOrNull {
                it.name == value && it != MuscleGroup.REST
            } ?: return null
            else -> return null
        }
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
        val muscleGroups = listOfNotNull(primaryMuscleGroup) + additionalMuscleGroups
        if (muscleGroups.distinct().size != muscleGroups.size) return null
        val exerciseTargets = data["exercises"].asStringKeyedMap() ?: return null
        val exercises = ExerciseCatalog.starterExercises.mapNotNull { catalogExercise ->
            val target = exerciseTargets[catalogExercise.id]?.asStringKeyedMap()
                ?: return@mapNotNull null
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
            val sets = (target["targetSets"] as? Number)?.toInt() ?: return null
            val reps = (target["targetReps"] as? Number)?.toInt() ?: return null
            val rawWeight = target["targetWeightKg"]
            val weight = if (rawWeight == null) null else (rawWeight as? Number)?.toDouble()
                ?: return null
            PlannedExercise(
                exerciseId = catalogExercise.id,
                nameSnapshot = name,
                targetSets = sets,
                targetReps = reps,
                targetWeightKg = weight,
            )
        }
        if (exercises.size != exerciseTargets.size) return null

        return WorkoutDayPlan(
            dayOfWeek = expectedDay,
            status = status,
            muscleGroups = muscleGroups,
            exercises = exercises,
        )
    }

    private fun Any?.asStringKeyedMap(): Map<String, Any?>? {
        val map = this as? Map<*, *> ?: return null
        if (map.keys.any { it !is String }) return null
        return map.entries.associate { (key, value) -> (key as String) to value }
    }

    private fun FirebaseFirestoreException.toWorkoutPlanFailure(): WorkoutPlanResult.Failure =
        when (code) {
            FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                WorkoutPlanResult.Failure(WorkoutPlanFailure.PERMISSION_DENIED)
            FirebaseFirestoreException.Code.UNAVAILABLE,
            FirebaseFirestoreException.Code.DEADLINE_EXCEEDED,
            -> WorkoutPlanResult.Failure(WorkoutPlanFailure.NETWORK)
            else -> WorkoutPlanResult.Failure(WorkoutPlanFailure.UNKNOWN)
        }
}
