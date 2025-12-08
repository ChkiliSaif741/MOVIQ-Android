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
            
            // Genre Distribution Chart - only show if we have real data
            if (details.genreDistribution.isNotEmpty() || details.topGenres.isNotEmpty()) {
                item {
                    GenreDistributionChart(details = details)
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
                    CareerRatingChart(movies = details.recentMovies, details = details)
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

// MARK: - Career Timeline Section with Periods
@Composable
private fun CareerTimelineSection(movies: List<ActorMovie>) {
    val sortedMovies = movies.sortedBy { it.releaseDate ?: "" }
    val careerPeriods = remember(sortedMovies) {
        calculateCareerPeriods(sortedMovies)
    }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.05f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.TrendingUp,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
                Text(
                    text = "Career Timeline",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            
            Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
                careerPeriods.forEachIndexed { index, period ->
                    CareerPeriodCard(
                        period = period,
                        isLast = index == careerPeriods.size - 1
                    )
                }
            }
        }
    }
}

data class CareerPeriod(
    val period: String,
    val movies: List<ActorMovie>,
    val color: Color
)

private fun calculateCareerPeriods(movies: List<ActorMovie>): List<CareerPeriod> {
    if (movies.isEmpty()) return emptyList()
    
    val years = getYearsDifference(movies.firstOrNull()?.releaseDate, movies.lastOrNull()?.releaseDate)
    
    return when {
        years < 5 -> listOf(CareerPeriod("Career Start", movies, Color(0xFF4DABF7)))
        years < 10 -> {
            val midPoint = movies.size / 2
            listOf(
                CareerPeriod("Early Career", movies.take(midPoint), Color(0xFF4DABF7)),
                CareerPeriod("Rising Star", movies.drop(midPoint), Color(0xFF845EF7))
            )
        }
        else -> {
            val thirdPoint = movies.size / 3
            val twoThirds = (movies.size * 2) / 3
            listOf(
                CareerPeriod("Early Years", movies.take(thirdPoint), Color(0xFF4DABF7)),
                CareerPeriod("Breakthrough", movies.subList(thirdPoint, twoThirds), Color(0xFF845EF7)),
                CareerPeriod("Peak Performance", movies.drop(twoThirds), Color(0xFFFF922B))
            )
        }
    }
}

private fun getYearsDifference(start: String?, end: String?): Int {
    if (start == null || end == null) return 0
    val startYear = start.take(4).toIntOrNull() ?: 0
    val endYear = end.take(4).toIntOrNull() ?: 0
    return endYear - startYear
}

@Composable
private fun CareerPeriodCard(period: CareerPeriod, isLast: Boolean) {
    var isExpanded by remember { mutableStateOf(false) }
    
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color.Transparent
            ),
            onClick = { isExpanded = !isExpanded }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Period indicator
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .background(period.color, CircleShape)
                )
                
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = period.period,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "${period.movies.size} films",
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                        
                        val avgRating = period.movies.filter { it.rating > 0 }
                            .map { it.rating }.average()
                        if (!avgRating.isNaN()) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = Color(0xFFFFD700),
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = String.format("%.1f", avgRating),
                                    fontSize = 13.sp,
                                    color = Color(0xFFFFD700)
                                )
                            }
                        }
                    }
                }
                
                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.6f)
                )
            }
        }
        
        AnimatedVisibility(visible = isExpanded) {
            Column(
                modifier = Modifier.padding(start = 28.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                period.movies.take(5).forEach { movie ->
                    TimelineMovieRow(movie)
                }
                if (period.movies.size > 5) {
                    Text(
                        text = "+ ${period.movies.size - 5} more films",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.5f),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }
        
        if (!isLast) {
            Box(
                modifier = Modifier
                    .padding(start = 7.dp)
                    .width(2.dp)
                    .height(20.dp)
                    .background(period.color.copy(alpha = 0.3f))
            )
        }
    }
}

@Composable
private fun TimelineMovieRow(movie: ActorMovie) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.05f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (movie.posterUrl != null) {
                AsyncImage(
                    model = movie.posterUrl,
                    contentDescription = movie.title,
                    modifier = Modifier
                        .width(40.dp)
                        .height(60.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    contentScale = ContentScale.Crop
                )
            }
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = movie.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    maxLines = 1
                )
                if (movie.character.isNotEmpty()) {
                    Text(
                        text = movie.character,
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.6f),
                        maxLines = 1
                    )
                }
                movie.releaseDate?.take(4)?.let { year ->
                    Text(
                        text = year,
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.5f)
                    )
                }
            }
            
            if (movie.rating > 0) {
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = Color(0xFFFFD700),
                        modifier = Modifier.size(10.dp)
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

// MARK: - Genre Distribution Chart with Real Data
@Composable
private fun GenreDistributionChart(details: ActorDetails) {
    // Only show if we have real data
    val genreData = details.genreDistribution
    if (genreData.isEmpty()) return
    
    val colorPalette = listOf(
        Color(0xFFFF4D4D), // Red
        Color(0xFF4D9FFF), // Blue
        Color(0xFF4DE88B), // Green
        Color(0xFFFFCC33), // Yellow
        Color(0xFFCC4DFF), // Purple
        Color(0xFFFF8033), // Orange
        Color(0xFF4DE8E8), // Cyan
        Color(0xFFFF66B2)  // Pink
    )
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.1f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.PieChart,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
                Text(
                    text = "Genre Distribution",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            
            Text(
                text = "${details.totalMovies} films analyzed",
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.7f)
            )
            
            // Genre bars with real data
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                genreData.take(8).forEachIndexed { index, genreCount ->
                    GenreBarRow(
                        genreCount = genreCount,
                        color = colorPalette[index % colorPalette.size]
                    )
                }
            }
            
            // Pie chart
            if (genreData.size > 1) {
                GenrePieChart(
                    genreData = genreData.take(6),
                    colorPalette = colorPalette
                )
            }
        }
    }
}

