package com.example.reserveapp.features.auth

import com.example.reserveapp.features.auth.presentation.AuthFormState
import com.example.reserveapp.features.auth.presentation.validateAuthForm
import org.junit.Assert.*
import org.junit.Test

class AuthFormValidationTest {
    private val valid = AuthFormState(
        name = "Test User",
        email = "test@example.com",
        password = "strong-password",
        confirmPassword = "strong-password",
    )

    @Test fun emptyRegistrationShowsRequiredErrors() {
        val errors = validateAuthForm(AuthFormState(), isSignUp = true)
        assertNotNull(errors.name)
        assertNotNull(errors.email)
        assertNotNull(errors.password)
    }

    @Test fun registrationRejectsInvalidEmailAndShortPassword() {
        val errors = validateAuthForm(valid.copy(email = "invalid", password = "123"), true)
        assertNotNull(errors.email)
        assertNotNull(errors.password)
    }

    @Test fun registrationRejectsMismatchedPasswords() {
        assertNotNull(validateAuthForm(valid.copy(confirmPassword = "different"), true).confirmPassword)
    }

    @Test fun validRegistrationAcceptsSurroundingEmailWhitespace() {
        assertFalse(validateAuthForm(valid.copy(email = " test@example.com "), true).hasErrors)
    }

    @Test fun signInDoesNotRequireNameOrConfirmation() {
        assertFalse(validateAuthForm(valid.copy(name = "", confirmPassword = ""), false).hasErrors)
    }

    @Test fun signInRequiresEmailAndPassword() {
        val errors = validateAuthForm(AuthFormState(), false)
        assertNotNull(errors.email)
        assertNotNull(errors.password)
    }
}
