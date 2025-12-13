package tn.esprit.MOVIQ.Views.Recommendation

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import tn.esprit.MOVIQ.Models.CastMember
import tn.esprit.MOVIQ.Models.Movie
import tn.esprit.MOVIQ.ModelViews.Recommendation.RecommendationViewModel
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.Tracks
import io.ktor.client.call.body
import io.ktor.client.request.get
import org.json.JSONObject
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.platform.LocalLifecycleOwner
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

@Composable
fun MovieDetailScreen(
    navController: NavController,
    movieId: String,
    viewModel: RecommendationViewModel,
    httpClient: io.ktor.client.HttpClient = tn.esprit.MOVIQ.utils.KtorConfig.client,
    onChatClick: (String, String) -> Unit = { _, _ -> } // Default empty lambda
) {
    android.util.Log.d("MovieDetailScreen", "🎬 MovieDetailScreen opened with movieId: $movieId")
    
    var selectedTab by remember { mutableStateOf("synopsis") }
    var isFavorite by remember { mutableStateOf(false) }
    var showAddToWatchlistDialog by remember { mutableStateOf(false) }
    val movieDetailsFlow = remember(movieId) { 
        android.util.Log.d("MovieDetailScreen", "🔄 Getting movie details for ID: $movieId")
        viewModel.getMovieDetails(movieId) 
    }
    val movieDetails by movieDetailsFlow.collectAsState()
    
    LaunchedEffect(movieDetails) {
        if (movieDetails != null) {
            android.util.Log.d("MovieDetailScreen", "✅ Movie details loaded: ${movieDetails?.title}")
        } else {
            android.util.Log.d("MovieDetailScreen", "⏳ Movie details still loading...")
        }
    }
    val similarMoviesFlow = remember(movieId) { viewModel.getSimilarMovies(movieId) }
    val similarMovies by similarMoviesFlow.collectAsState()
    
    // Watch providers state
    var watchProviders by remember { mutableStateOf<tn.esprit.MOVIQ.Models.WatchProvidersResponse?>(null) }
    var isLoadingProviders by remember { mutableStateOf(false) }
    var hasError by remember { mutableStateOf(false) }
    
    // Rotten Tomatoes reviews state
    var rottenTomatoesData by remember { mutableStateOf<tn.esprit.MOVIQ.Models.RottenTomatoesData?>(null) }
    var isLoadingRottenTomatoes by remember { mutableStateOf(false) }
    var rottenTomatoesError by remember { mutableStateOf<String?>(null) }
    
    // Movie videos/trailers state
    var movieVideos by remember { mutableStateOf<tn.esprit.MOVIQ.Models.MovieVideosResponse?>(null) }
    var isLoadingVideos by remember { mutableStateOf(false) }
    
    // Load watch providers when movie ID changes
    LaunchedEffect(movieId) {
        isLoadingProviders = true
        hasError = false
        watchProviders = null
        try {
            val service = tn.esprit.MOVIQ.services.RecommendationService(httpClient)
            val result = service.getWatchProviders(movieId)
            watchProviders = result
            android.util.Log.d("MovieDetailScreen", "🎬 Loaded watch providers: ${result?.flatrate?.size} flatrate, ${result?.rent?.size} rent, ${result?.buy?.size} buy")
            if (watchProviders == null) {
                hasError = false  // Not an error, just no data
            }
        } catch (e: Exception) {
            android.util.Log.e("MovieDetailScreen", "❌ Error loading watch providers: ${e.message}", e)
            hasError = true
        } finally {
            isLoadingProviders = false
        }
    }
    
    // Load movie videos when movie details are loaded
    LaunchedEffect(movieId) {
        if (movieVideos == null && !isLoadingVideos) {
            isLoadingVideos = true
            try {
                val service = tn.esprit.MOVIQ.services.RecommendationService(httpClient)
                val result = service.getMovieVideos(movieId)
                movieVideos = result
                android.util.Log.d("MovieDetailScreen", "✅ Loaded videos: ${result?.videos?.size} videos, mainTrailer=${result?.mainTrailer != null}")
            } catch (e: Exception) {
                android.util.Log.e("MovieDetailScreen", "❌ Error loading videos: ${e.message}", e)
            } finally {
                isLoadingVideos = false
            }
        }
    }
    
    // Load Rotten Tomatoes reviews when Reviews tab is selected or when movie details are loaded
    LaunchedEffect(selectedTab, movieDetails) {
        if (selectedTab == "reviews" && movieDetails != null && rottenTomatoesData == null && !isLoadingRottenTomatoes) {
            isLoadingRottenTomatoes = true
            rottenTomatoesError = null
            try {
                val service = tn.esprit.MOVIQ.services.RecommendationService(httpClient)
                val year = movieDetails!!.releaseDate?.take(4)?.toIntOrNull()
                val result = service.getRottenTomatoesReviews(movieDetails!!.title, year)
                rottenTomatoesData = result
                android.util.Log.d("MovieDetailScreen", "✅ Loaded RT reviews: Critics=${result?.rottenTomatoesScore}%, Audience=${result?.audienceScore}%")
            } catch (e: Exception) {
                android.util.Log.e("MovieDetailScreen", "❌ Error loading RT reviews: ${e.message}", e)
                rottenTomatoesError = "Unable to load Rotten Tomatoes reviews"
            } finally {
                isLoadingRottenTomatoes = false
            }
        }
    }
    
    val context = LocalContext.current
    val tokenManager = remember { tn.esprit.MOVIQ.utils.TokenManager(context) }
    val factory = tn.esprit.MOVIQ.utils.ViewModelFactory(httpClient, tokenManager)
    val watchlistViewModel: tn.esprit.MOVIQ.ModelViews.Recommendation.WatchlistViewModel = androidx.lifecycle.viewmodel.compose.viewModel(factory = factory)
    
    // Check if movie details are loading or failed
    var isLoadingMovieDetails by remember { mutableStateOf(true) }
    var movieDetailsError by remember { mutableStateOf<String?>(null) }
    
    // Update loading state when movieDetails changes
    LaunchedEffect(movieDetails) {
        if (movieDetails != null) {
            isLoadingMovieDetails = false
            movieDetailsError = null
        }
    }
    
    // Check for timeout after initial load
    LaunchedEffect(movieId) {
        isLoadingMovieDetails = true
        movieDetailsError = null
        // Wait a bit to see if details load
        kotlinx.coroutines.delay(3000)
        if (movieDetails == null) {
            movieDetailsError = "Unable to load movie details"
            isLoadingMovieDetails = false
        }
    }
    
    // Show loading state
    if (isLoadingMovieDetails && movieDetails == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF1a1a2e)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(48.dp),
                    color = Color(0xFF6366F1),
                    strokeWidth = 4.dp
                )
                Text(
                    text = "Loading details...",
                    fontSize = 16.sp,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }
        return
    }
    
    // Show error state
    if (movieDetailsError != null && movieDetails == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF1a1a2e)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ErrorOutline,
                    contentDescription = "Error",
                    modifier = Modifier.size(64.dp),
                    tint = Color(0xFFFF6B6B)
                )
                Text(
                    text = movieDetailsError ?: "Error",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Unable to load movie details",
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { navController.popBackStack() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF6366F1)
                    )
                ) {
                    Text("Back", color = Color.White)
                }
            }
        }
        return
    }
    
    if (movieDetails != null) {
        val movie = movieDetails!!
        
        // Parse dominant color from hex string
        val dominantColor = try {
            if (!movie.dominantColor.isNullOrEmpty()) {
                Color(android.graphics.Color.parseColor(movie.dominantColor))
            } else {
                Color(0xFF1a1a2e)
            }
        } catch (e: Exception) {
            Color(0xFF1a1a2e)
        }
        
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            dominantColor,
                            Color.Black
                        )
                    )
                )
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
            ) {
                // Header with backdrop
                item {
                    MovieDetailHeader(
                        movie = movie,
                        navController = navController
                    )
                }
                
                // Title and rating
                item {
                    MovieTitleSection(movie)
                }
                
                // Action buttons
                item {
                    ActionButtons(
                        isFavorite = isFavorite,
                        onFavoriteClick = { isFavorite = !isFavorite },
                        onWatchlistClick = {
                            watchlistViewModel.loadWatchlists()
                            showAddToWatchlistDialog = true
                        },
                        onChatClick = {
                            onChatClick(movie.id, movie.title)
                        },
                        onExploreUniverseClick = {
                            // Navigate to cinematic universe to find cousins
                            try {
                                val route = "cinematic_universe/cousins/${movie.id}"
                                android.util.Log.d("MovieDetailScreen", "🌌 Navigating to $route")
                                
                                navController.navigate(route) {
                                    launchSingleTop = true
                                }
                            } catch (e: Exception) {
                                android.util.Log.e("MovieDetailScreen", "❌ Navigation error: ${e.message}")
                                android.util.Log.e("MovieDetailScreen", "❌ Stack trace: ${e.stackTraceToString()}")
                                e.printStackTrace()
                            }
                        }
                    )
                }
                
                // Tabs
                item {
                    TabSelector(
                        selectedTab = selectedTab,
                        onTabSelected = { selectedTab = it }
                    )
                }
                
                // Tab content
                when (selectedTab) {
                    "synopsis" -> {
                        item {
                            SynopsisTab(movie, navController, movieVideos)
                        }
                    }
                    "details" -> {
                        item {
                            DetailsTab(movie)
                        }
                    }
                    "cast" -> {
                        item {
                            CastTab(movie, navController)
                        }
                    }
                    "watch" -> {
                        item {
                            WatchTab(
                                watchProviders = watchProviders,
                                isLoading = isLoadingProviders,
                                hasError = hasError
                            )
                        }
                    }
                    "reviews" -> {
                        item {
                            ReviewsTab(
                                rottenTomatoesData = rottenTomatoesData,
                                isLoading = isLoadingRottenTomatoes,
                                hasError = rottenTomatoesError != null
                            )
                        }
                    }
                    "similares" -> {
                        item {
                            SimilaresTab(
                                movies = similarMovies,
                                navController = navController
                            )
                        }
                    }
                }
            }
        }
    } else {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF1a1a2e),
                            Color.Black
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = Color(0xFF6B4CE5))
        }
    }
    
    if (showAddToWatchlistDialog && movieDetails != null) {
        AddToWatchlistDialog(
            movie = movieDetails!!,
            watchlistViewModel = watchlistViewModel,
            onDismiss = { showAddToWatchlistDialog = false }
        )
    }
}

