package tn.esprit.MOVIQ

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import tn.esprit.MOVIQ.utils.KtorConfig

class MOVIQApp : Application(), ImageLoaderFactory {
    override fun onCreate() {
        super.onCreate()
        // Initialize KtorConfig with context
        KtorConfig.initialize(this)
    }

    // Fondu à l'apparition des affiches + cache mémoire/disque
    override fun newImageLoader(): ImageLoader = ImageLoader.Builder(this)
        .crossfade(350)
        .build()
}
