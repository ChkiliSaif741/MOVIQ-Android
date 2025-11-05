package tn.esprit.planora

import android.app.Application
import tn.esprit.planora.utils.KtorConfig

class PlanoraApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Initialize KtorConfig with context
        KtorConfig.initialize(this)
    }
}