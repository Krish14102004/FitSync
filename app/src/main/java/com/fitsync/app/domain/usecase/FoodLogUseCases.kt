package com.fitsync.app.domain.usecase

import com.fitsync.app.domain.model.FoodLog
import com.fitsync.app.domain.model.FoodLogResult
import com.fitsync.app.domain.repository.FoodLogRepository
import java.time.LocalDate
import javax.inject.Inject

class GetFoodLogsForDate @Inject constructor(
    private val repository: FoodLogRepository,
) {
    suspend operator fun invoke(
        uid: String,
        date: LocalDate,
    ): FoodLogResult<List<FoodLog>> = repository.getLogsForDate(uid, date)
}

class SaveFoodLog @Inject constructor(
    private val repository: FoodLogRepository,
) {
    suspend operator fun invoke(
        uid: String,
        foodLog: FoodLog,
    ): FoodLogResult<Unit> = repository.saveLog(uid, foodLog)
}

class DeleteFoodLog @Inject constructor(
    private val repository: FoodLogRepository,
) {
    suspend operator fun invoke(
        uid: String,
        logId: String,
    ): FoodLogResult<Unit> = repository.deleteLog(uid, logId)
}
