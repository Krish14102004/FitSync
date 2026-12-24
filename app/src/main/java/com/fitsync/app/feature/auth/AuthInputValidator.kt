package com.fitsync.app.feature.auth

enum class AuthUiError {
    EMAIL_REQUIRED,
    INVALID_EMAIL,
    PASSWORD_REQUIRED,
    PASSWORD_TOO_SHORT,
    PASSWORDS_DO_NOT_MATCH,
    EMAIL_ALREADY_EXISTS,
    INVALID_CREDENTIALS,
    USER_DISABLED,
    NETWORK,
    UNKNOWN,
}

object AuthInputValidator {
    private const val MIN_PASSWORD_LENGTH = 6
    private val emailPattern = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")

    fun validateEmail(email: String): AuthUiError? {
        val normalizedEmail = email.trim()
        if (normalizedEmail.isEmpty()) return AuthUiError.EMAIL_REQUIRED
        if (!emailPattern.matches(normalizedEmail)) return AuthUiError.INVALID_EMAIL
        return null
    }

    fun validate(
        email: String,
        password: String,
        confirmation: String,
        isRegistration: Boolean,
    ): AuthUiError? {
        val normalizedEmail = email.trim()
        validateEmail(normalizedEmail)?.let { return it }
        if (password.isEmpty()) return AuthUiError.PASSWORD_REQUIRED
        if (password.length < MIN_PASSWORD_LENGTH) return AuthUiError.PASSWORD_TOO_SHORT
        if (isRegistration && password != confirmation) {
            return AuthUiError.PASSWORDS_DO_NOT_MATCH
        }
        return null
    }
}
