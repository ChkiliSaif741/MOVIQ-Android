package tn.esprit.MOVIQ.Views.Recommendation

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import tn.esprit.MOVIQ.Models.Movie
import tn.esprit.MOVIQ.Models.ViewingStatistics
import tn.esprit.MOVIQ.ModelViews.Recommendation.RecommendationViewModel
import tn.esprit.MOVIQ.Views.VideoBackground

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
        viewModel.getTrendingMovies(timeframe = "week", limit = 5)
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
    modifier = Modifier
        .fillMaxSize(),
    verticalArrangement = Arrangement.spacedBy(24.dp)
)
 {

                item {
                    PersonalizedSection(
                        movies = personalizedMovies,
                        isLoading = isPersonalizedLoading,
                        userProfile = userProfile,
                        navController = navController,
                        isAppeared = isAppeared
                    )
                }

                item { DecorativeDivider(isAppeared) }

                item { QuickActionGrid(navController, isAppeared) }

                item {
                    if (viewingStats != null)
                        StatisticsSection(viewingStats!!, isAppeared)
                    else
                        StatisticsPlaceholder(isAppeared)
                }

                item { CategoriesSection(isAppeared) }

                item {
                    TrendingSection(
                        movies = trendingMovies,
                        isLoading = isTrendingLoading,
                        navController = navController,
                        isAppeared = isAppeared
                    )
                }
                
                item { DecorativeDivider(isAppeared) }
                
                item {
                    DailyTrailersSection(
                        trailers = dailyTrailers,
                        isLoading = isLoadingTrailers,
                        navController = navController,
                        isAppeared = isAppeared
                    )
                }

                item { Spacer(modifier = Modifier.height(90.dp)) }
            }
        }
    }
}

@Composable
private fun RecommendationHeader(isAppeared: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            // ❌ removed gradient overlay
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(
                            Color(0xFFFFD700).copy(alpha = 0.1f),
                            shape = CircleShape
                        )
                )
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    modifier = Modifier.size(28.dp),
                    tint = Color(0xFFFFD700)
                )
            }

            Column {
                Text(
                    text = "Recommandations",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
                Text(
                    text = "Découvrez des films adaptés à votre humeur",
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
                            Color(0xFFFF1744).copy(alpha = 0.2f),
                            shape = CircleShape
                        )
                )
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = Color(0xFFFF1744)
                )
            }

            Text(
                text = "Pour vous",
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
                .background(Color.White.copy(alpha = 0.3f))
        )

        Box(
            modifier = Modifier
                .size(30.dp)
                .background(
                    Color.White.copy(alpha = 0.1f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.ArrowDownward,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = Color.White.copy(alpha = 0.5f)
            )
        }
    }
}

@Composable
private fun QuickActionGrid(navController: NavController, isAppeared: Boolean) {
    val gradients = listOf(
        listOf(Color(0xFF6B4CE5), Color(0xFFF24A7B)),
        listOf(Color(0xFF1A7BE5), Color(0xFF0640D4)),
        listOf(Color(0xFFFF8000), Color(0xFFFF2424)),
        listOf(Color(0xFF0FD584), Color(0xFF0F7C5C))
    )
    
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp)
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        item {
            QuickActionCard(
                icon = Icons.Default.Psychology,
                title = "Suggestion",
                subtitle = "Film personnalisé",
                gradient = gradients[0],
                onClick = { navController.navigate("suggestion") }
            )
        }

        item {
            QuickActionCard(
                icon = Icons.Default.Chat,
                title = "Assistant IA",
                subtitle = "Conseils personnalisés",
                gradient = gradients[1],
                onClick = { navController.navigate("chatbot") }
            )
        }

        item {
            QuickActionCard(
                icon = Icons.Default.PhotoCamera,
                title = "Analyse",
                subtitle = "Reconnaissance d'images",
                gradient = gradients[2],
                onClick = { navController.navigate("vision") }
            )
        }

        item {
            QuickActionCard(
                icon = Icons.Default.BarChart,
                title = "Statistiques",
                subtitle = "Vos tendances",
                gradient = gradients[3],
                onClick = { navController.navigate("stats") }
            )
        }
        
        item {
            QuickActionCard(
                icon = Icons.Default.PlaylistPlay,
                title = "Watchlist",
                subtitle = "Mes playlists",
                gradient = listOf(Color(0xFF9C27B0), Color(0xFF673AB7)),
                onClick = { navController.navigate("watchlist") }
            )
        }
        
        item {
            QuickActionCard(
                icon = Icons.Default.Star,
                title = "Roulette",
                subtitle = "Swipe & découvre",
                gradient = listOf(Color(0xFF6B4CE5), Color(0xFF1a1a2e)),
                onClick = { navController.navigate("roulette_entry") }
            )
        }
        
        item {
            QuickActionCard(
                icon = Icons.Default.Public,
                title = "Globe",
                subtitle = "Explore par pays",
                gradient = listOf(Color(0xFF00CED1), Color(0xFF1E90FF)),
                onClick = { navController.navigate("globe") }
            )
        }
    }
}

