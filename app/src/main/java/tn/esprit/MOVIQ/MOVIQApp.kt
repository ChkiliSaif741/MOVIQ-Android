package tn.esprit.MOVIQ

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.request.CachePolicy
import coil.util.DebugLogger
import tn.esprit.MOVIQ.utils.KtorConfig

class MOVIQApp : Application(), ImageLoaderFactory {
    override fun onCreate() {
        super.onCreate()
        // Initialize KtorConfig with context
        KtorConfig.initialize(this)
        tn.esprit.MOVIQ.utils.DemoMode.init(this)
    }

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .respectCacheHeaders(false) // Force caching
            .memoryCachePolicy(CachePolicy.ENABLED)
            .diskCachePolicy(CachePolicy.ENABLED)
            .logger(DebugLogger())
            .okHttpClient {
                okhttp3.OkHttpClient.Builder()
                    .addInterceptor { chain ->
                        val request = chain.request().newBuilder()
                            .addHeader("User-Agent", "MOVIQ-Android/1.0 (educational; +http://esprit.tn)")
                            .build()
                        chain.proceed(request)
                    }
                    .build()
            }
            .build()
    }
}