package tn.esprit.MOVIQ.Views.Recommendation

import androidx.compose.animation.core.*
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.navigation.NavController
import coil.compose.AsyncImage
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.Models.ActorDetails
import tn.esprit.MOVIQ.Models.ActorMovie
import tn.esprit.MOVIQ.Models.CastMember
import tn.esprit.MOVIQ.services.RecommendationService
import android.content.Context
import android.content.Intent
import androidx.compose.ui.platform.LocalContext
import tn.esprit.MOVIQ.utils.FollowedActorsManager
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.max
import kotlin.math.min

@Composable
fun ActorDetailScreen(
    navController: NavController,
    actor: CastMember
) {
    val service = RecommendationService.getInstance()
    var actorDetails by remember { mutableStateOf<ActorDetails?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    // Animation states
    val infiniteTransition = rememberInfiniteTransition(label = "infinite")
    val shimmerOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer"
    )
    
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )
    
    LaunchedEffect(actor.id) {
        isLoading = true
        errorMessage = null
        try {
            val details = service.getActorDetails(actor.id)
            actorDetails = details
            if (details == null) {
                errorMessage = "Actor details not found"
            }
        } catch (e: Exception) {
            errorMessage = "Failed to load actor details: ${e.message}"
        } finally {
            isLoading = false
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Background gradient with animation
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(android.graphics.Color.parseColor("#${actor.backgroundColor}")).copy(alpha = 0.15f),
                            Color.Black.copy(alpha = 0.8f),
                            Color.Black
                        )
                    )
                )
        )
        
        if (isLoading) {
            LoadingScreen()
        } else if (errorMessage != null || actorDetails == null) {
            ErrorScreen(
                errorMessage = errorMessage ?: "Actor details not available",
                actor = actor,
                onRetry = {
                    isLoading = true
                    errorMessage = null
                }
            )
        } else {
            actorDetails?.let { details ->
                UltraAttractiveActorProfile(
                    navController = navController,
                    actor = actor,
                    details = details,
                    shimmerOffset = shimmerOffset,
                    scale = scale
                )
            }
        }
    }
}

@Composable
private fun UltraAttractiveActorProfile(
    navController: NavController,
    actor: CastMember,
    details: ActorDetails,
    shimmerOffset: Float,
    scale: Float
) {
    val headerHeight = 400.dp
    
    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 80.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // Hero Header Section
            item {
                HeroHeaderSection(
                    actor = actor,
                    details = details,
                    headerHeight = headerHeight,
                    shimmerOffset = shimmerOffset,
                    scale = scale
                )
            }
            
            // Action Buttons (Share, Favorite)
            item {
                ActionButtonsSection(actor = actor, details = details)
            }
            
            // Statistics Cards with Interactive Charts
            item {
                StatisticsSection(details = details)
            }
            
            // Career Timeline
            if (details.recentMovies.isNotEmpty()) {
            item {
                    CareerTimelineSection(movies = details.recentMovies)
                }
            }
            
            // Biography Section
            if (!details.biography.isNullOrEmpty()) {
                item {
                    BiographySection(biography = details.biography)
                }
            }
            
            // Personal Information
            item {
                PersonalInfoSection(details = details)
            }
            
            // Top Genres with Chart
            if (details.topGenres.isNotEmpty()) {
                item {
                    TopGenresSection(genres = details.topGenres)
                }
                item {
                    GenreDistributionChart(genres = details.topGenres, totalMovies = details.totalMovies)
                }
            }
            
            // Profile Images Gallery with Zoom
            if (details.profileImages.isNotEmpty()) {
                item {
                    ProfileImagesGallery(images = details.profileImages)
                }
            }
            
            // Recent Movies
            if (details.recentMovies.isNotEmpty()) {
                item {
                    RecentMoviesSection(
                        movies = details.recentMovies,
                        navController = navController
                    )
                }
            }
            
            // Career Statistics Chart
            if (details.recentMovies.isNotEmpty()) {
                item {
                    CareerRatingChart(movies = details.recentMovies)
                }
            }
        }
        
        // Top Action Bar - Overlay
        TopActionBar(
            navController = navController,
            actor = actor,
            details = details
        )
    }
}

