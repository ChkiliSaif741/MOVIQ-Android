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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import tn.esprit.MOVIQ.Models.CastMember
import tn.esprit.MOVIQ.Models.Movie
import tn.esprit.MOVIQ.ModelViews.Recommendation.RecommendationViewModel

@Composable
fun MovieDetailScreen(
    navController: NavController,
    movieId: String,
    viewModel: RecommendationViewModel,
    httpClient: io.ktor.client.HttpClient = tn.esprit.MOVIQ.utils.KtorConfig.client
) {
    var selectedTab by remember { mutableStateOf("synopsis") }
    var isFavorite by remember { mutableStateOf(false) }
    var showAddToWatchlistDialog by remember { mutableStateOf(false) }
    val movieDetailsFlow = remember(movieId) { viewModel.getMovieDetails(movieId) }
    val movieDetails by movieDetailsFlow.collectAsState()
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
                rottenTomatoesError = "Impossible de charger les critiques Rotten Tomatoes"
            } finally {
                isLoadingRottenTomatoes = false
            }
        }
    }
    
    val factory = tn.esprit.MOVIQ.utils.ViewModelFactory(httpClient)
    val watchlistViewModel: tn.esprit.MOVIQ.ModelViews.Recommendation.WatchlistViewModel = androidx.lifecycle.viewmodel.compose.viewModel(factory = factory)
    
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
                    .padding(bottom = 80.dp)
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
                            SynopsisTab(movie, navController)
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
    onWatchlistClick: () -> Unit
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
                text = "Favori",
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
                text = "Ma liste",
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
                text = "Partager",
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
        "Détails" to "details",
        "Casting" to "cast",
        "Où regarder" to "watch",
        "Critiques" to "reviews",
        "Similaires" to "similares"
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
    navController: NavController
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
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
                    text = "Réalisateur",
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
            label = "Date de sortie",
            value = movie.releaseDate
        )
        
        // Duration
        DetailItem(
            label = "Durée",
            value = if (movie.duration > 0) "${movie.duration} minutes" else null
        )
        
        // Rating
        DetailItem(
            label = "Note",
            value = if (movie.rating > 0.0) String.format("%.1f / 10", movie.rating) else null
        )
        
        // Genres
        DetailItem(
            label = "Genres",
            value = movie.genre.joinToString(", ").ifEmpty { null }
        )
        
        // Language
        DetailItem(
            label = "Langue",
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
            text = value ?: "Non disponible",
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
                text = "Aucune information de casting disponible",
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
                text = "Où regarder",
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
                        text = "Erreur lors du chargement",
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
                            text = "Aucune plateforme disponible",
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
                        text = "Impossible de charger les plateformes",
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
                            text = "Voir prix",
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
                        text = "Aucune critique disponible",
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
                text = "Aucun film similaire trouvé",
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
