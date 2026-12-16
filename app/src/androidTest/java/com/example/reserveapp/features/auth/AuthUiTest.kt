package com.example.reserveapp.features.auth

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.reserveapp.features.auth.data.AuthException
import com.example.reserveapp.features.auth.data.AuthRepository
import com.example.reserveapp.features.auth.data.AuthUser
import com.example.reserveapp.features.auth.presentation.AuthViewModel
import com.example.reserveapp.features.search.data.*
import kotlinx.coroutines.flow.*
import com.example.reserveapp.navigation.AppNavHost
import com.example.reserveapp.navigation.AppRoute
import com.example.reserveapp.ui.theme.ReserveAppTheme
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class AuthUiTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val repository = FakeAuthRepository()
    private val workspaceRepository = FakeWorkspaceRepository()
    private lateinit var model: AuthViewModel
    private lateinit var navController: NavHostController

    @Composable
    private fun Content() {
        model = viewModel(factory = viewModelFactory { initializer { AuthViewModel(repository) } })
        navController = rememberNavController()
        ReserveAppTheme(darkTheme = false, dynamicColor = false) {
            AppNavHost(viewModel = model, navController = navController, workspaceRepository = workspaceRepository)
        }
    }

    @Before fun showApp() = installContent()

    private fun installContent() {
        compose.activityRule.scenario.onActivity { activity ->
            activity.setContent { Content() }
        }
    }

    private fun field(label: String) = compose.onNode(hasSetTextAction() and hasText(label))

    private fun openSignUp() {
        compose.onNodeWithText("New to ReserveIt? Sign up").performClick()
    }

    private fun fillSignIn() {
        field("Email").performTextInput("test@example.com")
        field("Password").performTextInput("secret123")
    }

    private fun waitForHome() {
        compose.waitUntil(5_000) { navController.currentDestination?.route == AppRoute.Home }
        compose.onNodeWithText("Find your next workspace.").assertIsDisplayed()
    }

    @Test fun invalidRegistrationShowsValidationErrors() {
        openSignUp()
        compose.onNodeWithText("Create account").performScrollTo().performClick()
        compose.onNodeWithText("Enter your name.").assertExists()
        compose.onNodeWithText("Enter your email address.").assertExists()
        compose.onNodeWithText("Enter your password.").assertExists()
        assertEquals(0, repository.calls)
    }

    @Test fun mismatchedPasswordsShowAnError() {
        openSignUp()
        field("Full name").performTextInput("Test User")
        field("Email").performTextInput("test@example.com")
        field("Password").performTextInput("secret123")
        field("Confirm password").performScrollTo().performTextInput("different")
        compose.onNodeWithText("Create account").performScrollTo().performClick()
        compose.onNodeWithText("Passwords do not match.").assertExists()
        assertEquals(0, repository.calls)
    }

    @Test fun keyboardActionsAndPasswordToggleLeadToSuccessfulRegistration() {
        openSignUp()
        field("Full name").performTextInput("Test User")
        field("Full name").performImeAction()
        field("Email").assertIsFocused().performTextInput("test@example.com")
        field("Email").performImeAction()
        field("Password").assertIsFocused().performTextInput("secret123")
        val masked = mutableListOf<TextLayoutResult>()
        field("Password").performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(masked) }
        assertNotEquals("secret123", masked.single().layoutInput.text.text)
        compose.onAllNodesWithText("Show")[0].performClick()
        val visible = mutableListOf<TextLayoutResult>()
        field("Password").performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(visible) }
        assertEquals("secret123", visible.single().layoutInput.text.text)
        field("Password").performClick().performImeAction()
        field("Confirm password").assertIsFocused().performTextInput("secret123")
        field("Confirm password").performImeAction()
        waitForHome()
        assertEquals("Test User", model.state.value.user?.displayName)
    }

    @Test fun signOutReturnsToSignInAndRemovesHomeFromBackStack() {
        fillSignIn()
        compose.onNodeWithText("Sign in").performScrollTo().performClick()
        waitForHome()
        compose.onNodeWithText("Sign out").performClick()
        compose.waitUntil(5_000) { navController.currentDestination?.route == AppRoute.SignIn }
        compose.onNodeWithText("Welcome back").assertIsDisplayed()
        compose.runOnIdle { assertNull(navController.previousBackStackEntry) }
    }

    @Test fun backAfterAuthenticationDoesNotReturnToAuthScreens() {
        fillSignIn()
        compose.onNodeWithText("Sign in").performScrollTo().performClick()
        waitForHome()
        val activity = compose.activity
        compose.runOnIdle {
            assertNull(navController.previousBackStackEntry)
            activity.onBackPressedDispatcher.onBackPressed()
        }
        compose.waitUntil(5_000) { activity.isFinishing || activity.isDestroyed }
    }

    @Test fun authenticationFailureIsDisplayedAndCanBeRetried() {
        repository.failure = "Incorrect email or password."
        fillSignIn()
        compose.onNodeWithText("Sign in").performScrollTo().performClick()
        compose.onNodeWithText("Incorrect email or password.").assertExists()
        repository.failure = null
        compose.onNodeWithText("Sign in").performClick()
        waitForHome()
    }

    @Test fun formAndDestinationSurviveActivityRecreation() {
        openSignUp()
        field("Full name").performTextInput("Rotation Test")
        field("Email").performTextInput("rotation@example.com")
        field("Password").performTextInput("secret123")
        val before = model
        compose.activityRule.scenario.recreate()
        installContent()
        compose.waitForIdle()
        assertSame(before, model)
        assertEquals(AppRoute.SignUp, navController.currentDestination?.route)
        field("Full name").assertTextContains("Rotation Test")
        field("Email").assertTextContains("rotation@example.com")
        field("Password").assertTextContains("secret123")
    }

    @Test fun workspacePageShowsLiveChangesAndStopsObservingWhenLeaving() {
        fillSignIn()
        compose.onNodeWithText("Sign in").performScrollTo().performClick()
        waitForHome()
        compose.onNodeWithText("See all").performScrollTo().performClick()
        compose.waitUntil(5_000) { navController.currentDestination?.route == AppRoute.Workspaces }
        compose.onNodeWithText("No workspaces yet").assertExists()
        compose.onNodeWithContentDescription("Filters").performClick()
        compose.onNodeWithContentDescription("Live workspace updates").performClick()
        compose.onNodeWithText("Done").performClick()
        compose.waitUntil(5_000) { workspaceRepository.activeObservers == 1 }
        val workspace = Workspace(
            "room", "Live Meeting Room", "A collaborative space.", WorkspaceCategory.meeting_room,
            WorkspaceScheduleInfo(8, 12000, "JOD", "08:00", "18:00", "Asia/Amman"),
            WorkspacePromotionalInfo(emptyList(), listOf("Wi-Fi"), "Abdoun, Amman"), true, "",
        )
        workspaceRepository.updates.value = listOf(workspace)
        compose.onNodeWithText("Live Meeting Room").assertExists()
        compose.onNodeWithText("12 JOD/hr").assertExists()
        workspaceRepository.updates.value = listOf(workspace.copy(schedule = workspace.schedule.copy(hourlyRate = 15000)))
        compose.onNodeWithText("15 JOD/hr").assertExists()
        compose.runOnIdle { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.waitUntil(5_000) { workspaceRepository.activeObservers == 0 }
        compose.runOnIdle { assertEquals(AppRoute.Home, navController.currentDestination?.route) }
    }

    private class FakeWorkspaceRepository : WorkspaceRepository {
        val updates = MutableStateFlow<List<Workspace>>(emptyList())
        @Volatile var activeObservers = 0
        override suspend fun getWorkspaces() = updates.value
        override fun observeWorkspaces(): Flow<List<Workspace>> = flow {
            activeObservers++
            try { emitAll(updates) } finally { activeObservers-- }
        }
    }

    private class FakeAuthRepository : AuthRepository {
        override val currentUser: AuthUser? = null
        var calls = 0
        var failure: String? = null
        override suspend fun signIn(email: String, password: String): AuthUser {
            calls++
            failure?.let { throw AuthException(it) }
            return AuthUser("test-user", email, "Test User")
        }
        override suspend fun signUp(name: String, email: String, password: String): AuthUser {
            calls++
            failure?.let { throw AuthException(it) }
            return AuthUser("test-user", email, name)
        }
        override fun signOut() = Unit
    }
}
