package tn.esprit.MOVIQ.Views.Recommendation

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import kotlinx.coroutines.launch
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.*
import androidx.compose.animation.core.AnimationSpec
import kotlinx.coroutines.delay
import androidx.navigation.NavController
import coil.compose.AsyncImage
import tn.esprit.MOVIQ.Models.Movie
import tn.esprit.MOVIQ.Models.ViewingStatistics
import tn.esprit.MOVIQ.ModelViews.Recommendation.RecommendationViewModel
import tn.esprit.MOVIQ.Views.VideoBackground

// Composant pour animer l'apparition des sections
@Composable
private fun AnimatedSection(
    delayMillis: Int = 0,
    content: @Composable () -> Unit
) {
    val density = LocalDensity.current
    var isVisible by remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        delay(delayMillis.toLong())
        isVisible = true
    }
    
    val alpha by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = tween(
            durationMillis = 600,
            easing = FastOutSlowInEasing
        ),
        label = "sectionAlpha"
    )
    
    val offsetY by animateDpAsState(
        targetValue = if (isVisible) 0.dp else 20.dp,
        animationSpec = tween(
            durationMillis = 600,
            easing = FastOutSlowInEasing
        ),
        label = "sectionOffsetY"
    )
    
    Box(
        modifier = Modifier
            .graphicsLayer {
                this.alpha = alpha
                translationY = with(density) { offsetY.toPx() }
            }
    ) {
        content()
    }
}

@Composable
fun RecommendationHomeScreen(
    navController: NavController,
    viewModel: RecommendationViewModel
) {
    val recommendations by viewModel.recommendations.collectAsState()
    val personalizedMovies by viewModel.personalizedMovies.collectAsState()
    val trendingMovies by viewModel.trendingMovies.collectAsState()
    val viewingStats by viewModel.viewingStats.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val isTrendingLoading by viewModel.isTrendingLoading.collectAsState()
    val isPersonalizedLoading by viewModel.isPersonalizedLoading.collectAsState()
    
    var isAppeared by remember { mutableStateOf(false) }
    var dailyTrailers by remember { mutableStateOf<List<tn.esprit.MOVIQ.Models.DailyTrailer>>(emptyList()) }
    var isLoadingTrailers by remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        viewModel.getUserProfile()
        viewModel.getUserTasteProfile()
        viewModel.getViewingStatistics()
        viewModel.getTrendingMovies(timeframe = "week", limit = 20)
        viewModel.getPersonalizedRecommendations(limit = 20)
        isAppeared = true
        
        // Load daily trailers
        isLoadingTrailers = true
        try {
            val service = tn.esprit.MOVIQ.services.RecommendationService(tn.esprit.MOVIQ.utils.KtorConfig.client)
            dailyTrailers = service.getDailyTrailers(10)
        } catch (e: Exception) {
            android.util.Log.e("RecommendationHomeScreen", "Error loading daily trailers: ${e.message}")
        } finally {
            isLoadingTrailers = false
        }
    }
    
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // 🎥 Background video (NO EFFECT)
        val videoUri = Uri.parse("android.resource://tn.esprit.MOVIQ/raw/background_video")
        VideoBackground(videoUri)

        // ❌ NO GRADIENT
        // ❌ NO OVERLAY
        // ❌ NO DARKEN / LIGHTEN

        // Content
        Column(modifier = Modifier.fillMaxSize()) {

            RecommendationHeader(isAppeared)

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {

                item {
                    AnimatedSection(
                        delayMillis = 0,
                        content = {
                            PersonalizedSection(
                                movies = personalizedMovies,
                                isLoading = isPersonalizedLoading,
                                userProfile = userProfile,
                                navController = navController,
                                isAppeared = isAppeared
                            )
                        }
                    )
                }

                item { 
                    AnimatedSection(
                        delayMillis = 100,
                        content = { DecorativeDivider(isAppeared) }
                    )
                }



                item {
                    AnimatedSection(
                        delayMillis = 300,
                        content = {
                            if (viewingStats != null)
                                StatisticsSection(viewingStats!!, navController, isAppeared)
                            else
                                StatisticsPlaceholder(navController, isAppeared)
                        }
                    )
                }

                item { 
                    AnimatedSection(
                        delayMillis = 400,
                        content = { CategoriesSection(isAppeared) }
                    )
                }

                item {
                    AnimatedSection(
                        delayMillis = 500,
                        content = {
                            TrendingSection(
                                movies = trendingMovies,
                                isLoading = isTrendingLoading,
                                navController = navController,
                                isAppeared = isAppeared
                            )
                        }
                    )
                }
                
                item { 
                    AnimatedSection(
                        delayMillis = 600,
                        content = { DecorativeDivider(isAppeared) }
                    )
                }
                
                item {
                    AnimatedSection(
                        delayMillis = 700,
                        content = {
                            DailyTrailersSection(
                                trailers = dailyTrailers,
                                isLoading = isLoadingTrailers,
                                navController = navController,
                                isAppeared = isAppeared
                            )
                        }
                    )
                }

                item { Spacer(modifier = Modifier.height(90.dp)) }
            }
        }
    }
}

