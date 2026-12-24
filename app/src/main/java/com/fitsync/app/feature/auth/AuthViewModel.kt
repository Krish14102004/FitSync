package com.fitsync.app.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fitsync.app.domain.model.AuthFailure
import com.fitsync.app.domain.model.AuthActionResult
import com.fitsync.app.domain.model.AuthOperationResult
import com.fitsync.app.domain.usecase.CreateAccount
import com.fitsync.app.domain.usecase.ObserveAuthState
import com.fitsync.app.domain.usecase.SignIn
import com.fitsync.app.domain.usecase.SendPasswordResetEmail
import com.fitsync.app.domain.usecase.SignOut
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class AuthViewModel @Inject constructor(
    observeAuthState: ObserveAuthState,
    private val createAccount: CreateAccount,
    private val signIn: SignIn,
    private val sendPasswordResetEmail: SendPasswordResetEmail,
    private val signOutUseCase: SignOut,
) : ViewModel() {
    private val mutableUiState = MutableStateFlow(AuthUiState())
    val uiState = mutableUiState.asStateFlow()

    init {
        viewModelScope.launch {
            observeAuthState().collect { user ->
                mutableUiState.update {
                    it.copy(user = user, isSessionLoading = false)
                }
            }
        }
    }

    fun onEmailChanged(email: String) {
        mutableUiState.update {
            it.copy(email = email, error = null, passwordResetSent = false)
        }
    }

    fun onPasswordChanged(password: String) {
        mutableUiState.update { it.copy(password = password, error = null) }
    }

    fun onConfirmationChanged(confirmation: String) {
        mutableUiState.update { it.copy(confirmation = confirmation, error = null) }
    }

    fun toggleRegistrationMode() {
        mutableUiState.update {
            it.copy(
                isRegistration = !it.isRegistration,
                isPasswordResetMode = false,
                password = "",
                confirmation = "",
                error = null,
                passwordResetSent = false,
            )
        }
    }

    fun openPasswordReset() {
        mutableUiState.update {
            it.copy(
                isPasswordResetMode = true,
                password = "",
                confirmation = "",
                error = null,
                passwordResetSent = false,
            )
        }
    }

    fun backToSignIn() {
        mutableUiState.update {
            it.copy(
                isPasswordResetMode = false,
                error = null,
                passwordResetSent = false,
            )
        }
    }

    fun submitPasswordReset() {
        val form = mutableUiState.value
        if (form.isSendingPasswordReset || form.passwordResetSent) return

        val validationError = AuthInputValidator.validateEmail(form.email)
        if (validationError != null) {
            mutableUiState.update { it.copy(error = validationError) }
            return
        }

        viewModelScope.launch {
            mutableUiState.update {
                it.copy(isSendingPasswordReset = true, error = null)
            }
            when (val result = sendPasswordResetEmail(form.email.trim())) {
                AuthActionResult.Success -> mutableUiState.update {
                    it.copy(
                        isSendingPasswordReset = false,
                        passwordResetSent = true,
                        error = null,
                    )
                }
                is AuthActionResult.Failure -> mutableUiState.update {
                    it.copy(
                        isSendingPasswordReset = false,
                        error = result.reason.toPasswordResetUiError(),
                    )
                }
            }
        }
    }

    fun submit() {
        val form = mutableUiState.value
        if (form.isSubmitting || form.isPasswordResetMode) return

        val validationError = AuthInputValidator.validate(
            email = form.email,
            password = form.password,
            confirmation = form.confirmation,
            isRegistration = form.isRegistration,
        )
        if (validationError != null) {
            mutableUiState.update { it.copy(error = validationError) }
            return
        }

        viewModelScope.launch {
            mutableUiState.update { it.copy(isSubmitting = true, error = null) }
            val result = if (form.isRegistration) {
                createAccount(form.email.trim(), form.password)
            } else {
                signIn(form.email.trim(), form.password)
            }
            mutableUiState.update { currentState ->
                when (result) {
                    is AuthOperationResult.Success -> currentState.copy(
                        user = result.user,
                        isSessionLoading = false,
                        isSubmitting = false,
                        error = null,
                    )
                    is AuthOperationResult.Failure -> currentState.copy(
                        isSubmitting = false,
                        error = result.reason.toUiError(),
                    )
                }
            }
        }
    }

    fun signOut() {
        signOutUseCase()
        mutableUiState.update {
            it.copy(
                user = null,
                password = "",
                confirmation = "",
                error = null,
            )
        }
    }

    private fun AuthFailure.toUiError(): AuthUiError =
        when (this) {
            AuthFailure.INVALID_EMAIL -> AuthUiError.INVALID_EMAIL
            AuthFailure.EMAIL_ALREADY_EXISTS -> AuthUiError.EMAIL_ALREADY_EXISTS
            AuthFailure.WEAK_PASSWORD -> AuthUiError.PASSWORD_TOO_SHORT
            AuthFailure.INVALID_CREDENTIALS -> AuthUiError.INVALID_CREDENTIALS
            AuthFailure.USER_DISABLED -> AuthUiError.USER_DISABLED
            AuthFailure.NETWORK -> AuthUiError.NETWORK
            AuthFailure.UNKNOWN -> AuthUiError.UNKNOWN
        }

    private fun AuthFailure.toPasswordResetUiError(): AuthUiError =
        when (this) {
            AuthFailure.INVALID_EMAIL -> AuthUiError.INVALID_EMAIL
            AuthFailure.NETWORK -> AuthUiError.NETWORK
            AuthFailure.USER_DISABLED -> AuthUiError.USER_DISABLED
            AuthFailure.EMAIL_ALREADY_EXISTS,
            AuthFailure.WEAK_PASSWORD,
            AuthFailure.INVALID_CREDENTIALS,
            AuthFailure.UNKNOWN,
            -> AuthUiError.UNKNOWN
        }
}
