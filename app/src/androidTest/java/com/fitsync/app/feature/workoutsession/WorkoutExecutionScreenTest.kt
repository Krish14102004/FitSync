package com.fitsync.app.feature.workoutsession

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.fitsync.app.core.designsystem.FitSyncTheme
import com.fitsync.app.domain.model.MuscleGroup
import com.fitsync.app.domain.model.PlannedExercise
import com.fitsync.app.domain.model.WorkoutDayPlan
import com.fitsync.app.domain.model.WorkoutDayStatus
import com.fitsync.app.domain.model.WorkoutPlan
import com.fitsync.app.domain.model.WorkoutPlanStatus
import com.fitsync.app.domain.model.WorkoutSession
import com.fitsync.app.domain.model.WorkoutSessionStatus
import com.fitsync.app.domain.model.WorkoutSetResult
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class WorkoutExecutionScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun plannedWorkoutShowsTargetsAndStartsFromItsAction() {
        var started = false
        composeRule.setContent {
            FitSyncTheme {
                WorkoutExecutionContent(
                    state = readyState(),
                    onRetry = {},
                    onStart = { started = true },
                    onUpdateRepetitions = { _, _, _ -> },
                    onUpdateWeight = { _, _, _ -> },
                    onUpdateCompletion = { _, _, _ -> },
                    onSaveProgress = {},
                    onFinish = {},
                    onSkip = {},
                )
            }
        }

        composeRule.onNodeWithText("Push-up · 3 sets × 10 reps planned").assertIsDisplayed()
        composeRule.onNodeWithText("Start workout").assertIsEnabled().performClick()
        composeRule.runOnIdle { assertTrue(started) }
    }

    @Test
    fun inProgressSessionSeparatesActualEntryAndShowsPreviousPerformance() {
        var saved = false
        var finished = false
        val session = WorkoutSession(
            id = "session-2026-12-21",
            scheduledDate = LocalDate.parse("2026-12-21"),
            planId = "v1",
            planVersion = 1,
            planSnapshot = workoutDay(),
            status = WorkoutSessionStatus.IN_PROGRESS,
            startedAt = Instant.parse("2026-12-21T09:00:00Z"),
            completedAt = null,
            exerciseResults = emptyList(),
        )
        composeRule.setContent {
            FitSyncTheme {
                WorkoutExecutionContent(
                    state = readyState().copy(
                        session = session,
                        isDirty = true,
                        setDrafts = listOf(
                            WorkoutSetDraft(
                                exerciseId = "push-up",
                                setNumber = 1,
                                repetitions = "",
                                weightKg = "",
                                isCompleted = false,
                            ),
                        ),
                        previousPerformance = mapOf(
                            "push-up" to listOf(
                                WorkoutSetResult(
                                    setNumber = 1,
                                    repetitions = 9,
                                    weightKg = 20.0,
                                    isCompleted = true,
                                ),
                            ),
                        ),
                    ),
                    onRetry = {},
                    onStart = {},
                    onUpdateRepetitions = { _, _, _ -> },
                    onUpdateWeight = { _, _, _ -> },
                    onUpdateCompletion = { _, _, _ -> },
                    onSaveProgress = { saved = true },
                    onFinish = { finished = true },
                    onSkip = {},
                )
            }
        }

        composeRule.onNodeWithText("Chest, Arms").assertIsDisplayed()
        composeRule.onNodeWithText("Previous performance: 9 reps × 20.0 kg").assertIsDisplayed()
        composeRule.onNodeWithText("Your performance").assertIsDisplayed()
        composeRule.onNodeWithText("Save progress").assertIsEnabled().performClick()
        composeRule.runOnIdle { assertTrue(saved) }
        composeRule.onNodeWithText("Finish workout").assertIsEnabled().performClick()
        composeRule.runOnIdle { assertTrue(finished) }
    }

    private fun readyState(): WorkoutSessionUiState {
        val day = workoutDay()
        val plan = WorkoutPlan(
            id = "v1",
            version = 1,
            status = WorkoutPlanStatus.ACTIVE,
            weeklySchedule = listOf(day),
        )
        return WorkoutSessionUiState(
            today = LocalDate.parse("2026-12-21"),
            plan = plan,
            todayWorkout = day,
        )
    }

    private fun workoutDay() = WorkoutDayPlan(
        dayOfWeek = DayOfWeek.MONDAY,
        status = WorkoutDayStatus.WORKOUT,
        muscleGroups = listOf(MuscleGroup.CHEST, MuscleGroup.ARMS),
        exercises = listOf(
            PlannedExercise(
                exerciseId = "push-up",
                nameSnapshot = "Push-up",
                targetSets = 3,
                targetReps = 10,
                targetWeightKg = null,
            ),
        ),
    )
}