@Composable
private fun RecommendationHeader(isAppeared: Boolean) {
    // Animation de pulse pour l'icône
    val infiniteTransition = rememberInfiniteTransition(label = "headerGlow")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )
    
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            Box(contentAlignment = Alignment.Center) {
                // Glow effect
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .scale(pulseScale)
                        .background(
                            brush = androidx.compose.ui.graphics.Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFFFFD700).copy(alpha = glowAlpha * 0.5f),
                                    Color(0xFFFFD700).copy(alpha = 0f)
                                )
                            ),
                            shape = CircleShape
                        )
                        .blur(8.dp)
                )
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(
                            brush = androidx.compose.ui.graphics.Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFFFFD700).copy(alpha = 0.2f),
                                    Color(0xFFFFD700).copy(alpha = 0.05f)
                                )
                            ),
                            shape = CircleShape
                        )
                        .shadow(6.dp, CircleShape, spotColor = Color(0xFFFFD700).copy(alpha = 0.4f))
                )
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    modifier = Modifier
                        .size(28.dp)
                        .scale(pulseScale),
                    tint = Color(0xFFFFD700)
                )
            }

            Column {
                Text(
                    text = "Recommendations",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
                Text(
                    text = "Discover movies tailored to your mood",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Composable
private fun PersonalizedSection(
    movies: List<Movie>,
    isLoading: Boolean,
    userProfile: tn.esprit.MOVIQ.Models.UserProfile?,
    navController: NavController,
    isAppeared: Boolean
) {
    val infiniteTransition = rememberInfiniteTransition(label = "heartPulse")
    
    val heartScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "heartScale"
    )
    
    val heartGlow by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.7f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "heartGlow"
    )
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 14.dp, end = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                // Glow effect
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .scale(heartScale)
                        .background(
                            brush = androidx.compose.ui.graphics.Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFFFF1744).copy(alpha = heartGlow * 0.5f),
                                    Color(0xFFFF1744).copy(alpha = 0f)
                                )
                            ),
                            shape = CircleShape
                        )
                        .blur(6.dp)
                )
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(
                            brush = androidx.compose.ui.graphics.Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFFFF1744).copy(alpha = 0.3f),
                                    Color(0xFFFF1744).copy(alpha = 0.1f)
                                )
                            ),
                            shape = CircleShape
                        )
                        .shadow(4.dp, CircleShape, spotColor = Color(0xFFFF1744).copy(alpha = 0.4f))
                )
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = null,
                    modifier = Modifier
                        .size(16.dp)
                        .scale(heartScale),
                    tint = Color(0xFFFF1744)
                )
            }

            Text(
                text = "For You",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            userProfile?.favoriteGenres?.take(2)?.let { genres ->
                if (genres.isNotEmpty()) {
                    Text(
                        text = "• ${genres.joinToString(", ")}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White.copy(alpha = 0.6f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.1f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        if (isLoading || movies.isEmpty()) {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(end = 20.dp)
            ) {
                items(3) { EnhancedMovieCardPlaceholder() }
            }
        } else {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(end = 20.dp)
            ) {
                items(movies) { movie ->
                    EnhancedMovieCard(
                        movie = movie,
                        onClick = { navController.navigate("movieDetail/${movie.id}") }
                    )
                }
            }
        }
    }
}

