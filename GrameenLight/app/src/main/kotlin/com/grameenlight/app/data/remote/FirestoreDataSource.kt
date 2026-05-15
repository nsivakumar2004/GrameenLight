package com.grameenlight.app.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.grameenlight.app.model.Complaint
import com.grameenlight.app.model.PoleStatus
import com.grameenlight.app.model.RepairStatus
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Data source for Firebase Firestore operations.
 * Handles real-time sync of poles and complaints.
 */
@Singleton
class FirestoreDataSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {

    companion object {
        private const val COLLECTION_POLES = "poles"
        private const val COLLECTION_COMPLAINTS = "complaints"
    }

    /**
     * Listens to real-time pole updates from Firestore.
     * Returns a Flow of raw document maps.
     */
    fun listenToPoles(): Flow<List<Map<String, Any>>> = callbackFlow {
        val listener = firestore.collection(COLLECTION_POLES)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val docs = snapshot?.documents?.mapNotNull { it.data?.plus("id" to it.id) } ?: emptyList()
                trySend(docs)
            }
        awaitClose { listener.remove() }
    }

    /**
     * Listens to real-time complaint updates from Firestore.
     */
    fun listenToComplaints(): Flow<List<Map<String, Any>>> = callbackFlow {
        val listener = firestore.collection(COLLECTION_COMPLAINTS)
            .orderBy("timestampMillis", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val docs = snapshot?.documents?.mapNotNull { it.data?.plus("complaintId" to it.id) } ?: emptyList()
                trySend(docs)
            }
        awaitClose { listener.remove() }
    }

    /**
     * Updates the status of a pole in Firestore.
     */
    suspend fun updatePoleStatus(poleId: String, status: PoleStatus) {
        firestore.collection(COLLECTION_POLES).document(poleId)
            .set(mapOf("status" to status.name), SetOptions.merge())
            .await()
    }

    /**
     * Submits a new complaint document to Firestore.
     */
    suspend fun submitComplaint(complaint: Complaint) {
        val data = mapOf(
            "poleId" to complaint.poleId,
            "streetName" to complaint.streetName,
            "reportedStatus" to complaint.reportedStatus.name,
            "repairStatus" to complaint.repairStatus.name,
            "assignedTo" to (complaint.assignedTo ?: ""),
            "timestampMillis" to complaint.timestampMillis
        )
        firestore.collection(COLLECTION_COMPLAINTS)
            .document(complaint.complaintId)
            .set(data)
            .await()
    }

    /**
     * Seeds initial pole data to Firestore (run once during first launch or testing).
     */
    suspend fun seedPolesIfEmpty(poles: List<Map<String, Any>>) {
        val existing = firestore.collection(COLLECTION_POLES).get().await()
        if (existing.isEmpty) {
            val batch = firestore.batch()
            poles.forEach { poleData ->
                val id = poleData["id"] as String
                val ref = firestore.collection(COLLECTION_POLES).document(id)
                batch.set(ref, poleData)
            }
            batch.commit().await()
        }
    }
}
