package com.fitsync.app.domain.repository

import com.fitsync.app.domain.model.WorkoutSession
import com.fitsync.app.domain.model.WorkoutSessionResult

interface WorkoutSessionRepository {
    suspend fun saveSession(
        uid: String,
        session: WorkoutSession,
    ): WorkoutSessionResult<Unit>

    suspend fun getRecentSessions(uid: String): WorkoutSessionResult<List<WorkoutSession>>
}
