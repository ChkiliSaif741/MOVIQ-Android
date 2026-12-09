package tn.esprit.MOVIQ.Views.Recommendation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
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
import kotlin.math.roundToInt
import androidx.navigation.NavController
import coil.compose.AsyncImage
import tn.esprit.MOVIQ.Models.Movie
import tn.esprit.MOVIQ.Models.QuickSuggestion
import tn.esprit.MOVIQ.ModelViews.Recommendation.RecommendationViewModel
import tn.esprit.MOVIQ.Views.Components.AuroraBackground
import tn.esprit.MOVIQ.Views.Components.NebulaButton

@Composable
fun SuggestionScreen(
    navController: NavController,
    viewModel: RecommendationViewModel
) {
    var selectedDuration by remember { mutableStateOf(120f) } // Default 2h in minutes
    
    val recommendations by viewModel.recommendations.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val selectedMoods by viewModel.selectedMoods.collectAsState()
    val currentSuggestion by viewModel.currentSuggestion.collectAsState()
    
    val suggestionHistory by viewModel.suggestionHistory.collectAsState()
    
    // Show error message if any
    if (!errorMessage.isNullOrEmpty()) {
        LaunchedEffect(errorMessage) {
            println("❌ Error: $errorMessage")
        }
    }
    
    // Load suggestion history on first load
    LaunchedEffect(Unit) {
        viewModel.getSuggestionHistory(4)
    }
    
    // Load similar movies when suggestion changes (after button click)
    LaunchedEffect(recommendations) {
        if (recommendations.isNotEmpty()) {
            val movieId = recommendations[0].id
            viewModel.getSimilarMovies(movieId, 3)
            viewModel.getSuggestionHistory(4)
        }
    }
    
    // Collect similar movies from StateFlow
    val similarMovies by if (recommendations.isNotEmpty()) {
        viewModel.getSimilarMovies(recommendations[0].id, 3).collectAsState()
    } else {
        remember { mutableStateOf<List<Movie>>(emptyList()) }
    }
    
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // 🌈 Animated background
        AuroraBackground()

        
        // Content
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Header
                item {
                    SuggestionHeader(navController)
                }
                
                // Mood Selection
                item {
                    MoodSelector(
                        selectedMoods = selectedMoods,
                        onMoodToggle = { viewModel.toggleMood(it) }
                    )
                }
                
                // Error message if no mood selected
                if (selectedMoods.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFFF6B6B).copy(alpha = 0.2f))
                                .padding(16.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                    tint = Color(0xFFFF6B6B)
                                )
                                Text(
                                    text = "Please select at least one mood",
                                    fontSize = 14.sp,
                                    color = Color(0xFFFF6B6B),
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
                
                // Duration Selection
                item {
                    DurationSelector(
                        selectedDuration = selectedDuration,
                        onDurationSelected = { selectedDuration = it }
                    )
                }
                
                // Get Suggestion Button
                item {
                    NebulaButton(
                        text = "Get Suggestion",
                        onClick = {
                            viewModel.getQuickSuggestion(
                                availableTime = selectedDuration.toInt()
                            )
                        },
                        enabled = !isLoading && selectedMoods.isNotEmpty(),
                        isLoading = isLoading,
                        modifier = Modifier.padding(horizontal = 20.dp) // même marge que le reste de l'écran
                    )
                }
            
            // Suggestion Result - Top Suggestion For You
            if (currentSuggestion != null) {
                item {
                    TopSuggestionForYou(
                        movie = currentSuggestion!!.movie,
                        reason = currentSuggestion!!.reason,
                        matchPercentage = currentSuggestion!!.matchPercentage,
                        navController = navController,
                        httpClient = tn.esprit.MOVIQ.utils.KtorConfig.client
                    )
                }
            } else if (recommendations.isNotEmpty()) {
                item {
                    TopSuggestionForYou(
                        movie = recommendations[0],
                        navController = navController,
                        httpClient = tn.esprit.MOVIQ.utils.KtorConfig.client
                    )
                }
            }
            
            // More Like This Section
            if (similarMovies.isNotEmpty()) {
                item {
                    MoreLikeThisSection(
                        movies = similarMovies,
                        navController = navController
                    )
                }
            }
            
            // Suggestion History Section
            item {
                SuggestionHistorySection(
                    movies = suggestionHistory,
                    navController = navController
                )
            }
            }
        }
    }
}

