package tn.esprit.MOVIQ.Design

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.animation.core.DurationBasedAnimationSpec
import androidx.compose.animation.core.tween

// MARK: - AI Roulette Design Tokens
// Premium cinematic holographic design system for MOVIQ AI Roulette

object AIRouletteDesignTokens {
    
    // MARK: - Colors (Neon Holographic Palette)
    
    object Colors {
        // Primary neon colors
        val neonCyan = Color(0xFF00FFFF)
        val neonPurple = Color(0xFFCC00FF)
        val neonGold = Color(0xFFFFD700)
        val neonPink = Color(0xFFFF00BF)
        
        // MOVIQ brand colors
        val moviqPurple = Color(0xFF9933FF)
        val moviqBlue = Color(0xFF3366FF)
        val moviqDark = Color(0xFF141420)
        
        // Holographic accents
        val holoBright = Color(0xFFF2F2FF)
        val holoGlow = Color(0xFF4DCCFF)
        
        // Feedback colors
        val successGreen = Color(0xFF33FF99)
        val rejectRed = Color(0xFFFF3366)
        val neutralOrange = Color(0xFFFF9933)
    }
    
    // MARK: - Sizes
    
    object Sizes {
        // Wheel dimensions
        val wheelDiameter: Dp = 280.dp
        val wheelBorderWidth: Dp = 8.dp
        val wheelHaloWidth: Dp = 40.dp
        
        // Card dimensions
        val cardWidth: Dp = 280.dp
        val cardHeight: Dp = 420.dp
        val cardCornerRadius: Dp = 24.dp
        
        // Particle sizes
        val particleSmall: Dp = 4.dp
        val particleMedium: Dp = 8.dp
        val particleLarge: Dp = 12.dp
        
        // Spacing
        val spacingSmall: Dp = 8.dp
        val spacingMedium: Dp = 16.dp
        val spacingLarge: Dp = 24.dp
    }
    
    // MARK: - Animation Timings
    
    object Timings {
        // Wheel rotation
        const val wheelRotationDuration: Int = 8000 // ms
        const val wheelSpinDuration: Int = 2500 // ms
        
        // Card animations
        const val cardSwipeDuration: Int = 400 // ms
        const val cardScaleDuration: Int = 300 // ms
        const val cardFadeDuration: Int = 250 // ms
        
        // Particle animations
        const val particleLifetime: Float = 1.5f // seconds
        const val particleSpawnRate: Float = 0.02f
        
        // Haptic feedback
        const val hapticDuration: Int = 100 // ms
        
        // Glow pulse
        const val glowPulseDuration: Int = 2000 // ms
        
        // Transition between cards
        const val transitionDuration: Int = 500 // ms
    }
    
    // MARK: - Opacity Values
    
    object Opacity {
        const val full: Float = 1.0f
        const val high: Float = 0.8f
        const val medium: Float = 0.6f
        const val low: Float = 0.3f
        const val veryLow: Float = 0.1f
        const val none: Float = 0.0f
    }
    
    // MARK: - Spring Animation Specs
    
    object Springs {
        // Bouncy spring for card swipe
        fun bouncySpring(): DurationBasedAnimationSpec<Float> = tween(
            durationMillis = 500,
            delayMillis = 0
        )
        
        // Smooth spring for scale
        fun smoothSpring(): DurationBasedAnimationSpec<Float> = tween(
            durationMillis = 400,
            delayMillis = 0
        )
        
        // Elastic spring for hesitation
        fun elasticSpring(): DurationBasedAnimationSpec<Float> = tween(
            durationMillis = 600,
            delayMillis = 0
        )
    }
}

// MARK: - Easing Functions

object EasingFunctions {
    
    // Cubic easing
    fun easeInCubic(t: Float): Float {
        return t * t * t
    }
    
    fun easeOutCubic(t: Float): Float {
        val t2 = t - 1
        return t2 * t2 * t2 + 1
    }
    
    fun easeInOutCubic(t: Float): Float {
        return if (t < 0.5f) {
            4 * t * t * t
        } else {
            val t2 = 2 * t - 2
            0.5f * t2 * t2 * t2 + 1
        }
    }
    
    // Elastic easing
    fun easeOutElastic(t: Float): Float {
        val c5 = (2 * Math.PI) / 4.5
        return if (t == 0f) {
            0f
        } else if (t == 1f) {
            1f
        } else {
            (Math.pow(2.0, (-10 * t).toDouble()) * Math.sin(((t * 10 - 0.75) * c5).toDouble()) + 1).toFloat()
        }
    }
    
    // Bounce easing
    fun easeOutBounce(t: Float): Float {
        val n1 = 7.5625f
        val d1 = 2.75f
        
        return when {
            t < 1 / d1 -> n1 * t * t
            t < 2 / d1 -> n1 * (t - 1.5f / d1) * (t - 1.5f / d1) + 0.75f
            t < 2.5f / d1 -> n1 * (t - 2.25f / d1) * (t - 2.25f / d1) + 0.9375f
            else -> n1 * (t - 2.625f / d1) * (t - 2.625f / d1) + 0.984375f
        }
    }
}
