package com.fitsync.app.domain.model

import java.time.Instant

data class FavouriteFood(
    val id: String,
    val name: String,
    val defaultQuantity: Double,
    val servingUnit: String,
    val proteinPerServingGrams: Double,
    val servingPresets: List<FoodServingPreset>,
    val createdAt: Instant? = null,
)

data class FoodServingPreset(
    val id: String,
    val label: String,
    val quantity: Double,
)
