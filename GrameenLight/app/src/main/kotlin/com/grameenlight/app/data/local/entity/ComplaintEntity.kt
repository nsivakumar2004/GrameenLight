package com.grameenlight.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.grameenlight.app.model.Complaint
import com.grameenlight.app.model.PoleStatus
import com.grameenlight.app.model.RepairStatus

@Entity(tableName = "complaints")
data class ComplaintEntity(
    @PrimaryKey
    val complaintId: String,
    val poleId: String,
    val streetName: String,
    val reportedStatus: String,
    val repairStatus: String,
    val assignedTo: String? = null,
    val timestampMillis: Long
)

fun ComplaintEntity.toDomain(): Complaint {
    return Complaint(
        complaintId = complaintId,
        poleId = poleId,
        streetName = streetName,
        reportedStatus = PoleStatus.valueOf(reportedStatus),
        repairStatus = RepairStatus.valueOf(repairStatus),
        assignedTo = assignedTo,
        timestampMillis = timestampMillis
    )
}

fun Complaint.toEntity(): ComplaintEntity {
    return ComplaintEntity(
        complaintId = complaintId,
        poleId = poleId,
        streetName = streetName,
        reportedStatus = reportedStatus.name,
        repairStatus = repairStatus.name,
        assignedTo = assignedTo,
        timestampMillis = timestampMillis
    )
}