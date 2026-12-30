package com.fitsync.app.feature.nutrition

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.fitsync.app.core.designsystem.FitSyncTheme
import com.fitsync.app.domain.model.FavouriteFood
import com.fitsync.app.domain.model.FoodLog
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class FoodDiaryScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun showsEstimatedProteinSummaryAndAllowsEditingItsFoodSnapshot() {
        val entry = FoodLog(
            id = "food-log-1",
            consumedDate = LocalDate.parse("2026-12-29"),
            foodNameSnapshot = "Greek yogurt",
            quantity = 1.5,
            servingUnitSnapshot = "cups",
            proteinPerServingGramsSnapshot = 10.0,
            proteinGramsSnapshot = 15.0,
        )
        var editedEntry: FoodLog? = null
        composeRule.setContent {
            FitSyncTheme {
                FoodDiaryContent(
                    state = FoodDiaryUiState(
                        selectedDate = entry.consumedDate,
                        targetGrams = 40,
                        entries = listOf(entry),
                    ),
                    onPreviousDay = {},
                    onNextDay = {},
                    onFoodNameChanged = {},
                    onQuantityChanged = {},
                    onServingUnitChanged = {},
                    onProteinPerServingChanged = {},
                    onSaveEntry = {},
                    onCancelEditing = {},
                    onEditEntry = { editedEntry = it },
                    onRequestDelete = {},
                    onCancelDelete = {},
                    onConfirmDelete = {},
                    onRetry = {},
                )
            }
        }

        composeRule.onNodeWithText("15.0 g logged of 40 g target").assertIsDisplayed()
        composeRule.onNodeWithText(
            "Logged or estimated intake, not verified consumption.",
        ).assertIsDisplayed()
        composeRule.onNodeWithText("Greek yogurt").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("1.5 cups · 15.0 g protein logged")
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithText("Edit").performScrollTo().performClick()
        composeRule.runOnIdle {
            assertEquals(entry, editedEntry)
        }
    }

    @Test
    fun favouriteQuickAddUsesTheDefaultServingAndKeepsItsTemplateIdentity() {
        val favourite = FavouriteFood(
            id = "favourite-yogurt",
            name = "Greek yogurt",
            defaultQuantity = 1.5,
            servingUnit = "cups",
            proteinPerServingGrams = 10.0,
            servingPresets = emptyList(),
        )
        var quickAdded: Pair<FavouriteFood, Double>? = null
        composeRule.setContent {
            FitSyncTheme {
                FoodDiaryContent(
                    state = FoodDiaryUiState(favouriteFoods = listOf(favourite)),
                    onPreviousDay = {},
                    onNextDay = {},
                    onFoodNameChanged = {},
                    onQuantityChanged = {},
                    onServingUnitChanged = {},
                    onProteinPerServingChanged = {},
                    onSaveEntry = {},
                    onCancelEditing = {},
                    onEditEntry = {},
                    onRequestDelete = {},
                    onCancelDelete = {},
                    onConfirmDelete = {},
                    onRetry = {},
                    onQuickAddFavourite = { food, quantity -> quickAdded = food to quantity },
                )
            }
        }

        composeRule.onNodeWithText("Greek yogurt").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Quick add").performScrollTo().performClick()
        composeRule.runOnIdle {
            assertEquals(favourite to 1.5, quickAdded)
        }
    }
}
