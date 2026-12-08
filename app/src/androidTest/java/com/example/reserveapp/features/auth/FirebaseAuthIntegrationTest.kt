package com.example.reserveapp.features.auth

import android.os.ParcelFileDescriptor
import android.util.Log
import androidx.test.platform.app.InstrumentationRegistry
import com.example.reserveapp.features.auth.data.AuthException
import com.example.reserveapp.features.auth.data.FirebaseAuthRepository
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.util.UUID

/**
 * Opt in with -Pandroid.testInstrumentationRunnerArguments.runFirebaseLiveTests=true.
 * Uses a secondary FirebaseApp so tests never sign out the app's existing user.
 */
class FirebaseAuthIntegrationTest {
    private fun testApp(): FirebaseApp {
        assumeTrue(
            "Live Firebase tests must be explicitly enabled.",
            InstrumentationRegistry.getArguments().getString("runFirebaseLiveTests") == "true",
        )
        return FirebaseApp.initializeApp(
            InstrumentationRegistry.getInstrumentation().targetContext,
            FirebaseApp.getInstance().options,
            "auth-test-" + UUID.randomUUID(),
        )
    }

    @Test fun registrationProfileDuplicateEmailAndSignIn() = runBlocking {
        val app = testApp()
        val auth = FirebaseAuth.getInstance(app)
        val repository = FirebaseAuthRepository(auth)
        val email = "reserveit-test-" + UUID.randomUUID() + "@example.com"
        val password = UUID.randomUUID().toString() + "Aa1!"
        try {
            withTimeout(90_000) {
                val created = repository.signUp("ReserveIt Integration Test", email, password)
                assertEquals(email, created.email)
                auth.currentUser!!.reload().await()
                assertEquals("ReserveIt Integration Test", auth.currentUser!!.displayName)
                repository.signOut()
                assertNull(repository.currentUser)

                val duplicate = try {
                    repository.signUp("Duplicate", email, password)
                    fail("Duplicate registration should fail.")
                    null
                } catch (failure: AuthException) { failure }
                assertEquals(
                    "An account already exists with this email. Sign in instead.",
                    duplicate?.message,
                )

                val incorrect = try {
                    repository.signIn(email, "incorrect-password")
                    fail("Incorrect credentials should fail.")
                    null
                } catch (failure: AuthException) { failure }
                assertEquals("Incorrect email or password.", incorrect?.message)
                assertNull(repository.currentUser)

                val signedIn = repository.signIn(email, password)
                assertEquals(created.uid, signedIn.uid)
                assertEquals("ReserveIt Integration Test", signedIn.displayName)
                Log.i("ReserveItAuthTest", "Verified Firebase test user: " + email + " uid=" + created.uid)
                if (InstrumentationRegistry.getArguments().getString("keepFirebaseTestUser") != "true") {
                    auth.currentUser!!.delete().await()
                }
                repository.signOut()
            }
        } finally {
            auth.signOut()
            app.delete()
        }
    }

    @Test fun authenticationWithoutInternetShowsNetworkFailure() = runBlocking {
        val app = testApp()
        val auth = FirebaseAuth.getInstance(app)
        val repository = FirebaseAuthRepository(auth)
        val wifiEnabled = shell("settings get global wifi_on") == "1"
        val dataEnabled = shell("settings get global mobile_data") == "1"
        try {
            shell("svc wifi disable")
            shell("svc data disable")
            delay(2_000)
            withTimeout(60_000) {
                val failure = try {
                    repository.signIn("offline-test@example.com", "not-a-real-password")
                    fail("Offline authentication should fail.")
                    null
                } catch (failure: AuthException) { failure }
                assertEquals("No internet connection. Please try again.", failure?.message)
                assertNull(repository.currentUser)
            }
        } finally {
            if (wifiEnabled) shell("svc wifi enable")
            if (dataEnabled) shell("svc data enable")
            auth.signOut()
            app.delete()
        }
    }

    private fun shell(command: String): String =
        ParcelFileDescriptor.AutoCloseInputStream(
            InstrumentationRegistry.getInstrumentation().uiAutomation.executeShellCommand(command),
        ).bufferedReader().use { it.readText().trim() }
}