@Composable
private fun QuickActionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    gradient: List<Color>,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                brush = androidx.compose.ui.graphics.Brush.linearGradient(colors = gradient)
            )
            .clickable(onClick = onClick)
            .padding(16.dp),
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
                modifier = Modifier.size(32.dp),
                tint = Color.White
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            )

            Text(
                text = subtitle,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White.copy(alpha = 0.8f),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun StatisticsSection(stats: ViewingStatistics, isAppeared: Boolean) {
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
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.TrendingUp,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = Color(0xFF00BCD4)
            )

            Text(
                text = "Vos statistiques",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            EnhancedStatCard(
                icon = Icons.Default.Movie,
                label = "Films",
                value = "${stats.totalMoviesWatched}",
                color = Color(0xFF2196F3),
                accentColor = Color(0xFF00BCD4),
                modifier = Modifier.weight(1f)
            )

            EnhancedStatCard(
                icon = Icons.Default.Star,
                label = "Moyenne",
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
private fun StatisticsPlaceholder(isAppeared: Boolean) {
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
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.TrendingUp,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = Color(0xFF00BCD4)
            )

            Text(
                text = "Vos statistiques",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            EnhancedStatCard(
                icon = Icons.Default.Movie,
                label = "Films",
                value = "0",
                color = Color(0xFF2196F3),
                accentColor = Color(0xFF00BCD4),
                modifier = Modifier.weight(1f)
            )

            EnhancedStatCard(
                icon = Icons.Default.Star,
                label = "Moyenne",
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
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                color.copy(alpha = 0.1f)
            )
            .border(
                width = 1.dp,
                color = color.copy(alpha = 0.2f),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(16.dp),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {

        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(
                        color.copy(alpha = 0.3f),
                        shape = CircleShape
                    )
            )
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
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
                text = "Catégories populaires",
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
            items(listOf("Action", "Comédie", "Drame", "Science-fiction", "Horreur", "Animation")) {
                category -> EnhancedCategoryButton(category)
            }
        }
    }
}

@Composable
private fun EnhancedCategoryButton(category: String) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.1f))
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.2f),
                shape = RoundedCornerShape(14.dp)
            )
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
        "comédie" -> Icons.Default.SentimentSatisfied
        "drame" -> Icons.Default.Favorite
        "science-fiction" -> Icons.Default.Star
        "horreur" -> Icons.Default.Dangerous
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
                text = "Tendances actuelles",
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
    Column(
        modifier = Modifier
            .width(160.dp)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .width(160.dp)
                .height(240.dp)
                .clip(RoundedCornerShape(18.dp))
                .shadow(16.dp, RoundedCornerShape(18.dp))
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

            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.Black.copy(alpha = 0.7f))
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        modifier = Modifier.size(10.dp),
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
                    text = "Bande-annonces du jour",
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
