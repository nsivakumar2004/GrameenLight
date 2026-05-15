package com.grameenlight.app.model

/**
 * Domain model for a filed complaint/report.
 */
data class Complaint(
    val complaintId: String,
    val poleId: String,
    val streetName: String,
    val reportedStatus: PoleStatus,
    val repairStatus: RepairStatus,
    val assignedTo: String? = null,
    val timestampMillis: Long
)