@Composable
private fun DecorativeDivider(isAppeared: Boolean) {
    val density = LocalDensity.current
    val infiniteTransition = rememberInfiniteTransition(label = "dividerPulse")
    
    val arrowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "arrowAlpha"
    )
    
    val arrowOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "arrowOffset"
    )
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 50.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .clip(RoundedCornerShape(1.dp))
                .background(
                    brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.4f),
                            Color.Transparent
                        )
                    )
                )
                .shadow(2.dp, RoundedCornerShape(1.dp), spotColor = Color.White.copy(alpha = 0.3f))
        )

        Box(
            modifier = Modifier
                .size(30.dp)
                .graphicsLayer {
                    translationY = with(density) { arrowOffset.dp.toPx() }
                }
                .background(
                    brush = androidx.compose.ui.graphics.Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.15f),
                            Color.White.copy(alpha = 0.05f)
                        )
                    ),
                    shape = CircleShape
                )
                .shadow(4.dp, CircleShape, spotColor = Color.White.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.ArrowDownward,
                contentDescription = null,
                modifier = Modifier
                    .size(14.dp)
                    .graphicsLayer(alpha = arrowAlpha),
                tint = Color.White
            )
        }
    }
}

@Composable
private fun QuickActionGrid(
    navController: NavController, 
    isAppeared: Boolean
) {
    val gradients = listOf(
        listOf(Color(0xFF6B4CE5), Color(0xFFF24A7B)),
        listOf(Color(0xFF1A7BE5), Color(0xFF0640D4)),
        listOf(Color(0xFFFF8000), Color(0xFFFF2424)),
        listOf(Color(0xFF0FD584), Color(0xFF0F7C5C))
    )
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Row 1
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickActionCard(
                icon = Icons.Default.Psychology,
                title = "Suggestion",
                subtitle = "Personalized movie",
                gradient = gradients[0],
                onClick = { navController.navigate("suggestion") },
                modifier = Modifier.weight(1f)
            )
            QuickActionCard(
                icon = Icons.Default.Chat,
                title = "AI Assistant",
                subtitle = "Personalized advice",
                gradient = gradients[1],
                onClick = { navController.navigate("chatbot") },
                modifier = Modifier.weight(1f)
            )
        }
        
        // Row 2
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickActionCard(
                icon = Icons.Default.PhotoCamera,
                title = "Analysis",
                subtitle = "Image recognition",
                gradient = gradients[2],
                onClick = { navController.navigate("vision") },
                modifier = Modifier.weight(1f)
            )
            QuickActionCard(
                icon = Icons.Default.BarChart,
                title = "Statistics",
                subtitle = "Your trends",
                gradient = gradients[3],
                onClick = { navController.navigate("stats") },
                modifier = Modifier.weight(1f)
            )
        }
        
        // Row 3
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickActionCard(
                icon = Icons.Default.PlaylistPlay,
                title = "Watchlist",
                subtitle = "My playlists",
                gradient = listOf(Color(0xFF9C27B0), Color(0xFF673AB7)),
                onClick = { navController.navigate("watchlist") },
                modifier = Modifier.weight(1f)
            )
            QuickActionCard(
                icon = Icons.Default.Circle,
                title = "AI Roulette",
                subtitle = "Holographic wheel",
                gradient = listOf(Color(0xFF00FFFF), Color(0xFFCC00FF)),
                onClick = { navController.navigate("ai_roulette") },
                modifier = Modifier.weight(1f)
            )
        }
        
        // Row 4
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickActionCard(
                icon = Icons.Default.Public,
                title = "Globe",
                subtitle = "Explore by country",
                gradient = listOf(Color(0xFF00CED1), Color(0xFF1E90FF)),
                onClick = { navController.navigate("globe") },
                modifier = Modifier.weight(1f)
            )
            QuickActionCard(
                icon = Icons.Default.Star,
                title = "Roulette",
                subtitle = "Swipe & discover",
                gradient = listOf(Color(0xFF6B4CE5), Color(0xFF1a1a2e)),
                onClick = { navController.navigate("roulette_entry") },
                modifier = Modifier.weight(1f)
            )
        }
        
        // Row 5
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickActionCard(
                icon = Icons.Default.GraphicEq,
                title = "CineEar",
                subtitle = "Audio Analysis",
                gradient = listOf(Color(0xFF8E2DE2), Color(0xFF4A00E0)),
                onClick = { navController.navigate("cine_ear") },
                modifier = Modifier.weight(1f)
            )
            QuickActionCard(
                icon = Icons.Default.Search,
                title = "Search",
                subtitle = "Advanced search",
                gradient = listOf(Color(0xFF6B4CE5), Color(0xFF9C27B0)),
                onClick = { navController.navigate("advanced_search") },
                modifier = Modifier.weight(1f)
            )
        }
        
        // Row 6 - Followed Actors
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickActionCard(
                icon = Icons.Default.Person,
                title = "Followed Actors",
                subtitle = "My followed actors",
                gradient = listOf(Color(0xFF4DABF7), Color(0xFF2196F3)),
                onClick = { navController.navigate("followedActors") },
                modifier = Modifier.weight(1f)
            )
            // Empty space to maintain grid layout
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun QuickActionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    gradient: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isPressed by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "cardScale"
    )
    
    val elevation by animateDpAsState(
        targetValue = if (isPressed) 4.dp else 12.dp,
        animationSpec = tween(150),
        label = "cardElevation"
    )
    
    // Animation de glow subtile
    val infiniteTransition = rememberInfiniteTransition(label = "glow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )
    
    Box(
        modifier = modifier
            .height(120.dp)
            .scale(scale)
            .shadow(elevation, RoundedCornerShape(16.dp), spotColor = gradient[0].copy(alpha = glowAlpha))
            .clip(RoundedCornerShape(16.dp))
            .background(
                brush = androidx.compose.ui.graphics.Brush.linearGradient(colors = gradient)
            )
            .clickable {
                scope.launch {
                    isPressed = true
                    delay(100)
                    isPressed = false
                    onClick()
                }
            }
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(28.dp),
                tint = Color.White
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            )

            Text(
                text = subtitle,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White.copy(alpha = 0.8f),
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun StatisticsSection(stats: ViewingStatistics, navController: NavController, isAppeared: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.TrendingUp,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = Color(0xFF00BCD4)
                )

                Text(
                    text = "Your Statistics",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            
            // Bouton Voir Plus
            TextButton(
                onClick = { navController.navigate("stats") },
                colors = ButtonDefaults.textButtonColors(
                    contentColor = Color(0xFFAA00FF)
                )
            ) {
                Text(
                    text = "Voir plus",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { navController.navigate("stats") }
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = 0.03f))
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            EnhancedStatCard(
                icon = Icons.Default.Movie,
                label = "Movies",
                value = "${stats.totalMoviesWatched}",
                color = Color(0xFF2196F3),
                accentColor = Color(0xFF00BCD4),
                modifier = Modifier.weight(1f)
            )

            EnhancedStatCard(
                icon = Icons.Default.Star,
                label = "Average",
                value = String.format("%.1f", stats.averageRating),
                color = Color(0xFFFFD700),
                accentColor = Color(0xFFFF9800),
                modifier = Modifier.weight(1f)
            )

            EnhancedStatCard(
                icon = Icons.Default.LocalFireDepartment,
                label = "Streak",
                value = "${stats.streakDays}j",
                color = Color(0xFFFF6F00),
                accentColor = Color(0xFFFF1744),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun StatisticsPlaceholder(navController: NavController, isAppeared: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.TrendingUp,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = Color(0xFF00BCD4)
                )

                Text(
                    text = "Your Statistics",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            
            // Bouton Voir Plus
            TextButton(
                onClick = { navController.navigate("stats") },
                colors = ButtonDefaults.textButtonColors(
                    contentColor = Color(0xFFAA00FF)
                )
            ) {
                Text(
                    text = "Voir plus",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { navController.navigate("stats") }
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = 0.03f))
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            EnhancedStatCard(
                icon = Icons.Default.Movie,
                label = "Movies",
                value = "0",
                color = Color(0xFF2196F3),
                accentColor = Color(0xFF00BCD4),
                modifier = Modifier.weight(1f)
            )

            EnhancedStatCard(
                icon = Icons.Default.Star,
                label = "Average",
                value = "0.0",
                color = Color(0xFFFFD700),
                accentColor = Color(0xFFFF9800),
                modifier = Modifier.weight(1f)
            )

            EnhancedStatCard(
                icon = Icons.Default.LocalFireDepartment,
                label = "Streak",
                value = "0j",
                color = Color(0xFFFF6F00),
                accentColor = Color(0xFFFF1744),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun EnhancedStatCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    color: Color,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    var isAppeared by remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        delay(100)
        isAppeared = true
    }
    
    val scale by animateFloatAsState(
        targetValue = if (isAppeared) 1f else 0.8f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "statCardScale"
    )
    
    val alpha by animateFloatAsState(
        targetValue = if (isAppeared) 1f else 0f,
        animationSpec = tween(400),
        label = "statCardAlpha"
    )
    
    // Animation de glow subtile pour l'icône
    val infiniteTransition = rememberInfiniteTransition(label = "statGlow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "statGlowAlpha"
    )
    
    Column(
        modifier = modifier
            .scale(scale)
            .graphicsLayer(alpha = alpha)
            .clip(RoundedCornerShape(16.dp))
            .background(
                brush = androidx.compose.ui.graphics.Brush.linearGradient(
                    colors = listOf(
                        color.copy(alpha = 0.15f),
                        accentColor.copy(alpha = 0.08f)
                    )
                )
            )
            .border(
                width = 1.5.dp,
                brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                    colors = listOf(
                        color.copy(alpha = 0.4f * glowAlpha),
                        accentColor.copy(alpha = 0.3f * glowAlpha)
                    )
                ),
                shape = RoundedCornerShape(16.dp)
            )
            .shadow(8.dp, RoundedCornerShape(16.dp), spotColor = color.copy(alpha = 0.3f))
            .padding(16.dp),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {

        Box(contentAlignment = Alignment.Center) {
            // Glow effect behind icon
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(
                        color.copy(alpha = 0.2f * glowAlpha),
                        shape = CircleShape
                    )
                    .blur(4.dp)
            )
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(
                        brush = androidx.compose.ui.graphics.Brush.radialGradient(
                            colors = listOf(
                                color.copy(alpha = 0.4f),
                                color.copy(alpha = 0.2f)
                            )
                        ),
                        shape = CircleShape
                    )
                    .shadow(4.dp, CircleShape, spotColor = color.copy(alpha = 0.5f))
            )
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = color
            )
        }

        Text(
            text = label.uppercase(),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White.copy(alpha = 0.6f),
            letterSpacing = 0.5.sp
        )

        Text(
            text = value,
            fontSize = 24.sp,
            fontWeight = FontWeight.Black,
            color = Color.White
        )
    }
}

@Composable
private fun CategoriesSection(isAppeared: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 14.dp, end = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.GridView,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = Color(0xFF9C27B0)
            )

            Text(
                text = "Popular Categories",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(end = 20.dp)
        ) {
            items(listOf("Action", "Comedy", "Drama", "Science Fiction", "Horror", "Animation")) {
                category -> EnhancedCategoryButton(category)
            }
        }
    }
}