@Composable
private fun HeroHeaderSection(
    actor: CastMember,
    details: ActorDetails,
    headerHeight: androidx.compose.ui.unit.Dp,
    shimmerOffset: Float,
    scale: Float
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(headerHeight)
    ) {
        // Background Image with Blur
        if (details.profileUrl != null) {
            AsyncImage(
                model = details.profileUrl,
                contentDescription = actor.name,
                modifier = Modifier
                    .fillMaxSize()
                    .blur(20.dp),
                contentScale = ContentScale.Crop
            )
        }
        
        // Gradient Overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.7f),
                        Color.Black
                        )
                    )
                )
        )
        
        // Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.height(60.dp))
            
            // Profile Image with Animation
            Box(
                modifier = Modifier
                    .size(180.dp)
                    .scale(scale)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.3f),
                                Color.Transparent
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
                if (details.profileUrl != null) {
                    AsyncImage(
                        model = details.profileUrl,
                        contentDescription = actor.name,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else if (actor.profileUrl != null) {
            AsyncImage(
                model = actor.profileUrl,
                contentDescription = actor.name,
                modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(
                modifier = Modifier
                            .fillMaxSize()
                    .clip(CircleShape)
                    .background(
                        Color(android.graphics.Color.parseColor("#${actor.backgroundColor}"))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = actor.initials,
                            fontSize = 64.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
                
                // Shimmer Effect
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.3f),
                                    Color.Transparent
                                ),
                                start = androidx.compose.ui.geometry.Offset(shimmerOffset - 200, 0f),
                                end = androidx.compose.ui.geometry.Offset(shimmerOffset, 0f)
                            )
                        )
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Name
            Text(
                text = details.name,
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            
            // Known For
            if (!details.knownForDepartment.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = details.knownForDepartment,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center
                )
            }
            
            // Character (if available)
            if (actor.character.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "as ${actor.character}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color.White.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun StatisticsSection(details: ActorDetails) {
    var selectedStat by remember { mutableStateOf<Int?>(null) }
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Statistics",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Total Movies Card
            StatCard(
                icon = Icons.Default.Movie,
                value = details.totalMovies.toString(),
                label = "Movies",
                modifier = Modifier.weight(1f),
                isSelected = selectedStat == 0,
                onClick = { selectedStat = if (selectedStat == 0) null else 0 }
            )
            
            // Average Rating Card
            StatCard(
                icon = Icons.Default.Star,
                value = details.averageRating,
                label = "Avg Rating",
                modifier = Modifier.weight(1f),
                isSelected = selectedStat == 1,
                onClick = { selectedStat = if (selectedStat == 1) null else 1 }
            )
            
            // Popularity Card
            StatCard(
                icon = Icons.Default.TrendingUp,
                value = String.format("%.1f", details.popularity),
                label = "Popularity",
                modifier = Modifier.weight(1f),
                isSelected = selectedStat == 2,
                onClick = { selectedStat = if (selectedStat == 2) null else 2 }
            )
        }
        
        // Expanded Stat Details
        selectedStat?.let { statIndex ->
            AnimatedVisibility(visible = true) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White.copy(alpha = 0.15f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
                        when (statIndex) {
                            0 -> {
        Text(
                                    text = "Total Movies",
                                    fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
                                    text = "${details.totalMovies} movies in total",
                                    fontSize = 14.sp,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                            }
                            1 -> {
                                Text(
                                    text = "Average Rating",
            fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = "Average rating of ${details.averageRating} across all movies",
                                    fontSize = 14.sp,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                            }
                            2 -> {
                                Text(
                                    text = "Popularity Score",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = "Popularity score of ${String.format("%.1f", details.popularity)}",
                                    fontSize = 14.sp,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    onClick: () -> Unit = {}
) {
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.05f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "scale"
    )
    
    Card(
        modifier = modifier
            .scale(scale)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) 
                Color.White.copy(alpha = 0.2f) 
            else 
                Color.White.copy(alpha = 0.1f)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isSelected) 8.dp else 4.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) Color(0xFF4DABF7) else Color.White,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = value,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = label,
                fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White.copy(alpha = 0.7f)
        )
        }
    }
}

@Composable
private fun BiographySection(biography: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Biography",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        
        Text(
            text = biography,
            fontSize = 15.sp,
            fontWeight = FontWeight.Normal,
            color = Color.White.copy(alpha = 0.9f),
            lineHeight = 22.sp
        )
    }
}

@Composable
private fun PersonalInfoSection(details: ActorDetails) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Personal Information",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        
        if (details.birthday != null) {
            InfoRow(
                icon = Icons.Default.Cake,
                label = "Birthday",
                value = formatDate(details.birthday)
            )
        }
        
        if (details.deathday != null) {
            InfoRow(
                icon = Icons.Default.Favorite,
                label = "Death Date",
                value = formatDate(details.deathday)
            )
        }
        
        if (!details.placeOfBirth.isNullOrEmpty()) {
            InfoRow(
                icon = Icons.Default.LocationOn,
                label = "Place of Birth",
                value = details.placeOfBirth
            )
        }
        
        if (details.alsoKnownAs.isNotEmpty()) {
            InfoRow(
                icon = Icons.Default.Info,
                label = "Also Known As",
                value = details.alsoKnownAs.joinToString(", ")
            )
        }
    }
}