@Composable
private fun SuggestionHeader(navController: NavController) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        IconButton(
            onClick = { navController.popBackStack() },
            modifier = Modifier.size(40.dp)
        ) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Back",
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
        
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Suggestion",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = "Personalized movie",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White.copy(alpha = 0.7f)
            )
        }
        
        // 📊 Stats Button
        IconButton(
            onClick = { navController.navigate("stats") },
            modifier = Modifier.size(40.dp)
        ) {
            Icon(
                imageVector = Icons.Default.BarChart,
                contentDescription = "Statistics",
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
private fun MoodSelector(
    selectedMoods: Set<String>,
    onMoodToggle: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Text(
            text = "What's your mood?",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        
        val moods = listOf(
            "Happy", "Sad", "Excited", "Bored", 
            "Relaxed", "Stressed", "Angry", "Romantic", 
            "Lonely", "Tired"
        )
        
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            moods.chunked(2).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    row.forEach { moodLabel ->
                        MoodChip(
                            label = moodLabel,
                            isSelected = selectedMoods.contains(moodLabel),
                            onClick = { onMoodToggle(moodLabel) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    // Add empty space if row has only 1 item
                    if (row.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun MoodChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (isSelected)
                    Color(0xFF6B4CE5)
                else
                    Color.White.copy(alpha = 0.1f)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White
        )
    }
}

@Composable
private fun DurationSelector(
    selectedDuration: Float,
    onDurationSelected: (Float) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Available time",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            
            Text(
                text = formatDuration(selectedDuration.toInt()),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF00BCD4)
            )
        }
        
        Slider(
            value = selectedDuration,
            onValueChange = onDurationSelected,
            valueRange = 30f..240f,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = Color(0xFF00BCD4),
                inactiveTrackColor = Color.White.copy(alpha = 0.2f)
            )
        )
        
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "30m",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White.copy(alpha = 0.6f)
            )
            
            Text(
                text = "4h",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White.copy(alpha = 0.6f)
            )
        }
    }
}

private fun formatDuration(minutes: Int): String {
    return when {
        minutes < 60 -> "${minutes}m"
        else -> "${minutes / 60}h"
    }
}

