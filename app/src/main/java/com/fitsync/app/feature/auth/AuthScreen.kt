package com.fitsync.app.feature.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.fitsync.app.R

@Composable
fun AuthScreen(
    state: AuthUiState,
    onEmailChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onConfirmationChanged: (String) -> Unit,
    onSubmit: () -> Unit,
    onToggleMode: () -> Unit,
    onOpenPasswordReset: () -> Unit,
    onSubmitPasswordReset: () -> Unit,
    onBackToSignIn: () -> Unit,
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
                when {
                    state.isPasswordResetMode -> R.string.auth_reset_title
                    state.isRegistration -> R.string.auth_register_title
                    else -> R.string.auth_title
                },
            ),
            style = MaterialTheme.typography.headlineMedium,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(
                if (state.isPasswordResetMode) R.string.auth_reset_description
                else R.string.auth_description,
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(24.dp))

        OutlinedTextField(
            value = state.email,
            onValueChange = onEmailChanged,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.auth_email)) },
            singleLine = true,
            enabled = !state.isSubmitting && !state.isSendingPasswordReset,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next,
            ),
        )
        Spacer(Modifier.height(12.dp))

        if (state.isPasswordResetMode && state.passwordResetSent) {
            Spacer(Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.auth_reset_sent),
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium,
            )
        } else if (!state.isPasswordResetMode) {
            OutlinedTextField(
                value = state.password,
                onValueChange = onPasswordChanged,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.auth_password)) },
                singleLine = true,
                enabled = !state.isSubmitting,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = if (state.isRegistration) ImeAction.Next else ImeAction.Done,
                ),
            )
        }

        if (state.isRegistration && !state.isPasswordResetMode) {
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = state.confirmation,
                onValueChange = onConfirmationChanged,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.auth_confirm_password)) },
                singleLine = true,
                enabled = !state.isSubmitting,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                ),
            )
        }

        state.error?.let { error ->
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(error.toStringResource()),
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        Spacer(Modifier.height(20.dp))
        if (!state.isPasswordResetMode || !state.passwordResetSent) {
            Button(
                onClick = if (state.isPasswordResetMode) onSubmitPasswordReset else onSubmit,
                enabled = if (state.isPasswordResetMode) {
                    !state.isSendingPasswordReset && !state.passwordResetSent
                } else {
                    !state.isSubmitting
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (state.isSubmitting || state.isSendingPasswordReset) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                } else {
                    Text(
                        text = stringResource(
                            when {
                                state.isPasswordResetMode -> R.string.auth_send_reset
                                state.isRegistration -> R.string.auth_create_account
                                else -> R.string.auth_sign_in
                            },
                        ),
                    )
                }
            }
        }

        if (state.isPasswordResetMode) {
            TextButton(
                onClick = onBackToSignIn,
                enabled = !state.isSendingPasswordReset,
            ) {
                Text(stringResource(R.string.auth_back_to_sign_in))
            }
        } else {
            if (!state.isRegistration) {
                TextButton(
                    onClick = onOpenPasswordReset,
                    enabled = !state.isSubmitting,
                ) {
                    Text(stringResource(R.string.auth_forgot_password))
                }
            }
            TextButton(
                onClick = onToggleMode,
                enabled = !state.isSubmitting,
            ) {
                Text(
                    text = stringResource(
                        if (state.isRegistration) R.string.auth_switch_to_sign_in
                        else R.string.auth_switch_to_registration,
                    ),
                )
            }
        }
    }
}

private fun AuthUiError.toStringResource(): Int =
    when (this) {
        AuthUiError.EMAIL_REQUIRED -> R.string.auth_error_email_required
        AuthUiError.INVALID_EMAIL -> R.string.auth_error_invalid_email
        AuthUiError.PASSWORD_REQUIRED -> R.string.auth_error_password_required
        AuthUiError.PASSWORD_TOO_SHORT -> R.string.auth_error_password_too_short
        AuthUiError.PASSWORDS_DO_NOT_MATCH -> R.string.auth_error_passwords_do_not_match
        AuthUiError.EMAIL_ALREADY_EXISTS -> R.string.auth_error_email_already_exists
        AuthUiError.INVALID_CREDENTIALS -> R.string.auth_error_invalid_credentials
        AuthUiError.USER_DISABLED -> R.string.auth_error_user_disabled
        AuthUiError.NETWORK -> R.string.auth_error_network
        AuthUiError.UNKNOWN -> R.string.auth_error_unknown
    }
