package com.grameenlight.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.grameenlight.app.data.local.dao.ComplaintDao
import com.grameenlight.app.data.local.dao.PoleDao
import com.grameenlight.app.data.local.entity.ComplaintEntity
import com.grameenlight.app.data.local.entity.PoleEntity

/**
 * Main Room database for Grameen-Light.
 * Provides offline caching for poles and complaints.
 */
@Database(
    entities = [PoleEntity::class, ComplaintEntity::class],
    version = 1,
    exportSchema = false
)
abstract class GrameenLightDatabase : RoomDatabase() {
    abstract fun poleDao(): PoleDao
    abstract fun complaintDao(): ComplaintDao
}
