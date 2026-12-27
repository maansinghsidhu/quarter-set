package com.northfield.quarterset

import android.app.Application
import com.google.firebase.FirebaseApp

class QuarterSetApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Safe initialization: never crash when google-services.json is absent in untrusted PR CI
        runCatching {
            if (FirebaseApp.getApps(this).isEmpty()) {
                FirebaseApp.initializeApp(this)
            }
        }
    }
}
