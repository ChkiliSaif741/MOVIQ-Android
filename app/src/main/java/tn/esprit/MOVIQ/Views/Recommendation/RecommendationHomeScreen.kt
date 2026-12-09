package tn.esprit.MOVIQ.Views.Recommendation

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
    
    LaunchedEffect(Unit) {
        viewModel.getUserProfile()
        viewModel.getUserTasteProfile()
        viewModel.getViewingStatistics()
        viewModel.getTrendingMovies(timeframe = "week", limit = 5)
    }
    
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // 🎥 Background video (same as iOS)
        val videoUri = Uri.parse("android.resource://tn.esprit.MOVIQ/raw/background_video")
        VideoBackground(videoUri)
        
        // 🌫️ Semi-transparent overlay (same as iOS)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.4f),
                            Color(0xFF6B4CE5).copy(alpha = 0.25f)
                        ),
                        start = androidx.compose.ui.geometry.Offset(0f, 0f),
                        end = androidx.compose.ui.geometry.Offset(1000f, 1000f)
                    )
                )
        )
        
        // Content
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                // Marge en bas dans le contenu (et non sur la liste) : les cartes défilent jusqu'à la barre sans être coupées
                contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 130.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Header
                item {
                    RecommendationHeader()
                }
                
                // Personalized Section
                item {
                    PersonalizedSection(
                        movies = personalizedMovies,
                        isLoading = isPersonalizedLoading,
                        userProfile = userProfile,
                        navController = navController
                    )
                }
                
                // Quick Action Buttons
                item {
                    QuickActionButtons(navController)
                }
                
                // Statistics Section
                item {
                    if (viewingStats != null) {
                        StatisticsSection(stats = viewingStats!!)
                    } else {
                        StatisticsPlaceholder()
                    }
                }
                
                // Categories Section
                item {
                    CategoriesSection()
                }
                
                // Trending Section
                item {
                    TrendingSection(
                        movies = trendingMovies,
                        isLoading = isTrendingLoading,
                        navController = navController
                    )
                }
            }
        }
    }
}