@Composable
private fun EnhancedCategoryButton(category: String) {
    var isPressed by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.9f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "categoryButtonScale"
    )
    
    Row(
        modifier = Modifier
            .scale(scale)
            .clip(RoundedCornerShape(14.dp))
            .background(
                brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.15f),
                        Color.White.copy(alpha = 0.08f)
                    )
                )
            )
            .border(
                width = 1.5.dp,
                brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.4f),
                        Color.White.copy(alpha = 0.2f)
                    )
                ),
                shape = RoundedCornerShape(14.dp)
            )
            .shadow(4.dp, RoundedCornerShape(14.dp), spotColor = Color.White.copy(alpha = 0.2f))
            .clickable {
                scope.launch {
                    isPressed = true
                    delay(100)
                    isPressed = false
                }
            }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Icon(
            imageVector = getCategoryIcon(category),
            contentDescription = null,
            modifier = Modifier.size(14.dp),
            tint = Color.White
        )

        Text(
            text = category,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White
        )
    }
}

private fun getCategoryIcon(category: String): androidx.compose.ui.graphics.vector.ImageVector {
    return when (category.lowercase()) {
        "action" -> Icons.Default.FlashOn
        "comedy" -> Icons.Default.SentimentSatisfied
        "drama" -> Icons.Default.Favorite
        "science fiction" -> Icons.Default.Star
        "horror" -> Icons.Default.Dangerous
        "animation" -> Icons.Default.Star
        else -> Icons.Default.Movie
    }
}

