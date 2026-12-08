package com.example.reserveapp.features.home.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.reserveapp.ui.theme.ReserveAppTheme

private val HomeBackground = Color(0xFFF5F8F5)
private val HomeGreen = Color(0xFF386E59)
private val HomeText = Color(0xFF19271F)
private val HomeMuted = Color(0xFF65766D)

data class WorkspaceUiModel(
    val id: String,
    val name: String,
    val capacity: String,
    val price: String,
    val icon: ImageVector,
)

data class ReservationUiModel(
    val name: String,
    val schedule: String,
    val status: String,
)

val SampleWorkspaces = listOf(
    WorkspaceUiModel("meeting-a", "Meeting Room A", "Up to 8 people", "$20/hr", HomeIcons.People),
    WorkspaceUiModel("desk-b", "Private Desk B", "1 person", "$8/hr", HomeIcons.Desk),
)

val SampleReservation = ReservationUiModel(
    name = "Meeting Room A",
    schedule = "Tomorrow · 10:00 AM – 12:00 PM",
    status = "CONFIRMED",
)

/** Stateless screen: the caller owns search state and handles all actions. */
@Composable
fun Home(
    modifier: Modifier = Modifier,
    searchQuery: String = "",
    workspaces: List<WorkspaceUiModel> = SampleWorkspaces,
    reservation: ReservationUiModel = SampleReservation,
    onSearchQueryChange: (String) -> Unit = {},
    onNotificationsClick: () -> Unit = {},
    onReservationClick: () -> Unit = {},
    onSeeAllClick: () -> Unit = {},
    onWorkspaceClick: (WorkspaceUiModel) -> Unit = {},
    onSignOutClick: (() -> Unit)? = null,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = HomeBackground,
        contentColor = HomeText,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            HomeHeader(onNotificationsClick = onNotificationsClick, onSignOutClick = onSignOutClick)
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .consumeWindowInsets(innerPadding),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = innerPadding.calculateTopPadding() + 12.dp,
                bottom = innerPadding.calculateBottomPadding() + 20.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Good morning!", color = HomeMuted, fontSize = 16.sp)
                    Text(
                        "Find your next workspace.",
                        fontSize = 27.sp,
                        lineHeight = 33.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text("A space for every kind of work.", color = HomeMuted, fontSize = 16.sp)
                }
            }
            item {
                WorkspaceSearchField(
                    query = searchQuery,
                    onQueryChange = onSearchQueryChange,
                )
            }
            item {
                Text(
                    "Upcoming reservation",
                    modifier = Modifier.padding(top = 2.dp),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF111411),
                )
            }
            item {
                ReservationCard(reservation = reservation, onClick = onReservationClick)
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        "Available workspaces",
                        modifier = Modifier.weight(1f),
                        fontSize = 21.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF111411),
                    )
                    TextButton(onClick = onSeeAllClick) {
                        Text("See all", color = HomeGreen, fontSize = 16.sp)
                    }
                }
            }
            items(workspaces, key = { it.id }) { workspace ->
                WorkspaceCard(workspace = workspace, onClick = { onWorkspaceClick(workspace) })
            }
        }
    }
}

@Composable
fun HomeHeader(
    onNotificationsClick: () -> Unit,
    modifier: Modifier = Modifier,
    onSignOutClick: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(start = 20.dp, end = 8.dp)
            .heightIn(min = 64.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("ReserveIt.", color = HomeGreen, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (onSignOutClick != null) {
                TextButton(onClick = onSignOutClick) { Text("Sign out", color = HomeGreen) }
            }
            IconButton(onClick = onNotificationsClick) {
                Icon(HomeIcons.Bell, contentDescription = "Notifications", tint = Color(0xFF111411))
            }
        }
    }
}

@Composable
fun WorkspaceSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth().heightIn(min = 56.dp),
        placeholder = { Text("Search workspaces", color = HomeMuted, fontSize = 17.sp) },
        leadingIcon = { Icon(HomeIcons.Search, contentDescription = null) },
        singleLine = true,
        shape = RoundedCornerShape(10.dp),
        textStyle = TextStyle(fontSize = 17.sp, color = HomeText),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = HomeGreen,
            unfocusedBorderColor = Color(0xFFBFCDC4),
            focusedLeadingIconColor = HomeGreen,
            unfocusedLeadingIconColor = HomeMuted,
            cursorColor = HomeGreen,
        ),
    )
}

@Composable
fun ReservationCard(
    reservation: ReservationUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE0EEE4)),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(HomeIcons.Calendar, contentDescription = null, tint = HomeGreen, modifier = Modifier.size(20.dp))
                Text(reservation.status, color = HomeGreen, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            }
            Text(reservation.name, color = Color(0xFF111411), fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            Text(reservation.schedule, color = Color(0xFF52695B), fontSize = 16.sp)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text("View reservation", color = HomeGreen, fontSize = 17.sp, fontWeight = FontWeight.Medium)
                Icon(HomeIcons.Arrow, contentDescription = null, tint = HomeGreen, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
fun WorkspaceCard(
    workspace: WorkspaceUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(shape = RoundedCornerShape(10.dp), color = Color(0xFFE2EBE4)) {
                Box(modifier = Modifier.size(78.dp), contentAlignment = Alignment.Center) {
                    Icon(workspace.icon, contentDescription = null, tint = HomeGreen, modifier = Modifier.size(30.dp))
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(workspace.name, color = Color(0xFF111411), fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                Text(workspace.capacity, color = HomeMuted, fontSize = 14.sp)
                Text(workspace.price, color = HomeGreen, fontSize = 18.sp, fontWeight = FontWeight.Medium)
            }
            Icon(HomeIcons.Chevron, contentDescription = null, tint = HomeMuted, modifier = Modifier.size(20.dp))
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun HomePreview() {
    ReserveAppTheme {
        Home()
    }
}
