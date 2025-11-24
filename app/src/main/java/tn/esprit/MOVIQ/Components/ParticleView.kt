package tn.esprit.MOVIQ.Components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import tn.esprit.MOVIQ.Managers.Particle
import tn.esprit.MOVIQ.Managers.ParticleEngine
import tn.esprit.MOVIQ.Managers.ParticleShape
import kotlin.math.cos
import kotlin.math.sin

// MARK: - Particle View

@Composable
fun ParticleView(
    engine: ParticleEngine,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier.fillMaxSize()
    ) {
        for (particle in engine.particles) {
            drawParticle(particle)
        }
    }
}

// MARK: - Draw Particle

private fun DrawScope.drawParticle(particle: Particle) {
    val path = when (particle.shape) {
        ParticleShape.CIRCLE -> {
            Path().apply {
                addOval(
                    androidx.compose.ui.geometry.Rect(
                        left = particle.x - particle.size / 2,
                        top = particle.y - particle.size / 2,
                        right = particle.x + particle.size / 2,
                        bottom = particle.y + particle.size / 2
                    )
                )
            }
        }
        
        ParticleShape.STAR -> createStarPath(particle.x, particle.y, particle.size)
        
        ParticleShape.SQUARE -> {
            Path().apply {
                addRect(
                    androidx.compose.ui.geometry.Rect(
                        left = particle.x - particle.size / 2,
                        top = particle.y - particle.size / 2,
                        right = particle.x + particle.size / 2,
                        bottom = particle.y + particle.size / 2
                    )
                )
            }
        }
        
        ParticleShape.TRIANGLE -> createTrianglePath(particle.x, particle.y, particle.size)
        
        ParticleShape.POPCORN -> createPopcornPath(particle.x, particle.y, particle.size)
        
        ParticleShape.SPARKLE -> createSparklePath(particle.x, particle.y, particle.size)
    }
    
    drawPath(
        path = path,
        color = particle.color.copy(alpha = particle.opacity)
    )
}

// MARK: - Shape Creators

private fun createStarPath(x: Float, y: Float, size: Float): Path {
    return Path().apply {
        val points = 5
        val radius = size / 2
        val innerRadius = radius * 0.4f
        
        for (i in 0 until points * 2) {
            val angle = (i * Math.PI / points).toFloat()
            val r = if (i % 2 == 0) radius else innerRadius
            val px = x + r * sin(angle)
            val py = y - r * cos(angle)
            
            if (i == 0) {
                moveTo(px, py)
            } else {
                lineTo(px, py)
            }
        }
        close()
    }
}

private fun createTrianglePath(x: Float, y: Float, size: Float): Path {
    return Path().apply {
        val height = size * 0.866f
        moveTo(x, y - height / 2)
        lineTo(x + size / 2, y + height / 2)
        lineTo(x - size / 2, y + height / 2)
        close()
    }
}

private fun createPopcornPath(x: Float, y: Float, size: Float): Path {
    return Path().apply {
        val r = size / 3
        
        // Multiple circles clustered
        addOval(
            androidx.compose.ui.geometry.Rect(
                left = x - r,
                top = y - r,
                right = x + r,
                bottom = y + r
            )
        )
        
        addOval(
            androidx.compose.ui.geometry.Rect(
                left = x + r / 2,
                top = y - r / 2,
                right = x + r / 2 + r * 2,
                bottom = y - r / 2 + r * 2
            )
        )
        
        addOval(
            androidx.compose.ui.geometry.Rect(
                left = x - r / 2,
                top = y + r / 2,
                right = x - r / 2 + r * 2,
                bottom = y + r / 2 + r * 2
            )
        )
    }
}

private fun createSparklePath(x: Float, y: Float, size: Float): Path {
    return Path().apply {
        val r = size / 2
        
        // Cross pattern
        moveTo(x - r, y)
        lineTo(x + r, y)
        moveTo(x, y - r)
        lineTo(x, y + r)
    }
}