@Composable
private fun GenreBarRow(genreCount: tn.esprit.MOVIQ.Models.GenreCount, color: Color) {
    var animatedWidth by remember { mutableStateOf(0f) }
    
    LaunchedEffect(Unit) {
        animatedWidth = (genreCount.percentage / 100.0).toFloat()
    }
    
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .background(color, CircleShape)
                )
                
                Text(
                    text = genreCount.genre,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
            
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${genreCount.count} films",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = String.format("%.1f%%", genreCount.percentage),
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.7f)
                )
            }
        }
        
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(6.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedWidth)
                    .height(10.dp)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(color, color.copy(alpha = 0.6f))
                        ),
                        shape = RoundedCornerShape(6.dp)
                    )
            )
        }
    }
}

@Composable
private fun GenrePieChart(
    genreData: List<tn.esprit.MOVIQ.Models.GenreCount>,
    colorPalette: List<Color>
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Pie Chart
        Box(
            modifier = Modifier
                .size(160.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                var startAngle = -90f
                genreData.forEachIndexed { index, genreCount ->
                    val sweepAngle = (genreCount.percentage / 100.0 * 360.0).toFloat()
                    drawArc(
                        color = colorPalette[index % colorPalette.size],
                        startAngle = startAngle,
                        sweepAngle = sweepAngle,
                        useCenter = true,
                        size = Size(size.width, size.height)
                    )
                    startAngle += sweepAngle
                }
            }
        }
        
        // Legend
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            genreData.forEachIndexed { index, genreCount ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(colorPalette[index % colorPalette.size], CircleShape)
                    )
                    
                    Text(
                        text = genreCount.genre,
                        fontSize = 12.sp,
                        color = Color.White,
                        modifier = Modifier.weight(1f)
                    )
                    
                    Text(
                        text = String.format("%.0f%%", genreCount.percentage),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}

// MARK: - Career Rating Chart with Enhanced Stats
@Composable
private fun CareerRatingChart(movies: List<ActorMovie>, details: ActorDetails) {
    val sortedMovies = movies.sortedBy { it.releaseDate ?: "" }
    val maxRating = movies.maxOfOrNull { it.rating } ?: 10.0
    
    // Calculate decade statistics if not provided by backend
    val decadeStats = remember(details, movies) {
        if (details.decadeStats.isNotEmpty()) {
            details.decadeStats
        } else {
            calculateDecadeStats(movies)
        }
    }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.1f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Timeline,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
                Text(
                    text = "Career Evolution",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            
            // Decade stats cards
            if (decadeStats.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(decadeStats.size) { index ->
                        DecadeStatCard(stat = decadeStats[index])
                    }
                }
            }
            
            // Rating Trend Chart
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Rating Trend",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White.copy(alpha = 0.9f)
                )
                
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White.copy(alpha = 0.05f)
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
            
            // Career Insights
            CareerInsightsView(movies = movies, decadeStats = decadeStats)
        }
    }
}

