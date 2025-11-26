package tn.esprit.MOVIQ.Managers

import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.mutableStateOf
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

// MARK: - Particle Model

data class Particle(
    var x: Float,
    var y: Float,
    var velocityX: Float,
    var velocityY: Float,
    var accelerationX: Float,
    var accelerationY: Float,
    var size: Float,
    var opacity: Float,
    var color: Color,
    var rotation: Float,
    var lifetime: Float,
    val maxLifetime: Float,
    val shape: ParticleShape
) {
    fun update(deltaTime: Float) {
        // Update velocity with acceleration
        velocityX += accelerationX * deltaTime
        velocityY += accelerationY * deltaTime
        
        // Update position with velocity
        x += velocityX * deltaTime
        y += velocityY * deltaTime
        
        // Update lifetime
        lifetime -= deltaTime
        
        // Update opacity based on lifetime
        val progress = 1.0f - (lifetime / maxLifetime)
        opacity = maxOf(0f, 1.0f - progress)
        
        // Add rotation
        rotation += velocityX * 0.5f
    }
    
    val isAlive: Boolean
        get() = lifetime > 0
}

// MARK: - Particle Shape

enum class ParticleShape {
    CIRCLE,
    STAR,
    SQUARE,
    TRIANGLE,
    POPCORN,
    SPARKLE
}

// MARK: - Particle Engine

class ParticleEngine {
    
    private val _particles = mutableStateOf<List<Particle>>(emptyList())
    val particles: List<Particle>
        get() = _particles.value
    
    private val maxParticles = 500
    private var lastUpdateTime = System.currentTimeMillis()
    
    // MARK: - Particle Emission
    
    /// Emit particles for like/success feedback
    fun emitSuccessParticles(x: Float, y: Float, count: Int = 30) {
        val colors = listOf(
            Color(0xFFFFD700),  // Gold
            Color(0xFF33FF99),  // Green
            Color(0xFF00FFFF),  // Cyan
            Color(0xFFCC00FF)   // Purple
        )
        
        val shapes = listOf(
            ParticleShape.STAR,
            ParticleShape.SPARKLE,
            ParticleShape.CIRCLE,
            ParticleShape.POPCORN
        )
        
        val newParticles = mutableListOf<Particle>()
        
        for (i in 0 until count) {
            val angle = Random.nextDouble(0.0, 2 * Math.PI)
            val speed = Random.nextDouble(200.0, 400.0)
            
            val particle = Particle(
                x = x,
                y = y,
                velocityX = (cos(angle) * speed).toFloat(),
                velocityY = (sin(angle) * speed).toFloat(),
                accelerationX = 0f,
                accelerationY = 100f, // Gravity
                size = Random.nextFloat() * 8f + 4f,
                opacity = 1.0f,
                color = colors.random(),
                rotation = Random.nextFloat() * 360f,
                lifetime = Random.nextFloat() * 0.7f + 0.8f,
                maxLifetime = Random.nextFloat() * 0.7f + 0.8f,
                shape = shapes.random()
            )
            
            newParticles.add(particle)
        }
        
        _particles.value = (_particles.value + newParticles).take(maxParticles)
    }
    
    /// Emit particles for reject/dislike feedback
    fun emitRejectParticles(x: Float, y: Float, count: Int = 20) {
        val colors = listOf(
            Color(0xFFFF3366),  // Red
            Color(0xFFFF00BF),  // Pink
            Color(0xFFFF9933)   // Orange
        )
        
        val newParticles = mutableListOf<Particle>()
        
        for (i in 0 until count) {
            val angle = Random.nextDouble(0.0, 2 * Math.PI)
            val speed = Random.nextDouble(150.0, 300.0)
            
            val particle = Particle(
                x = x,
                y = y,
                velocityX = (cos(angle) * speed).toFloat(),
                velocityY = (sin(angle) * speed).toFloat(),
                accelerationX = 0f,
                accelerationY = 80f,
                size = Random.nextFloat() * 5f + 3f,
                opacity = 1.0f,
                color = colors.random(),
                rotation = Random.nextFloat() * 360f,
                lifetime = Random.nextFloat() * 0.6f + 0.6f,
                maxLifetime = Random.nextFloat() * 0.6f + 0.6f,
                shape = ParticleShape.CIRCLE
            )
            
            newParticles.add(particle)
        }
        
        _particles.value = (_particles.value + newParticles).take(maxParticles)
    }
    
    /// Emit confetti-style particles (popcorn theme)
    fun emitConfettiParticles(x: Float, y: Float, count: Int = 50) {
        val colors = listOf(
            Color(0xFFFFD700),  // Gold
            Color(0xFF00FFFF),  // Cyan
            Color(0xFFCC00FF),  // Purple
            Color(0xFFFF00BF),  // Pink
            Color(0xFF33FF99)   // Green
        )
        
        val shapes = listOf(
            ParticleShape.POPCORN,
            ParticleShape.STAR,
            ParticleShape.SPARKLE
        )
        
        val newParticles = mutableListOf<Particle>()
        
        for (i in 0 until count) {
            val angle = Random.nextDouble(0.0, 2 * Math.PI)
            val speed = Random.nextDouble(250.0, 500.0)
            
            val particle = Particle(
                x = x,
                y = y,
                velocityX = (cos(angle) * speed).toFloat(),
                velocityY = (sin(angle) * speed - 200).toFloat(), // Upward bias
                accelerationX = 0f,
                accelerationY = 200f, // Strong gravity
                size = Random.nextFloat() * 8f + 6f,
                opacity = 1.0f,
                color = colors.random(),
                rotation = Random.nextFloat() * 360f,
                lifetime = Random.nextFloat() * 1.0f + 1.0f,
                maxLifetime = Random.nextFloat() * 1.0f + 1.0f,
                shape = shapes.random()
            )
            
            newParticles.add(particle)
        }
        
        _particles.value = (_particles.value + newParticles).take(maxParticles)
    }
    
    /// Emit subtle glow particles
    fun emitGlowParticles(x: Float, y: Float, count: Int = 15) {
        val colors = listOf(
            Color(0xFF00FFFF),  // Cyan
            Color(0xFF4DCCFF),  // Glow
            Color(0xFFCC00FF)   // Purple
        )
        
        val newParticles = mutableListOf<Particle>()
        
        for (i in 0 until count) {
            val angle = Random.nextDouble(0.0, 2 * Math.PI)
            val speed = Random.nextDouble(50.0, 150.0)
            
            val particle = Particle(
                x = x,
                y = y,
                velocityX = (cos(angle) * speed).toFloat(),
                velocityY = (sin(angle) * speed).toFloat(),
                accelerationX = 0f,
                accelerationY = 0f,
                size = Random.nextFloat() * 4f + 2f,
                opacity = 0.8f,
                color = colors.random(),
                rotation = 0f,
                lifetime = Random.nextFloat() * 0.5f + 0.5f,
                maxLifetime = Random.nextFloat() * 0.5f + 0.5f,
                shape = ParticleShape.SPARKLE
            )
            
            newParticles.add(particle)
        }
        
        _particles.value = (_particles.value + newParticles).take(maxParticles)
    }
    
    // MARK: - Update
    
    fun update() {
        val currentTime = System.currentTimeMillis()
        val deltaTime = (currentTime - lastUpdateTime) / 1000f
        lastUpdateTime = currentTime
        
        val updatedParticles = _particles.value.mapNotNull { particle ->
            particle.update(deltaTime)
            if (particle.isAlive) particle else null
        }
        
        _particles.value = updatedParticles
    }
    
    fun clear() {
        _particles.value = emptyList()
    }
}
