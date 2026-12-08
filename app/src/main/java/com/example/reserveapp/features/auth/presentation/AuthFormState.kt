package com.example.reserveapp.features.auth.presentation

enum class AuthField { Name, Email, Password, ConfirmPassword }

data class AuthFormErrors(
    val name: String? = null,
    val email: String? = null,
    val password: String? = null,
    val confirmPassword: String? = null,
) {
    val hasErrors: Boolean
        get() = listOf(name, email, password, confirmPassword).any { it != null }
}

data class AuthFormState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val passwordVisible: Boolean = false,
    val confirmPasswordVisible: Boolean = false,
    val errors: AuthFormErrors = AuthFormErrors(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)

fun validateAuthForm(form: AuthFormState, isSignUp: Boolean): AuthFormErrors =
    AuthFormErrors(
        name = if (isSignUp && form.name.isBlank()) "Enter your name." else null,
        email = when {
            form.email.isBlank() -> "Enter your email address."
            !Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$").matches(form.email.trim()) ->
                "Enter a valid email address."
            else -> null
        },
        password = when {
            form.password.isBlank() -> "Enter your password."
            isSignUp && form.password.length < 6 -> "Use at least 6 characters."
            else -> null
        },
        confirmPassword = if (isSignUp && form.confirmPassword != form.password) {
            "Passwords do not match."
        } else null,
    )
