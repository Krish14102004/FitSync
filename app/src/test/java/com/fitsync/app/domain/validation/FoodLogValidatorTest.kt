package com.fitsync.app.domain.validation

import com.fitsync.app.domain.model.FoodLog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class FoodLogValidatorTest {
    @Test
    fun acceptsValidFoodLogWithSnapshotValues() {
        assertNull(FoodLogValidator.validate(validFoodLog()))
    }

    @Test
    fun rejectsInvalidIdentityAndText() {
        val log = validFoodLog()
        assertEquals(
            FoodLogValidationError.INVALID_ID,
            FoodLogValidator.validate(log.copy(id = "bad/id")),
        )
        assertEquals(
            FoodLogValidationError.INVALID_NAME,
            FoodLogValidator.validate(log.copy(foodNameSnapshot = " ")),
        )
        assertEquals(
            FoodLogValidationError.INVALID_UNIT,
            FoodLogValidator.validate(log.copy(servingUnitSnapshot = "")),
        )
    }

    @Test
    fun rejectsInvalidQuantitiesAndProteinSnapshots() {
        val log = validFoodLog()
        assertEquals(
            FoodLogValidationError.INVALID_QUANTITY,
            FoodLogValidator.validate(log.copy(quantity = 0.0)),
        )
        assertEquals(
            FoodLogValidationError.INVALID_QUANTITY,
            FoodLogValidator.validate(log.copy(quantity = Double.NaN)),
        )
        assertEquals(
            FoodLogValidationError.INVALID_PROTEIN,
            FoodLogValidator.validate(log.copy(proteinPerServingGramsSnapshot = -1.0)),
        )
        assertEquals(
            FoodLogValidationError.INVALID_PROTEIN_SNAPSHOT,
            FoodLogValidator.validate(log.copy(proteinGramsSnapshot = 20.0)),
        )
    }

    private fun validFoodLog() = FoodLog(
        id = "food-log-1",
        consumedDate = LocalDate.parse("2026-12-29"),
        foodNameSnapshot = "Greek yogurt",
        quantity = 1.5,
        servingUnitSnapshot = "cups",
        proteinPerServingGramsSnapshot = 10.0,
        proteinGramsSnapshot = 15.0,
    )
}
