package com.example.reserveapp.features.search.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.reserveapp.features.search.data.*
import com.example.reserveapp.ui.theme.ReserveAppTheme
import java.math.BigDecimal
import java.util.Currency

private val WorkspaceGreen = Color(0xFF104F34)
private val WorkspaceMuted = Color(0xFF647573)
private val WorkspaceInk = Color(0xFF0C1913)
private val WorkspaceBackground = Color(0xFFFAFBF9)
private val WorkspacePale = Color(0xFFE7ECE8)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkspacesScreen(
    state: WorkspacesUiState,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onLiveUpdatesChange: (Boolean) -> Unit,
    onRefresh: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    displayName: String? = null,
    email: String? = null,
    browser: WorkspaceBrowserState = WorkspaceBrowserState(),
    onBrowserChange: (WorkspaceBrowserState) -> Unit = {},
    onSignOut: () -> Unit = {},
) {
    val direction = LocalLayoutDirection.current
    val query = searchQuery.trim()
    val visibleWorkspaces = state.workspaces.filter {
        (browser.category == null || it.category == browser.category) &&
            (!browser.wifiOnly || it.hasWifi()) &&
            (browser.tab != WorkspaceTab.Favorites || it.id in browser.favorites) &&
            (it.name.contains(query, true) || it.promotionalInfo.address.contains(query, true) ||
                it.category.label.contains(query, true))
    }
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = WorkspaceBackground,
        contentColor = WorkspaceInk,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            WorkspaceHeader(onNotifications = {
                onBrowserChange(browser.copy(notificationsOpen = true))
            })
        },
        bottomBar = {
            WorkspaceNavigation(browser.tab) { onBrowserChange(browser.copy(tab = it)) }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().consumeWindowInsets(padding),
            contentPadding = PaddingValues(
                start = padding.calculateStartPadding(direction) + 16.dp,
                end = padding.calculateEndPadding(direction) + 16.dp,
                top = padding.calculateTopPadding() + 10.dp,
                bottom = padding.calculateBottomPadding() + 16.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            when (browser.tab) {
                WorkspaceTab.Bookings -> item {
                    WorkspaceMessage("Your bookings", "Your upcoming reservations will appear here.")
                }
                WorkspaceTab.Profile -> item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Text("Your profile", fontSize = 26.sp, fontWeight = FontWeight.Bold)
                        Text(displayName?.takeIf { it.isNotBlank() } ?: "ReserveIt member", fontSize = 20.sp)
                        email?.let { Text(it, color = WorkspaceMuted) }
                        OutlinedButton(onClick = onSignOut) { Text("Sign out", color = WorkspaceGreen) }
                    }
                }
                else -> {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            if (browser.tab == WorkspaceTab.Home) {
                                Text(
                                    displayName?.takeIf { it.isNotBlank() }?.let { "Good morning, ${it.substringBefore(' ')}" }
                                        ?: "Good morning",
                                    color = WorkspaceMuted, fontSize = 16.sp, fontWeight = FontWeight.Medium,
                                )
                            }
                            Text(
                                if (browser.tab == WorkspaceTab.Favorites) "Your favorite spaces." else "Find your workspace.",
                                fontSize = 27.sp, lineHeight = 33.sp, fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    item {
                        WorkspaceSearch(searchQuery, onSearchQueryChange) {
                            onBrowserChange(browser.copy(filtersOpen = true))
                        }
                    }
                    item {
                        WorkspaceCategories(browser.category) {
                            onBrowserChange(browser.copy(category = it))
                        }
                    }
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                if (browser.tab == WorkspaceTab.Favorites) "Saved workspaces" else "Explore workspaces",
                                modifier = Modifier.weight(1f), fontSize = 20.sp, fontWeight = FontWeight.SemiBold,
                            )
                            if (!state.isLoading && state.errorMessage == null) {
                                Text(
                                    "${visibleWorkspaces.size} ${if (visibleWorkspaces.size == 1) "result" else "results"}",
                                    color = WorkspaceMuted, fontSize = 13.sp,
                                )
                            }
                        }
                    }
                    when {
                        state.isLoading -> item {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                            ) {
                                CircularProgressIndicator(color = WorkspaceGreen)
                                Text("Loading workspaces…", color = WorkspaceMuted)
                            }
                        }
                        state.errorMessage != null -> item {
                            WorkspaceMessage("Couldn't load workspaces", state.errorMessage, onRefresh)
                        }
                        state.workspaces.isEmpty() -> item {
                            WorkspaceMessage("No workspaces yet", "Available workspaces will appear here.")
                        }
                        visibleWorkspaces.isEmpty() -> item {
                            if (browser.tab == WorkspaceTab.Favorites && browser.favorites.isEmpty()) {
                                WorkspaceMessage("Save a space you love", "Tap a heart to add a workspace to your favorites.")
                            } else {
                                WorkspaceMessage("No matches", "Try another search or category.")
                            }
                        }
                        else -> items(visibleWorkspaces, key = { it.id }) { workspace ->
                            WorkspaceListCard(
                                workspace = workspace,
                                favorite = workspace.id in browser.favorites,
                                onFavoriteChange = {
                                    val favorites = if (workspace.id in browser.favorites) {
                                        browser.favorites - workspace.id
                                    } else {
                                        browser.favorites + workspace.id
                                    }
                                    onBrowserChange(browser.copy(favorites = favorites))
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    if (browser.filtersOpen) {
        ModalBottomSheet(
            onDismissRequest = { onBrowserChange(browser.copy(filtersOpen = false)) },
            containerColor = WorkspaceBackground,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text("Filters", fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
                FilterSwitch("Wi-Fi available", browser.wifiOnly, "Wi-Fi filter") {
                    onBrowserChange(browser.copy(wifiOnly = it))
                }
                HorizontalDivider(color = WorkspacePale)
                FilterSwitch("Live updates", state.liveUpdates, "Live workspace updates", onLiveUpdatesChange)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    TextButton(onClick = onRefresh, enabled = !state.isLoading) { Text("Refresh", color = WorkspaceGreen) }
                    Button(
                        onClick = { onBrowserChange(browser.copy(filtersOpen = false)) },
                        colors = ButtonDefaults.buttonColors(containerColor = WorkspaceGreen),
                    ) { Text("Done") }
                }
                TextButton(onClick = onBack) { Text("Back to overview", color = WorkspaceMuted) }
            }
        }
    }
    if (browser.notificationsOpen) {
        AlertDialog(
            onDismissRequest = { onBrowserChange(browser.copy(notificationsOpen = false)) },
            title = { Text("Notifications") },
            text = { Text("Reservation updates and reminders will appear here.") },
            confirmButton = {
                TextButton(onClick = { onBrowserChange(browser.copy(notificationsOpen = false)) }) { Text("Close") }
            },
        )
    }
}

@Composable
private fun WorkspaceHeader(onNotifications: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().background(WorkspaceBackground)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
            .padding(start = 24.dp, end = 12.dp).height(64.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("ReserveIt.", color = WorkspaceGreen, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        IconButton(onClick = onNotifications) {
            BadgedBox(badge = { Badge(containerColor = Color(0xFFD52C32), modifier = Modifier.size(7.dp)) }) {
                Icon(WorkspaceIcons.Bell, "Notifications", tint = WorkspaceInk, modifier = Modifier.size(27.dp))
            }
        }
    }
}

@Composable
private fun WorkspaceSearch(query: String, onQueryChange: (String) -> Unit, onFilters: () -> Unit) {
    OutlinedTextField(
        value = query, onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text("Search workspaces", color = WorkspaceMuted, fontSize = 15.sp) },
        leadingIcon = { Icon(WorkspaceIcons.Search, null, tint = WorkspaceGreen) },
        trailingIcon = {
            IconButton(onClick = onFilters) { Icon(WorkspaceIcons.Filters, "Filters", tint = WorkspaceGreen) }
        },
        singleLine = true, shape = RoundedCornerShape(17.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = WorkspaceGreen, unfocusedBorderColor = Color(0xFFC9D3CD),
            cursorColor = WorkspaceGreen,
        ),
    )
}

@Composable
private fun WorkspaceCategories(selected: WorkspaceCategory?, onSelect: (WorkspaceCategory?) -> Unit) {
    val categories = listOf(
        null to "All", WorkspaceCategory.meeting_room to "Meeting Rooms",
        WorkspaceCategory.private_desk to "Desks", WorkspaceCategory.private_office to "Offices",
        WorkspaceCategory.coworking to "Coworking", WorkspaceCategory.conference_room to "Conference",
    )
    LazyRow(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
        items(categories, key = { it.second }) { (category, label) ->
            val isSelected = selected == category
            val foreground = if (isSelected) Color.White else WorkspaceInk
            Row(
                modifier = Modifier.clip(CircleShape)
                    .background(if (isSelected) WorkspaceGreen else WorkspacePale)
                    .selectable(selected = isSelected, role = Role.Tab, onClick = { onSelect(category) })
                    .height(34.dp).padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                category?.let { Icon(categoryIcon(it), null, tint = foreground, modifier = Modifier.size(17.dp)) }
                Text(label, color = foreground, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
fun WorkspaceListCard(
    workspace: Workspace,
    modifier: Modifier = Modifier,
    favorite: Boolean = false,
    onFavoriteChange: () -> Unit = {},
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(15.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(112.dp).background(WorkspacePale)) {
            Icon(
                categoryIcon(workspace.category), null, tint = WorkspaceGreen.copy(alpha = 0.35f),
                modifier = Modifier.size(40.dp).align(Alignment.Center),
            )
            AsyncImage(
                model = workspace.promotionalInfo.imageUrls.firstOrNull(),
                contentDescription = workspace.name + " workspace photo",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
            IconToggleButton(
                checked = favorite, onCheckedChange = { onFavoriteChange() },
                modifier = Modifier.align(Alignment.TopEnd).padding(6.dp)
                    .size(38.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.96f)),
            ) {
                Icon(
                    WorkspaceIcons.Heart,
                    if (favorite) "Remove ${workspace.name} from favorites" else "Save ${workspace.name} to favorites",
                    tint = if (favorite) Color(0xFFBD3A43) else WorkspaceGreen,
                    modifier = Modifier.size(23.dp),
                )
            }
        }
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)) {
            Text(
                workspace.name, fontSize = 17.sp, lineHeight = 21.sp,
                fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            Text(
                listOf(workspace.category.label, workspace.promotionalInfo.address.substringBefore(','))
                    .filter { it.isNotBlank() }.joinToString(" · "),
                color = WorkspaceMuted, fontSize = 13.sp, lineHeight = 19.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    if (workspace.schedule.capacity == 1) WorkspaceIcons.Person else WorkspaceIcons.People,
                    null, modifier = Modifier.size(17.dp),
                )
                Text(
                    if (workspace.schedule.capacity == 1) "1 person" else "${workspace.schedule.capacity} people",
                    modifier = Modifier.padding(start = 6.dp), fontSize = 12.sp,
                )
                if (workspace.hasWifi()) {
                    VerticalDivider(
                        modifier = Modifier.padding(horizontal = 12.dp).height(14.dp),
                        color = Color(0xFFCBD2CF),
                    )
                    Icon(WorkspaceIcons.Wifi, null, modifier = Modifier.size(17.dp))
                    Text("Wi-Fi", modifier = Modifier.padding(start = 6.dp), fontSize = 12.sp)
                }
                Spacer(Modifier.weight(1f))
                Text(workspace.hourlyPriceLabel(), color = WorkspaceGreen, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun WorkspaceNavigation(selected: WorkspaceTab, onSelect: (WorkspaceTab) -> Unit) {
    NavigationBar(containerColor = WorkspaceBackground, tonalElevation = 0.dp) {
        WorkspaceTab.entries.forEach { tab ->
            NavigationBarItem(
                selected = tab == selected, onClick = { onSelect(tab) },
                icon = {
                    Icon(
                        when (tab) {
                            WorkspaceTab.Home -> WorkspaceIcons.Home
                            WorkspaceTab.Bookings -> WorkspaceIcons.Calendar
                            WorkspaceTab.Favorites -> WorkspaceIcons.Heart
                            WorkspaceTab.Profile -> WorkspaceIcons.Person
                        },
                        null, modifier = Modifier.size(24.dp),
                    )
                },
                label = { Text(tab.label, fontSize = 11.sp) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = WorkspaceGreen, selectedTextColor = WorkspaceGreen,
                    unselectedIconColor = WorkspaceMuted, unselectedTextColor = WorkspaceMuted,
                    indicatorColor = Color.Transparent,
                ),
            )
        }
    }
}

@Composable
private fun FilterSwitch(label: String, checked: Boolean, description: String, onChecked: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, modifier = Modifier.weight(1f))
        Switch(
            checked = checked, onCheckedChange = onChecked,
            modifier = Modifier.semantics { contentDescription = description },
            colors = SwitchDefaults.colors(checkedTrackColor = WorkspaceGreen, checkedThumbColor = Color.White),
        )
    }
}

@Composable
private fun WorkspaceMessage(title: String, message: String, onRetry: (() -> Unit)? = null) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Text(message, color = WorkspaceMuted)
        onRetry?.let { TextButton(onClick = it) { Text("Retry", color = WorkspaceGreen) } }
    }
}

private fun categoryIcon(category: WorkspaceCategory): ImageVector = when (category) {
    WorkspaceCategory.meeting_room, WorkspaceCategory.conference_room, WorkspaceCategory.coworking -> WorkspaceIcons.People
    WorkspaceCategory.private_desk -> WorkspaceIcons.Desk
    WorkspaceCategory.private_office -> WorkspaceIcons.Office
}

private fun Workspace.hasWifi() = promotionalInfo.amenities.any {
    it.replace("-", "").replace(" ", "").equals("wifi", ignoreCase = true)
}

internal fun Workspace.hourlyPriceLabel(): String {
    val currency = Currency.getInstance(schedule.currency)
    val amount = BigDecimal.valueOf(schedule.hourlyRate, currency.defaultFractionDigits.coerceAtLeast(0))
    return "${amount.stripTrailingZeros().toPlainString()} ${currency.currencyCode}/hr"
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun WorkspacesPreview() {
    val room = Workspace(
        "preview-room", "The Green Room", "", WorkspaceCategory.meeting_room,
        WorkspaceScheduleInfo(8, 12000, "JOD", "08:00", "18:00", "Asia/Amman"),
        WorkspacePromotionalInfo(
            listOf("https://images.unsplash.com/photo-1497366811353-6870744d04b2?auto=format&fit=crop&w=900&q=80"),
            listOf("Wi-Fi", "Projector"), "Amman, Jordan",
        ), true, "",
    )
    val desk = room.copy(
        id = "preview-desk", name = "Focus Desk", category = WorkspaceCategory.private_desk,
        schedule = room.schedule.copy(capacity = 1, hourlyRate = 5000),
        promotionalInfo = room.promotionalInfo.copy(address = "Abdoun, Amman"),
    )
    ReserveAppTheme(darkTheme = false, dynamicColor = false) {
        WorkspacesScreen(
            WorkspacesUiState(listOf(room, desk), isLoading = false), "", {}, {}, {}, {},
            displayName = "Rouqaya",
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun EmptyWorkspacesPreview() {
    ReserveAppTheme(darkTheme = false, dynamicColor = false) {
        WorkspacesScreen(WorkspacesUiState(isLoading = false), "", {}, {}, {}, {})
    }
}
