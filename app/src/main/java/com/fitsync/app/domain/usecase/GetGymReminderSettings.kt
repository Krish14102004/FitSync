package com.fitsync.app.domain.usecase

import com.fitsync.app.domain.repository.GymReminderRepository
import javax.inject.Inject

class GetGymReminderSettings @Inject constructor(
    private val repository: GymReminderRepository,
) {
    suspend operator fun invoke(uid: String) = repository.getSettings(uid)
}