@Composable
private fun CastPreviewItem(
    member: CastMember,
    navController: NavController
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .width(100.dp)
            .clickable {
                val profilePath = member.profilePath ?: ""
                val encodedName = java.net.URLEncoder.encode(member.name, "UTF-8")
                val encodedCharacter = java.net.URLEncoder.encode(member.character, "UTF-8")
                val encodedProfilePath = java.net.URLEncoder.encode(profilePath, "UTF-8")
                navController.navigate(
                    "actorDetail/${member.id}/$encodedName/$encodedCharacter/$encodedProfilePath"
                )
            }
    ) {
        if (!member.profileUrl.isNullOrEmpty()) {
            AsyncImage(
                model = member.profileUrl,
                contentDescription = member.name,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(member.backgroundColor.toLong(16) or 0xFF000000L).copy(alpha = 0.4f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = member.initials,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        Text(
            text = member.name,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 1
        )
        Text(
            text = member.character,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White.copy(alpha = 0.6f),
            maxLines = 1
        )
    }
}

@Composable
private fun MovieDetailHeader(
    movie: Movie,
    navController: NavController
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp)
    ) {
        // Backdrop
        if (!movie.backdropUrl.isNullOrEmpty()) {
            AsyncImage(
                model = movie.backdropUrl,
                contentDescription = movie.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else if (!movie.posterUrl.isNullOrEmpty()) {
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
        
        // Gradient overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.3f),
                            Color.Black.copy(alpha = 0.7f)
                        )
                    )
                )
        )
        
        // Back button
        IconButton(
            onClick = { navController.popBackStack() },
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp)
                .size(40.dp)
                .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
        ) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Back",
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
        
        // Poster at bottom
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (!movie.posterUrl.isNullOrEmpty()) {
                AsyncImage(
                    model = movie.posterUrl,
                    contentDescription = movie.title,
                    modifier = Modifier
                        .width(100.dp)
                        .height(150.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )
            }
            
            Column(
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.Bottom)
            ) {
                Text(
                    text = movie.title,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                
                Text(
                    text = movie.releaseDate?.take(4) ?: "N/A",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.7f)
                )
            }
        }
    }
}

