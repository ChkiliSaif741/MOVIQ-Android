package tn.esprit.MOVIQ.Views.Events

import android.net.Uri

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import tn.esprit.MOVIQ.Models.*
import tn.esprit.MOVIQ.ModelViews.Events.EventsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventDetailScreen(
    eventId: String,
    navController: NavController,
    viewModel: EventsViewModel
) {
    val eventDetails by viewModel.eventDetails.collectAsState()
    val userPredictions by viewModel.userPredictions.collectAsState()
    val userParticipation by viewModel.userParticipation.collectAsState()
    val isLoadingDetails by viewModel.isLoadingDetails.collectAsState()
    val isLoadingPredictions by viewModel.isLoadingPredictions.collectAsState()
    val isMakingPrediction by viewModel.isMakingPrediction.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    
    var selectedCategoryId by remember { mutableStateOf<String?>(null) }
    
    LaunchedEffect(eventId) {
        viewModel.loadEventDetails(eventId)
        viewModel.loadUserPredictions(eventId)
        viewModel.loadUserParticipation(eventId)
    }
    
    val event = eventDetails?.event
    
    // Video Background URI
    val videoUri = Uri.parse("android.resource://tn.esprit.MOVIQ/raw/background_video")
    
    // Helper to sanitize URL properly
    fun getValidUrl(url: String?): String? {
        if (url.isNullOrBlank()) return null
        val trimmed = url.trim()
        return try {
            java.net.URI(trimmed).toASCIIString()
        } catch (e: Exception) {
            trimmed.replace(" ", "%20")
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // 🎥 Video Background
        tn.esprit.MOVIQ.Views.VideoBackground(videoUri)
        
        // 🌑 Dark Overlay for Readability
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.7f))
        )

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { Text(event?.name ?: "Details", color = Color.White) },
                    navigationIcon = {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.Default.ArrowBack, "Back", tint = Color.White)
                        }
                    },
                    actions = {
                        IconButton(onClick = { navController.navigate("event_leaderboard/$eventId") }) {
                            Icon(Icons.Default.EmojiEvents, "Leaderboard", tint = Color.White)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        scrolledContainerColor = Color.Black.copy(alpha = 0.5f)
                    )
                )
            }
        ) { paddingValues ->
            when {
                isLoadingDetails -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }
                eventDetails == null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Événement introuvable", color = Color.White)
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Event Header
                        item {
                            EventHeader(event = event!!, getValidUrl = ::getValidUrl)
                        }
                        
                        // User Stats
                        item {
                            userParticipation?.let {
                                UserStatsCard(participation = it)
                            }
                        }
                        
                        // Categories and Nominations
                        items(eventDetails!!.categories) { categoryWithNominations ->
                            CategorySection(
                                category = categoryWithNominations.category,
                                nominations = categoryWithNominations.nominations,
                                userPrediction = userPredictions?.predictions?.find { 
                                    it.categoryId == categoryWithNominations.category.id 
                                },
                                isExpanded = selectedCategoryId == categoryWithNominations.category.id,
                                onExpandToggle = {
                                    selectedCategoryId = if (selectedCategoryId == categoryWithNominations.category.id) null
                                    else categoryWithNominations.category.id
                                },
                                onPredictionClick = { nominationId ->
                                    viewModel.makePrediction(
                                        eventId = eventId,
                                        categoryId = categoryWithNominations.category.id,
                                        nominationId = nominationId
                                    )
                                },
                                isMakingPrediction = isMakingPrediction,
                                getValidUrl = ::getValidUrl
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EventHeader(event: Event, getValidUrl: (String?) -> String?) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(320.dp) // Increased height for immersive feel
    ) {
        // 🖼️ Immersive Banner
        val validUrl = getValidUrl(event.bannerUrl)
        if (validUrl != null) {
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(validUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)),
                contentScale = ContentScale.Crop,
                loading = {
                    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF2D2D3A)), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color.White.copy(0.5f))
                    }
                },
                error = {
                    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF2D2D3A)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.BrokenImage, null, tint = Color.White.copy(0.2f), modifier = Modifier.size(48.dp))
                    }
                }
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                    .background(Color(0xFF2D2D3A)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Movie, null, tint = Color.White.copy(0.2f), modifier = Modifier.size(64.dp))
            }
        }

        // 🌑 Gradient Overlay (Bottom Up)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                .background(
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0xFF14141F).copy(alpha = 0.4f),
                            Color(0xFF14141F).copy(alpha = 0.95f),
                            Color(0xFF14141F)
                        ),
                        startY = 100f
                    )
                )
        )

        // 📝 Content Overlay
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(24.dp)
        ) {
            // Status Badge
            StatusBadge(status = event.status ?: EventStatus.UPCOMING)
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = event.name,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-0.5).sp,
                    shadow = androidx.compose.ui.graphics.Shadow(
                        color = Color.Black.copy(alpha = 0.5f),
                        blurRadius = 10f
                    )
                ),
                color = Color.White
            )
            
            Text(
                text = "${event.edition}${getOrdinalSuffix(event.edition)} Edition",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White.copy(alpha = 0.8f)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = event.description,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.7f),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// Helper for ordinal suffix (e.g., 1st, 2nd, 3rd)