@Composable
private fun RecommendationHeader() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Icon with gradient background
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFFFFD700).copy(alpha = 0.3f),
                                Color(0xFFFF8C00).copy(alpha = 0.2f)
                            )
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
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
    navController: NavController
) {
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
                imageVector = Icons.Default.Favorite,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = Color(0xFFFF1744)
            )
            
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
            
            Spacer(modifier = Modifier.weight(1f))
        }
        
        if (isLoading || movies.isEmpty()) {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(3) {
                    MovieCardPlaceholder()
                }
            }
        } else {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(movies) { movie ->
                    MovieCard(
                        movie = movie,
                        onClick = {
                            // Navigate to movie details
                            navController.navigate("movieDetail/${movie.id}")
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickActionButtons(navController: NavController) {
    val gradients = listOf(
        listOf(Color(0xFF6B4CE5), Color(0xFFF24A7B)),
        listOf(Color(0xFF1A7BE5), Color(0xFF0640D4)),
        listOf(Color(0xFFFF8000), Color(0xFFFF2424)),
        listOf(Color(0xFF0FD584), Color(0xFF0F7C5C))
    )
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Suggestion
            QuickActionCard(
                icon = Icons.Default.Psychology,
                title = "Suggestion",
                subtitle = "Film personnalisé",
                gradient = gradients[0],
                modifier = Modifier.weight(1f),
                onClick = { navController.navigate("suggestion") }
            )
            
            // Chatbot
            QuickActionCard(
                icon = Icons.Default.Chat,
                title = "Assistant IA",
                subtitle = "Conseils personnalisés",
                gradient = gradients[1],
                modifier = Modifier.weight(1f),
                onClick = { navController.navigate("chatbot") }
            )
        }
        
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Vision
            QuickActionCard(
                icon = Icons.Default.PhotoCamera,
                title = "Analyse",
                subtitle = "Reconnaissance d'images",
                gradient = gradients[2],
                modifier = Modifier.weight(1f),
                onClick = { navController.navigate("vision") }
            )
            
            // Stats
            QuickActionCard(
                icon = Icons.Default.BarChart,
                title = "Statistiques",
                subtitle = "Vos tendances",
                gradient = gradients[3],
                modifier = Modifier.weight(1f),
                onClick = { navController.navigate("stats") }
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
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                brush = Brush.linearGradient(
                    colors = gradient
                )
            )
            .clickable(onClick = onClick)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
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
                color = Color.White
            )
            
            Text(
                text = subtitle,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
private fun StatisticsSection(stats: ViewingStatistics) {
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
                modifier = Modifier.size(20.dp),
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
            modifier = Modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            StatCard(
                icon = Icons.Default.Movie,
                label = "Films",
                value = "${stats.totalMoviesWatched}",
                color = Color(0xFF2196F3)
            )
            
            StatCard(
                icon = Icons.Default.Star,
                label = "Moyenne",
                value = String.format("%.1f", stats.averageRating),
                color = Color(0xFFFFD700)
            )
            
            StatCard(
                icon = Icons.Default.LocalFireDepartment,
                label = "Streak",
                value = "${stats.streakDays}j",
                color = Color(0xFFFF6F00)
            )
        }
    }
}

@Composable
private fun StatCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    color: Color
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        color.copy(alpha = 0.15f),
                        color.copy(alpha = 0.08f)
                    )
                )
            )
            .padding(16.dp),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(
                    color = color.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(8.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = color
            )
        }
        
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White.copy(alpha = 0.6f)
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
private fun StatisticsPlaceholder() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.TrendingUp,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = Color(0xFF00BCD4)
            )
            
            Spacer(modifier = Modifier.width(10.dp))
            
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
            StatCard(
                icon = Icons.Default.Movie,
                label = "Films",
                value = "0",
                color = Color(0xFF2196F3)
            )
            
            StatCard(
                icon = Icons.Default.Star,
                label = "Moyenne",
                value = "0.0",
                color = Color(0xFFFFD700)
            )
            
            StatCard(
                icon = Icons.Default.LocalFireDepartment,
                label = "Streak",
                value = "0j",
                color = Color(0xFFFF6F00)
            )
        }
    }
}

@Composable
private fun CategoriesSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.GridView,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = Color(0xFF9C27B0)
            )
            
            Spacer(modifier = Modifier.width(10.dp))
            
            Text(
                text = "Catégories populaires",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
        
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(listOf("Action", "Comédie", "Drame", "Science-fiction", "Horreur", "Animation")) { category ->
                CategoryButton(category)
            }
        }
    }
}

@Composable
private fun CategoryButton(category: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.15f))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = category,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White
        )
    }
}

@Composable
private fun TrendingSection(
    movies: List<Movie>,
    isLoading: Boolean,
    navController: NavController
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.LocalFireDepartment,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = Color(0xFFFF6F00)
            )
            
            Spacer(modifier = Modifier.width(10.dp))
            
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
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(3) {
                    MovieCardPlaceholder()
                }
            }
        } else {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(movies) { movie ->
                    MovieCard(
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
fun MovieCard(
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
                .background(Color.Gray.copy(alpha = 0.3f))
        ) {
            if (!movie.posterUrl.isNullOrEmpty()) {
                AsyncImage(
                    model = movie.posterUrl,
                    contentDescription = movie.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Movie,
                    contentDescription = null,
                    modifier = Modifier
                        .size(32.dp)
                        .align(Alignment.Center),
                    tint = Color.White.copy(alpha = 0.3f)
                )
            }
            
            // Rating Badge
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Black.copy(alpha = 0.7f))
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
        
        Text(
            text = movie.title,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.width(160.dp)
        )
        
        if (movie.genre.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .width(160.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                movie.genre.take(2).forEach { genre ->
                    Text(
                        text = genre,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White.copy(alpha = 0.8f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color.White.copy(alpha = 0.12f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MovieCardPlaceholder() {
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
                .background(Color.Gray.copy(alpha = 0.2f))
        )
        
        Box(
            modifier = Modifier
                .width(160.dp)
                .height(16.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color.Gray.copy(alpha = 0.2f))
        )
    }
}
