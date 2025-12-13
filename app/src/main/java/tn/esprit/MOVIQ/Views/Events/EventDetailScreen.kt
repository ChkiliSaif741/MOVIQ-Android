package tn.esprit.MOVIQ.Views.Events

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import tn.esprit.MOVIQ.Models.*
import tn.esprit.MOVIQ.ModelViews.Events.EventsViewModel
import tn.esprit.MOVIQ.Views.VideoBackground

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventDetailScreen(
    eventId: String,
    navController: NavController,
    viewModel: EventsViewModel
) {
    val eventDetails by viewModel.eventDetails.collectAsState()
    val isLoadingDetails by viewModel.isLoadingDetails.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    LaunchedEffect(eventId) {
        viewModel.loadEventDetails(eventId)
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
        VideoBackground(videoUri)

        // 🌑 Dark Overlay for Readability
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.8f))
        )

        if (isLoadingDetails) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color.White)
            }
        } else if (errorMessage != null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.Warning,
                        contentDescription = null,
                        tint = Color.Yellow,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(errorMessage!!, color = Color.White)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { viewModel.loadEventDetails(eventId) }) {
                        Text("Retry")
                    }
                }
            }
        } else if (event != null) {
            val categories = eventDetails?.categories ?: emptyList()
            val allNominations = remember(categories) {
                categories.flatMap { catWithNom ->
                    catWithNom.nominations.map { nom -> catWithNom.category to nom }
                }.distinctBy { (cat, nom) ->
                    "${cat.name}-${nom.nomineeName}"
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Header
                item(span = { GridItemSpan(maxLineSpan) }) {
                    EventHeader(
                        event = event,
                        onBack = { navController.popBackStack() },
                        getValidUrl = ::getValidUrl
                    )
                }

                // About Section
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "About the Event",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        if (event.description.isNotBlank()) {
                            Text(
                                text = event.description,
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color.White.copy(alpha = 0.7f),
                                lineHeight = 24.sp
                            )
                        }
                    }
                }

                // Categories Section
                if (allNominations.isNotEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Text(
                            text = "Awards & Nominees",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                        )
                    }

                    items(allNominations) { (category, nomination) ->
                        NominationShowcaseCard(
                            nomination = nomination,
                            categoryName = category.name,
                            getValidUrl = ::getValidUrl,
                            onClick = {
                                nomination.movieData?.id?.let { movieId ->
                                    navController.navigate("movieDetail/$movieId")
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EventHeader(
    event: Event,
    onBack: () -> Unit,
    getValidUrl: (String?) -> String?
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(400.dp)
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
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                loading = { Box(modifier = Modifier.fillMaxSize().background(Color(0xFF2D2D3A))) },
                error = { Box(modifier = Modifier.fillMaxSize().background(Color(0xFF2D2D3A))) }
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF2D2D3A))
            )
        }

        // 🌑 Gradient Overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.8f),
                            Color.Black
                        ),
                        startY = 300f
                    )
                )
        )
        
        // Back Button
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .padding(top = 48.dp, start = 16.dp)
                .align(Alignment.TopStart)
                .background(Color.Black.copy(alpha = 0.5f), CircleShape)
        ) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
        }

        // 📝 Content Overlay
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(24.dp)
        ) {
            // Badges
            Row(verticalAlignment = Alignment.CenterVertically) {
                event.status?.let { StatusBadge(it) }
                Spacer(modifier = Modifier.width(8.dp))
                
                Box(
                    modifier = Modifier
                        .background(Color.White.copy(0.1f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = event.type.toString(),
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = event.name,
                style = MaterialTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.Black
                ),
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.EmojiEvents, null, tint = Color.White.copy(0.8f), modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${event.edition}${getOrdinalSuffix(event.edition)} Edition",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 14.sp
                )
                
                Spacer(modifier = Modifier.width(16.dp))
                
                Icon(Icons.Default.CalendarToday, null, tint = Color.White.copy(0.8f), modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = formatDate(event.startDate),
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 14.sp
                )
            }
        }
    }
}

// CategoryHeader function removed as it is no longer used

@Composable
fun NominationShowcaseCard(
    nomination: AwardNomination,
    categoryName: String? = null,
    getValidUrl: (String?) -> String?,
    onClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        // Poster Image
        Box(
            modifier = Modifier
                .aspectRatio(2f/3f) // Cinematic aspect ratio
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF1E1E2C))
        ) {
            val posterUrl = getValidUrl(nomination.movieData?.posterUrl)
            if (posterUrl != null) {
                SubcomposeAsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(posterUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(
                    Icons.Default.Movie,
                    contentDescription = null,
                    tint = Color.White.copy(0.2f),
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            
            // Winner Badge
            if (nomination.isWinner) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 8.dp, y = (-8).dp)
                        .size(32.dp)
                        .background(Color.Black.copy(0.5f), CircleShape)
                        .padding(2.dp)
                ) {
                    Icon(
                        Icons.Default.EmojiEvents,
                        contentDescription = "Winner",
                        tint = Color(0xFFFFD700),
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Category Name (Tiny)
        if (categoryName != null) {
            Text(
                text = categoryName.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFE91E63),
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
        }
        
        // Info
        Text(
            text = nomination.nomineeName,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        
        nomination.movieData?.title?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(0.6f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun StatusBadge(status: EventStatus) {
    val (color, text) = when (status) {
        EventStatus.UPCOMING -> Color(0xFF4CAF50) to "UPCOMING"
        EventStatus.ONGOING -> Color(0xFF2196F3) to "ONGOING"
        EventStatus.FINISHED -> Color(0xFF9E9E9E) to "FINISHED"
    }

    Box(
        modifier = Modifier
            .background(color.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
            .border(1.dp, color.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            color = color,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

private fun formatDate(dateString: String): String {
    return try {
        val inputFormat = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", java.util.Locale.US)
        val outputFormat = java.text.SimpleDateFormat("MMMM yyyy", java.util.Locale.US)
        val date = inputFormat.parse(dateString)
        date?.let { outputFormat.format(it) } ?: ""
    } catch (e: Exception) {
        ""
    }
}

private fun getOrdinalSuffix(number: Int): String {
    return when {
        number % 100 in 11..13 -> "th"
        number % 10 == 1 -> "st"
        number % 10 == 2 -> "nd"
        number % 10 == 3 -> "rd"
        else -> "th"
    }
}