@Composable
private fun InfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.7f),
            modifier = Modifier.size(24.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White.copy(alpha = 0.7f)
            )
            Text(
                text = value,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
        }
    }
}

@Composable
private fun TopGenresSection(genres: List<String>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Top Genres",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(genres) { genre ->
                GenreChip(genre = genre)
            }
        }
    }
}

@Composable
private fun GenreChip(genre: String) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.15f)
        )
    ) {
        Text(
            text = genre,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White
        )
    }
}

@Composable
private fun ProfileImagesGallery(images: List<tn.esprit.MOVIQ.Models.ProfileImage>) {
    var selectedImageIndex by remember { mutableStateOf(0) }
    var showFullScreen by remember { mutableStateOf(false) }
    val pagerState = rememberPagerState(pageCount = { images.size })
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
                text = "Gallery",
                fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        
            if (images.size > 5) {
                TextButton(onClick = { showFullScreen = true }) {
                    Text(
                        text = "View All (${images.size})",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 14.sp
                    )
                }
            }
        }
        
        // Main Image Pager
        if (images.isNotEmpty()) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
            ) { page ->
                val image = images[page]
                if (image.url != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { showFullScreen = true }
                    ) {
                        AsyncImage(
                            model = image.url,
                            contentDescription = "Profile image",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }
            
            // Page Indicator
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(images.size.coerceAtMost(10)) { index ->
                    Box(
                        modifier = Modifier
                            .size(if (pagerState.currentPage == index) 8.dp else 6.dp)
                            .padding(horizontal = 4.dp)
                            .background(
                                if (pagerState.currentPage == index) 
                                    Color.White 
                                else 
                                    Color.White.copy(alpha = 0.4f),
                                CircleShape
                            )
                    )
                }
            }
        }
        
        // Thumbnail Strip
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(top = 12.dp)
        ) {
            items(images.take(10)) { image ->
                if (image.url != null) {
                    AsyncImage(
                        model = image.url,
                        contentDescription = "Thumbnail",
                        modifier = Modifier
                            .size(60.dp, 90.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                // Scroll to this image in pager
                            },
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }
    }
    
    // Full Screen Gallery (TODO: Implement full screen viewer)
    if (showFullScreen) {
        // Full screen image viewer would go here
    }
}

@Composable
private fun RecentMoviesSection(
    movies: List<ActorMovie>,
    navController: NavController
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Recent Movies",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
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

@Composable
private fun MovieCard(
    movie: ActorMovie,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(140.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.1f)
        )
    ) {
        Column {
            if (movie.posterUrl != null) {
                AsyncImage(
                    model = movie.posterUrl,
                    contentDescription = movie.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentScale = ContentScale.Crop
                )
            }
            
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = movie.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 2
                )
                
                if (movie.character.isNotEmpty()) {
                    Text(
                        text = movie.character,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color.White.copy(alpha = 0.7f),
                        maxLines = 1
                    )
                }
                
                if (movie.rating > 0) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = Color(0xFFFFD700),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = String.format("%.1f", movie.rating),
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
private fun LoadingScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            color = Color.White,
            modifier = Modifier.size(48.dp)
        )
    }
}

@Composable
private fun ErrorScreen(
    errorMessage: String,
    actor: CastMember,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = errorMessage,
            fontSize = 16.sp,
            color = Color.White.copy(alpha = 0.7f),
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Button(onClick = onRetry) {
            Text("Retry")
        }
    }
}

