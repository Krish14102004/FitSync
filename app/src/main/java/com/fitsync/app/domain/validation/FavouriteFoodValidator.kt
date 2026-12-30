package com.fitsync.app.domain.validation

import com.fitsync.app.domain.model.FavouriteFood

object FavouriteFoodValidator {
    fun validate(favouriteFood: FavouriteFood): FavouriteFoodValidationError? =
        when {
            !favouriteFood.id.matches(ID_PATTERN) ->
                FavouriteFoodValidationError.INVALID_ID
            favouriteFood.name.isBlank() ||
                favouriteFood.name != favouriteFood.name.trim() ||
                favouriteFood.name.length > MAX_NAME_LENGTH ->
                FavouriteFoodValidationError.INVALID_NAME
            !favouriteFood.defaultQuantity.isFinite() ||
                favouriteFood.defaultQuantity < MIN_QUANTITY ||
                favouriteFood.defaultQuantity > MAX_QUANTITY ->
                FavouriteFoodValidationError.INVALID_QUANTITY
            favouriteFood.servingUnit.isBlank() ||
                favouriteFood.servingUnit != favouriteFood.servingUnit.trim() ||
                favouriteFood.servingUnit.length > MAX_UNIT_LENGTH ->
                FavouriteFoodValidationError.INVALID_UNIT
            !favouriteFood.proteinPerServingGrams.isFinite() ||
                favouriteFood.proteinPerServingGrams < 0.0 ||
                favouriteFood.proteinPerServingGrams > MAX_PROTEIN_PER_SERVING_GRAMS ||
                com.fitsync.app.domain.model.ProteinSummary.proteinFor(
                    favouriteFood.defaultQuantity,
                    favouriteFood.proteinPerServingGrams,
                ) > MAX_PROTEIN_PER_ENTRY_GRAMS ->
                FavouriteFoodValidationError.INVALID_PROTEIN
            favouriteFood.servingPresets.size > MAX_PRESETS ->
                FavouriteFoodValidationError.TOO_MANY_PRESETS
            favouriteFood.servingPresets.any { preset ->
                !preset.id.matches(ID_PATTERN) ||
                    preset.label.isBlank() ||
                    preset.label != preset.label.trim() ||
                    preset.label.length > MAX_PRESET_LABEL_LENGTH ||
                    !preset.quantity.isFinite() ||
                    preset.quantity < MIN_QUANTITY ||
                    preset.quantity > MAX_QUANTITY ||
                    com.fitsync.app.domain.model.ProteinSummary.proteinFor(
                        preset.quantity,
                        favouriteFood.proteinPerServingGrams,
                    ) > MAX_PROTEIN_PER_ENTRY_GRAMS
            } ->
                FavouriteFoodValidationError.INVALID_PRESET
            favouriteFood.servingPresets.map { it.id }.distinct().size !=
                favouriteFood.servingPresets.size ->
                FavouriteFoodValidationError.DUPLICATE_PRESET_ID
            favouriteFood.servingPresets.map { it.quantity }.distinct().size !=
                favouriteFood.servingPresets.size ->
                FavouriteFoodValidationError.DUPLICATE_PRESET_QUANTITY
            else -> null
        }

    private const val MIN_QUANTITY = 0.01
    private const val MAX_QUANTITY = 100.0
    private const val MAX_NAME_LENGTH = 80
    private const val MAX_UNIT_LENGTH = 32
    private const val MAX_PRESET_LABEL_LENGTH = 40
    private const val MAX_PROTEIN_PER_SERVING_GRAMS = 500.0
    private const val MAX_PROTEIN_PER_ENTRY_GRAMS = 1_000.0
    private const val MAX_PRESETS = 6
    private val ID_PATTERN = Regex("[A-Za-z0-9_-]{1,128}")
}

enum class FavouriteFoodValidationError {
    INVALID_ID,
    INVALID_NAME,
    INVALID_QUANTITY,
    INVALID_UNIT,
    INVALID_PROTEIN,
    TOO_MANY_PRESETS,
    INVALID_PRESET,
    DUPLICATE_PRESET_ID,
    DUPLICATE_PRESET_QUANTITY,
}
