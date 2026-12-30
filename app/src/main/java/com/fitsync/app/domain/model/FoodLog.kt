package com.fitsync.app.domain.model

import java.time.Instant
import java.time.LocalDate

data class FoodLog(
    val id: String,
    val consumedDate: LocalDate,
    val foodNameSnapshot: String,
    val quantity: Double,
    val servingUnitSnapshot: String,
    val proteinPerServingGramsSnapshot: Double,
    val proteinGramsSnapshot: Double,
    val sourceFavouriteId: String? = null,
    val createdAt: Instant? = null,
)
