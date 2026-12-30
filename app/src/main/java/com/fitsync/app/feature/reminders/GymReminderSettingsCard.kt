package com.fitsync.app.feature.reminders

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.fitsync.app.R
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun GymReminderSettingsCard(
    state: GymReminderUiState,
    notificationsAvailable: Boolean,
    onEnabledChanged: (Boolean) -> Unit,
    onTimeSelected: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
) {
    val timeLabel = LocalTime.of(state.settings.hour, state.settings.minute)
        .format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT))

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.gym_reminder_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(R.string.gym_reminder_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.gym_reminder_enable),
                    style = MaterialTheme.typography.bodyLarge,
                )
                Switch(
                    checked = state.settings.isEnabled,
                    onCheckedChange = onEnabledChanged,
                    enabled = !state.isLoading && !state.isSaving,
                )
            }
            TextButton(
                onClick = onTimeSelected,
                enabled = !state.isLoading && !state.isSaving,
                modifier = Modifier.align(Alignment.Start),
            ) {
                Text(stringResource(R.string.gym_reminder_time, timeLabel))
            }
            when {
                state.settings.isEnabled && !state.hasWorkoutDays ->
                    Text(
                        text = stringResource(R.string.gym_reminder_no_workout_days),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                state.settings.isEnabled ->
                    Text(
                        text = stringResource(R.string.gym_reminder_schedule_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
            }
            if (state.permissionDenied ||
                (state.settings.isEnabled && !notificationsAvailable)
            ) {
                Text(
                    text = stringResource(R.string.gym_reminder_permission_denied),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
                Button(onClick = onOpenNotificationSettings) {
                    Text(stringResource(R.string.gym_reminder_open_settings))
                }
            }
            state.error?.let { error ->
                Text(
                    text = stringResource(error.toStringResource()),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

private fun GymReminderUiError.toStringResource(): Int =
    when (this) {
        GymReminderUiError.LOCAL_STORAGE -> R.string.gym_reminder_error_storage
        GymReminderUiError.SCHEDULING -> R.string.gym_reminder_error_scheduling
        GymReminderUiError.UNKNOWN -> R.string.gym_reminder_error_unknown
    }
