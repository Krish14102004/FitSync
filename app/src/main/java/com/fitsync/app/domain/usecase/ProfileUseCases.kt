package com.fitsync.app.domain.usecase

import com.fitsync.app.domain.model.ProfileResult
import com.fitsync.app.domain.model.UserProfile
import com.fitsync.app.domain.repository.ProfileRepository
import javax.inject.Inject

class GetUserProfile @Inject constructor(
    private val profileRepository: ProfileRepository,
) {
    suspend operator fun invoke(uid: String): ProfileResult<UserProfile?> =
        profileRepository.getProfile(uid)
}

class SaveUserProfile @Inject constructor(
    private val profileRepository: ProfileRepository,
) {
    suspend operator fun invoke(
        uid: String,
        email: String,
        displayName: String,
        dailyProteinTargetGrams: Int,
    ): ProfileResult<UserProfile> = profileRepository.saveProfile(
        uid = uid,
        email = email,
        displayName = displayName,
        dailyProteinTargetGrams = dailyProteinTargetGrams,
    )
}
