package com.example.reserveapp.features.auth.data

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

class FirebaseAuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
) : AuthRepository {
    override val currentUser: AuthUser?
        get() = auth.currentUser?.toAuthUser()

    override suspend fun signIn(email: String, password: String): AuthUser = authenticate {
        auth.signInWithEmailAndPassword(email, password).await().user
            ?.toAuthUser() ?: throw AuthException("Unable to sign in. Please try again.")
    }

    override suspend fun signUp(name: String, email: String, password: String): AuthUser = authenticate {
        val user = auth.createUserWithEmailAndPassword(email, password).await().user
            ?: throw AuthException("Unable to create your account. Please try again.")
        try {
            user.updateProfile(
                UserProfileChangeRequest.Builder().setDisplayName(name).build(),
            ).await()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            // Account creation already succeeded: do not report a retryable registration failure.
            auth.signOut()
            throw AuthException(
                "Your account was created, but your name could not be saved. Sign in to continue.",
                failure,
            )
        }
        user.toAuthUser()
    }

    override fun signOut() = auth.signOut()

    private suspend fun authenticate(operation: suspend () -> AuthUser): AuthUser =
        try {
            operation()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: AuthException) {
            throw failure
        } catch (failure: Exception) {
            throw authFailure(failure)
        }
}

private fun FirebaseUser.toAuthUser() = AuthUser(uid, email, displayName)

internal fun authFailure(failure: Exception): AuthException {
    val message = when {
        failure is FirebaseNetworkException -> "No internet connection. Please try again."
        failure is FirebaseTooManyRequestsException -> "Too many attempts. Please try again later."
        failure is FirebaseAuthException -> when (failure.errorCode) {
            "ERROR_EMAIL_ALREADY_IN_USE", "ERROR_ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL" ->
                "An account already exists with this email. Sign in instead."
            "ERROR_WRONG_PASSWORD", "ERROR_USER_NOT_FOUND", "ERROR_INVALID_CREDENTIAL",
            "ERROR_INVALID_LOGIN_CREDENTIALS" -> "Incorrect email or password."
            "ERROR_INVALID_EMAIL" -> "Enter a valid email address."
            "ERROR_WEAK_PASSWORD" -> "Choose a stronger password that meets the password requirements."
            "ERROR_USER_DISABLED" -> "This account has been disabled."
            "ERROR_OPERATION_NOT_ALLOWED" -> "Email and password sign-in is currently unavailable."
            else -> "Unable to authenticate. Please try again."
        }
        else -> "Unable to authenticate. Please try again."
    }
    return AuthException(message, failure)
}
