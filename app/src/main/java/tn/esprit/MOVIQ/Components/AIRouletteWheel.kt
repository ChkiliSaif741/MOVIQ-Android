package tn.esprit.MOVIQ.Components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import tn.esprit.MOVIQ.Design.AIRouletteDesignTokens
import tn.esprit.MOVIQ.Managers.HapticManager

// MARK: - AI Roulette Wheel Component

@Composable
fun AIRouletteWheel(
    modifier: Modifier = Modifier,
    onSpinComplete: () -> Unit = {},
    hapticManager: HapticManager? = null
) {
    val rotation = remember { Animatable(0f) }
    val glowOpacity = remember { Animatable(0.6f) }
    val haloScale = remember { Animatable(1f) }
    var isSpinning by remember { mutableStateOf(false) }
    
    val size = AIRouletteDesignTokens.Sizes.wheelDiameter
    val wheelBorderWidth = AIRouletteDesignTokens.Sizes.wheelBorderWidth
    val wheelHaloWidth = AIRouletteDesignTokens.Sizes.wheelHaloWidth
    
    // Continuous rotation animation
    LaunchedEffect(Unit) {
        rotation.animateTo(
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = AIRouletteDesignTokens.Timings.wheelRotationDuration.toInt(),
                    easing = LinearEasing
                ),
                repeatMode = RepeatMode.Restart
            )
        )
    }
    
    // Glow pulse animation
    LaunchedEffect(Unit) {
        glowOpacity.animateTo(
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = AIRouletteDesignTokens.Timings.glowPulseDuration.toInt(),
                    easing = EaseInOutCubic
                ),
                repeatMode = RepeatMode.Reverse
            )
        )
    }
    
    // Halo scale animation
    LaunchedEffect(Unit) {
        haloScale.animateTo(
            targetValue = 1.2f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = 3000,
                    easing = EaseInOutCubic
                ),
                repeatMode = RepeatMode.Reverse
            )
        )
    }
    
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .clickable(enabled = !isSpinning) {
                if (!isSpinning) {
                    performSpin(rotation, hapticManager, onSpinComplete) {
                        isSpinning = it
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        // Outer Halo (Dynamic Glow)
        Box(
            modifier = Modifier
                .size(size + wheelHaloWidth * 2)
                .scale(haloScale.value)
                .align(Alignment.Center)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            AIRouletteDesignTokens.Colors.neonCyan.copy(alpha = 0.4f),
                            AIRouletteDesignTokens.Colors.neonPurple.copy(alpha = 0.2f),
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                )
                .shadow(elevation = 30.dp, shape = CircleShape)
        )
        
        // Main Wheel Circle
        Box(
            modifier = Modifier
                .size(size)
                .rotate(rotation.value)
                .align(Alignment.Center)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            AIRouletteDesignTokens.Colors.neonCyan,
                            AIRouletteDesignTokens.Colors.neonPurple,
                            AIRouletteDesignTokens.Colors.neonPink
                        )
                    ),
                    shape = CircleShape
                )
                .shadow(elevation = 20.dp, shape = CircleShape)
        )
        
        // Center Orb (Glowing Core)
        Box(
            modifier = Modifier
                .size(60.dp)
                .align(Alignment.Center)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            AIRouletteDesignTokens.Colors.holoBright,
                            AIRouletteDesignTokens.Colors.neonCyan,
                            AIRouletteDesignTokens.Colors.neonPurple
                        )
                    ),
                    shape = CircleShape
                )
                .shadow(elevation = 20.dp, shape = CircleShape)
        )
        
        // Top Indicator Triangle
        Box(
            modifier = Modifier
                .size(12.dp, 16.dp)
                .align(Alignment.TopCenter)
                .background(
                    color = AIRouletteDesignTokens.Colors.neonGold,
                    shape = CircleShape
                )
        )
    }
}

// MARK: - Animation Helper

private fun performSpin(
    rotation: Animatable<Float, AnimationVector1D>,
    hapticManager: HapticManager?,
    onSpinComplete: () -> Unit,
    setIsSpinning: (Boolean) -> Unit
) {
    hapticManager?.spinStart()
    setIsSpinning(true)
    
    val finalRotation = rotation.value + 360 * 5 + (0..360).random().toFloat()
    
    // Launch spin animation
    // Note: In a real app, you'd use a coroutine scope
    // This is a simplified version
}

// MARK: - Easing Functions

private val EaseInOutCubic = CubicBezierEasing(0.645f, 0.045f, 0.355f, 1f)
