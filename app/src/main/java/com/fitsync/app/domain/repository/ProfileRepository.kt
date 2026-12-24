package com.fitsync.app.domain.repository

import com.fitsync.app.domain.model.ProfileResult
import com.fitsync.app.domain.model.UserProfile

interface ProfileRepository {
    suspend fun getProfile(uid: String): ProfileResult<UserProfile?>

    suspend fun saveProfile(
        uid: String,
        email: String,
        displayName: String,
        dailyProteinTargetGrams: Int,
    ): ProfileResult<UserProfile>
}
