package com.grameenlight.app.utils

import com.grameenlight.app.data.local.entity.ComplaintEntity
import com.grameenlight.app.data.local.entity.PoleEntity
import com.grameenlight.app.model.*

/**
 * Extension functions to map between domain models and Room entities.
 */

fun PoleEntity.toDomain() = Pole(
    id = id,
    streetName = streetName,
    latitude = latitude,
    longitude = longitude,
    gridX = gridX,
    gridY = gridY,
    status = PoleStatus.valueOf(status),
    repairStatus = RepairStatus.valueOf(repairStatus),
    assignedTo = assignedTo,
    complaintId = complaintId,
    lastReportedMillis = lastReportedMillis
)

fun Pole.toEntity() = PoleEntity(
    id = id,
    streetName = streetName,
    latitude = latitude,
    longitude = longitude,
    gridX = gridX,
    gridY = gridY,
    status = status.name,
    repairStatus = repairStatus.name,
    assignedTo = assignedTo,
    complaintId = complaintId,
    lastReportedMillis = lastReportedMillis
)

fun ComplaintEntity.toDomain() = Complaint(
    complaintId = complaintId,
    poleId = poleId,
    streetName = streetName,
    reportedStatus = PoleStatus.valueOf(reportedStatus),
    repairStatus = RepairStatus.valueOf(repairStatus),
    assignedTo = assignedTo,
    timestampMillis = timestampMillis
)

fun Complaint.toEntity() = ComplaintEntity(
    complaintId = complaintId,
    poleId = poleId,
    streetName = streetName,
    reportedStatus = reportedStatus.name,
    repairStatus = repairStatus.name,
    assignedTo = assignedTo,
    timestampMillis = timestampMillis
)

/**
 * Maps a Firestore document map to a domain Pole.
 */
fun Map<String, Any>.toPole(): Pole? {
    return try {
        Pole(
            id = this["id"] as? String ?: return null,
            streetName = this["streetName"] as? String ?: "",
            latitude = (this["latitude"] as? Double) ?: 0.0,
            longitude = (this["longitude"] as? Double) ?: 0.0,
            gridX = ((this["gridX"] as? Double)?.toFloat()) ?: 0f,
            gridY = ((this["gridY"] as? Double)?.toFloat()) ?: 0f,
            status = PoleStatus.valueOf(this["status"] as? String ?: PoleStatus.WORKING.name),
            repairStatus = RepairStatus.valueOf(this["repairStatus"] as? String ?: RepairStatus.PENDING.name),
            assignedTo = (this["assignedTo"] as? String)?.ifBlank { null },
            complaintId = (this["complaintId"] as? String)?.ifBlank { null },
            lastReportedMillis = (this["lastReportedMillis"] as? Long)?.takeIf { it > 0 }
        )
    } catch (e: Exception) {
        null
    }
}

fun Map<String, Any>.toComplaint(): Complaint? {
    return try {
        Complaint(
            complaintId = this["complaintId"] as? String ?: return null,
            poleId = this["poleId"] as? String ?: return null,
            streetName = this["streetName"] as? String ?: "",
            reportedStatus = PoleStatus.valueOf(this["reportedStatus"] as? String ?: PoleStatus.FUSED.name),
            repairStatus = RepairStatus.valueOf(this["repairStatus"] as? String ?: RepairStatus.PENDING.name),
            assignedTo = (this["assignedTo"] as? String)?.ifBlank { null },
            timestampMillis = (this["timestampMillis"] as? Long) ?: System.currentTimeMillis()
        )
    } catch (e: Exception) {
        null
    }
}
