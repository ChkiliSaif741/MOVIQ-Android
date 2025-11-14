package tn.esprit.MOVIQ

import android.app.Application
import tn.esprit.MOVIQ.utils.KtorConfig

class MOVIQApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Initialize KtorConfig with context
        KtorConfig.initialize(this)
    }
}