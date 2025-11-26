package tn.esprit.MOVIQ.Managers

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

// MARK: - Swipe Direction

enum class SwipeDirection {
    LEFT,   // Dislike
    RIGHT,  // Like
    NONE
}

// MARK: - Swipe Engine

class SwipeEngine {
    
    var swipeOffset by mutableStateOf(0f)
    var swipeRotation by mutableStateOf(0.0)
    var swipeOpacity by mutableStateOf(1.0)
    var swipeDirection by mutableStateOf(SwipeDirection.NONE)
    var isHesitating by mutableStateOf(false)
    
    private var lastVelocity: Float = 0f
    private var dragStartX: Float = 0f
    private val swipeThreshold: Float = 100f
    private val hesitationThreshold: Float = 30f
    
    // MARK: - Drag Handling
    
    fun onDragChanged(translation: Float, hapticManager: HapticManager? = null) {
        swipeOffset = translation
        swipeRotation = (translation * 0.1).toDouble()
        
        // Determine direction
        when {
            translation > hesitationThreshold -> {
                swipeDirection = SwipeDirection.RIGHT
                hapticManager?.swipeHesitation()
            }
            translation < -hesitationThreshold -> {
                swipeDirection = SwipeDirection.LEFT
                hapticManager?.swipeHesitation()
            }
            else -> {
                swipeDirection = SwipeDirection.NONE
            }
        }
        
        // Calculate opacity based on swipe distance
        val maxDistance = 200f
        val distance = kotlin.math.abs(translation)
        swipeOpacity = maxOf(0.3, 1.0 - (distance / maxDistance) * 0.7)
        
        // Detect hesitation
        isHesitating = kotlin.math.abs(translation) < hesitationThreshold && translation != 0f
    }
    
    fun onDragEnded(translation: Float, velocity: Float, hapticManager: HapticManager? = null): Boolean {
        lastVelocity = velocity
        
        // Determine if swipe is complete
        val isSwipeComplete = kotlin.math.abs(translation) > swipeThreshold || kotlin.math.abs(velocity) > 1000
        
        return if (isSwipeComplete) {
            val isLike = translation > 0
            completeSwipe(isLike, hapticManager)
            true
        } else {
            bounceBack()
            false
        }
    }
    
    // MARK: - Swipe Completion
    
    private fun completeSwipe(isLike: Boolean, hapticManager: HapticManager?) {
        val finalOffset = if (isLike) 500f else -500f
        
        // Haptic feedback
        if (isLike) {
            hapticManager?.swipeSuccess()
            hapticManager?.likeConfirmed()
        } else {
            hapticManager?.swipeReject()
        }
        
        // Animate swipe out
        swipeOffset = finalOffset
        swipeRotation = if (isLike) 20.0 else -20.0
        swipeOpacity = 0.0
    }
    
    private fun bounceBack() {
        swipeOffset = 0f
        swipeRotation = 0.0
        swipeOpacity = 1.0
        swipeDirection = SwipeDirection.NONE
        isHesitating = false
    }
    
    // MARK: - Reset
    
    fun reset() {
        swipeOffset = 0f
        swipeRotation = 0.0
        swipeOpacity = 1.0
        swipeDirection = SwipeDirection.NONE
        isHesitating = false
        lastVelocity = 0f
    }
    
    // MARK: - AI Decision (Automatic Swipe)
    
    fun performAISwipe(isLike: Boolean, hapticManager: HapticManager? = null) {
        hapticManager?.aiDecisionMade()
        
        val finalOffset = if (isLike) 500f else -500f
        
        swipeOffset = finalOffset
        swipeRotation = if (isLike) 25.0 else -25.0
        swipeOpacity = 0.0
    }
}
