package com.fitsync.app.domain.validation

import com.fitsync.app.domain.model.FavouriteFood
import com.fitsync.app.domain.model.FoodServingPreset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FavouriteFoodValidatorTest {
    @Test
    fun acceptsValidFavouriteWithServingPresets() {
        assertNull(FavouriteFoodValidator.validate(validFavourite()))
    }

    @Test
    fun rejectsInvalidTextAndNutritionValues() {
        val favourite = validFavourite()
        assertEquals(
            FavouriteFoodValidationError.INVALID_NAME,
            FavouriteFoodValidator.validate(favourite.copy(name = " ")),
        )
        assertEquals(
            FavouriteFoodValidationError.INVALID_QUANTITY,
            FavouriteFoodValidator.validate(favourite.copy(defaultQuantity = Double.NaN)),
        )
        assertEquals(
            FavouriteFoodValidationError.INVALID_PROTEIN,
            FavouriteFoodValidator.validate(favourite.copy(proteinPerServingGrams = -1.0)),
        )
    }

    @Test
    fun rejectsInvalidOrDuplicatePresetsAndMoreThanSixPresets() {
        val favourite = validFavourite()
        assertEquals(
            FavouriteFoodValidationError.INVALID_PRESET,
            FavouriteFoodValidator.validate(
                favourite.copy(
                    servingPresets = listOf(
                        FoodServingPreset(id = "bad", label = " ", quantity = 1.0),
                    ),
                ),
            ),
        )
        assertEquals(
            FavouriteFoodValidationError.DUPLICATE_PRESET_ID,
            FavouriteFoodValidator.validate(
                favourite.copy(
                    servingPresets = listOf(
                        FoodServingPreset("same", "1", 1.0),
                        FoodServingPreset("same", "2", 2.0),
                    ),
                ),
            ),
        )
        assertEquals(
            FavouriteFoodValidationError.DUPLICATE_PRESET_QUANTITY,
            FavouriteFoodValidator.validate(
                favourite.copy(
                    servingPresets = listOf(
                        FoodServingPreset("first", "2", 2.0),
                        FoodServingPreset("second", "two", 2.0),
                    ),
                ),
            ),
        )
        assertEquals(
            FavouriteFoodValidationError.TOO_MANY_PRESETS,
            FavouriteFoodValidator.validate(
                favourite.copy(
                    servingPresets = (1..7).map { FoodServingPreset("p$it", "$it", it.toDouble()) },
                ),
            ),
        )
    }

    private fun validFavourite() = FavouriteFood(
        id = "favourite-1",
        name = "Greek yogurt",
        defaultQuantity = 1.0,
        servingUnit = "cup",
        proteinPerServingGrams = 10.0,
        servingPresets = listOf(FoodServingPreset("preset-2", "2", 2.0)),
    )
}
