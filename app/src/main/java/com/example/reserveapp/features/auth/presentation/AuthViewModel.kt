package com.example.reserveapp.features.auth.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.reserveapp.features.auth.data.AuthException
import com.example.reserveapp.features.auth.data.AuthRepository
import com.example.reserveapp.features.auth.data.AuthUser
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val signIn: AuthFormState = AuthFormState(),
    val signUp: AuthFormState = AuthFormState(),
    val user: AuthUser? = null,
)

/** Form values survive rotation in memory. Passwords are never written to saved state. */
class AuthViewModel(private val repository: AuthRepository) : ViewModel() {
    private val mutableState = MutableStateFlow(AuthUiState(user = repository.currentUser))
    val state = mutableState.asStateFlow()

    fun updateField(isSignUp: Boolean, field: AuthField, value: String) {
        if (isBusy()) return
        updateForm(isSignUp) { form ->
            val updated = when (field) {
                AuthField.Name -> form.copy(name = value, errors = form.errors.copy(name = null))
                AuthField.Email -> form.copy(email = value, errors = form.errors.copy(email = null))
                AuthField.Password -> form.copy(
                    password = value,
                    errors = form.errors.copy(password = null, confirmPassword = null),
                )
                AuthField.ConfirmPassword -> form.copy(
                    confirmPassword = value,
                    errors = form.errors.copy(confirmPassword = null),
                )
            }
            updated.copy(errorMessage = null)
        }
    }

    fun setPasswordVisible(isSignUp: Boolean, visible: Boolean, confirmation: Boolean = false) {
        updateForm(isSignUp) {
            if (confirmation) it.copy(confirmPasswordVisible = visible)
            else it.copy(passwordVisible = visible)
        }
    }

    fun submit(isSignUp: Boolean) {
        if (isBusy()) return
        val form = if (isSignUp) state.value.signUp else state.value.signIn
        val errors = validateAuthForm(form, isSignUp)
        updateForm(isSignUp) { it.copy(errors = errors, errorMessage = null) }
        if (errors.hasErrors) return
        updateForm(isSignUp) { it.copy(isLoading = true) }
        viewModelScope.launch {
            try {
                val user = if (isSignUp) {
                    repository.signUp(form.name.trim(), form.email.trim(), form.password)
                } else {
                    repository.signIn(form.email.trim(), form.password)
                }
                // Clear both passwords and all form state when authentication succeeds.
                mutableState.value = AuthUiState(user = user)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                updateForm(isSignUp) {
                    it.copy(
                        isLoading = false,
                        errorMessage = if (failure is AuthException) failure.message
                        else "Unable to authenticate. Please try again.",
                    )
                }
            }
        }
    }

    fun signOut() {
        repository.signOut()
        mutableState.value = AuthUiState()
    }

    private fun isBusy() = state.value.signIn.isLoading || state.value.signUp.isLoading

    private fun updateForm(isSignUp: Boolean, update: (AuthFormState) -> AuthFormState) {
        mutableState.update {
            if (isSignUp) it.copy(signUp = update(it.signUp))
            else it.copy(signIn = update(it.signIn))
        }
    }
}
