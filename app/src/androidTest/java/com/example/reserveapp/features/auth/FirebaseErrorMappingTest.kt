package com.example.reserveapp.features.auth

import com.example.reserveapp.features.auth.data.authFailure
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthException
import org.junit.Assert.assertEquals
import org.junit.Test

class FirebaseErrorMappingTest {
    @Test fun networkFailuresHaveAnActionableMessage() {
        assertEquals(
            "No internet connection. Please try again.",
            authFailure(FirebaseNetworkException("network unavailable")).message,
        )
    }

    @Test fun invalidCredentialsDoNotRevealWhetherAnAccountExists() {
        for (code in listOf("ERROR_WRONG_PASSWORD", "ERROR_USER_NOT_FOUND", "ERROR_INVALID_CREDENTIAL", "ERROR_INVALID_LOGIN_CREDENTIALS")) {
            assertEquals(
                "Incorrect email or password.",
                authFailure(FirebaseAuthException(code, "backend detail")).message,
            )
        }
    }

    @Test fun duplicateEmailAndThrottlingHaveSpecificMessages() {
        assertEquals(
            "An account already exists with this email. Sign in instead.",
            authFailure(FirebaseAuthException("ERROR_EMAIL_ALREADY_IN_USE", "backend detail")).message,
        )
        assertEquals(
            "Too many attempts. Please try again later.",
            authFailure(FirebaseTooManyRequestsException("backend detail")).message,
        )
    }
}
