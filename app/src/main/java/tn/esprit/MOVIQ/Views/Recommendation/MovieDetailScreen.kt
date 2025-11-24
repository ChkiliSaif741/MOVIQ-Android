package tn.esprit.MOVIQ.Views.Recommendation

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
                    "similaires" -> {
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
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.Center
    ) {
        TabUnderlineButton(
            label = "Synopsis",
            isSelected = selectedTab == "synopsis",
            onClick = { onTabSelected("synopsis") }
        )
        TabUnderlineButton(
            label = "Détails",
            isSelected = selectedTab == "details",
            onClick = { onTabSelected("details") }
        )
        TabUnderlineButton(
            label = "Casting",
            isSelected = selectedTab == "cast",
            onClick = { onTabSelected("cast") }
        )
        TabUnderlineButton(
            label = "Similaires",
            isSelected = selectedTab == "similaires",
            onClick = { onTabSelected("similaires") }
        )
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
