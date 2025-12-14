package tn.esprit.MOVIQ.Views.Components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.tooling.preview.Preview
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun AuroraBackground() {
    
    // Premium Vibrant Colors (matching iOS)
    val colors = listOf(
        Color(0xFFFF0080), // Hot Pink
        Color(0xFF7928CA), // Deep Violet
        Color(0xFF00DFD8), // Cyan/Teal
        Color(0xFF4A00E0), // Electric Blue
        Color(0xFFFF4D4D)  // Soft Red/Orange Accent
    )
    
    // Single animation value that drives everything
    val infiniteTransition = rememberInfiniteTransition(label = "aurora")
    
    // Orb 1: Cyan/Teal (8 seconds)
    val orb1Progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb1"
    )
    
    // Orb 2: Deep Violet (12 seconds)
    val orb2Progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb2"
    )
    
    // Orb 3: Hot Pink (7 seconds)
    val orb3Progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(7000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb3"
    )
    
    // Orb 4: Electric Blue (10 seconds)
    val orb4Progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb4"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        
        // 1. Deep Space Background (matching iOS)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF1E1235), // Lighter Deep Purple
                            Color(0xFF381A5C), // Lighter Rich Violet
                            Color(0xFF231966)  // Lighter Navy Blue
                        ),
                        start = Offset.Zero,
                        end = Offset.Infinite
                    )
                )
        )
        
        // 2. Animated Glowing Orbs (The "Aurora")
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            
            // Helper function to draw glowing orbs
            fun drawGlowingOrb(
                color: Color,
                centerX: Float,
                centerY: Float,
                radius: Float,
                alpha: Float
            ) {
                // Outer glow (larger, more transparent)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            color.copy(alpha = alpha * 0.3f),
                            color.copy(alpha = alpha * 0.15f),
                            Color.Transparent
                        ),
                        center = Offset(centerX, centerY),
                        radius = radius * 1.5f
                    ),
                    radius = radius * 1.5f,
                    center = Offset(centerX, centerY),
                    blendMode = BlendMode.Plus
                )
                
                // Inner glow (brighter)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            color.copy(alpha = alpha * 0.6f),
                            color.copy(alpha = alpha * 0.3f),
                            Color.Transparent
                        ),
                        center = Offset(centerX, centerY),
                        radius = radius
                    ),
                    radius = radius,
                    center = Offset(centerX, centerY),
                    blendMode = BlendMode.Plus
                )
                
                // Core (brightest)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            color.copy(alpha = alpha * 0.8f),
                            color.copy(alpha = alpha * 0.4f),
                            Color.Transparent
                        ),
                        center = Offset(centerX, centerY),
                        radius = radius * 0.5f
                    ),
                    radius = radius * 0.5f,
                    center = Offset(centerX, centerY),
                    blendMode = BlendMode.Plus
                )
            }
            
            // Orb 1: Cyan/Teal (Top Left movement)
            val orb1X = w * 0.3f + (sin(orb1Progress * Math.PI * 2).toFloat() * 100f)
            val orb1Y = h * 0.25f + (sin(orb1Progress * Math.PI * 2 + 0.5).toFloat() * 80f)
            drawGlowingOrb(colors[2], orb1X, orb1Y, w * 0.35f, 0.6f)
            
            // Orb 2: Deep Violet (Bottom Right movement)
            val orb2X = w * 0.75f + (sin(orb2Progress * Math.PI * 2).toFloat() * 80f)
            val orb2Y = h * 0.8f + (sin(orb2Progress * Math.PI * 2 + 1.0).toFloat() * 100f)
            drawGlowingOrb(colors[1], orb2X, orb2Y, w * 0.3f, 0.5f)
            
            // Orb 3: Hot Pink (Center pulsating)
            val orb3X = w * 0.5f + (sin(orb3Progress * Math.PI * 2).toFloat() * 50f)
            val orb3Y = h * 0.5f + (sin(orb3Progress * Math.PI * 2 + 0.3).toFloat() * 50f)
            val orb3Scale = 0.9f + (sin(orb3Progress * Math.PI * 2).toFloat() * 0.15f)
            drawGlowingOrb(colors[0], orb3X, orb3Y, w * 0.225f * orb3Scale, 0.4f)
            
            // Orb 4: Electric Blue (Crossing)
            val orb4X = w * 0.7f + (sin(orb4Progress * Math.PI * 2).toFloat() * -100f)
            val orb4Y = h * 0.3f + (sin(orb4Progress * Math.PI * 2 + 0.7).toFloat() * -80f)
            drawGlowingOrb(colors[3], orb4X, orb4Y, w * 0.325f, 0.4f)
        }
        
        // 3. Subtle Particle/Star Field (matching iOS - 20 stars)
        StarField()
        
        // 4. Overlay for depth (Vignette)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.12f)),
                        radius = 1600f
                    )
                )
        )
    }
}

// Data class to hold star properties
data class Star(
    val x: Float,
    val y: Float,
    val duration: Int,
    val initialOpacity: Float,
    val initialScale: Float
)

@Composable
fun StarField() {
    // Generate 20 stars with random properties (matching iOS)
    val stars = remember {
        List(20) {
            Star(
                x = Random.nextFloat(),
                y = Random.nextFloat(),
                duration = Random.nextInt(2000, 4000),
                initialOpacity = Random.nextFloat() * 0.4f + 0.3f, // 0.3 to 0.7
                initialScale = Random.nextFloat() * 0.5f + 0.5f // 0.5 to 1.0
            )
        }
    }
    
    // Create individual animations for each star
    val starStates = stars.map { star ->
        val infiniteTransition = rememberInfiniteTransition(label = "star_${star.hashCode()}")
        
        val opacity by infiniteTransition.animateFloat(
            initialValue = star.initialOpacity,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(star.duration, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "opacity_${star.hashCode()}"
        )
        
        val scale by infiniteTransition.animateFloat(
            initialValue = star.initialScale,
            targetValue = 1.5f,
            animationSpec = infiniteRepeatable(
                animation = tween(star.duration, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "scale_${star.hashCode()}"
        )
        
        Triple(star, opacity, scale)
    }
    
    // Single Canvas for all stars
    Canvas(modifier = Modifier.fillMaxSize()) {
        starStates.forEach { (star, opacity, scale) ->
            val x = size.width * star.x
            val y = size.height * star.y
            
            // Draw star with glow (matching iOS)
            drawCircle(
                color = Color.White.copy(alpha = opacity * 0.7f),
                radius = 2f * scale,
                center = Offset(x, y),
                blendMode = BlendMode.Plus
            )
            
            // Glow effect (shadow/halo)
            drawCircle(
                color = Color.White.copy(alpha = opacity * 0.3f),
                radius = 4f * scale,
                center = Offset(x, y),
                blendMode = BlendMode.Plus
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AuroraBackgroundPreview() {
    AuroraBackground()
}
