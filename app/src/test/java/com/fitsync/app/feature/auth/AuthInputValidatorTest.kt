package com.fitsync.app.feature.auth

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AuthInputValidatorTest {
    @Test
    fun passwordResetRejectsMissingEmail() {
        assertEquals(AuthUiError.EMAIL_REQUIRED, AuthInputValidator.validateEmail(" "))
    }

    @Test
    fun passwordResetAcceptsTrimmedValidEmail() {
        assertNull(AuthInputValidator.validateEmail(" person@example.com "))
    }

    @Test
    fun rejectsInvalidEmail() {
        val result = AuthInputValidator.validate(
            email = "not-an-email",
            password = "strongpass",
            confirmation = "",
            isRegistration = false,
        )

        assertEquals(AuthUiError.INVALID_EMAIL, result)
    }

    @Test
    fun registrationRequiresMatchingPasswords() {
        val result = AuthInputValidator.validate(
            email = "person@example.com",
            password = "strongpass",
            confirmation = "differentpass",
            isRegistration = true,
        )

        assertEquals(AuthUiError.PASSWORDS_DO_NOT_MATCH, result)
    }

    @Test
    fun acceptsValidSignInInput() {
        val result = AuthInputValidator.validate(
            email = " person@example.com ",
            password = "secret1",
            confirmation = "",
            isRegistration = false,
        )

        assertNull(result)
    }
}
