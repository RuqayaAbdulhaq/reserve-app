package com.example.reserveapp.features.search.presentation

import com.example.reserveapp.features.search.data.WorkspaceCategory
import java.io.Serializable

enum class WorkspaceTab(val label: String) { Home("Home"), Bookings("Bookings"), Favorites("Favorites"), Profile("Profile") }

/** Local presentation state only; favorites and tabs do not write to Firebase. */
data class WorkspaceBrowserState(
    val category: WorkspaceCategory? = null,
    val favorites: List<String> = emptyList(),
    val tab: WorkspaceTab = WorkspaceTab.Home,
    val filtersOpen: Boolean = false,
    val notificationsOpen: Boolean = false,
    val wifiOnly: Boolean = false,
) : Serializable
