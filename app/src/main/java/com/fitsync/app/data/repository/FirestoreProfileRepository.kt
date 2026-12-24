package com.fitsync.app.data.repository

import com.fitsync.app.data.remote.firebase.FirestoreProfileDataSource
import com.fitsync.app.domain.model.ProfileFailure
import com.fitsync.app.domain.model.ProfileResult
import com.fitsync.app.domain.model.UserProfile
import com.fitsync.app.domain.repository.ProfileRepository
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.firestore.FirebaseFirestoreException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreProfileRepository @Inject constructor(
    private val dataSource: FirestoreProfileDataSource,
) : ProfileRepository {
    override suspend fun getProfile(uid: String): ProfileResult<UserProfile?> =
        try {
            val data = dataSource.getProfile(uid)
            if (data == null) {
                ProfileResult.Success(null)
            } else {
                data.toUserProfile(uid)?.let { ProfileResult.Success(it) }
                    ?: ProfileResult.Failure(ProfileFailure.INVALID_DATA)
            }
        } catch (exception: FirebaseNetworkException) {
            ProfileResult.Failure(ProfileFailure.NETWORK)
        } catch (exception: FirebaseFirestoreException) {
            exception.toProfileFailure()
        }

    override suspend fun saveProfile(
        uid: String,
        email: String,
        displayName: String,
        dailyProteinTargetGrams: Int,
    ): ProfileResult<UserProfile> =
        try {
            dataSource.saveProfile(
                uid = uid,
                email = email,
                displayName = displayName,
                dailyProteinTargetGrams = dailyProteinTargetGrams,
            )
            ProfileResult.Success(
                UserProfile(
                    uid = uid,
                    email = email,
                    displayName = displayName,
                    dailyProteinTargetGrams = dailyProteinTargetGrams,
                ),
            )
        } catch (exception: FirebaseNetworkException) {
            ProfileResult.Failure(ProfileFailure.NETWORK)
        } catch (exception: FirebaseFirestoreException) {
            exception.toProfileFailure()
        }

    private fun Map<String, Any?>.toUserProfile(uid: String): UserProfile? {
        val email = this["email"] as? String ?: return null
        val displayName = this["displayName"] as? String ?: return null
        val targetNumber = this["dailyProteinTargetGrams"] as? Number ?: return null
        val target = targetNumber.toInt()
        if (targetNumber.toDouble() != target.toDouble()) return null
        if (displayName.isBlank() || target !in MIN_PROTEIN_TARGET..MAX_PROTEIN_TARGET) {
            return null
        }
        return UserProfile(
            uid = uid,
            email = email,
            displayName = displayName,
            dailyProteinTargetGrams = target,
        )
    }

    private fun FirebaseFirestoreException.toProfileFailure(): ProfileResult.Failure =
        when (code) {
            FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                ProfileResult.Failure(ProfileFailure.PERMISSION_DENIED)
            FirebaseFirestoreException.Code.UNAVAILABLE,
            FirebaseFirestoreException.Code.DEADLINE_EXCEEDED,
            -> ProfileResult.Failure(ProfileFailure.NETWORK)
            else -> ProfileResult.Failure(ProfileFailure.UNKNOWN)
        }

    private companion object {
        const val MIN_PROTEIN_TARGET = 1
        const val MAX_PROTEIN_TARGET = 500
    }
}
