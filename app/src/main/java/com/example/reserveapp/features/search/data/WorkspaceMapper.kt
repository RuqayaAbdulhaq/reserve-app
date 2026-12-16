package com.example.reserveapp.features.search.data

import java.util.Currency
import java.util.Locale

/** Maps the existing flat JSON records into the grouped app model. */
internal fun workspaceFromValues(id: String, values: Map<*, *>): Workspace {
    fun string(field: String): String = values[field] as? String
        ?: if (values[field] == null) "" else error("Invalid $field.")

    fun integer(field: String): Long {
        val number = values[field] as? Number ?: error("Missing $field.")
        val value = number.toLong()
        require(number.toDouble().isFinite() && number.toDouble() == value.toDouble()) {
            "Invalid $field."
        }
        return value
    }

    fun strings(field: String): List<String> {
        val raw = values[field] ?: return emptyList()
        return (raw as? List<*>)?.map { it as? String ?: error("Invalid $field.") }
            ?: error("Invalid $field.")
    }

    val name = string("name")
    require(id.isNotBlank() && name.isNotBlank()) { "Missing workspace identity." }
    val category = WorkspaceCategory.entries.firstOrNull { it.name == string("category") }
        ?: error("Unknown workspace category.")
    val capacity = integer("capacity")
    val hourlyRate = integer("hourlyRate")
    require(capacity in 1..Int.MAX_VALUE.toLong() && hourlyRate >= 0) { "Invalid workspace schedule." }
    val currency = string("currency").uppercase(Locale.ROOT)
    Currency.getInstance(currency) // Reject malformed currencies before formatting a price.
    val active = values["isActive"] as? Boolean ?: error("Missing isActive.")

    return Workspace(
        id = id,
        name = name,
        description = string("description"),
        category = category,
        schedule = WorkspaceScheduleInfo(
            capacity = capacity.toInt(),
            hourlyRate = hourlyRate,
            currency = currency,
            openingTime = string("openingTime"),
            closingTime = string("closingTime"),
            timeZone = string("timeZone"),
        ),
        promotionalInfo = WorkspacePromotionalInfo(
            imageUrls = strings("imageUrls"),
            amenities = strings("amenities"),
            address = string("address"),
        ),
        isActive = active,
        createdAt = string("createdAt"),
    )
}