@Composable
private fun MovieTitleSection(movie: Movie) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Rating
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFFFD700).copy(alpha = 0.2f))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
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
            }
            
            // Duration
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.White.copy(alpha = 0.1f))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = Color.White
                    )
                    
                    Text(
                        text = "${movie.duration} min",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
        
        // Genres
        if (movie.genre.isNotEmpty()) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(movie.genre) { genre ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.1f))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = genre,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ActionButtons(
    isFavorite: Boolean,
    onFavoriteClick: () -> Unit,
    onWatchlistClick: () -> Unit,
    onChatClick: () -> Unit,
    onExploreUniverseClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.1f))
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Favorite button
        Column(
            modifier = Modifier
                .weight(1f)
                .clickable { onFavoriteClick() }
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = "Favorite",
                modifier = Modifier.size(24.dp),
                tint = if (isFavorite) Color(0xFFFF1744) else Color.White
            )
            Text(
                text = "Favorite",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White.copy(alpha = 0.8f)
            )
        }
        
        // Watchlist button
        Column(
            modifier = Modifier
                .weight(1f)
                .clickable { onWatchlistClick() }
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.PlaylistAdd,
                contentDescription = "Watchlist",
                modifier = Modifier.size(24.dp),
                tint = Color.White
            )
            Text(
                text = "My List",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White.copy(alpha = 0.8f)
            )
        }

        // Chat button
        Column(
            modifier = Modifier
                .weight(1f)
                .clickable { onChatClick() }
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.ChatBubbleOutline,
                contentDescription = "Chat",
                modifier = Modifier.size(24.dp),
                tint = Color.White
            )
            Text(
                text = "Chat",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White.copy(alpha = 0.8f)
            )
        }
        
        // Explore Universe button
        Column(
            modifier = Modifier
                .weight(1f)
                .clickable { onExploreUniverseClick() }
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = "Explore Universe",
                modifier = Modifier.size(24.dp),
                tint = Color.White
            )
            Text(
                text = "Universe",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White.copy(alpha = 0.8f)
            )
        }
        
        // Share button
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Share,
                contentDescription = "Share",
                modifier = Modifier.size(24.dp),
                tint = Color.White
            )
            Text(
                text = "Share",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
private fun TabSelector(
    selectedTab: String,
    onTabSelected: (String) -> Unit
) {
    val tabs = listOf(
        "Synopsis" to "synopsis",
        "Details" to "details",
        "Cast" to "cast",
        "Where to Watch" to "watch",
        "Reviews" to "reviews",
        "Similar" to "similares"
    )
    
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        items(tabs.size) { index ->
            val (label, tabId) = tabs[index]
        TabUnderlineButton(
                label = label,
                isSelected = selectedTab == tabId,
                onClick = { onTabSelected(tabId) }
        )
        }
    }
}

