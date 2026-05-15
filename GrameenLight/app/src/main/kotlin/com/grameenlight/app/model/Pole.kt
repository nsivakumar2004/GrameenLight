package com.grameenlight.app.model

/**
 * Domain model representing a lamp post (pole) in the village.
 * Used across ViewModel and UI layers.
 */
data class Pole(
    val id: String,                         // e.g. "LP-001"
    val streetName: String,
    val latitude: Double,
    val longitude: Double,
    val gridX: Float,                       // Normalized 0..1 for map canvas
    val gridY: Float,
    val status: PoleStatus,
    val repairStatus: RepairStatus,
    val assignedTo: String? = null,
    val complaintId: String? = null,
    val lastReportedMillis: Long? = null
)