private fun getOrdinalSuffix(number: Int): String {
    return when {
        number % 100 in 11..13 -> "th"
        number % 10 == 1 -> "st"
        number % 10 == 2 -> "nd"
        number % 10 == 3 -> "rd"
        else -> "th"
    }
}

@Composable
fun UserStatsCard(participation: UserEventParticipation) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .background(
                    androidx.compose.ui.graphics.Brush.horizontalGradient(
                        colors = listOf(Color(0xFF9C27B0), Color(0xFFE91E63))
                    )
                )
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatItem(
                    label = "POINTS",
                    value = "${participation.totalPoints}",
                    icon = Icons.Default.Star,
                    tint = Color(0xFFFFD700) // Gold
                )
                
                // Vertical Divider
                Box(modifier = Modifier.width(1.dp).height(40.dp).background(Color.White.copy(0.3f)))
                
                StatItem(
                    label = "PREDICTION",
                    value = "${participation.correctPredictions}/${participation.totalPredictions}",
                    icon = Icons.Default.Psychology,
                    tint = Color.White
                )
                
                // Vertical Divider
                Box(modifier = Modifier.width(1.dp).height(40.dp).background(Color.White.copy(0.3f)))
                
                StatItem(
                    label = "RANK",
                    value = "#${participation.rank}",
                    icon = Icons.Default.EmojiEvents,
                    tint = Color.White
                )
            }
        }
    }
}

@Composable
fun StatItem(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, tint: Color = Color.White) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(28.dp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
            color = Color.White
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
            color = Color.White.copy(alpha = 0.8f)
        )
    }
}

