package com.fitsync.app.feature.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.fitsync.app.R

@Composable
fun ProfileScreen(
    state: ProfileUiState,
    onDisplayNameChanged: (String) -> Unit,
    onProteinTargetChanged: (String) -> Unit,
    onSave: () -> Unit,
    onRetry: () -> Unit,
    onClose: () -> Unit,
    onSignOut: () -> Unit,
) {
    when {
        state.isLoading -> CenteredProfileMessage {
            CircularProgressIndicator()
        }
        state.error != null -> Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = stringResource(state.error.toStringResource()),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyLarge,
            )
            Spacer(Modifier.height(12.dp))
            Button(onClick = onRetry) {
                Text(stringResource(R.string.profile_retry))
            }
            TextButton(onClick = onSignOut) {
                Text(stringResource(R.string.auth_sign_out))
            }
            if (state.profile != null) {
                TextButton(onClick = onClose) {
                    Text(stringResource(R.string.profile_done))
                }
            }
        }
        state.profile == null -> ProfileSetupForm(
            state = state,
            onDisplayNameChanged = onDisplayNameChanged,
            onProteinTargetChanged = onProteinTargetChanged,
            onSave = onSave,
            onClose = onClose,
            onSignOut = onSignOut,
        )
        else -> ProfileSetupForm(
            state = state,
            onDisplayNameChanged = onDisplayNameChanged,
            onProteinTargetChanged = onProteinTargetChanged,
            onSave = onSave,
            onClose = onClose,
            onSignOut = onSignOut,
        )
    }
}

@Composable
private fun CenteredProfileMessage(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        content()
    }
}

@Composable
private fun ProfileSetupForm(
    state: ProfileUiState,
    onDisplayNameChanged: (String) -> Unit,
    onProteinTargetChanged: (String) -> Unit,
    onSave: () -> Unit,
    onClose: () -> Unit,
    onSignOut: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(
                if (state.profile == null) R.string.profile_setup_title
                else R.string.profile_title,
            ),
            style = MaterialTheme.typography.headlineMedium,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(
                if (state.profile == null) R.string.profile_setup_description
                else R.string.profile_description,
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(24.dp))
        OutlinedTextField(
            value = state.displayName,
            onValueChange = onDisplayNameChanged,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.profile_display_name)) },
            singleLine = true,
            enabled = !state.isSaving,
            isError = state.inputError == ProfileInputError.NAME_REQUIRED ||
                state.inputError == ProfileInputError.NAME_TOO_LONG,
        )
        if (state.inputError == ProfileInputError.NAME_REQUIRED ||
            state.inputError == ProfileInputError.NAME_TOO_LONG
        ) {
            InputErrorText(state.inputError.toStringResource())
        }
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = state.proteinTarget,
            onValueChange = onProteinTargetChanged,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.profile_protein_target)) },
            supportingText = { Text(stringResource(R.string.profile_protein_target_support)) },
            singleLine = true,
            enabled = !state.isSaving,
            isError = state.inputError == ProfileInputError.INVALID_PROTEIN_TARGET,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        )
        if (state.inputError == ProfileInputError.INVALID_PROTEIN_TARGET) {
            InputErrorText(R.string.profile_error_invalid_target)
        }
        state.error?.let { error ->
            Spacer(Modifier.height(12.dp))
            InputErrorText(error.toStringResource())
        }
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onSave,
            enabled = !state.isSaving,
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (state.isSaving) CircularProgressIndicator()
            else Text(
                stringResource(
                    if (state.profile == null) R.string.profile_save
                    else R.string.profile_save_changes,
                ),
            )
        }
        if (state.profile != null) {
            TextButton(onClick = onClose, enabled = !state.isSaving) {
                Text(stringResource(R.string.profile_done))
            }
        }
        TextButton(onClick = onSignOut, enabled = !state.isSaving) {
            Text(stringResource(R.string.auth_sign_out))
        }
    }
}

@Composable
private fun InputErrorText(stringId: Int) {
    Text(
        text = stringResource(stringId),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodySmall,
    )
}

private fun ProfileInputError.toStringResource(): Int =
    when (this) {
        ProfileInputError.NAME_REQUIRED -> R.string.profile_error_name_required
        ProfileInputError.NAME_TOO_LONG -> R.string.profile_error_name_too_long
        ProfileInputError.INVALID_PROTEIN_TARGET -> R.string.profile_error_invalid_target
    }

private fun ProfileUiError.toStringResource(): Int =
    when (this) {
        ProfileUiError.NETWORK -> R.string.profile_error_network
        ProfileUiError.PERMISSION_DENIED -> R.string.profile_error_permission
        ProfileUiError.INVALID_DATA -> R.string.profile_error_invalid_data
        ProfileUiError.UNKNOWN -> R.string.profile_error_unknown
    }
