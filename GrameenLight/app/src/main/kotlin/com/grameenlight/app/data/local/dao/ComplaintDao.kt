package com.grameenlight.app.data.local.dao

import androidx.room.*
import com.grameenlight.app.data.local.entity.ComplaintEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO for complaint records.
 */
@Dao
interface ComplaintDao {

    @Query("SELECT * FROM complaints ORDER BY timestampMillis DESC")
    fun getAllComplaints(): Flow<List<ComplaintEntity>>

    @Query("SELECT * FROM complaints WHERE poleId = :poleId ORDER BY timestampMillis DESC LIMIT 1")
    suspend fun getLatestComplaintForPole(poleId: String): ComplaintEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComplaint(complaint: ComplaintEntity)

    @Update
    suspend fun updateComplaint(complaint: ComplaintEntity)

    @Query("SELECT COUNT(*) FROM complaints WHERE repairStatus = :status")
    suspend fun countByRepairStatus(status: String): Int

    @Query("DELETE FROM complaints")
    suspend fun deleteAll()
}
