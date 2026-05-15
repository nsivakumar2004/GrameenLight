package com.grameenlight.app.data.repository

import com.grameenlight.app.data.local.dao.ComplaintDao
import com.grameenlight.app.data.local.dao.PoleDao
import com.grameenlight.app.data.remote.FirestoreDataSource
import com.grameenlight.app.model.Complaint
import com.grameenlight.app.model.Pole
import com.grameenlight.app.model.PoleStatus
import com.grameenlight.app.model.RepairStatus
import com.grameenlight.app.utils.*
import kotlinx.coroutines.flow.*
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Single source of truth for pole and complaint data.
 * Combines Firestore (remote) with Room (local cache) using offline-first strategy.
 */
@Singleton
class PoleRepository @Inject constructor(
    private val poleDao: PoleDao,
    private val complaintDao: ComplaintDao,
    private val firestoreDataSource: FirestoreDataSource
) {

    // ── Poles ─────────────────────────────────────────────────────────────────

    /**
     * Observes poles from local Room DB (offline-first).
     */
    fun observePoles(): Flow<List<Pole>> =
        poleDao.getAllPoles().map { entities -> entities.map { it.toDomain() } }

    /**
     * Syncs Firestore pole updates to local Room DB.
     */
    fun syncPolesFromFirestore(): Flow<Unit> =
        firestoreDataSource.listenToPoles().map { docs ->
            val poles = docs.mapNotNull { it.toPole() }
            if (poles.isNotEmpty()) {
                poleDao.insertAll(poles.map { it.toEntity() })
            }
        }

    /**
     * Reports a pole status update — writes to Room and Firestore.
     * Takes complaintId as parameter to ensure consistency.
     */
    suspend fun reportPoleStatus(pole: Pole, newStatus: PoleStatus, complaintId: String): Pole {
        val updated = pole.copy(
            status = newStatus,
            repairStatus = RepairStatus.PENDING,
            lastReportedMillis = System.currentTimeMillis(),
            complaintId = complaintId
        )
        poleDao.updatePole(updated.toEntity())
        try {
            firestoreDataSource.updatePoleStatus(pole.id, newStatus)
        } catch (_: Exception) {
            // Offline — local update already persisted
        }
        return updated
    }

    /**
     * Seeds sample poles into Room DB if it's empty (first launch).
     */
    suspend fun seedIfEmpty() {
        val existing = poleDao.getAllPoles().first()
        if (existing.isEmpty()) {
            poleDao.insertAll(SampleData.samplePoles.map { it.toEntity() })
            try {
                firestoreDataSource.seedPolesIfEmpty(SampleData.polesToFirestoreMaps())
            } catch (_: Exception) { /* offline */ }
        }
    }

    // ── Complaints ────────────────────────────────────────────────────────────

    /**
     * Observes all complaints from local Room DB.
     */
    fun observeComplaints(): Flow<List<Complaint>> =
        complaintDao.getAllComplaints().map { it.map { e -> e.toDomain() } }

    /**
     * Files a complaint — saves to Room and Firestore.
     */
    suspend fun fileComplaint(complaint: Complaint) {
        complaintDao.insertComplaint(complaint.toEntity())
        try {
            firestoreDataSource.submitComplaint(complaint)
        } catch (_: Exception) { /* offline */ }
    }

    /**
     * Syncs Firestore complaint updates to Room.
     */
    fun syncComplaintsFromFirestore(): Flow<Unit> =
        firestoreDataSource.listenToComplaints().map { docs ->
            val complaints = docs.mapNotNull { it.toComplaint() }
            complaints.forEach { complaintDao.insertComplaint(it.toEntity()) }
        }
}
