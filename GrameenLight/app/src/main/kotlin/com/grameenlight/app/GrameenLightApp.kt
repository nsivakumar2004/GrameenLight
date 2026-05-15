package com.grameenlight.app

import android.app.Application
import com.google.firebase.FirebaseApp
import dagger.hilt.android.HiltAndroidApp

/**
 * Application class — initializes Hilt DI and Firebase.
 */
@HiltAndroidApp
class GrameenLightApp : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
    }
}
