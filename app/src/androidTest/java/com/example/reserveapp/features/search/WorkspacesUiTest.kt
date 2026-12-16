package com.example.reserveapp.features.search

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.reserveapp.features.search.data.*
import com.example.reserveapp.features.search.presentation.WorkspaceBrowserState
import com.example.reserveapp.features.search.presentation.WorkspacesScreen
import com.example.reserveapp.features.search.presentation.WorkspacesUiState
import com.example.reserveapp.ui.theme.ReserveAppTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class WorkspacesUiTest {
    @get:Rule val compose = createComposeRule()

    @Test fun categoryFavoritesTabsAndNotificationsWorkLocally() {
        val browser = mutableStateOf(WorkspaceBrowserState())
        val room = Workspace(
            "room", "The Green Room", "", WorkspaceCategory.meeting_room,
            WorkspaceScheduleInfo(8, 12000, "JOD", "08:00", "18:00", "Asia/Amman"),
            WorkspacePromotionalInfo(emptyList(), listOf("Wi-Fi"), "Amman"), true, "",
        )
        val desk = room.copy(
            id = "desk", name = "Focus Desk", category = WorkspaceCategory.private_desk,
            schedule = room.schedule.copy(capacity = 1, hourlyRate = 5000),
        )
        compose.setContent {
            ReserveAppTheme(darkTheme = false, dynamicColor = false) {
                WorkspacesScreen(
                    WorkspacesUiState(listOf(room, desk), isLoading = false), "", {}, {}, {}, {},
                    displayName = "Rouqaya", browser = browser.value, onBrowserChange = { browser.value = it },
                )
            }
        }
        compose.onNodeWithText("Good morning, Rouqaya").assertExists()
        compose.onNodeWithText("Desks").performClick()
        compose.onNodeWithText("1 result").assertExists()
        compose.onNodeWithText("The Green Room").assertDoesNotExist()
        compose.onNodeWithContentDescription("Save Focus Desk to favorites").performClick()
        compose.onNodeWithText("Favorites").performClick()
        compose.onNodeWithText("Focus Desk").assertExists()
        compose.onNodeWithContentDescription("Remove Focus Desk from favorites").performClick()
        compose.onNodeWithText("Save a space you love").assertExists()
        compose.onNodeWithText("Bookings").performClick()
        compose.onNodeWithText("Your bookings").assertExists()
        compose.onNodeWithText("Profile").performClick()
        compose.onNodeWithText("Your profile").assertExists()
        compose.onNodeWithContentDescription("Notifications").performClick()
        compose.onNodeWithText("Reservation updates and reminders will appear here.").assertExists()
    }

    @Test fun touchSwipesScrollCategoriesAndWorkspaceCards() {
        val room = Workspace(
            "room", "Room 1", "", WorkspaceCategory.meeting_room,
            WorkspaceScheduleInfo(8, 12000, "JOD", "08:00", "18:00", "Asia/Amman"),
            WorkspacePromotionalInfo(emptyList(), listOf("Wi-Fi"), "Amman"), true, "",
        )
        compose.setContent {
            ReserveAppTheme(darkTheme = false, dynamicColor = false) {
                WorkspacesScreen(
                    WorkspacesUiState((1..20).map { room.copy(id = "room-$it", name = "Room $it") }, isLoading = false),
                    "", {}, {}, {}, {},
                )
            }
        }
        val categories = compose.onNode(
            SemanticsMatcher.keyIsDefined(SemanticsProperties.HorizontalScrollAxisRange),
        )
        categories.performTouchInput { swipeLeft(durationMillis = 500) }
        compose.onNodeWithText("Conference").assertIsDisplayed()
        val workspaces = compose.onNode(
            SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange),
        )
        workspaces.performTouchInput {
            swipe(Offset(center.x, height * 0.7f), Offset(center.x, height * 0.25f), durationMillis = 500)
        }
        compose.onNodeWithText("Find your workspace.").assertIsNotDisplayed()
        compose.onNodeWithText("Room 3").assertIsDisplayed()
    }

    @Test fun loadingFailureRetryAndEmptyStatesAreDisplayed() {
        val state = mutableStateOf(WorkspacesUiState())
        var retries = 0
        compose.setContent {
            ReserveAppTheme(darkTheme = false, dynamicColor = false) {
                WorkspacesScreen(state.value, "", {}, {}, { retries++ }, {})
            }
        }
        compose.onNodeWithText("Loading workspaces…").assertIsDisplayed()
        compose.runOnIdle {
            state.value = WorkspacesUiState(isLoading = false, errorMessage = "Connection unavailable.")
        }
        compose.onNodeWithText("Couldn't load workspaces").assertExists()
        compose.onNodeWithText("Connection unavailable.").assertExists()
        compose.onNodeWithText("Retry").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(1, retries) }
        compose.runOnIdle { state.value = WorkspacesUiState(isLoading = false) }
        compose.onNodeWithText("No workspaces yet").assertExists()
    }
}
