package tn.esprit.MOVIQ.Views.Events

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.navigation.NavController
import coil.compose.AsyncImage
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
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(event?.name ?: "Details") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { navController.navigate("event_leaderboard/$eventId") }) {
                        Icon(Icons.Default.EmojiEvents, "Leaderboard")
                    }
                }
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
                    CircularProgressIndicator()
                }
            }
            eventDetails == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Événement introuvable")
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
                        EventHeader(event = event!!)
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
                            isMakingPrediction = isMakingPrediction
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EventHeader(event: Event) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column {
            if (event.bannerUrl != null) {
                AsyncImage(
                    model = event.bannerUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
                    contentScale = ContentScale.Crop
                )
            }
            
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = event.name,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${event.type} - ${event.edition}ème édition",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    StatusBadge(status = event.status ?: EventStatus.UPCOMING)
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Text(
                    text = event.description,
                    style = MaterialTheme.typography.bodyMedium
                )
                
                event.history?.let {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                event.officialLink?.let {
                    Spacer(modifier = Modifier.height(12.dp))
                    TextButton(onClick = { /* Open link */ }) {
                        Icon(Icons.Default.Link, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Lien officiel")
                    }
                }
            }
        }
    }
}

@Composable
fun UserStatsCard(participation: UserEventParticipation) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StatItem(
                label = "Points",
                value = "${participation.totalPoints}",
                icon = Icons.Default.Star
            )
            StatItem(
                label = "Predictions",
                value = "${participation.correctPredictions}/${participation.totalPredictions}",
                icon = Icons.Default.CheckCircle
            )
            StatItem(
                label = "Ranking",
                value = "#${participation.rank}",
                icon = Icons.Default.EmojiEvents
            )
        }
    }
}

@Composable
fun StatItem(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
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
    isMakingPrediction: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onExpandToggle)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = category.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${category.pointsValue} points",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    userPrediction?.let {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Your prediction: ${it.nomineeName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (it.isCorrect == true) Color(0xFF4CAF50) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Icon(
                    if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    null
                )
            }
            
            if (isExpanded) {
                Divider()
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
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
                            isMakingPrediction = isMakingPrediction
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NominationCard(
    nomination: AwardNomination,
    isSelected: Boolean,
    isWinner: Boolean,
    onClick: () -> Unit,
    isMakingPrediction: Boolean
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !isMakingPrediction, onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = when {
                isWinner -> Color(0xFFFFD700).copy(alpha = 0.2f)
                isSelected -> MaterialTheme.colorScheme.primaryContainer
                else -> MaterialTheme.colorScheme.surface
            }
        ),
        border = if (isSelected || isWinner) {
            androidx.compose.foundation.BorderStroke(
                2.dp,
                if (isWinner) Color(0xFFFFD700) else MaterialTheme.colorScheme.primary
            )
        } else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                nomination.movieData?.posterUrl?.let {
                    AsyncImage(
                        model = it,
                        contentDescription = null,
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop
                    )
                }
                Column {
                    Text(
                        text = nomination.nomineeName,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )
                    nomination.movieData?.let {
                        Text(
                            text = it.title,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isWinner) {
                    Icon(
                        Icons.Default.EmojiEvents,
                        "Gagnant",
                        tint = Color(0xFFFFD700),
                        modifier = Modifier.size(24.dp)
                    )
                }
                if (isSelected) {
                    Icon(
                        Icons.Default.CheckCircle,
                        "Your prediction",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Text(
                    text = "${nomination.predictionCount}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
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