@Composable
private fun TabUnderlineButton(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .padding(horizontal = 12.dp)
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
            color = if (isSelected) Color.White else Color(0xFFD6D6E1)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .height(2.dp)
                .width(48.dp)
                .background(if (isSelected) Color.White else Color.Transparent)
        )
    }
}

@Composable
private fun SynopsisTab(
    movie: Movie,
    navController: NavController,
    videos: tn.esprit.MOVIQ.Models.MovieVideosResponse? = null
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Trailer section
        videos?.mainTrailer?.let { trailer ->
            TrailerPlayer(trailer = trailer)
        }
        
        Text(
            text = "Synopsis",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        
        Text(
            text = movie.overview,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White.copy(alpha = 0.8f),
            lineHeight = 20.sp
        )
        
        if (!movie.director.isNullOrEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Director",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.6f)
                )
                
                Text(
                    text = movie.director,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White
                )
            }
        }

        val castList = movie.cast?.take(10) ?: emptyList()
        if (castList.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Casting",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.6f)
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(castList) { member ->
                        CastPreviewItem(member, navController)
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailsTab(movie: Movie) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Release Date
        DetailItem(
            label = "Release Date",
            value = movie.releaseDate
        )
        
        // Duration
        DetailItem(
            label = "Duration",
            value = if (movie.duration > 0) "${movie.duration} minutes" else null
        )
        
        // Rating
        DetailItem(
            label = "Rating",
            value = if (movie.rating > 0.0) String.format("%.1f / 10", movie.rating) else null
        )
        
        // Genres
        DetailItem(
            label = "Genres",
            value = movie.genre.joinToString(", ").ifEmpty { null }
        )
        
        // Language
        DetailItem(
            label = "Language",
            value = movie.language ?: movie.originalLanguage
        )
        
        // Budget
        if (!movie.budget.isNullOrEmpty() && movie.budget != "0") {
            DetailItem(
                label = "Budget",
                value = movie.budget
            )
        }
    }
}

@Composable
private fun DetailItem(label: String, value: String?) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White.copy(alpha = 0.6f)
        )
        
        Text(
            text = value ?: "Not available",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White
        )
    }
}

@Composable
private fun CastTab(
    movie: Movie,
    navController: NavController
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (!movie.cast.isNullOrEmpty()) {
            movie.cast.forEach { member ->
                CastMemberItem(member, navController)
            }
        } else {
            Text(
                text = "No casting information available",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
private fun CastMemberItem(
    member: tn.esprit.MOVIQ.Models.CastMember,
    navController: NavController
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .clickable {
                val profilePath = member.profilePath ?: ""
                val encodedName = java.net.URLEncoder.encode(member.name, "UTF-8")
                val encodedCharacter = java.net.URLEncoder.encode(member.character, "UTF-8")
                val encodedProfilePath = java.net.URLEncoder.encode(profilePath, "UTF-8")
                navController.navigate(
                    "actorDetail/${member.id}/$encodedName/$encodedCharacter/$encodedProfilePath"
                )
            }
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (!member.profileUrl.isNullOrEmpty()) {
            AsyncImage(
                model = member.profileUrl,
                contentDescription = member.name,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(member.backgroundColor.toLong(16) or 0xFF000000L).copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = member.initials,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
        
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = member.name,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            
            Text(
                text = member.character,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
private fun WatchTab(
    watchProviders: tn.esprit.MOVIQ.Models.WatchProvidersResponse?,
    isLoading: Boolean,
    hasError: Boolean = false
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.PlayCircle,
                contentDescription = "Watch",
                modifier = Modifier.size(28.dp),
                tint = Color.White
            )
            Text(
                text = "Where to Watch",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
        
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 60.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFF6B4CE5))
            }
        } else if (hasError) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 40.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ErrorOutline,
                        contentDescription = "Error",
                        modifier = Modifier.size(48.dp),
                        tint = Color.White.copy(alpha = 0.5f)
                    )
                    Text(
                        text = "Error loading",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }
            }
        } else if (watchProviders != null) {
            // Streaming (Flatrate)
            if (watchProviders.flatrate.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayCircle,
                            contentDescription = "Streaming",
                            modifier = Modifier.size(24.dp),
                            tint = Color(0xFF4CAF50)
                        )
                        Text(
                            text = "Streaming",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                    
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp)
                    ) {
                        items(watchProviders.flatrate) { provider ->
                            WatchProviderCard(provider = provider)
                        }
                    }
                }
            }
            
            // Rent
            if (watchProviders.rent.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AttachMoney,
                            contentDescription = "Rent",
                            modifier = Modifier.size(24.dp),
                            tint = Color(0xFFFF9800)
                        )
                        Text(
                            text = "Location",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                    
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp)
                    ) {
                        items(watchProviders.rent) { provider ->
                            val isLowestPrice = isLowestPriceProvider(provider, watchProviders.rent)
                            WatchProviderCard(
                                provider = provider,
                                showPrice = true,
                                priceType = "rent",
                                isLowestPrice = isLowestPrice
                            )
                        }
                    }
                }
            }
            
            // Buy
            if (watchProviders.buy.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = "Buy",
                            modifier = Modifier.size(24.dp),
                            tint = Color(0xFF2196F3)
                        )
                        Text(
                            text = "Achat",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                    
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp)
                    ) {
                        items(watchProviders.buy) { provider ->
                            val isLowestPrice = isLowestPriceProvider(provider, watchProviders.buy)
                            WatchProviderCard(
                                provider = provider,
                                showPrice = true,
                                priceType = "buy",
                                isLowestPrice = isLowestPrice
                            )
                        }
                    }
                }
            }
            
            if (watchProviders.flatrate.isEmpty() && watchProviders.rent.isEmpty() && watchProviders.buy.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.TvOff,
                            contentDescription = "No providers",
                            modifier = Modifier.size(48.dp),
                            tint = Color.White.copy(alpha = 0.5f)
                        )
                        Text(
                            text = "No platforms available",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 40.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ErrorOutline,
                        contentDescription = "Error",
                        modifier = Modifier.size(48.dp),
                        tint = Color.White.copy(alpha = 0.5f)
                    )
                    Text(
                        text = "Unable to load platforms",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
}

