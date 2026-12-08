package com.example.reserveapp.features.auth.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.reserveapp.ui.theme.ReserveAppTheme

private val AuthGreen = Color(0xFF386E59)
private val AuthBackground = Color(0xFFF5F8F5)

@Composable
fun SignInScreen(
    state: AuthFormState,
    onFieldChange: (AuthField, String) -> Unit,
    onPasswordVisibilityChange: (Boolean) -> Unit,
    onSubmit: () -> Unit,
    onSignUp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AuthScreen(
        state = state,
        isSignUp = false,
        onFieldChange = onFieldChange,
        onPasswordVisibilityChange = onPasswordVisibilityChange,
        onConfirmPasswordVisibilityChange = {},
        onSubmit = onSubmit,
        onSwitchScreen = onSignUp,
        modifier = modifier,
    )
}

@Composable
fun SignUpScreen(
    state: AuthFormState,
    onFieldChange: (AuthField, String) -> Unit,
    onPasswordVisibilityChange: (Boolean) -> Unit,
    onConfirmPasswordVisibilityChange: (Boolean) -> Unit,
    onSubmit: () -> Unit,
    onSignIn: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AuthScreen(
        state = state,
        isSignUp = true,
        onFieldChange = onFieldChange,
        onPasswordVisibilityChange = onPasswordVisibilityChange,
        onConfirmPasswordVisibilityChange = onConfirmPasswordVisibilityChange,
        onSubmit = onSubmit,
        onSwitchScreen = onSignIn,
        modifier = modifier,
    )
}

@Composable
private fun AuthScreen(
    state: AuthFormState,
    isSignUp: Boolean,
    onFieldChange: (AuthField, String) -> Unit,
    onPasswordVisibilityChange: (Boolean) -> Unit,
    onConfirmPasswordVisibilityChange: (Boolean) -> Unit,
    onSubmit: () -> Unit,
    onSwitchScreen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    val submit = {
        focusManager.clearFocus()
        onSubmit()
    }
    val next = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) })
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = AuthBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { padding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 480.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text("ReserveIt.", color = AuthGreen, fontSize = 28.sp, fontWeight = FontWeight.SemiBold)
                Column(
                    modifier = Modifier.padding(top = 16.dp, bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        if (isSignUp) "Create your account" else "Welcome back",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        if (isSignUp) "Find a space to do your best work." else "Sign in to find your next workspace.",
                        color = Color(0xFF65766D),
                    )
                }
                if (isSignUp) {
                    AuthTextField(
                        value = state.name,
                        onValueChange = { onFieldChange(AuthField.Name, it) },
                        label = "Full name",
                        error = state.errors.name,
                        enabled = !state.isLoading,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Next,
                        ),
                        keyboardActions = next,
                    )
                }
                AuthTextField(
                    value = state.email,
                    onValueChange = { onFieldChange(AuthField.Email, it) },
                    label = "Email",
                    error = state.errors.email,
                    enabled = !state.isLoading,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next,
                    ),
                    keyboardActions = next,
                )
                PasswordField(
                    value = state.password,
                    onValueChange = { onFieldChange(AuthField.Password, it) },
                    visible = state.passwordVisible,
                    onVisibilityChange = onPasswordVisibilityChange,
                    error = state.errors.password,
                    enabled = !state.isLoading,
                    imeAction = if (isSignUp) ImeAction.Next else ImeAction.Done,
                    keyboardActions = if (isSignUp) next else KeyboardActions(onDone = { submit() }),
                )
                if (isSignUp) {
                    PasswordField(
                        value = state.confirmPassword,
                        onValueChange = { onFieldChange(AuthField.ConfirmPassword, it) },
                        label = "Confirm password",
                        visible = state.confirmPasswordVisible,
                        onVisibilityChange = onConfirmPasswordVisibilityChange,
                        error = state.errors.confirmPassword,
                        enabled = !state.isLoading,
                        keyboardActions = KeyboardActions(onDone = { submit() }),
                    )
                }
                state.errorMessage?.let { message ->
                    Text(
                        message,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    )
                }
                Button(
                    onClick = submit,
                    enabled = !state.isLoading,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AuthGreen),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        if (state.isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        }
                        Text(
                            if (state.isLoading) "Please wait…" else if (isSignUp) "Create account" else "Sign in",
                        )
                    }
                }
                TextButton(
                    onClick = onSwitchScreen,
                    enabled = !state.isLoading,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                ) {
                    Text(
                        if (isSignUp) "Already have an account? Sign in" else "New to ReserveIt? Sign up",
                        color = AuthGreen,
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    error: String?,
    enabled: Boolean,
    keyboardOptions: KeyboardOptions,
    keyboardActions: KeyboardActions,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        enabled = enabled,
        singleLine = true,
        isError = error != null,
        supportingText = error?.let { message -> { Text(message) } },
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = AuthGreen,
            focusedLabelColor = AuthGreen,
            cursorColor = AuthGreen,
        ),
        shape = RoundedCornerShape(12.dp),
    )
}

@Composable
fun PasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    visible: Boolean,
    onVisibilityChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Password",
    error: String? = null,
    enabled: Boolean = true,
    imeAction: ImeAction = ImeAction.Done,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text(label) },
        enabled = enabled,
        singleLine = true,
        isError = error != null,
        supportingText = error?.let { message -> { Text(message) } },
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password,
            imeAction = imeAction,
            autoCorrectEnabled = false,
        ),
        keyboardActions = keyboardActions,
        trailingIcon = {
            TextButton(onClick = { onVisibilityChange(!visible) }, enabled = enabled) {
                Text(if (visible) "Hide" else "Show", color = AuthGreen)
            }
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = AuthGreen,
            focusedLabelColor = AuthGreen,
            cursorColor = AuthGreen,
        ),
        shape = RoundedCornerShape(12.dp),
    )
}

@Preview(showBackground = true)
@Composable
private fun SignInPreview() {
    ReserveAppTheme(darkTheme = false, dynamicColor = false) {
        SignInScreen(AuthFormState(), { _, _ -> }, {}, {}, {})
    }
}

@Preview(showBackground = true)
@Composable
private fun SignUpPreview() {
    ReserveAppTheme(darkTheme = false, dynamicColor = false) {
        SignUpScreen(AuthFormState(), { _, _ -> }, {}, {}, {}, {})
    }
}
