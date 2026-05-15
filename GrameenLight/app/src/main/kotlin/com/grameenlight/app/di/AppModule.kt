package com.grameenlight.app.di

import android.content.Context
import androidx.room.Room
import com.google.firebase.firestore.FirebaseFirestore
import com.grameenlight.app.data.local.GrameenLightDatabase
import com.grameenlight.app.data.local.dao.ComplaintDao
import com.grameenlight.app.data.local.dao.PoleDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt DI module — provides app-wide singletons.
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): GrameenLightDatabase =
        Room.databaseBuilder(
            context,
            GrameenLightDatabase::class.java,
            "grameen_light_db"
        ).fallbackToDestructiveMigration()
            .build()

    @Provides
    fun providePoleDao(db: GrameenLightDatabase): PoleDao = db.poleDao()

    @Provides
    fun provideComplaintDao(db: GrameenLightDatabase): ComplaintDao = db.complaintDao()

    @Provides
    @Singleton
    fun provideFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()
}