// MARK: - Top Action Bar
@Composable
private fun TopActionBar(
    navController: NavController,
    actor: CastMember,
    details: ActorDetails
) {
    val context = LocalContext.current
    var isFavorite by remember { mutableStateOf(false) }
    var isFollowing by remember { 
        mutableStateOf(FollowedActorsManager.isActorFollowed(context, details.id))
    }
    
    LaunchedEffect(details.id) {
        isFollowing = FollowedActorsManager.isActorFollowed(context, details.id)
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(10f)
    ) {
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Back Button
            IconButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        Color.Black.copy(alpha = 0.6f),
                        CircleShape
                    )
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
            
            // Share and Favorite Buttons
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(
                    onClick = { 
                        shareActorProfile(context, actor, details)
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .background(
                            Color.Black.copy(alpha = 0.6f),
                            CircleShape
                        )
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Share",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                
                IconButton(
                    onClick = { isFavorite = !isFavorite },
                    modifier = Modifier
                        .size(48.dp)
                        .background(
                            Color.Black.copy(alpha = 0.6f),
                            CircleShape
                        )
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (isFavorite) Color(0xFFFF6B6B) else Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

// MARK: - Action Buttons Section
@Composable
private fun ActionButtonsSection(
    actor: CastMember,
    details: ActorDetails
) {
    val context = LocalContext.current
    var isFollowing by remember { 
        mutableStateOf(FollowedActorsManager.isActorFollowed(context, details.id))
    }
    
    LaunchedEffect(details.id) {
        isFollowing = FollowedActorsManager.isActorFollowed(context, details.id)
    }
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Share Button
        Button(
            onClick = { 
                shareActorProfile(context, actor, details)
            },
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.White.copy(alpha = 0.15f)
            )
        ) {
            Icon(
                imageVector = Icons.Default.Share,
                contentDescription = "Share",
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Share",
                color = Color.White,
                fontWeight = FontWeight.Medium
            )
        }
        
        // Follow Button
        Button(
            onClick = { 
                isFollowing = !isFollowing
                if (isFollowing) {
                    FollowedActorsManager.saveFollowedActor(context, details)
                } else {
                    FollowedActorsManager.removeFollowedActor(context, details.id)
                }
            },
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isFollowing) 
                    Color(0xFF4DABF7) 
                else 
                    Color.White.copy(alpha = 0.15f)
            )
        ) {
            Icon(
                imageVector = if (isFollowing) Icons.Default.Person else Icons.Default.PersonAdd,
                contentDescription = "Follow",
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isFollowing) "Following" else "Follow",
                color = Color.White,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

// MARK: - Career Timeline Section
@Composable
private fun CareerTimelineSection(movies: List<ActorMovie>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Career Timeline",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        
        // Timeline
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            movies.take(10).forEachIndexed { index, movie ->
                TimelineItem(
                    movie = movie,
                    isFirst = index == 0,
                    isLast = index == movies.take(10).size - 1
                )
            }
        }
    }
}

@Composable
private fun TimelineItem(
    movie: ActorMovie,
    isFirst: Boolean,
    isLast: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Timeline Line
        Column(
            modifier = Modifier.width(2.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (!isFirst) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(20.dp)
                        .background(Color.White.copy(alpha = 0.3f))
                )
            }
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .background(Color.White, CircleShape)
            )
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(20.dp)
                        .background(Color.White.copy(alpha = 0.3f))
                )
            }
        }
        
        // Movie Info
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = movie.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            if (movie.releaseDate != null) {
                Text(
                    text = formatDate(movie.releaseDate),
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.7f)
                )
            }
            if (movie.rating > 0) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = Color(0xFFFFD700),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = String.format("%.1f", movie.rating),
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}

// MARK: - Genre Distribution Chart
@Composable
private fun GenreDistributionChart(genres: List<String>, totalMovies: Int) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Genre Distribution",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White.copy(alpha = 0.1f)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                genres.forEachIndexed { index, genre ->
                    val percentage = (100.0 / genres.size).toInt()
                    val colors = listOf(
                        Color(0xFFFF6B6B),
                        Color(0xFF4DABF7),
                        Color(0xFF51CF66),
                        Color(0xFFFFD43B),
                        Color(0xFF845EF7)
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Color indicator
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .background(colors[index % colors.size], RoundedCornerShape(4.dp))
                        )
                        
                        // Genre name
                        Text(
                            text = genre,
                            modifier = Modifier.weight(1f),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White
                        )
                        
                        // Percentage
                        Text(
                            text = "$percentage%",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        
                        // Bar
                        Box(
                            modifier = Modifier
                                .width(100.dp)
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color.White.copy(alpha = 0.2f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .width((100.dp * percentage / 100f))
                                    .background(colors[index % colors.size], RoundedCornerShape(4.dp))
                            )
                        }
                    }
                }
            }
        }
    }
}

