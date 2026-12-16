package com.example.reserveapp.features.search.data

enum class WorkspaceCategory(val label: String) {
    meeting_room("Meeting room"),
    private_desk("Private desk"),
    private_office("Private office"),
    coworking("Coworking"),
    conference_room("Conference room"),
}

data class WorkspaceScheduleInfo(
    val capacity: Int,
    val hourlyRate: Long,
    val currency: String,
    val openingTime: String,
    val closingTime: String,
    val timeZone: String,
)

data class WorkspacePromotionalInfo(
    val imageUrls: List<String>,
    val amenities: List<String>,
    val address: String,
)

data class Workspace(
    val id: String,
    val name: String,
    val description: String,
    val category: WorkspaceCategory,
    val schedule: WorkspaceScheduleInfo,
    val promotionalInfo: WorkspacePromotionalInfo,
    val isActive: Boolean,
    val createdAt: String,
)
