package com.fitsync.app.domain.model

import java.math.BigDecimal
import java.math.RoundingMode

data class ProteinSummary(
    val loggedGrams: Double,
    val targetGrams: Int,
    val remainingGrams: Double,
    val progress: Float,
) {
    companion object {
        fun calculate(
            entries: List<FoodLog>,
            targetGrams: Int,
        ): ProteinSummary {
            val logged = entries.fold(BigDecimal.ZERO) { total, entry ->
                total.add(BigDecimal.valueOf(entry.proteinGramsSnapshot))
            }.setScale(1, RoundingMode.HALF_UP).toDouble()
            val remaining = (targetGrams - logged).coerceAtLeast(0.0)
            return ProteinSummary(
                loggedGrams = logged,
                targetGrams = targetGrams,
                remainingGrams = remaining,
                progress = (logged / targetGrams.coerceAtLeast(1)).toFloat().coerceIn(0f, 1f),
            )
        }

        fun proteinFor(
            quantity: Double,
            proteinPerServingGrams: Double,
        ): Double =
            BigDecimal.valueOf(quantity)
                .multiply(BigDecimal.valueOf(proteinPerServingGrams))
                .setScale(1, RoundingMode.HALF_UP)
                .toDouble()
    }
}