@Composable
private fun TrendingSection(
    movies: List<Movie>,
    isLoading: Boolean,
    navController: NavController,
    isAppeared: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 14.dp, end = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(
                            Color(0xFFFF6F00).copy(alpha = 0.2f),
                            shape = CircleShape
                        )
                )
                Icon(
                    imageVector = Icons.Default.LocalFireDepartment,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = Color(0xFFFF6F00)
                )
            }

            Text(
                text = "Trending Now",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        if (isLoading || movies.isEmpty()) {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(end = 20.dp)
            ) { items(3) { EnhancedMovieCardPlaceholder() } }
        } else {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(end = 20.dp)
            ) {
                items(movies) { movie ->
                    EnhancedMovieCard(
                        movie = movie,
                        onClick = {
                            navController.navigate("movieDetail/${movie.id}")
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun EnhancedMovieCard(
    movie: Movie,
    onClick: () -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "movieCardScale"
    )
    
    val elevation by animateDpAsState(
        targetValue = if (isPressed) 8.dp else 20.dp,
        animationSpec = tween(200),
        label = "movieCardElevation"
    )
    
    Column(
        modifier = Modifier
            .width(160.dp)
            .scale(scale)
            .clickable {
                scope.launch {
                    isPressed = true
                    delay(150)
                    isPressed = false
                    onClick()
                }
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .width(160.dp)
                .height(240.dp)
                .clip(RoundedCornerShape(18.dp))
                .shadow(elevation, RoundedCornerShape(18.dp), spotColor = Color(0xFFFFD700).copy(alpha = 0.3f))
        ) {
            if (!movie.posterUrl.isNullOrEmpty()) {
                AsyncImage(
                    model = movie.posterUrl,
                    contentDescription = movie.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Gray.copy(alpha = 0.3f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Movie,
                        contentDescription = null,
                        modifier = Modifier.size(32.dp),
                        tint = Color.White.copy(alpha = 0.3f)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(18.dp)
                    )
            )

            // Rating badge avec effet glassmorphism
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        brush = androidx.compose.ui.graphics.Brush.linearGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.85f),
                                Color.Black.copy(alpha = 0.65f)
                            )
                        )
                    )
                    .border(
                        width = 1.5.dp,
                        brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFFFFD700).copy(alpha = 0.4f),
                                Color(0xFFFFD700).copy(alpha = 0.2f)
                            )
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .shadow(6.dp, RoundedCornerShape(12.dp), spotColor = Color(0xFFFFD700).copy(alpha = 0.3f))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        modifier = Modifier.size(12.dp),
                        tint = Color(0xFFFFD700)
                    )

                    Text(
                        text = String.format("%.1f", movie.rating),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .width(160.dp)
                .padding(horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = movie.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )

            if (!movie.genre.isNullOrEmpty()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    movie.genre.take(2).forEach { genre ->
                        Text(
                            text = genre,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(alpha = 0.8f),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White.copy(alpha = 0.12f))
                                .border(
                                    width = 0.5.dp,
                                    color = Color.White.copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            movie.recommendationReason?.let { reason ->
                Text(
                    text = reason,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color.White.copy(alpha = 0.6f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun EnhancedMovieCardPlaceholder() {
    Column(
        modifier = Modifier.width(160.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .width(160.dp)
                .height(240.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color.Gray.copy(alpha = 0.3f))
                .shadow(12.dp, RoundedCornerShape(18.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Movie,
                contentDescription = null,
                modifier = Modifier.size(40.dp),
                tint = Color.White.copy(alpha = 0.2f)
            )
        }

        Column(
            modifier = Modifier
                .width(160.dp)
                .padding(horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(120.dp)
                    .height(16.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.Gray.copy(alpha = 0.2f))
            )

            Box(
                modifier = Modifier
                    .width(100.dp)
                    .height(12.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.Gray.copy(alpha = 0.15f))
            )
        }
    }
}

@Composable
fun MovieCard(
    movie: Movie,
    onClick: () -> Unit
) {
    EnhancedMovieCard(movie = movie, onClick = onClick)
}

@Composable
private fun DailyTrailersSection(
    trailers: List<tn.esprit.MOVIQ.Models.DailyTrailer>,
    isLoading: Boolean,
    navController: NavController,
    isAppeared: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.PlayCircle,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    tint = Color.White
                )
                Text(
                    text = "Today's Trailers",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        if (isLoading || trailers.isEmpty()) {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(end = 20.dp)
            ) {
                items(3) { TrailerCardPlaceholder() }
            }
        } else {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(end = 20.dp)
            ) {
                items(trailers) { trailer ->
                    TrailerCard(
                        trailer = trailer,
                        onClick = {
                            navController.navigate("movieDetail/${trailer.movieId}")
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun TrailerCard(
    trailer: tn.esprit.MOVIQ.Models.DailyTrailer,
    onClick: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    
    Column(
        modifier = Modifier
            .width(280.dp)
            .clickable(onClick = onClick),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.Black)
        ) {
            if (!trailer.trailerThumbnail.isNullOrEmpty()) {
                AsyncImage(
                    model = trailer.trailerThumbnail,
                    contentDescription = trailer.trailerName,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PlayCircle,
                    contentDescription = "Play",
                    modifier = Modifier.size(48.dp),
                    tint = Color.White
                )
            }
            
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .background(
                        brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.8f)
                            )
                        )
                    )
                    .padding(12.dp)
            ) {
                Column {
                    Text(
                        text = trailer.movieTitle,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1
                    )
                    Text(
                        text = trailer.trailerName,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White.copy(alpha = 0.8f),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun TrailerCardPlaceholder() {
    Box(
        modifier = Modifier
            .width(280.dp)
            .height(160.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Gray.copy(alpha = 0.3f)),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(32.dp),
            color = Color.White.copy(alpha = 0.5f)
        )
    }
}
