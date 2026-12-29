package com.fitsync.app.domain.usecase

import com.fitsync.app.domain.model.WorkoutSession
import com.fitsync.app.domain.model.WorkoutSessionResult
import com.fitsync.app.domain.repository.WorkoutSessionRepository
import javax.inject.Inject

class SaveWorkoutSession @Inject constructor(
    private val repository: WorkoutSessionRepository,
) {
    suspend operator fun invoke(
        uid: String,
        session: WorkoutSession,
    ): WorkoutSessionResult<Unit> = repository.saveSession(uid, session)
}

class GetRecentWorkoutSessions @Inject constructor(
    private val repository: WorkoutSessionRepository,
) {
    suspend operator fun invoke(
        uid: String,
    ): WorkoutSessionResult<List<WorkoutSession>> = repository.getRecentSessions(uid)
}