@Composable
private fun DecadeStatCard(stat: tn.esprit.MOVIQ.Models.DecadeStats) {
    Card(
        modifier = Modifier.width(180.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.1f)
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Decade label
            Text(
                text = stat.decade,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            
            HorizontalDivider(color = Color.White.copy(alpha = 0.3f))
            
            // Stats
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                StatRow(
                    icon = Icons.Default.Movie,
                    label = "Films",
                    value = stat.movieCount.toString()
                )
                
                StatRow(
                    icon = Icons.Default.Star,
                    label = "Avg Rating",
                    value = String.format("%.1f", stat.averageRating),
                    valueColor = getRatingColor(stat.averageRating)
                )
                
                if (stat.topGenre.isNotEmpty()) {
                    StatRow(
                        icon = Icons.Default.Category,
                        label = "Top Genre",
                        value = stat.topGenre
                    )
                }
            }
            
            // Best movie
            stat.bestMovie?.let { bestMovie ->
                if (bestMovie.isNotEmpty()) {
                    Column(
                        modifier = Modifier.padding(top = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Best Film",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.6f)
                        )
                        Text(
                            text = bestMovie,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            maxLines = 2
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    valueColor: Color = Color.White
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.7f),
            modifier = Modifier.size(16.dp)
        )
        
        Text(
            text = label,
            fontSize = 12.sp,
            color = Color.White.copy(alpha = 0.7f),
            modifier = Modifier.weight(1f)
        )
        
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
    }
}

private fun getRatingColor(rating: Double): Color {
    return when {
        rating >= 7.5 -> Color(0xFF51CF66) // Green
        rating >= 6.0 -> Color(0xFFFFD43B) // Yellow
        else -> Color(0xFFFF922B) // Orange
    }
}

@Composable
private fun CareerInsightsView(
    movies: List<ActorMovie>,
    decadeStats: List<tn.esprit.MOVIQ.Models.DecadeStats>
) {
    val insights = remember(movies, decadeStats) {
        buildCareerInsights(movies, decadeStats)
    }
    
    if (insights.isEmpty()) return
    
    Column(
        modifier = Modifier.padding(top = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Career Insights",
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White
        )
        
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White.copy(alpha = 0.05f)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                insights.forEach { insight ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 6.dp)
                                .size(6.dp)
                                .background(Color(0xFF4DABF7), CircleShape)
                        )
                        
                        Text(
                            text = insight,
                            fontSize = 14.sp,
                            color = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

private fun calculateDecadeStats(movies: List<ActorMovie>): List<tn.esprit.MOVIQ.Models.DecadeStats> {
    val decadeMap = mutableMapOf<String, MutableList<ActorMovie>>()
    
    movies.forEach { movie ->
        movie.releaseDate?.take(4)?.toIntOrNull()?.let { year ->
            val decade = "${(year / 10) * 10}s"
            decadeMap.getOrPut(decade) { mutableListOf() }.add(movie)
        }
    }
    
    return decadeMap.map { (decade, movieList) ->
        val ratings = movieList.filter { it.rating > 0 }.map { it.rating }
        val avgRating = if (ratings.isNotEmpty()) ratings.average() else 0.0
        val bestMovie = movieList.maxByOrNull { it.rating }?.title
        
        tn.esprit.MOVIQ.Models.DecadeStats(
            decade = decade,
            movieCount = movieList.size,
            averageRating = avgRating,
            topGenre = "Drama", // Default, would need genre data
            bestMovie = bestMovie
        )
    }.sortedBy { it.decade }
}

private fun buildCareerInsights(
    movies: List<ActorMovie>,
    decadeStats: List<tn.esprit.MOVIQ.Models.DecadeStats>
): List<String> {
    val insights = mutableListOf<String>()
    
    // Most productive decade
    decadeStats.maxByOrNull { it.movieCount }?.let { mostProductive ->
        insights.add("📈 Most productive in ${mostProductive.decade} with ${mostProductive.movieCount} films")
    }
    
    // Best rated decade
    decadeStats.maxByOrNull { it.averageRating }?.let { bestRated ->
        insights.add("⭐ Highest ratings in ${bestRated.decade} (avg ${String.format("%.1f", bestRated.averageRating)})")
    }
    
    // Career span
    val years = movies.mapNotNull { it.releaseDate?.take(4)?.toIntOrNull() }
    if (years.isNotEmpty()) {
        val minYear = years.minOrNull() ?: 0
        val maxYear = years.maxOrNull() ?: 0
        val span = maxYear - minYear
        if (span > 0) {
            insights.add("🎬 $span-year career spanning $minYear to $maxYear")
        }
    }
    
    // High rated movies percentage
    val highRated = movies.count { it.rating >= 7.0 }
    if (movies.isNotEmpty()) {
        val percentage = (highRated.toDouble() / movies.size * 100).toInt()
        insights.add("🏆 $percentage% of films rated 7.0+")
    }
    
    return insights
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
