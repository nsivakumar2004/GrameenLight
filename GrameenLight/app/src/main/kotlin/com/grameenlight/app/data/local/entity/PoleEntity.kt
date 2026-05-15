package com.grameenlight.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity for offline caching of pole data.
 */
@Entity(tableName = "poles")
data class PoleEntity(
    @PrimaryKey val id: String,
    val streetName: String,
    val latitude: Double,
    val longitude: Double,
    val gridX: Float,
    val gridY: Float,
    val status: String,          // PoleStatus.name
    val repairStatus: String,    // RepairStatus.name
    val assignedTo: String? = null,
    val complaintId: String? = null,
    val lastReportedMillis: Long? = null
)
