package com.grameenlight.app.model

/**
 * Represents the repair/resolution status of a reported complaint.
 */
enum class RepairStatus(val displayName: String) {
    PENDING("Pending"),
    ASSIGNED("Assigned"),
    FIXED("Fixed")
}
