package com.fitsync.app.feature.reminders

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.fitsync.app.core.designsystem.FitSyncTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GymReminderSettingsCardTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun notificationPermissionDenialOffersSystemSettings() {
        var settingsOpened = false
        composeRule.setContent {
            FitSyncTheme {
                GymReminderSettingsCard(
                    state = GymReminderUiState(permissionDenied = true),
                    notificationsAvailable = false,
                    onEnabledChanged = {},
                    onTimeSelected = {},
                    onOpenNotificationSettings = { settingsOpened = true },
                )
            }
        }

        composeRule.onNodeWithText(
            "Notifications are blocked. Allow notifications in Android settings, then enable reminders.",
        ).assertIsDisplayed()
        composeRule.onNodeWithText("Open notification settings").performClick()
        composeRule.runOnIdle {
            assertTrue(settingsOpened)
        }
    }

    @Test
    fun enabledRemindersExplainWhenNoWorkoutDaysAreAvailable() {
        composeRule.setContent {
            FitSyncTheme {
                GymReminderSettingsCard(
                    state = GymReminderUiState(
                        isLoading = false,
                        settings = com.fitsync.app.domain.model.GymReminderSettings(
                            isEnabled = true,
                        ),
                        hasWorkoutDays = false,
                    ),
                    notificationsAvailable = true,
                    onEnabledChanged = {},
                    onTimeSelected = {},
                    onOpenNotificationSettings = {},
                )
            }
        }

        composeRule.onNodeWithText(
            "Reminders are enabled, but there are no workout days in the active plan yet.",
        ).assertIsDisplayed()
    }
}
