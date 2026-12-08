package com.example.reserveapp.features.auth

import com.example.reserveapp.features.auth.data.authFailure
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class FirebaseAuthFailureTest {
    @Test fun unexpectedFailuresAreSanitizedAndRetainTheirCause() {
        val cause = IllegalStateException("internal backend details")
        val failure = authFailure(cause)
        assertEquals("Unable to authenticate. Please try again.", failure.message)
        assertSame(cause, failure.cause)
    }
}
