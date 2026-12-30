package com.fitsync.app.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class ProteinSummaryTest {
    @Test
    fun calculatesRoundedEntryProteinAndDailyTotal() {
        val firstLog = foodLog("first", quantity = 1.0, proteinPerServing = 10.04)
            .copy(proteinGramsSnapshot = ProteinSummary.proteinFor(1.0, 10.04))
        val secondLog = foodLog("second", quantity = 1.5, proteinPerServing = 5.0)
            .copy(proteinGramsSnapshot = ProteinSummary.proteinFor(1.5, 5.0))

        val summary = ProteinSummary.calculate(listOf(firstLog, secondLog), targetGrams = 40)

        assertEquals(17.5, summary.loggedGrams, 0.0)
        assertEquals(22.5, summary.remainingGrams, 0.0)
        assertEquals(0.4375f, summary.progress, 0.0001f)
    }

    @Test
    fun capsProgressAndRemainingAtZeroAfterTargetIsExceeded() {
        val summary = ProteinSummary.calculate(
            entries = listOf(foodLog("large", quantity = 3.0, proteinPerServing = 40.0)),
            targetGrams = 100,
        )

        assertEquals(120.0, summary.loggedGrams, 0.0)
        assertEquals(0.0, summary.remainingGrams, 0.0)
        assertEquals(1f, summary.progress, 0.0f)
    }

    private fun foodLog(
        id: String,
        quantity: Double,
        proteinPerServing: Double,
    ) = FoodLog(
        id = id,
        consumedDate = LocalDate.parse("2026-12-29"),
        foodNameSnapshot = "Food",
        quantity = quantity,
        servingUnitSnapshot = "serving",
        proteinPerServingGramsSnapshot = proteinPerServing,
        proteinGramsSnapshot = ProteinSummary.proteinFor(quantity, proteinPerServing),
    )
}
