package com.grameenlight.app.data.local.dao

import androidx.room.*
import com.grameenlight.app.data.local.entity.PoleEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO for lamp post (pole) data.
 */
@Dao
interface PoleDao {

    @Query("SELECT * FROM poles ORDER BY id ASC")
    fun getAllPoles(): Flow<List<PoleEntity>>

    @Query("SELECT * FROM poles WHERE id = :poleId")
    suspend fun getPoleById(poleId: String): PoleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(poles: List<PoleEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPole(pole: PoleEntity)

    @Update
    suspend fun updatePole(pole: PoleEntity)

    @Query("DELETE FROM poles")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM poles WHERE status = :status")
    suspend fun countByStatus(status: String): Int
}