private fun isLowestPriceProvider(
    provider: tn.esprit.MOVIQ.Models.WatchProvider,
    providers: List<tn.esprit.MOVIQ.Models.WatchProvider>
): Boolean {
    val providerPrice = provider.price?.toDoubleOrNull() ?: return false
    
    for (otherProvider in providers) {
        val otherPrice = otherProvider.price?.toDoubleOrNull() ?: continue
        if (otherPrice < providerPrice) {
            return false
        }
    }
    
    return true
}

@Composable
private fun WatchProviderCard(
    provider: tn.esprit.MOVIQ.Models.WatchProvider,
    showPrice: Boolean = false,
    priceType: String? = null,
    isLowestPrice: Boolean = false
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var isAnimating by remember { mutableStateOf(false) }
    
    LaunchedEffect(isLowestPrice) {
        if (isLowestPrice) {
            isAnimating = true
        }
    }
    
    Box {
        Column(
            modifier = Modifier
                .width(90.dp)
                .height(160.dp)
                .clickable {
                    openProviderLink(context, provider)
                }
                .padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Logo container with fixed size for perfect alignment
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = 0.08f)),
                contentAlignment = Alignment.Center
            ) {
                if (!provider.logoUrl.isNullOrEmpty()) {
                    AsyncImage(
                        model = provider.logoUrl,
                        contentDescription = provider.name,
                        modifier = Modifier
                            .size(70.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Fit
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Tv,
                        contentDescription = provider.name,
                        modifier = Modifier.size(36.dp),
                        tint = Color.White.copy(alpha = 0.5f)
                    )
                }
            }
            
            // Provider name with fixed height for perfect alignment (even if 2 lines)
            Text(
                text = provider.name,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White,
                maxLines = 2,
                minLines = if (showPrice) 1 else 2,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier
                    .width(80.dp)
                    .height(if (showPrice) 24.dp else 32.dp)
            )
            
            // Price display
            if (showPrice) {
                if (provider.displayPrice != null) {
                    val priceText = provider.displayPrice!!
                    val isReallyLowest = isLowestPrice && !priceText.contains("0.00")
                    val priceColor = if (isReallyLowest) Color(0xFFFFD700) else Color(0xFF4CAF50)
                    
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(24.dp)
                    ) {
                        Icon(
                            imageVector = if (priceType == "rent") Icons.Default.AttachMoney else Icons.Default.ShoppingCart,
                            contentDescription = "Price",
                            modifier = Modifier.size(12.dp),
                            tint = priceColor
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = priceText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = priceColor,
                            maxLines = 1
                        )
                    }
                } else {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(24.dp)
                    ) {
                        Icon(
                            imageVector = if (priceType == "rent") Icons.Default.AttachMoney else Icons.Default.ShoppingCart,
                            contentDescription = "Price",
                            modifier = Modifier.size(12.dp),
                            tint = Color(0xFFFF9800)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "View Price",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFFFF9800).copy(alpha = 0.9f),
                            maxLines = 1
                        )
                    }
                }
            }
        }
        
        // "Meilleur prix" badge - simplified version
        if (isLowestPrice && showPrice) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 15.dp, y = (-15).dp)
            ) {
                // Outer pulsing circle
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .border(
                            width = 2.dp,
                            color = Color(0xFFFFD700).copy(alpha = 0.5f),
                            shape = CircleShape
                        )
                )
                
                // Main badge
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFFFFD700), Color(0xFFFF8C00)),
                                start = Offset.Zero,
                                end = Offset(100f, 100f)
                            )
                        )
                        .shadow(
                            elevation = 8.dp,
                            shape = CircleShape,
                            ambientColor = Color(0xFFFFD700).copy(alpha = 0.8f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Meilleur prix",
                            modifier = Modifier.size(12.dp),
                            tint = Color.White
                        )
                        Text(
                            text = "Meilleur",
                            fontSize = 7.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            lineHeight = 7.sp
                        )
                        Text(
                            text = "prix",
                            fontSize = 7.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            lineHeight = 7.sp
                        )
                    }
                }
            }
        }
    }
}

