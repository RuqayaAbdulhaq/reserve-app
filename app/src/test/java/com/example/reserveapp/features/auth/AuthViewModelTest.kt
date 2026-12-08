package com.example.reserveapp.features.auth

import com.example.reserveapp.features.auth.data.AuthException
import com.example.reserveapp.features.auth.data.AuthRepository
import com.example.reserveapp.features.auth.data.AuthUser
import com.example.reserveapp.features.auth.presentation.AuthField
import com.example.reserveapp.features.auth.presentation.AuthViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val repository = FakeAuthRepository()

    @Before fun setUp() { Dispatchers.setMain(dispatcher) }
    @After fun tearDown() { Dispatchers.resetMain() }

    private fun filledModel(isSignUp: Boolean = false): AuthViewModel =
        AuthViewModel(repository).apply {
            updateField(isSignUp, AuthField.Name, " Test User ")
            updateField(isSignUp, AuthField.Email, " test@example.com ")
            updateField(isSignUp, AuthField.Password, "secret123")
            updateField(isSignUp, AuthField.ConfirmPassword, "secret123")
        }

    @Test fun invalidRegistrationNeverCallsRepository() = runTest(dispatcher) {
        val model = AuthViewModel(repository)
        model.submit(true)
        advanceUntilIdle()
        assertEquals(0, repository.calls)
        assertTrue(model.state.value.signUp.errors.hasErrors)
    }

    @Test fun mismatchedPasswordsNeverCallRepository() = runTest(dispatcher) {
        val model = filledModel(true)
        model.updateField(true, AuthField.ConfirmPassword, "different")
        model.submit(true)
        advanceUntilIdle()
        assertNotNull(model.state.value.signUp.errors.confirmPassword)
        assertEquals(0, repository.calls)
    }

    @Test fun registrationTrimsNameAndEmailButPreservesPassword() = runTest(dispatcher) {
        val model = filledModel(true)
        model.submit(true)
        advanceUntilIdle()
        assertEquals(listOf("Test User", "test@example.com", "secret123"), repository.registration)
        assertEquals(repository.user, model.state.value.user)
        assertEquals("", model.state.value.signUp.password)
        assertEquals("", model.state.value.signIn.password)
    }

    @Test fun loadingPreventsDuplicateRequestsAndInputChanges() = runTest(dispatcher) {
        val gate = CompletableDeferred<Unit>()
        repository.gate = gate
        val model = filledModel()
        model.submit(false)
        runCurrent()
        assertTrue(model.state.value.signIn.isLoading)
        model.submit(false)
        model.updateField(false, AuthField.Email, "changed@example.com")
        assertEquals(" test@example.com ", model.state.value.signIn.email)
        assertEquals(1, repository.calls)
        gate.complete(Unit)
        advanceUntilIdle()
        assertFalse(model.state.value.signIn.isLoading)
        assertNotNull(model.state.value.user)
    }

    @Test fun existingEmailShowsFailureWithoutAuthenticating() = runTest(dispatcher) {
        repository.failure = AuthException("An account already exists with this email. Sign in instead.")
        val model = filledModel(true)
        model.submit(true)
        advanceUntilIdle()
        assertNull(model.state.value.user)
        assertFalse(model.state.value.signUp.isLoading)
        assertEquals(repository.failure?.message, model.state.value.signUp.errorMessage)
    }

    @Test fun wrongCredentialsAndNetworkFailureRemainOnSignIn() = runTest(dispatcher) {
        for (message in listOf("Incorrect email or password.", "No internet connection. Please try again.")) {
            repository.failure = AuthException(message)
            val model = filledModel()
            model.submit(false)
            advanceUntilIdle()
            assertNull(model.state.value.user)
            assertFalse(model.state.value.signIn.isLoading)
            assertEquals(message, model.state.value.signIn.errorMessage)
        }
    }

    @Test fun unexpectedFailureDoesNotExposeBackendDetails() = runTest(dispatcher) {
        repository.failure = IllegalStateException("internal configuration details")
        val model = filledModel()
        model.submit(false)
        advanceUntilIdle()
        assertEquals("Unable to authenticate. Please try again.", model.state.value.signIn.errorMessage)
    }

    @Test fun signOutClearsSessionAndForms() = runTest(dispatcher) {
        val model = filledModel()
        model.submit(false)
        advanceUntilIdle()
        model.signOut()
        assertTrue(repository.signedOut)
        assertNull(model.state.value.user)
        assertEquals("", model.state.value.signIn.password)
    }

    @Test fun visibilityIsObservableAndFieldsClearTheirErrors() {
        val model = AuthViewModel(repository)
        model.submit(true)
        model.setPasswordVisible(true, visible = true)
        model.setPasswordVisible(true, visible = true, confirmation = true)
        model.updateField(true, AuthField.Email, "test@example.com")
        assertTrue(model.state.value.signUp.passwordVisible)
        assertTrue(model.state.value.signUp.confirmPasswordVisible)
        assertNull(model.state.value.signUp.errors.email)
    }

    private class FakeAuthRepository : AuthRepository {
        val user = AuthUser("test-user", "test@example.com", "Test User")
        override val currentUser: AuthUser? = null
        var calls = 0
        var failure: Exception? = null
        var gate: CompletableDeferred<Unit>? = null
        var registration: List<String>? = null
        var signedOut = false

        override suspend fun signIn(email: String, password: String): AuthUser = authenticate()

        override suspend fun signUp(name: String, email: String, password: String): AuthUser {
            registration = listOf(name, email, password)
            return authenticate()
        }

        private suspend fun authenticate(): AuthUser {
            calls++
            gate?.await()
            failure?.let { throw it }
            return user
        }

        override fun signOut() { signedOut = true }
    }
}
