package com.grameenlight.app.utils

import com.grameenlight.app.model.Pole
import com.grameenlight.app.model.PoleStatus
import com.grameenlight.app.model.RepairStatus

/**
 * Sample dummy data for demo / offline fallback.
 * 28 lamp posts spread across 5 streets in Nayagaon Village.
 */
object SampleData {

    private val streets = listOf("Main Road", "Temple Lane", "School Path", "Market Street", "Farm Track")

    /**
     * Returns a list of 28 sample poles with varied statuses.
     */
    val samplePoles: List<Pole> = (1..28).map { i ->
        val status = when {
            i % 9 == 0 -> PoleStatus.BURNING_DAY
            i % 4 == 0 -> PoleStatus.FUSED
            else -> PoleStatus.WORKING
        }
        val repairStatus = when {
            i % 9 == 0 && i % 18 == 0 -> RepairStatus.FIXED
            i % 4 == 0 && i % 8 == 0 -> RepairStatus.ASSIGNED
            i % 4 == 0 -> RepairStatus.PENDING
            else -> RepairStatus.PENDING
        }
        Pole(
            id = "LP-${i.toString().padStart(3, '0')}",
            streetName = streets[i % streets.size],
            latitude = 18.5204 + (i * 0.0012),
            longitude = 73.8567 + (i * 0.0015),
            gridX = (8f + ((i * 37) % 84)) / 100f,
            gridY = (10f + ((i * 53) % 78)) / 100f,
            status = status,
            repairStatus = repairStatus,
            assignedTo = if (repairStatus == RepairStatus.ASSIGNED) "Ramesh (Electrician)" else null,
            complaintId = if (status != PoleStatus.WORKING) "GRL-SEED${i.toString().padStart(3,'0')}" else null,
            lastReportedMillis = if (status != PoleStatus.WORKING) System.currentTimeMillis() - (86400000L * (i % 7)) else null
        )
    }

    /**
     * Converts poles to Firestore-compatible maps for seeding.
     */
    fun polesToFirestoreMaps(): List<Map<String, Any>> = samplePoles.map { pole ->
        mapOf(
            "id" to pole.id,
            "streetName" to pole.streetName,
            "latitude" to pole.latitude,
            "longitude" to pole.longitude,
            "gridX" to pole.gridX,
            "gridY" to pole.gridY,
            "status" to pole.status.name,
            "repairStatus" to pole.repairStatus.name,
            "assignedTo" to (pole.assignedTo ?: ""),
            "complaintId" to (pole.complaintId ?: ""),
            "lastReportedMillis" to (pole.lastReportedMillis ?: 0L)
        )
    }
}