@Composable
fun CategorySection(
    category: AwardCategory,
    nominations: List<AwardNomination>,
    userPrediction: Prediction?,
    isExpanded: Boolean,
    onExpandToggle: () -> Unit,
    onPredictionClick: (String) -> Unit,
    isMakingPrediction: Boolean,
    getValidUrl: (String?) -> String?
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        // 🏷️ Category Header (Clickable)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onExpandToggle)
                .background(if (isExpanded) Color(0xFF2D2D3A).copy(alpha = 0.8f) else Color.Transparent)
                .padding(vertical = 12.dp, horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Points Badge
                    Surface(
                        color = Color(0xFFFFD700).copy(alpha = 0.15f),
                        shape = RoundedCornerShape(6.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFD700).copy(alpha = 0.3f))
                    ) {
                        Text(
                            text = "${category.pointsValue} pts",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFFFFD700),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    
                    if (userPrediction != null) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (userPrediction.isCorrect == true) "✅ Correct" else "🗳️ Voted",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (userPrediction.isCorrect == true) Color(0xFF4CAF50) else Color(0xFFE91E63),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            
            // Animated Chevron
            Icon(
                if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = Color.White.copy(0.7f),
                modifier = Modifier
                    .size(28.dp)
                    .background(Color.White.copy(0.1f), CircleShape)
                    .padding(4.dp)
            )
        }
        
        // 🗳️ Nominations List (Expanded)
        if (isExpanded) {
            Spacer(modifier = Modifier.height(8.dp))
            Column(
                modifier = Modifier.padding(horizontal = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                nominations.forEach { nomination ->
                    NominationCard(
                        nomination = nomination,
                        isSelected = userPrediction?.nominationId == nomination.id,
                        isWinner = nomination.isWinner,
                        onClick = {
                            if (!isMakingPrediction) {
                                onPredictionClick(nomination.id)
                            }
                        },
                        isMakingPrediction = isMakingPrediction,
                        getValidUrl = getValidUrl
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Divider(color = Color.White.copy(0.1f), thickness = 1.dp)
        } else {
             Divider(color = Color.White.copy(0.1f), thickness = 1.dp)
        }
    }
}

@Composable
fun NominationCard(
    nomination: AwardNomination,
    isSelected: Boolean,
    isWinner: Boolean,
    onClick: () -> Unit,
    isMakingPrediction: Boolean,
    getValidUrl: (String?) -> String?
) {
    val isEnabled = !isMakingPrediction
    
    val borderColor = when {
        isWinner -> Color(0xFFFFD700) // Gold
        isSelected -> Color(0xFFE91E63) // Pink/Primary
        else -> Color.White.copy(alpha = 0.1f) // Subtle border for non-selected
    }
    
    val backgroundColor = when {
        isWinner -> Color(0xFF2C2C1E).copy(alpha = 0.9f)
        isSelected -> Color(0xFF2C1E26).copy(alpha = 0.9f)
        else -> Color(0xFF252535).copy(alpha = 0.8f) // Slightly lighter and transparent
    }

    Card(
        onClick = onClick,
        enabled = isEnabled,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        border = androidx.compose.foundation.BorderStroke(if (isSelected || isWinner) 2.dp else 1.dp, borderColor),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 🖼️ Movie Poster (Larger & Rounded)
            val posterUrl = getValidUrl(nomination.movieData?.posterUrl)
            Box(
                modifier = Modifier
                    .size(70.dp, 105.dp) // Cinematic aspect ratio 2:3, bigger
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF1E1E2C)) // Dark placeholder
            ) {
                if (posterUrl != null) {
                    SubcomposeAsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(posterUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                         loading = {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = Color.White.copy(0.5f), modifier = Modifier.size(20.dp))
                            }
                        }
                    )
                } else {
                    Icon(
                        Icons.Default.Movie,
                        contentDescription = null,
                        tint = Color.White.copy(0.1f),
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(32.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // 📝 Details
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = nomination.nomineeName,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                
                nomination.movieData?.let {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = it.title,
                        style = MaterialTheme.typography.bodyMedium.copy(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic),
                        color = Color.White.copy(alpha = 0.7f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Prediction Count & Action Call
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                   Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Group,
                            contentDescription = null,
                            tint = Color.Gray,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${nomination.predictionCount} votes",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.Gray
                        )
                   }
                }
            }

            // 🏆 Icons / Action Button
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(start = 8.dp)
            ) {
                if (isWinner) {
                    Icon(
                        Icons.Default.EmojiEvents,
                        "Winner",
                        tint = Color(0xFFFFD700),
                        modifier = Modifier.size(32.dp)
                    )
                } else if (isSelected) {
                     Icon(
                        Icons.Default.CheckCircle,
                        "Selected",
                        tint = Color(0xFFE91E63),
                        modifier = Modifier.size(32.dp)
                    )
                } else {
                    // Show a subtle "Vote" circle to indicate clickability
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .border(2.dp, Color.White.copy(alpha = 0.3f), CircleShape)
                    )
                }
            }
        }
    }
}

@Composable
fun StatusBadge(status: EventStatus) {
    val (backgroundColor, textColor, text) = when (status) {
        EventStatus.UPCOMING -> Triple(
            Color(0xFF4CAF50).copy(alpha = 0.2f),
            Color(0xFF4CAF50),
            "Upcoming"
        )
        EventStatus.ONGOING -> Triple(
            Color(0xFF2196F3).copy(alpha = 0.2f),
            Color(0xFF2196F3),
            "Ongoing"
        )
        EventStatus.FINISHED -> Triple(
            Color(0xFF9E9E9E).copy(alpha = 0.2f),
            Color(0xFF9E9E9E),
            "Finished"
        )
    }
    
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = backgroundColor,
        border = androidx.compose.foundation.BorderStroke(1.dp, textColor.copy(alpha = 0.5f))
    ) {
        Text(
            text = text.uppercase(),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            color = textColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
    }
}

