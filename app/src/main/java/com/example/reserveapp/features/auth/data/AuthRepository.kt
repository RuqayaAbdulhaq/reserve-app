package com.example.reserveapp.features.auth.data

data class AuthUser(val uid: String, val email: String?, val displayName: String?)

/** Implementations own authentication; UI code never stores tokens or credentials. */
interface AuthRepository {
    val currentUser: AuthUser?
    suspend fun signIn(email: String, password: String): AuthUser
    suspend fun signUp(name: String, email: String, password: String): AuthUser
    fun signOut()
}

/** A message suitable for showing to the user, without exposing backend details. */
class AuthException(message: String, cause: Throwable? = null) : Exception(message, cause)