@Composable
private fun TopSuggestionForYou(
    movie: Movie,
    reason: String? = null,
    matchPercentage: Int? = null,
    navController: NavController,
    httpClient: io.ktor.client.HttpClient = tn.esprit.MOVIQ.utils.KtorConfig.client
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val tokenManager = remember { tn.esprit.MOVIQ.utils.TokenManager(context) }
    val factory = tn.esprit.MOVIQ.utils.ViewModelFactory(httpClient, tokenManager)
    val watchlistViewModel: tn.esprit.MOVIQ.ModelViews.Recommendation.WatchlistViewModel = androidx.lifecycle.viewmodel.compose.viewModel(factory = factory)
    var showAddToWatchlistDialog by remember { mutableStateOf(false) }
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Text(
            text = "Top Suggestion For You",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        // Reason Text (if available)
        if (reason != null) {
            Text(
                text = reason,
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.8f),
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }
        
        // Movie Poster
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .clip(RoundedCornerShape(16.dp))
                .clickable { navController.navigate("movieDetail/${movie.id}") }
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
                        modifier = Modifier.size(64.dp),
                        tint = Color.White.copy(alpha = 0.3f)
                    )
                }
            }
            
            // Add to Watchlist Button
            IconButton(
                onClick = {
                    watchlistViewModel.loadWatchlists()
                    showAddToWatchlistDialog = true
                },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add to Watchlist",
                    tint = Color.White
                )
            }
        }
        
        // Add to Watchlist Dialog
        if (showAddToWatchlistDialog) {
            AddToWatchlistDialog(
                movie = movie,
                watchlistViewModel = watchlistViewModel,
                onDismiss = { showAddToWatchlistDialog = false }
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Movie Title
        Text(
            text = movie.title,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Rating, Duration, Match
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Rating
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = Color(0xFFFFD700)
                )
                Text(
                    text = String.format("%.1f", movie.rating),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            
            // Duration
            Text(
                text = "• ${movie.duration}m",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White.copy(alpha = 0.7f)
            )
            
            Spacer(modifier = Modifier.weight(1f))
            
            // Match percentage
            if (matchPercentage != null) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF6B4CE5).copy(alpha = 0.3f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "$matchPercentage% Match",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF6B4CE5)
                    )
                }
            } else {
                 // Placeholder if no match percentage provided (legacy)
                 Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF6B4CE5).copy(alpha = 0.3f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                     Text(
                        text = "90% Match",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF6B4CE5)
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        // Genres
        if (movie.genre.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                movie.genre.take(3).forEach { genre ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color.White.copy(alpha = 0.15f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = genre,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MoreLikeThisSection(
    movies: List<Movie>,
    navController: NavController
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Text(
            text = "More Like This",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            movies.forEach { movie ->
                Column(
                    modifier = Modifier
                        .width(130.dp)
                        .clickable { navController.navigate("movieDetail/${movie.id}") }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                            .clip(RoundedCornerShape(12.dp))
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
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = movie.title,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            modifier = Modifier.size(12.dp),
                            tint = Color(0xFFFFD700)
                        )
                        Text(
                            text = String.format("%.1f", movie.rating),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "• ${movie.duration}m",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SuggestionHistorySection(
    movies: List<Movie>,
    navController: NavController
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Text(
            text = "Suggestion history",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        if (movies.isEmpty()) {
            // Placeholder when no history
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                repeat(4) {
                    Box(
                        modifier = Modifier
                            .width(110.dp)
                            .height(160.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Gray.copy(alpha = 0.2f)),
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
            }
        } else {
            // Real history movies
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                movies.forEach { movie ->
                    Column(
                        modifier = Modifier
                            .width(110.dp)
                            .clickable { navController.navigate("movieDetail/${movie.id}") }
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(12.dp))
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
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Text(
                            text = movie.title,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AddToWatchlistDialog(
    movie: Movie,
    watchlistViewModel: tn.esprit.MOVIQ.ModelViews.Recommendation.WatchlistViewModel,
    onDismiss: () -> Unit
) {
    val watchlists by watchlistViewModel.watchlists.collectAsState()
    val isLoading by watchlistViewModel.isLoading.collectAsState()
    var showCreateNewDialog by remember { mutableStateOf(false) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add to playlist", color = Color.White) },
        text = {
            if (isLoading) {
                CircularProgressIndicator(color = Color(0xFF6B4CE5))
            } else if (watchlists.isEmpty()) {
                Column {
                    Text("No playlist available", color = Color.White)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Create a new playlist", color = Color.White.copy(alpha = 0.7f))
                }
            } else {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 400.dp)
                ) {
                    item {
                        Button(
                            onClick = {
                                showCreateNewDialog = true
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF6B4CE5)
                            )
                        ) {
                            Text("Create a new playlist")
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    
                    items(watchlists) { watchlist ->
                        val isMovieInWatchlist = watchlist.movies.any { it.movieId == movie.id }
                        
                        println("🎬 Watchlist item: id=${watchlist.id}, name=${watchlist.name}")
                        
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable {
                                    println("✅ Clicked on watchlist: id=${watchlist.id}, name=${watchlist.name}")
                                    if (!isMovieInWatchlist) {
                                        watchlistViewModel.addMovieToWatchlist(
                                            movieId = movie.id,
                                            watchlistId = watchlist.id
                                        )
                                    }
                                    onDismiss()
                                },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isMovieInWatchlist) 
                                    Color.Green.copy(alpha = 0.2f) 
                                else 
                                    Color.White.copy(alpha = 0.05f)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = watchlist.name,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (!watchlist.description.isNullOrEmpty()) {
                                        Text(
                                            text = watchlist.description ?: "",
                                            color = Color.White.copy(alpha = 0.7f),
                                            fontSize = 12.sp
                                        )
                                    }
                                    Text(
                                        text = "${watchlist.movies.size} film${if (watchlist.movies.size > 1) "s" else ""}",
                                        color = Color.White.copy(alpha = 0.5f),
                                        fontSize = 12.sp
                                    )
                                }
                                
                                if (isMovieInWatchlist) {
                                    Icon(
                                        Icons.Default.CheckCircle,
                                        "Already in watchlist",
                                        tint = Color.Green
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = Color.White)
            }
        },
        containerColor = Color(0xFF1A1A2E),
        titleContentColor = Color.White,
        textContentColor = Color.White
    )
    
    if (showCreateNewDialog) {
        CreateNewWatchlistForMovieDialog(
            movie = movie,
            watchlistViewModel = watchlistViewModel,
            onDismiss = { 
                showCreateNewDialog = false
                onDismiss()
            }
        )
    }
}

@Composable
private fun CreateNewWatchlistForMovieDialog(
    movie: Movie,
    watchlistViewModel: tn.esprit.MOVIQ.ModelViews.Recommendation.WatchlistViewModel,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var isCreating by remember { mutableStateOf(false) }
    
    AlertDialog(
        onDismissRequest = { if (!isCreating) onDismiss() },
        title = { Text("Nouvelle playlist", color = Color.White) },
        text = {
            if (isCreating) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color(0xFF6B4CE5))
                }
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Playlist name") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF6B4CE5),
                            unfocusedBorderColor = Color.White.copy(alpha = 0.5f)
                        )
                    )
                    
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Description (optionnel)") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF6B4CE5),
                            unfocusedBorderColor = Color.White.copy(alpha = 0.5f)
                        )
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotEmpty() && !isCreating) {
                        isCreating = true
                        watchlistViewModel.createWatchlist(
                            name = name,
                            description = if (description.isEmpty()) null else description
                        )
                        // Add movie to the newly created watchlist
                        watchlistViewModel.addMovieToWatchlist(
                            movieId = movie.id,
                            watchlistId = null,
                            watchlistName = name
                        )
                        onDismiss()
                    }
                },
                enabled = name.isNotEmpty() && !isCreating,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF6B4CE5),
                    disabledContainerColor = Color(0xFF6B4CE5).copy(alpha = 0.5f)
                )
            ) {
                Text("Create and add")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isCreating
            ) {
                Text("Annuler", color = Color.White)
            }
        },
        containerColor = Color(0xFF1A1A2E),
        titleContentColor = Color.White,
        textContentColor = Color.White
    )
}
