package com.fitsync.app.feature.workoutplan

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.fitsync.app.core.designsystem.FitSyncTheme
import com.fitsync.app.domain.model.MuscleGroup
import com.fitsync.app.domain.model.WorkoutDayStatus
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.DayOfWeek

@RunWith(AndroidJUnit4::class)
class WorkoutPlanEditorScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun pairedMuscleGroupsShowExercisesForBothAndLimitSelectionToTwo() {
        var toggledGroup: MuscleGroup? = null
        val state = WorkoutPlanUiState().copy(
            days = WorkoutPlanUiState().days.map { day ->
                if (day.dayOfWeek == DayOfWeek.MONDAY) {
                    day.copy(
                        status = WorkoutDayStatus.WORKOUT,
                        muscleGroups = listOf(MuscleGroup.CHEST, MuscleGroup.ARMS),
                    )
                } else {
                    day
                }
            },
            expandedDay = DayOfWeek.MONDAY,
        )

        composeRule.setContent {
            FitSyncTheme {
                WorkoutPlanEditorScreen(
                    state = state,
                    onRetry = {},
                    onSelectDay = {},
                    onDayStatusChanged = { _, _ -> },
                    onMuscleGroupToggled = { _, group -> toggledGroup = group },
                    onExerciseToggled = { _, _ -> },
                    onExerciseTargetChanged = { _, _, _, _ -> },
                    onSave = {},
                    onTogglePlanStatus = {},
                )
            }
        }

        composeRule.onNodeWithText("Push-up").assertIsDisplayed()
        composeRule.onNodeWithText("Dumbbell biceps curl").assertIsDisplayed()
        composeRule.onNodeWithText("Shoulders").assertIsNotEnabled()
        composeRule.onNode(hasText("Arms") and hasClickAction()).performClick()
        composeRule.runOnIdle {
            assertEquals(MuscleGroup.ARMS, toggledGroup)
        }
    }
}