private fun openProviderLink(context: android.content.Context, provider: tn.esprit.MOVIQ.Models.WatchProvider) {
    // Open the provider-specific link (not TMDB)
    if (!provider.platformLink.isNullOrEmpty()) {
        try {
            val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(provider.platformLink))
            intent.flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK
            context.startActivity(intent)
            android.util.Log.d("WatchProvider", "Opening provider link: ${provider.platformLink}")
            return
        } catch (e: Exception) {
            android.util.Log.e("WatchProvider", "Error opening provider link: ${e.message}")
        }
    }
    
    // Fallback to deep link to app if available
    val deepLink = provider.getDeepLinkUrl()
    if (!deepLink.isNullOrEmpty()) {
        try {
            val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(deepLink))
            intent.flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK
            
            if (intent.resolveActivity(context.packageManager) != null) {
                context.startActivity(intent)
                android.util.Log.d("WatchProvider", "Opening deep link: $deepLink")
            }
        } catch (e: Exception) {
            android.util.Log.e("WatchProvider", "Error opening deep link: ${e.message}")
        }
    }
}

@Composable
private fun ReviewsTab(
    rottenTomatoesData: tn.esprit.MOVIQ.Models.RottenTomatoesData?,
    isLoading: Boolean,
    hasError: Boolean
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 60.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFF6B4CE5))
            }
        } else if (hasError || rottenTomatoesData == null || 
            (rottenTomatoesData.rottenTomatoesScore == 0 && 
             rottenTomatoesData.audienceScore == 0 && 
             rottenTomatoesData.reviews.isEmpty())) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 40.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ErrorOutline,
                        contentDescription = "Error",
                        modifier = Modifier.size(48.dp),
                        tint = Color.White.copy(alpha = 0.5f)
                    )
                    Text(
                        text = "No reviews available",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }
            }
        } else {
            RottenTomatoesView(
                rottenTomatoesData = rottenTomatoesData,
                onOpenUrl = { url ->
                    try {
                        val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url))
                        intent.flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        android.util.Log.e("ReviewsTab", "Error opening URL: ${e.message}")
                    }
                }
            )
        }
    }
}

