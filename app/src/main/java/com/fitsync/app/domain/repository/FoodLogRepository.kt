package com.fitsync.app.domain.repository

import com.fitsync.app.domain.model.FoodLog
import com.fitsync.app.domain.model.FoodLogResult
import java.time.LocalDate

interface FoodLogRepository {
    suspend fun getLogsForDate(
        uid: String,
        date: LocalDate,
    ): FoodLogResult<List<FoodLog>>

    suspend fun saveLog(
        uid: String,
        foodLog: FoodLog,
    ): FoodLogResult<Unit>

    suspend fun deleteLog(
        uid: String,
        logId: String,
    ): FoodLogResult<Unit>
}