// MARK: - Career Rating Chart
@Composable
private fun CareerRatingChart(movies: List<ActorMovie>) {
    val sortedMovies = movies.sortedBy { it.releaseDate ?: "" }
    val maxRating = movies.maxOfOrNull { it.rating } ?: 10.0
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Career Rating Evolution",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White.copy(alpha = 0.1f)
            )
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                val chartWidth = size.width
                val chartHeight = size.height
                val padding = 20f
                val graphWidth = chartWidth - padding * 2
                val graphHeight = chartHeight - padding * 2
                
                // Draw grid lines
                for (i in 0..4) {
                    val y = padding + (graphHeight / 4) * i
                    drawLine(
                        color = Color.White.copy(alpha = 0.1f),
                        start = Offset(padding, y),
                        end = Offset(chartWidth - padding, y),
                        strokeWidth = 1f
                    )
                }
                
                // Draw rating line
                if (sortedMovies.size > 1) {
                    val path = Path()
                    sortedMovies.forEachIndexed { index, movie ->
                        val x = (padding + (graphWidth / (sortedMovies.size - 1)) * index).toFloat()
                        val y = (padding + graphHeight - ((movie.rating / maxRating) * graphHeight)).toFloat()
                        
                        if (index == 0) {
                            path.moveTo(x, y)
                        } else {
                            path.lineTo(x, y)
                        }
                    }
                    
                    drawPath(
                        path = path,
                        color = Color(0xFF4DABF7),
                        style = Stroke(width = 3f)
                    )
                    
                    // Draw points
                    sortedMovies.forEachIndexed { index, movie ->
                        val x = (padding + (graphWidth / (sortedMovies.size - 1)) * index).toFloat()
                        val y = (padding + graphHeight - ((movie.rating / maxRating) * graphHeight)).toFloat()
                        
                        drawCircle(
                            color = Color(0xFF4DABF7),
                            radius = 6f,
                            center = Offset(x, y)
                        )
                    }
                }
            }
        }
    }
}

private fun shareActorProfile(context: Context, actor: CastMember, details: ActorDetails) {
    val shareText = buildString {
        appendLine("🎬 ${details.name}")
        appendLine()
        
        if (!details.biography.isNullOrEmpty()) {
            val bioPreview = if (details.biography.length > 200) {
                details.biography.take(200) + "..."
            } else {
                details.biography
            }
            appendLine(bioPreview)
            appendLine()
        }
        
        // Statistics
        appendLine("📊 Statistics:")
        appendLine("• ${details.totalMovies} movies")
        appendLine("• Average rating: ${details.averageRating}/10")
        appendLine("• Popularity: ${String.format("%.1f", details.popularity)}")
        appendLine()
        
        // Top genres
        if (details.topGenres.isNotEmpty()) {
            appendLine("🎭 Top Genres: ${details.topGenres.joinToString(", ")}")
            appendLine()
        }
        
        // Recent movies
        if (details.recentMovies.isNotEmpty()) {
            appendLine("🎥 Recent Movies:")
            details.recentMovies.take(5).forEach { movie ->
                appendLine("• ${movie.title}${if (movie.rating > 0) " ⭐ ${String.format("%.1f", movie.rating)}" else ""}")
            }
            appendLine()
        }
        
        // Profile URL if available
        if (details.profileUrl != null) {
            appendLine("View profile: ${details.profileUrl}")
            appendLine()
        }
        
        appendLine("Shared from MOVIQ 🎬")
    }
    
    val sendIntent = Intent().apply {
        action = Intent.ACTION_SEND
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, shareText)
        putExtra(Intent.EXTRA_SUBJECT, "Check out ${details.name} on MOVIQ")
    }
    
    val shareIntent = Intent.createChooser(sendIntent, "Share ${details.name}'s profile")
    context.startActivity(shareIntent)
}

private fun formatDate(dateString: String?): String {
    if (dateString.isNullOrEmpty()) return ""
    
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val outputFormat = SimpleDateFormat("MMMM d, yyyy", Locale.getDefault())
        val date = inputFormat.parse(dateString)
        date?.let { outputFormat.format(it) } ?: dateString
    } catch (e: Exception) {
        dateString
    }
}
