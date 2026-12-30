package com.fitsync.app.domain.validation

import com.fitsync.app.domain.model.FoodLog
import com.fitsync.app.domain.model.ProteinSummary

object FoodLogValidator {
    fun validate(foodLog: FoodLog): FoodLogValidationError? =
        when {
            !foodLog.id.matches(ID_PATTERN) ->
                FoodLogValidationError.INVALID_ID
            foodLog.foodNameSnapshot.isBlank() ||
                foodLog.foodNameSnapshot != foodLog.foodNameSnapshot.trim() ||
                foodLog.foodNameSnapshot.length > MAX_NAME_LENGTH ->
                FoodLogValidationError.INVALID_NAME
            !foodLog.quantity.isFinite() ||
                foodLog.quantity < MIN_QUANTITY ||
                foodLog.quantity > MAX_QUANTITY ->
                FoodLogValidationError.INVALID_QUANTITY
            foodLog.servingUnitSnapshot.isBlank() ||
                foodLog.servingUnitSnapshot != foodLog.servingUnitSnapshot.trim() ||
                foodLog.servingUnitSnapshot.length > MAX_UNIT_LENGTH ->
                FoodLogValidationError.INVALID_UNIT
            !foodLog.proteinPerServingGramsSnapshot.isFinite() ||
                foodLog.proteinPerServingGramsSnapshot < 0.0 ||
                foodLog.proteinPerServingGramsSnapshot > MAX_PROTEIN_PER_SERVING_GRAMS ->
                FoodLogValidationError.INVALID_PROTEIN
            !foodLog.proteinGramsSnapshot.isFinite() ||
                foodLog.proteinGramsSnapshot < 0.0 ||
                foodLog.proteinGramsSnapshot > MAX_PROTEIN_PER_ENTRY_GRAMS ||
                foodLog.proteinGramsSnapshot != ProteinSummary.proteinFor(
                    foodLog.quantity,
                    foodLog.proteinPerServingGramsSnapshot,
                ) ->
                FoodLogValidationError.INVALID_PROTEIN_SNAPSHOT
            foodLog.sourceFavouriteId != null &&
                !foodLog.sourceFavouriteId.matches(ID_PATTERN) ->
                FoodLogValidationError.INVALID_FAVOURITE_REFERENCE
            else -> null
        }

    private const val MIN_QUANTITY = 0.01
    private const val MAX_QUANTITY = 100.0
    private const val MAX_NAME_LENGTH = 80
    private const val MAX_UNIT_LENGTH = 32
    private const val MAX_PROTEIN_PER_SERVING_GRAMS = 500.0
    private const val MAX_PROTEIN_PER_ENTRY_GRAMS = 1_000.0
    private val ID_PATTERN = Regex("[A-Za-z0-9_-]{1,128}")
}

enum class FoodLogValidationError {
    INVALID_ID,
    INVALID_NAME,
    INVALID_QUANTITY,
    INVALID_UNIT,
    INVALID_PROTEIN,
    INVALID_PROTEIN_SNAPSHOT,
    INVALID_FAVOURITE_REFERENCE,
}
