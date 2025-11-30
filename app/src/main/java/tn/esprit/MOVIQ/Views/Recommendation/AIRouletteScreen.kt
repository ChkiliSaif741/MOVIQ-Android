package tn.esprit.MOVIQ.Views.Recommendation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.Components.AIRouletteWheel
import tn.esprit.MOVIQ.Components.MovieCard3D
import tn.esprit.MOVIQ.Components.ParticleView
import tn.esprit.MOVIQ.Design.AIRouletteDesignTokens
import tn.esprit.MOVIQ.Managers.HapticManager
import tn.esprit.MOVIQ.Managers.ParticleEngine
import tn.esprit.MOVIQ.Managers.SwipeEngine
import tn.esprit.MOVIQ.Models.Movie
import android.content.Context

// MARK: - AI Roulette Screen

@Composable
fun AIRouletteScreen(
    context: Context,
    onMovieSelected: (Movie) -> Unit = {}
) {
    val swipeEngine = remember { SwipeEngine() }
    val particleEngine = remember { ParticleEngine() }
    val hapticManager = remember { HapticManager.getInstance(context) }
    val scope = rememberCoroutineScope()
    
    var movies by remember { mutableStateOf<List<Movie>>(emptyList()) }
    var currentIndex by remember { mutableStateOf(0) }
    var showWheelAnimation by remember { mutableStateOf(false) }
    var isWheelSpinning by remember { mutableStateOf(false) }
    var showNoMoreMovies by remember { mutableStateOf(false) }
    
    val currentMovie = if (currentIndex < movies.size) movies[currentIndex] else null
    
    // Load movies on first appearance
    LaunchedEffect(Unit) {
        // Load fallback movies if API fails
        movies = listOf(
            Movie(id = "27205", title = "Inception", genre = listOf("Sci-Fi", "Action"), releaseDate = "2010-07-16", rating = 8.8, posterUrl = "https://image.tmdb.org/t/p/w500/9gk7adHYeDMNNGP-0ev6baSD79c.jpg"),
            Movie(id = "603", title = "The Matrix", genre = listOf("Sci-Fi", "Action"), releaseDate = "1999-03-31", rating = 8.7, posterUrl = "https://image.tmdb.org/t/p/w500/f89U3ADr1oiB1s9GkdPOEpXqfAe.jpg"),
            Movie(id = "157336", title = "Interstellar", genre = listOf("Sci-Fi", "Drama"), releaseDate = "2014-11-07", rating = 8.6, posterUrl = "https://image.tmdb.org/t/p/w500/gEU2QniE6E77NI6lCU6MxlNBvIx.jpg"),
            Movie(id = "155", title = "The Dark Knight", genre = listOf("Action", "Crime"), releaseDate = "2008-07-18", rating = 9.0, posterUrl = "https://image.tmdb.org/t/p/w500/1hqwGsib1xNguFYXWLnPqeza2z9.jpg"),
            Movie(id = "680", title = "Pulp Fiction", genre = listOf("Crime", "Drama"), releaseDate = "1994-10-14", rating = 8.9, posterUrl = "https://image.tmdb.org/t/p/w500/dM2w364MScsjFjS91ChM4QiBA9o.jpg")
        )
    }
    
    // Update particle engine
    LaunchedEffect(Unit) {
        while (true) {
            particleEngine.update()
            kotlinx.coroutines.delay(16) // ~60 FPS
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AIRouletteDesignTokens.Colors.moviqDark)
    ) {
        // Animated Background Gradient
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            AIRouletteDesignTokens.Colors.moviqPurple.copy(alpha = 0.1f),
                            AIRouletteDesignTokens.Colors.moviqDark
                        )
                    )
                )
        )
        
        // Particle Layer
        ParticleView(engine = particleEngine)
        
        // Main Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // MARK: - Header
            Column(
                modifier = Modifier
                    .padding(horizontal = 24.dp, vertical = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "AI Roulette",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        
                        Text(
                            text = "Let AI pick your next favorite",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = AIRouletteDesignTokens.Colors.holoGlow.copy(alpha = 0.8f)
                        )
                    }
                    
                    IconButton(onClick = {}) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Info",
                            tint = AIRouletteDesignTokens.Colors.neonCyan,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
            
            // MARK: - Wheel Section
            AnimatedVisibility(
                visible = showWheelAnimation && !isWheelSpinning,
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Spin the wheel",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AIRouletteDesignTokens.Colors.holoGlow
                    )
                    
                    AIRouletteWheel(
                        modifier = Modifier
                            .size(AIRouletteDesignTokens.Sizes.wheelDiameter)
                            .pointerInput(Unit) {
                                detectDragGestures { _, _ ->
                                    // Handle wheel spin
                                }
                            },
                        hapticManager = hapticManager,
                        onSpinComplete = {
                            isWheelSpinning = true
                            // Simulate AI decision
                            val isLike = kotlin.random.Random.nextBoolean()
                            swipeEngine.performAISwipe(isLike, hapticManager)
                            
                            // Wait for animation to complete before hiding wheel
                            scope.launch {
                                // Wait for spin animation to complete (1.5s)
                                delay(1500)
                                
                                // Wait a bit more before starting fade out (0.8s total)
                                delay(800)
                                
                                // Hide wheel with fade out animation (0.6s)
                                showWheelAnimation = false
                                
                                // Wait for fade out animation to complete
                                delay(600)
                                
                                // Move to next movie
                                currentIndex++
                                swipeEngine.reset()
                                
                                if (currentIndex >= movies.size) {
                                    showNoMoreMovies = true
                                }
                                
                                isWheelSpinning = false
                            }
                        }
                    )
                    
                    Text(
                        text = "Tap the wheel to spin",
                        fontSize = 12.sp,
                        color = AIRouletteDesignTokens.Colors.holoGlow.copy(alpha = 0.6f)
                    )
                }
            }
            
            // MARK: - Card Section
            AnimatedVisibility(
                visible = !showWheelAnimation && currentMovie != null && !showNoMoreMovies,
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut()
            ) {
                if (currentMovie != null) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        // Movie Card with Swipe Gesture
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(500.dp)
                                .padding(horizontal = 24.dp)
                                .pointerInput(Unit) {
                                    detectDragGestures(
                                        onDrag = { change, dragAmount ->
                                            swipeEngine.onDragChanged(dragAmount.x, hapticManager)
                                        },
                                        onDragEnd = {
                                            val translation = swipeEngine.swipeOffset
                                            val isSwipeComplete = swipeEngine.onDragEnded(
                                                translation,
                                                0f,
                                                hapticManager
                                            )
                                            
                                            if (isSwipeComplete) {
                                                val isLike = translation > 0
                                                if (isLike) {
                                                    particleEngine.emitConfettiParticles(
                                                        x = 500f,
                                                        y = 500f,
                                                        count = 50
                                                    )
                                                } else {
                                                    particleEngine.emitRejectParticles(
                                                        x = 500f,
                                                        y = 500f,
                                                        count = 20
                                                    )
                                                }
                                                
                                                currentIndex++
                                                swipeEngine.reset()
                                                
                                                if (currentIndex >= movies.size) {
                                                    showNoMoreMovies = true
                                                }
                                            }
                                        }
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            MovieCard3D(
                                movie = currentMovie,
                                isActive = true,
                                swipeOffset = swipeEngine.swipeOffset,
                                swipeRotation = swipeEngine.swipeRotation,
                                swipeOpacity = swipeEngine.swipeOpacity
                            )
                        }
                    }
                }
            }
            
            // MARK: - No More Movies
            AnimatedVisibility(
                visible = showNoMoreMovies,
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                        .clip(androidx.compose.foundation.shape.RoundedCornerShape(16.dp))
                        .background(AIRouletteDesignTokens.Colors.moviqPurple.copy(alpha = 0.2f))
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    Text(
                        text = "✓",
                        fontSize = 60.sp,
                        color = AIRouletteDesignTokens.Colors.successGreen
                    )
                    
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "All caught up!",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        
                        Text(
                            text = "You've reviewed all available movies",
                            fontSize = 14.sp,
                            color = AIRouletteDesignTokens.Colors.holoGlow.copy(alpha = 0.7f)
                        )
                    }
                    
                    Button(
                        onClick = {
                            currentIndex = 0
                            showNoMoreMovies = false
                            showWheelAnimation = false
                            swipeEngine.reset()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AIRouletteDesignTokens.Colors.neonCyan
                        )
                    ) {
                        Text(
                            text = "Start Over",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            // MARK: - Action Buttons
            if (!showWheelAnimation && currentMovie != null && !showNoMoreMovies) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // AI Swipe Button
                    Button(
                        onClick = {
                            val isLike = kotlin.random.Random.nextBoolean()
                            swipeEngine.performAISwipe(isLike, hapticManager)
                            
                            if (isLike) {
                                particleEngine.emitConfettiParticles(
                                    x = 500f,
                                    y = 500f,
                                    count = 50
                                )
                            }
                            
                            currentIndex++
                            swipeEngine.reset()
                            
                            if (currentIndex >= movies.size) {
                                showNoMoreMovies = true
                            }
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AIRouletteDesignTokens.Colors.neonPurple
                        )
                    ) {
                        Text(
                            text = "AI Swipe",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    }
                    
                    // Spin Wheel Button
                    Button(
                        onClick = {
                            showWheelAnimation = true
                            scope.launch {
                                delay(500) // Wait for wheel to appear
                                // Simulate spin by triggering AI swipe after wheel animation
                                delay(2000) // Let user see the wheel spinning
                                val isLike = kotlin.random.Random.nextBoolean()
                                swipeEngine.performAISwipe(isLike, hapticManager)
                                
                                if (isLike) {
                                    particleEngine.emitConfettiParticles(
                                        x = 500f,
                                        y = 500f,
                                        count = 50
                                    )
                                }
                                
                                delay(1000)
                                showWheelAnimation = false
                                delay(600)
                                currentIndex++
                                swipeEngine.reset()
                                
                                if (currentIndex >= movies.size) {
                                    showNoMoreMovies = true
                                }
                            }
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AIRouletteDesignTokens.Colors.neonCyan
                        )
                    ) {
                        Text(
                            text = "Spin",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    }
                }
            }
        }
    }
}