@Composable
private fun TrailerPlayer(
    trailer: tn.esprit.MOVIQ.Models.MovieVideo,
    httpClient: io.ktor.client.HttpClient = tn.esprit.MOVIQ.utils.KtorConfig.client
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var showPlayer by remember { mutableStateOf(false) }
    val videoKey = trailer.key
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Trailer",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        
        if (showPlayer) {
            // Trailer video with ExoPlayer - Using direct video URL from backend
            var exoPlayer by remember { mutableStateOf<ExoPlayer?>(null) }
            var isLoading by remember { mutableStateOf(true) }
            var errorMessage by remember { mutableStateOf<String?>(null) }
            var playerReady by remember { mutableStateOf(false) }
            var isDrmProtected by remember { mutableStateOf(false) }
            val coroutineScope = rememberCoroutineScope()
            
            LaunchedEffect(httpClient, context) {
                if (!playerReady) {
                    playerReady = true
                    try {
                        // Get video URL from backend
                        val youtubeUrl = trailer.youtubeUrl ?: "https://www.youtube.com/watch?v=$videoKey"
                        
                        // YOUR SERVER URL - Change this to your actual IP
                        val serverUrl = "http://172.18.12.81:3000"
                        val extractUrl = "$serverUrl/youtube/extract-url?url=${java.net.URLEncoder.encode(youtubeUrl, "UTF-8")}"
                        
                        android.util.Log.d("TrailerPlayer", "🔄 Fetching video URL from: $extractUrl")
                        
                        // Call backend to extract video URL with timeout
                        val response = withTimeout(60000L) { // 60 seconds timeout
                            httpClient.get(extractUrl)
                        }
                        val jsonBody: String = response.body()
                        
                        android.util.Log.d("TrailerPlayer", "📥 Response: $jsonBody")
                        
                        val json = JSONObject(jsonBody)
                        
                        if (json.getBoolean("success")) {
                            val videoUrl = json.getJSONObject("data").getString("url")
                            android.util.Log.d("TrailerPlayer", "✅ Got video URL: ${videoUrl.take(80)}...")
                            
                            val player = ExoPlayer.Builder(context).build()
                            
                            // Create MediaItem with better HLS support
                            val mediaItem = MediaItem.Builder()
                                .setUri(videoUrl)
                                .setMimeType(if (videoUrl.contains(".m3u8")) "application/x-mpegURL" else "video/mp4")
                                .build()
                            
                            player.setMediaItem(mediaItem)
                            player.prepare()
                            
                            // Capture coroutineScope for use in listener callbacks
                            val scope = coroutineScope
                            
                            // Wait a bit for buffering then play
                            player.addListener(object : Player.Listener {
                                override fun onTracksChanged(tracks: Tracks) {
                                    // Check if we have video tracks and their quality
                                    var hasVideo = false
                                    var hasAudio = false
                                    var videoWidth = 0
                                    var videoHeight = 0
                                    
                                    for (group in tracks.groups) {
                                        for (i in 0 until group.length) {
                                            val format = group.getTrackFormat(i)
                                            val mimeType = format.sampleMimeType ?: ""
                                            
                                            if (mimeType.startsWith("video/")) {
                                                hasVideo = true
                                                videoWidth = format.width
                                                videoHeight = format.height
                                            }
                                            if (mimeType.startsWith("audio/")) {
                                                hasAudio = true
                                            }
                                        }
                                    }
                                    
                                    android.util.Log.d("TrailerPlayer", "📊 Tracks - Video: $hasVideo (${videoWidth}x${videoHeight}), Audio: $hasAudio")
                                    
                                    // Check if video is missing (only audio) - that's a real DRM issue
                                    if (hasAudio && !hasVideo) {
                                        android.util.Log.w("TrailerPlayer", "⚠️ Only audio available - likely DRM blocking video")
                                        isDrmProtected = true
                                        errorMessage = "🔒 DRM Protected - Open in YouTube?"
                                        isLoading = false
                                    } else if (hasVideo) {
                                        // Video track exists - let it play even if low quality
                                        android.util.Log.d("TrailerPlayer", "✅ Video track detected (${videoWidth}x${videoHeight}) - allowing playback")
                                        // Don't block playback for low quality, just log it
                                    }
                                }
                                
                                override fun onPlaybackStateChanged(playbackState: Int) {
                                    if (playbackState == Player.STATE_READY) {
                                        android.util.Log.d("TrailerPlayer", "🎬 Player ready")
                                        isLoading = false
                                        
                                        // Check after 3 seconds if video is actually displaying
                                        // If resolution is very low, likely DRM blocking proper video
                                        scope.launch {
                                            delay(3000)
                                            val currentTracks = player.currentTracks
                                            var hasGoodVideo = false
                                            
                                            for (group in currentTracks.groups) {
                                                for (i in 0 until group.length) {
                                                    val format = group.getTrackFormat(i)
                                                    if (format.sampleMimeType?.startsWith("video/") == true) {
                                                        val width = format.width
                                                        val height = format.height
                                                        if (width >= 640 && height >= 360) {
                                                            hasGoodVideo = true
                                                            break
                                                        }
                                                    }
                                                }
                                                if (hasGoodVideo) break
                                            }
                                            
                                            // Only show DRM error if video is NOT playing at all (only audio)
                                            // If video is playing even in low quality, let it play
                                            if (!hasGoodVideo && player.isPlaying) {
                                                val hasAnyVideo = currentTracks.groups.any { group ->
                                                    (0 until group.length).any { i ->
                                                        val format = group.getTrackFormat(i)
                                                        format.sampleMimeType?.startsWith("video/") == true
                                                    }
                                                }
                                                
                                                if (!hasAnyVideo) {
                                                    // No video track at all - only audio
                                                    android.util.Log.w("TrailerPlayer", "⚠️ Only audio available - DRM blocking video")
                                                    isDrmProtected = true
                                                    errorMessage = "🔒 DRM Protected - Open in YouTube?"
                                                } else {
                                                    // Video is playing, just low quality - let it play
                                                    android.util.Log.d("TrailerPlayer", "✅ Video playing in low quality (acceptable)")
                                                }
                                            }
                                        }
                                    } else if (playbackState == Player.STATE_BUFFERING) {
                                        android.util.Log.d("TrailerPlayer", "⏳ Player buffering...")
                                    }
                                }
                                
                                override fun onPlayerError(error: PlaybackException) {
                                    android.util.Log.e("TrailerPlayer", "❌ Playback error: ${error.message}", error)
                                    
                                    // Check if it's a DRM/decryption error
                                    val isDrmError = error.message?.contains("drm", ignoreCase = true) == true ||
                                                    error.message?.contains("decrypt", ignoreCase = true) == true ||
                                                    error.errorCode == PlaybackException.ERROR_CODE_DRM_CONTENT_ERROR ||
                                                    error.errorCode == PlaybackException.ERROR_CODE_DRM_DEVICE_REVOKED ||
                                                    error.errorCode == PlaybackException.ERROR_CODE_DRM_LICENSE_ACQUISITION_FAILED ||
                                                    error.errorCode == PlaybackException.ERROR_CODE_DRM_SYSTEM_ERROR
                                    
                                    if (isDrmError) {
                                        isDrmProtected = true
                                        errorMessage = "🔒 DRM Protected - Open in YouTube?"
                                    } else {
                                        errorMessage = "Playback error: ${error.message}"
                                    }
                                    isLoading = false
                                }
                            })
                            
                            exoPlayer = player
                        } else {
                            val error = json.getString("error")
                            errorMessage = "❌ Error: $error"
                            isLoading = false
                            android.util.Log.e("TrailerPlayer", "API Error: $error")
                        }
                    } catch (e: Exception) {
                        android.util.Log.e("TrailerPlayer", "❌ Error loading video: ${e.message}", e)
                        errorMessage = "❌ Error: ${e.localizedMessage}"
                        isLoading = false
                    }
                }
            }
            
            DisposableEffect(Unit) {
                onDispose {
                    exoPlayer?.release()
                    exoPlayer = null
                }
            }

            // Handle lifecycle events
            DisposableEffect(exoPlayer, lifecycleOwner) {
                val player = exoPlayer
                if (player != null) {
                    val observer = LifecycleEventObserver { _, event ->
                        when (event) {
                            Lifecycle.Event.ON_PAUSE -> {
                                player.pause()
                            }
                            else -> {}
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose {
                        lifecycleOwner.lifecycle.removeObserver(observer)
                    }
                } else {
                    onDispose { }
                }
            }
                            
            // Start playback after surface is ready
            LaunchedEffect(exoPlayer, isLoading) {
                val player = exoPlayer
                if (player != null && !isLoading && player.playbackState == Player.STATE_READY) {
                    // Wait a bit for the PlayerView surface to be attached
                    delay(500) // Give time for AndroidView to create and attach the surface
                    if (player.playbackState == Player.STATE_READY && !player.isPlaying) {
                        android.util.Log.d("TrailerPlayer", "✅ Starting playback after surface ready")
                        player.play()
                    }
                }
            }
            
            Box(
                    modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.Black)
            ) {
                when {
                    isLoading -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(
                                color = Color(0xFF6B4CE5),
                                modifier = Modifier.size(60.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "⏳ Loading video...",
                                color = Color.White,
                                fontSize = 14.sp
                            )
                        }
                    }
                    errorMessage != null -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = if (isDrmProtected) Icons.Default.Lock else Icons.Default.ErrorOutline,
                                contentDescription = "Error",
                                modifier = Modifier.size(60.dp),
                                tint = if (isDrmProtected) Color(0xFFFFA000) else Color(0xFFFF6B6B)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = errorMessage ?: "Error",
                                color = if (isDrmProtected) Color(0xFFFFA000) else Color(0xFFFF6B6B),
                                fontSize = 13.sp,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                modifier = Modifier.padding(8.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            if (isDrmProtected) {
                                // DRM Error - Show button to open in YouTube
                                Button(
                        onClick = {
                                        val youtubeUrl = trailer.youtubeUrl ?: "https://www.youtube.com/watch?v=$videoKey"
                            val intent = android.content.Intent(
                                android.content.Intent.ACTION_VIEW,
                                            android.net.Uri.parse(youtubeUrl)
                            )
                            intent.flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK
                            context.startActivity(intent)
                        },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFFFF0000) // YouTube red
                                    ),
                                    modifier = Modifier.padding(horizontal = 16.dp)
                    ) {
                                    Icon(
                                        imageVector = Icons.Default.PlayCircle,
                                        contentDescription = null,
                                        modifier = Modifier
                                            .size(20.dp)
                                            .padding(end = 8.dp)
                                    )
                                    Text("Open in YouTube")
                                }
                            } else {
                                // Other error - Show retry button
                                Button(
                                    onClick = { 
                                        isLoading = true
                                        playerReady = false
                                        errorMessage = null
                                        isDrmProtected = false
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF6B4CE5)
                                    )
                                ) {
                                    Text("🔄 Réessayer")
                                }
                            }
                        }
                    }
                    exoPlayer != null -> {
                        AndroidView(
                            factory = { ctx ->
                                PlayerView(ctx).apply {
                                    player = exoPlayer
                                    useController = true
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
                
                // Close button
                IconButton(
                    onClick = { 
                        showPlayer = false
                        exoPlayer?.stop()
                        exoPlayer?.release()
                        exoPlayer = null
                    },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Fermer",
                        tint = Color.White,
                        modifier = Modifier
                            .size(32.dp)
                            .background(
                                Color.Black.copy(alpha = 0.6f),
                                CircleShape
                            )
                            .padding(6.dp)
                    )
                }
            }
        } else {
            // Thumbnail with play button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.Black)
                    .clickable {
                        showPlayer = true
                    }
            ) {
                // Thumbnail
                if (!trailer.thumbnailUrl.isNullOrEmpty()) {
                    AsyncImage(
                        model = trailer.thumbnailUrl,
                        contentDescription = trailer.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
                
                // Play button overlay
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.3f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayCircle,
                        contentDescription = "Play",
                        modifier = Modifier.size(64.dp),
                        tint = Color.White
                    )
                }
                
                // Trailer name
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.8f)
                                )
                            )
                        )
                        .padding(12.dp)
                ) {
                    Text(
                        text = trailer.name,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        maxLines = 2
                    )
                }
            }
        }
    }
}

@Composable
private fun SimilaresTab(
    movies: List<Movie>,
    navController: NavController
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (movies.isEmpty()) {
            Text(
                text = "No similar movies found",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White.copy(alpha = 0.6f)
            )
        } else {
            LazyRow(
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
