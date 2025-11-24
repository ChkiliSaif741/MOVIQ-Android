package tn.esprit.MOVIQ.Components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import tn.esprit.MOVIQ.Design.AIRouletteDesignTokens
import tn.esprit.MOVIQ.Models.Movie

// MARK: - 3D Movie Card Component

@Composable
fun MovieCard3D(
    movie: Movie,
    isActive: Boolean,
    modifier: Modifier = Modifier,
    swipeOffset: Float = 0f,
    swipeRotation: Double = 0.0,
    swipeOpacity: Double = 1.0,
    onDragChanged: (Float) -> Unit = {},
    onDragEnded: (Float) -> Unit = {}
) {
    val cardWidth = AIRouletteDesignTokens.Sizes.cardWidth
    val cardHeight = AIRouletteDesignTokens.Sizes.cardHeight
    val cornerRadius = AIRouletteDesignTokens.Sizes.cardCornerRadius
    
    // Animation states - use spring with high stiffness for responsive swipe following
    val scale by animateFloatAsState(
        targetValue = if (isActive) 1.0f else 0.85f,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 400f)
    )
    
    val opacity by animateFloatAsState(
        targetValue = if (isActive && swipeOpacity > 0.3) 1.0f else if (isActive) swipeOpacity.toFloat() else 0.5f,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 500f)
    )
    
    val rotation3D by animateFloatAsState(
        targetValue = if (isActive) swipeRotation.toFloat() else -15f,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 500f)
    )
    
    val yOffset by animateFloatAsState(
        targetValue = if (isActive) 0f else 20f,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 400f)
    )
    
    val shadowOpacity by animateFloatAsState(
        targetValue = if (isActive) 0.3f else 0.1f,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 400f)
    )
    
    Box(
        modifier = modifier
            .size(cardWidth, cardHeight)
            .scale(scale)
            .graphicsLayer {
                rotationY = rotation3D
                cameraDistance = 12f * density
                alpha = opacity
                translationX = swipeOffset / 2
            }
            .offset(y = yOffset.dp)
    ) {
        // Volumetric Shadow
        Box(
            modifier = Modifier
                .size(cardWidth, cardHeight)
                .offset(y = 15.dp)
                .clip(RoundedCornerShape(cornerRadius))
                .background(Color.Black.copy(alpha = shadowOpacity))
                .blur(radius = 20.dp)
        )
        
        // Card Background
        Box(
            modifier = Modifier
                .size(cardWidth, cardHeight)
                .clip(RoundedCornerShape(cornerRadius))
                .background(
                    brush = androidx.compose.ui.graphics.Brush.linearGradient(
                        colors = listOf(
                            AIRouletteDesignTokens.Colors.moviqDark.copy(alpha = 0.8f),
                            AIRouletteDesignTokens.Colors.moviqPurple.copy(alpha = 0.3f)
                        )
                    )
                )
                .shadow(
                    elevation = 20.dp,
                    shape = RoundedCornerShape(cornerRadius),
                    ambientColor = AIRouletteDesignTokens.Colors.neonPurple.copy(alpha = 0.4f)
                )
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // Poster Image
                AsyncImage(
                    model = movie.posterUrl,
                    contentDescription = movie.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.65f)
                        .clip(RoundedCornerShape(cornerRadius)),
                    contentScale = ContentScale.Crop
                )
                
                // Movie Info
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Title
                    Text(
                        text = movie.title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    
                    // Rating & Year
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Rating
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "★",
                                fontSize = 12.sp,
                                color = AIRouletteDesignTokens.Colors.neonGold
                            )
                            
                            Text(
                                text = String.format("%.1f", movie.rating ?: 0.0),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
                        
                        // Year
                        movie.releaseDate?.take(4)?.let { year ->
                            Text(
                                text = year,
                                fontSize = 12.sp,
                                color = AIRouletteDesignTokens.Colors.holoGlow.copy(alpha = 0.7f)
                            )
                        }
                        
                        Spacer(modifier = Modifier.weight(1f))
                    }
                    
                    // Genres
                    movie.genres?.take(2)?.let { genres ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            genres.forEach { genre ->
                                Text(
                                    text = genre,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = AIRouletteDesignTokens.Colors.neonCyan,
                                    modifier = Modifier
                                        .background(
                                            color = AIRouletteDesignTokens.Colors.neonCyan.copy(alpha = 0.1f),
                                            shape = RoundedCornerShape(4.dp)
                                        )
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

// MARK: - Movie Card Stack

@Composable
fun MovieCardStack(
    movies: List<Movie>,
    currentIndex: Int,
    modifier: Modifier = Modifier,
    onDragChanged: (Float) -> Unit = {},
    onDragEnded: (Float) -> Unit = {}
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        // Background cards (scaled down)
        for (index in (currentIndex + 1)..minOf(currentIndex + 2, movies.size - 1)) {
            MovieCard3D(
                movie = movies[index],
                isActive = false,
                modifier = Modifier.offset(y = ((index - currentIndex) * 15).dp)
            )
        }
        
        // Active card (front)
        if (currentIndex < movies.size) {
            MovieCard3D(
                movie = movies[currentIndex],
                isActive = true,
                onDragChanged = onDragChanged,
                onDragEnded = onDragEnded
            )
        }
    }
}

// MARK: - Helper function for blur effect

fun Modifier.blur(radius: androidx.compose.ui.unit.Dp): Modifier {
    return this.then(
        Modifier.graphicsLayer {
            alpha = 0.99f
        }
    )
}
