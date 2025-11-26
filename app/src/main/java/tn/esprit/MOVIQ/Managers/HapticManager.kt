package tn.esprit.MOVIQ.Managers

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.annotation.RequiresApi

// MARK: - Haptic Manager
// Manages all haptic feedback for AI Roulette Cinematic

class HapticManager(private val context: Context) {
    
    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
        vibratorManager.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    }
    
    // MARK: - Haptic Patterns
    
    /// Light tap for wheel rotation tick
    fun wheelTick() {
        vibrate(duration = 20)
    }
    
    /// Medium impact for card swipe success
    fun swipeSuccess() {
        vibrate(duration = 40)
        Thread.sleep(100)
        vibrate(duration = 20)
    }
    
    /// Heavy impact for card swipe reject
    fun swipeReject() {
        vibrate(duration = 60)
    }
    
    /// Neutral feedback for hesitation/bounce
    fun swipeHesitation() {
        vibrate(duration = 30)
    }
    
    /// Success notification (like confirmed)
    fun likeConfirmed() {
        vibrate(duration = 50)
        Thread.sleep(80)
        vibrate(duration = 30)
    }
    
    /// Error notification (no more movies)
    fun errorOccurred() {
        vibrate(duration = 100)
        Thread.sleep(100)
        vibrate(duration = 100)
    }
    
    /// Warning notification (low confidence)
    fun warningOccurred() {
        vibrate(duration = 50)
        Thread.sleep(50)
        vibrate(duration = 50)
    }
    
    /// Soft impact for particle generation
    fun particleGenerated() {
        vibrate(duration = 15)
    }
    
    /// Rapid vibration pattern for wheel spin start
    fun spinStart() {
        vibrate(duration = 40)
        Thread.sleep(100)
        vibrate(duration = 20)
    }
    
    /// Rapid vibration pattern for wheel spin end
    fun spinEnd() {
        vibrate(duration = 60)
        Thread.sleep(80)
        vibrate(duration = 40)
        Thread.sleep(80)
        vibrate(duration = 20)
    }
    
    /// Complex pattern for AI decision made
    fun aiDecisionMade() {
        vibrate(duration = 40)
        Thread.sleep(100)
        vibrate(duration = 20)
        Thread.sleep(100)
        vibrate(duration = 40)
    }
    
    /// Continuous vibration for loading state
    fun loadingVibration(count: Int = 3) {
        for (i in 0 until count) {
            vibrate(duration = 20)
            Thread.sleep(150)
        }
    }
    
    // MARK: - Private Methods
    
    private fun vibrate(duration: Long) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val effect = VibrationEffect.createOneShot(
                duration,
                VibrationEffect.DEFAULT_AMPLITUDE
            )
            vibrator?.vibrate(effect)
        } else {
            @Suppress("DEPRECATION")
            vibrator?.vibrate(duration)
        }
    }
    
    companion object {
        @Volatile
        private var instance: HapticManager? = null
        
        fun getInstance(context: Context): HapticManager {
            return instance ?: synchronized(this) {
                HapticManager(context).also { instance = it }
            }
        }
    }
}
