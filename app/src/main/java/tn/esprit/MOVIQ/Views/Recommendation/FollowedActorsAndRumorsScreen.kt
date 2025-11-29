package tn.esprit.MOVIQ.Views.Recommendation

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.Models.ActorDetails
import tn.esprit.MOVIQ.Models.ActorRumor
import tn.esprit.MOVIQ.services.RecommendationService
import tn.esprit.MOVIQ.utils.FollowedActorsManager
import java.text.SimpleDateFormat
import java.util.*

enum class FollowedTab {
    ACTORS, RUMORS, UPCOMING
}

@Composable
fun FollowedActorsAndRumorsScreen(
    navController: NavController,
    initialTab: FollowedTab = FollowedTab.ACTORS
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(initialTab) }
    var followedActors by remember { mutableStateOf<List<ActorDetails>>(emptyList()) }
    var rumors by remember { mutableStateOf<List<ActorRumor>>(emptyList()) }
    var upcomingMovies by remember { mutableStateOf<List<tn.esprit.MOVIQ.Models.Movie>>(emptyList()) }
    var savedRumorsCount by remember { mutableStateOf(0) }
    var isLoadingActors by remember { mutableStateOf(true) }
    var isLoadingRumors by remember { mutableStateOf(false) }
    var isLoadingUpcoming by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val httpClient = tn.esprit.MOVIQ.utils.KtorConfig.client
    val service = RecommendationService(httpClient)
    
    // Load saved rumors count
    LaunchedEffect(Unit) {
        scope.launch {
            try {
                val saved = service.getSavedRumors()
                savedRumorsCount = saved.size
            } catch (e: Exception) {
                savedRumorsCount = 0
            }
        }
    }
    
    // Refresh count when returning from saved rumors screen
    LaunchedEffect(navController.currentBackStackEntry?.id) {
        if (selectedTab == FollowedTab.RUMORS) {
            scope.launch {
                try {
                    val saved = service.getSavedRumors()
                    savedRumorsCount = saved.size
                } catch (e: Exception) {
                    savedRumorsCount = 0
                }
            }
        }
    }
    
    // Load followed actors from backend first, fallback to local
    LaunchedEffect(Unit) {
        scope.launch {
            isLoadingActors = true
            
            // First, sync local actors to backend (migrate existing data)
            val localActors = FollowedActorsManager.getFollowedActors(context)
            if (localActors.isNotEmpty()) {
                println("📤 Found ${localActors.size} local actors, syncing to backend first...")
                try {
                    FollowedActorsManager.syncToBackend(context)
                } catch (e: Exception) {
                    println("⚠️ Failed to sync local actors to backend: ${e.message}")
                }
            }
            
            // Then, load from backend (server is source of truth)
            try {
                val syncedActors = FollowedActorsManager.syncFromBackend(context)
                println("🔄 Updating UI with ${syncedActors.size} actors from backend...")
                followedActors = syncedActors
                println("✅ UI updated: ${followedActors.size} actors displayed (from BACKEND)")
                if (followedActors.isNotEmpty()) {
                    println("   Actor names from BACKEND: ${followedActors.joinToString(", ") { it.name }}")
                    followedActors.forEach { actor ->
                        println("     - ${actor.name} (ID: ${actor.id})")
                    }
                }
            } catch (e: Exception) {
                // If sync fails, use local cache as fallback
                println("⚠️ Backend sync failed, using local cache as fallback: ${e.message}")
                e.printStackTrace()
                followedActors = FollowedActorsManager.getFollowedActors(context)
                println("⚠️ Displaying ${followedActors.size} actors from LOCAL CACHE (fallback)")
            } finally {
                isLoadingActors = false
                println("🏁 Loading completed. Displaying ${followedActors.size} actors")
            }
        }
    }
    
    // Load rumors when switching to rumors tab
    LaunchedEffect(selectedTab) {
        if (selectedTab == FollowedTab.RUMORS && rumors.isEmpty() && followedActors.isNotEmpty()) {
            isLoadingRumors = true
            val actorIds = followedActors.map { it.id }
            scope.launch {
                rumors = service.getActorRumors(actorIds)
                isLoadingRumors = false
            }
        }
        
        // Load upcoming movies when switching to upcoming tab
        if (selectedTab == FollowedTab.UPCOMING && upcomingMovies.isEmpty()) {
            isLoadingUpcoming = true
            scope.launch {
                upcomingMovies = service.getUpcomingMovies(limit = 20)
                isLoadingUpcoming = false
            }
        }
    }
    
    // Animated gradient background
    val infiniteTransition = rememberInfiniteTransition(label = "gradient")
    val gradientOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "gradient"
    )
    
    Box(modifier = Modifier.fillMaxSize()) {
        // Animated gradient background
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF0F0C29),
                            Color(0xFF302B63),
                            Color(0xFF24243e),
                            Color(0xFF1a1a2e)
                        ),
                        start = Offset(gradientOffset, gradientOffset),
                        end = Offset(gradientOffset + 1000f, gradientOffset + 1000f)
                    )
                )
        )
        
        Column(modifier = Modifier.fillMaxSize()) {
            // Magical Header with animated tabs
            AnimatedTabsHeader(
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it },
                followedActorsCount = followedActors.size,
                rumorsCount = rumors.size,
                upcomingMoviesCount = upcomingMovies.size,
                savedRumorsCount = savedRumorsCount,
                onBackClick = { navController.popBackStack() },
                navController = navController
            )
            
            // Content with smooth transitions
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    fadeIn(animationSpec = tween(300)) togetherWith
                    fadeOut(animationSpec = tween(300))
                },
                label = "tabContent"
            ) { tab ->
                when (tab) {
                    FollowedTab.ACTORS -> {
                        if (isLoadingActors) {
                            LoadingActorsState()
                        } else if (followedActors.isEmpty()) {
                            EmptyActorsState()
                        } else {
                            // Log what's being displayed
                            LaunchedEffect(followedActors.size) {
                                println("🎬 Displaying ${followedActors.size} actors in UI:")
                                followedActors.forEach { actor ->
                                    println("   👤 ${actor.name} (ID: ${actor.id})")
                                }
                            }
                            
                            MagicalActorsView(
                                actors = followedActors,
                                onActorClick = { actor ->
                                    val encodedName = java.net.URLEncoder.encode(actor.name, "UTF-8")
                                    val encodedProfilePath = java.net.URLEncoder.encode(actor.profilePath ?: "", "UTF-8")
                                    navController.navigate("actorDetail/${actor.id}/$encodedName//$encodedProfilePath")
                                },
                                onUnfollow = { actor ->
                                    // Remove from local first for immediate UI update
                                    followedActors = followedActors.filter { it.id != actor.id }
                                    // Sync to backend in background
                                    FollowedActorsManager.removeFollowedActor(context, actor.id)
                                }
                            )
                        }
                    }
                    FollowedTab.RUMORS -> {
                        if (isLoadingRumors) {
                            LoadingRumorsState()
                        } else if (rumors.isEmpty()) {
                            EmptyRumorsState(hasActors = followedActors.isNotEmpty())
                        } else {
                            MagicalRumorsFeed(
                                rumors = rumors,
                                onRumorClick = { rumor ->
                                    val rumorJson = com.google.gson.Gson().toJson(rumor)
                                    val encodedJson = java.net.URLEncoder.encode(rumorJson, "UTF-8")
                                    navController.navigate("rumorDetail/$encodedJson")
                                },
                                onActorClick = { rumor ->
                                    val encodedName = java.net.URLEncoder.encode(rumor.actorName, "UTF-8")
                                    val encodedProfilePath = java.net.URLEncoder.encode(rumor.actorProfileUrl ?: "", "UTF-8")
                                    navController.navigate("actorDetail/${rumor.actorId}/$encodedName//$encodedProfilePath")
                                }
                            )
                        }
                    }
                    FollowedTab.UPCOMING -> {
                        if (isLoadingUpcoming) {
                            LoadingUpcomingState()
                        } else if (upcomingMovies.isEmpty()) {
                            EmptyUpcomingState()
                        } else {
                            MagicalUpcomingMoviesView(
                                movies = upcomingMovies,
                                onMovieClick = { movie ->
                                    android.util.Log.d("FollowedActorsAndRumorsScreen", "🎬 Clicked on upcoming movie: ${movie.title} (ID: ${movie.id})")
                                    try {
                                        navController.navigate("movieDetail/${movie.id}")
                                        android.util.Log.d("FollowedActorsAndRumorsScreen", "✅ Navigation successful to movieDetail/${movie.id}")
                                    } catch (e: Exception) {
                                        android.util.Log.e("FollowedActorsAndRumorsScreen", "❌ Navigation error: ${e.message}", e)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AnimatedTabsHeader(
    selectedTab: FollowedTab,
    onTabSelected: (FollowedTab) -> Unit,
    followedActorsCount: Int,
    rumorsCount: Int,
    upcomingMoviesCount: Int,
    savedRumorsCount: Int,
    onBackClick: () -> Unit,
    navController: NavController
) {
    val tabs = listOf(
        Triple(FollowedTab.ACTORS, "Actors", followedActorsCount),
        Triple(FollowedTab.RUMORS, "Rumors", rumorsCount),
        Triple(FollowedTab.UPCOMING, "Upcoming", upcomingMoviesCount)
    )
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1a1a2e).copy(alpha = 0.95f),
                        Color.Transparent
                    )
                )
            )
            .padding(16.dp)
    ) {
        // Top bar with back button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        Color.White.copy(alpha = 0.1f),
                        CircleShape
                    )
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }
            
            Text(
                text = "My Favorites",
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                letterSpacing = 0.5.sp,
                modifier = Modifier.weight(1f)
            )
            
            // Saved Rumors Button (only show in RUMORS tab)
            if (selectedTab == FollowedTab.RUMORS) {
                Box {
                    IconButton(
                        onClick = {
                            navController.navigate("savedRumors")
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .background(
                                Color(0xFF4DABF7).copy(alpha = 0.2f),
                                CircleShape
                            )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bookmark,
                            contentDescription = "Saved Rumors",
                            tint = Color(0xFF4DABF7)
                        )
                    }
                    
                    // Badge with count
                    if (savedRumorsCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(20.dp)
                                .background(
                                    Color(0xFFFF6B6B),
                                    CircleShape
                                )
                        ) {
                            Text(
                                text = if (savedRumorsCount > 99) "99+" else savedRumorsCount.toString(),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                    }
                }
            } else {
                Spacer(modifier = Modifier.width(48.dp))
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Animated tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Color.White.copy(alpha = 0.1f),
                    RoundedCornerShape(20.dp)
                )
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            tabs.forEach { (tab, label, count) ->
                val isSelected = selectedTab == tab
                
                val animatedAlpha by animateFloatAsState(
                    targetValue = if (isSelected) 1f else 0.6f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    ),
                    label = "tabAlpha"
                )
                
                val scale by animateFloatAsState(
                    targetValue = if (isSelected) 1.05f else 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy
                    ),
                    label = "tabScale"
                )
                
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .scale(scale)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (isSelected) {
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFF6366F1),
                                        Color(0xFF8B5CF6),
                                        Color(0xFFEC4899)
                                    )
                                )
                            } else {
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.Transparent
                                    )
                                )
                            }
                        )
                        .clickable { onTabSelected(tab) }
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = label,
                            fontSize = 16.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = Color.White.copy(alpha = animatedAlpha),
                            letterSpacing = 0.5.sp
                        )
                        
                        Box(
                            modifier = Modifier
                                .background(
                                    Color.White.copy(alpha = if (isSelected) 0.3f else 0.15f),
                                    CircleShape
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = count.toString(),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MagicalActorsView(
    actors: List<ActorDetails>,
    onActorClick: (ActorDetails) -> Unit,
    onUnfollow: (ActorDetails) -> Unit
) {
    val listState = rememberLazyListState()
    
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        itemsIndexed(actors) { index, actor ->
            key(actor.id) {
                MagicalActorCard(
                    actor = actor,
                    index = index,
                    onActorClick = { onActorClick(actor) },
                    onUnfollow = { onUnfollow(actor) }
                )
            }
        }
    }
}

@Composable
private fun MagicalActorCard(
    actor: ActorDetails,
    index: Int,
    onActorClick: () -> Unit,
    onUnfollow: () -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }
    
    // Entry animation delay based on index
    val delay = index * 100
    var animated by remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(delay.toLong())
        animated = true
    }
    
    val translateY by animateDpAsState(
        targetValue = if (animated) 0.dp else 50.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "translateY"
    )
    
    val alpha by animateFloatAsState(
        targetValue = if (animated) 1f else 0f,
        animationSpec = tween(400),
        label = "alpha"
    )
    
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy
        ),
        label = "scale"
    )
    
    // Parallax effect - simplified without scroll state
    val parallaxOffset = 0f
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .offset(y = translateY)
            .alpha(alpha)
            .scale(scale)
            .shadow(
                elevation = if (isPressed) 8.dp else 24.dp,
                shape = RoundedCornerShape(24.dp),
                spotColor = Color(0xFF6366F1).copy(alpha = 0.5f)
            )
            .clickable(onClick = onActorClick)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        tryAwaitRelease()
                        isPressed = false
                    }
                )
            }
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.Transparent
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.15f),
                                Color.White.copy(alpha = 0.05f)
                            ),
                            start = Offset(0f, 0f),
                            end = Offset(1000f, 1000f)
                        )
                    )
            ) {
                // Glassmorphism effect
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Color.White.copy(alpha = 0.1f),
                            RoundedCornerShape(24.dp)
                        )
                        .blur(20.dp)
                )
                
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Profile Image with animated border
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                    ) {
                        val borderAnimation = rememberInfiniteTransition(label = "border")
                        val borderWidth by borderAnimation.animateFloat(
                            initialValue = 2f,
                            targetValue = 4f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(2000, easing = FastOutSlowInEasing),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "borderWidth"
                        )
                        
                        // Animated border gradient
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            Color(0xFF6366F1),
                                            Color(0xFF8B5CF6),
                                            Color(0xFFEC4899),
                                            Color(0xFF6366F1)
                                        )
                                    ),
                                    CircleShape
                                )
                                .padding(borderWidth.dp)
                        ) {
                            if (actor.profileUrl != null) {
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
                                            Brush.linearGradient(
                                                colors = listOf(
                                                    Color(0xFF6366F1),
                                                    Color(0xFF8B5CF6)
                                                )
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = actor.name.take(2).uppercase(),
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                    
                    // Actor Info
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = actor.name,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            letterSpacing = 0.3.sp
                        )
                        
                        if (!actor.knownForDepartment.isNullOrEmpty()) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Work,
                                    contentDescription = null,
                                    tint = Color(0xFF8B5CF6),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = actor.knownForDepartment,
                                    fontSize = 14.sp,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                            }
                        }
                        
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Movie,
                                    contentDescription = null,
                                    tint = Color(0xFFEC4899),
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "${actor.totalMovies}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = "films",
                                    fontSize = 12.sp,
                                    color = Color.White.copy(alpha = 0.7f)
                                )
                            }
                            
                            if (actor.averageRating != "0.0") {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = null,
                                        tint = Color(0xFFFFD700),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = actor.averageRating,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                    
                    // Unfollow Button
                    IconButton(
                        onClick = onUnfollow,
                        modifier = Modifier
                            .size(48.dp)
                            .background(
                                Color(0xFFFF6B6B).copy(alpha = 0.15f),
                                CircleShape
                            )
                    ) {
                        Icon(
                            imageVector = Icons.Default.PersonRemove,
                            contentDescription = "Unfollow",
                            tint = Color(0xFFFF6B6B),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MagicalRumorsFeed(
    rumors: List<ActorRumor>,
    onRumorClick: (ActorRumor) -> Unit,
    onActorClick: (ActorRumor) -> Unit
) {
    val listState = rememberLazyListState()
    
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        itemsIndexed(rumors) { index, rumor ->
            key(rumor.id) {
                MagicalRumorCard(
                    rumor = rumor,
                    index = index,
                    onRumorClick = { onRumorClick(rumor) },
                    onActorClick = { onActorClick(rumor) }
                )
            }
        }
    }
}

@Composable
private fun MagicalRumorCard(
    rumor: ActorRumor,
    index: Int,
    onRumorClick: () -> Unit,
    onActorClick: () -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }
    
    // Entry animation
    val delay = index * 100
    var animated by remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(delay.toLong())
        animated = true
    }
    
    val translateY by animateDpAsState(
        targetValue = if (animated) 0.dp else 80.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "rumorTranslateY"
    )
    
    val alpha by animateFloatAsState(
        targetValue = if (animated) 1f else 0f,
        animationSpec = tween(400),
        label = "rumorAlpha"
    )
    
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy
        ),
        label = "rumorScale"
    )
    
    // Get type color with gradient
    val typeColors = when (rumor.type) {
        "upcoming_project" -> listOf(Color(0xFF4DABF7), Color(0xFF3B82F6))
        "trending" -> listOf(Color(0xFFFF6B6B), Color(0xFFEF4444))
        "recent_release" -> listOf(Color(0xFF51CF66), Color(0xFF22C55E))
        else -> listOf(Color(0xFF845EF7), Color(0xFF6366F1))
    }
    
    val typeLabel = when (rumor.type) {
        "upcoming_project" -> "🎬 Upcoming Project"
        "trending" -> "🔥 Trending Now"
        "recent_release" -> "✨ New Release"
        else -> "📰 Latest News"
    }
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .offset(y = translateY)
            .alpha(alpha)
            .scale(scale)
            .shadow(
                elevation = if (isPressed) 12.dp else 24.dp,
                shape = RoundedCornerShape(28.dp),
                spotColor = typeColors.first().copy(alpha = 0.5f)
            )
            .clickable {
                isPressed = true
                kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main).launch {
                    kotlinx.coroutines.delay(150)
                    isPressed = false
                    onRumorClick()
                }
            }
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.Transparent
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                typeColors.first().copy(alpha = 0.2f),
                                typeColors.last().copy(alpha = 0.1f),
                                Color.Transparent
                            ),
                            start = Offset(0f, 0f),
                            end = Offset(1000f, 1000f)
                        )
                    )
            ) {
                // Glassmorphism
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Color.White.copy(alpha = 0.1f),
                            RoundedCornerShape(28.dp)
                        )
                        .blur(30.dp)
                )
                
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                ) {
                    // Header with actor and type
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Actor profile
                        if (rumor.actorProfileUrl != null) {
                            AsyncImage(
                                model = rumor.actorProfileUrl,
                                contentDescription = rumor.actorName,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .shadow(8.dp, CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            colors = typeColors
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = rumor.actorName.take(2).uppercase(),
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                        
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = rumor.actorName,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            Brush.linearGradient(colors = typeColors)
                                        )
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = typeLabel,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                                
                                if (rumor.verified) {
                                    Icon(
                                        imageVector = Icons.Default.Verified,
                                        contentDescription = "Verified",
                                        tint = Color(0xFF4DABF7),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                        
                        Text(
                            text = formatRumorDate(rumor.date),
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.6f)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Title with gradient
                    Text(
                        text = rumor.title,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Content (preview only)
                    Text(
                        text = rumor.content,
                        fontSize = 15.sp,
                        color = Color.White.copy(alpha = 0.9f),
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = 22.sp,
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    if (rumor.content.length > 150) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Read more",
                                fontSize = 13.sp,
                                color = typeColors.first(),
                                fontWeight = FontWeight.Bold
                            )
                            Icon(
                                imageVector = Icons.Default.ArrowForward,
                                contentDescription = null,
                                tint = typeColors.first(),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    
                    // Image if available
                    if (rumor.imageUrl != null) {
                        Spacer(modifier = Modifier.height(16.dp))
                        AsyncImage(
                            model = rumor.imageUrl,
                            contentDescription = rumor.title,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .shadow(12.dp, RoundedCornerShape(20.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Action button with gradient
                    Button(
                        onClick = onActorClick,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent
                        ),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(colors = typeColors),
                                    RoundedCornerShape(16.dp)
                                )
                                .padding(vertical = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "View Profile",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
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
private fun EmptyActorsState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF6366F1).copy(alpha = 0.3f),
                                Color(0xFF8B5CF6).copy(alpha = 0.3f)
                            )
                        ),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PersonAdd,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.6f),
                    modifier = Modifier.size(64.dp)
                )
            }
            
            Text(
                text = "No Followed Actors",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            
            Text(
                text = "Start following your favorite actors to see them here and get personalized news!",
                fontSize = 15.sp,
                color = Color.White.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )
        }
    }
}

@Composable
private fun EmptyRumorsState(hasActors: Boolean) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFFEC4899).copy(alpha = 0.3f),
                                Color(0xFF8B5CF6).copy(alpha = 0.3f)
                            )
                        ),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Newspaper,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.6f),
                    modifier = Modifier.size(64.dp)
                )
            }
            
            Text(
                text = if (hasActors) "No Rumors Yet" else "No Rumors Available",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            
            Text(
                text = if (hasActors) {
                    "Stay tuned! News and updates from your followed actors will appear here soon."
                } else {
                    "Follow actors to see their latest news, upcoming projects, and trending updates!"
                },
                fontSize = 15.sp,
                color = Color.White.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )
        }
    }
}

@Composable
private fun LoadingActorsState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(48.dp),
                color = Color(0xFF6366F1),
                strokeWidth = 4.dp
            )
            Text(
                text = "Loading actors...",
                fontSize = 16.sp,
                color = Color.White.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
private fun LoadingRumorsState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(48.dp),
                color = Color(0xFF6366F1),
                strokeWidth = 4.dp
            )
            Text(
                text = "Loading rumors...",
                fontSize = 16.sp,
                color = Color.White.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
private fun LoadingUpcomingState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(48.dp),
                color = Color(0xFF6366F1),
                strokeWidth = 4.dp
            )
            Text(
                text = "Loading upcoming movies...",
                fontSize = 16.sp,
                color = Color.White.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
private fun EmptyUpcomingState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF4DABF7).copy(alpha = 0.3f),
                                Color(0xFF3B82F6).copy(alpha = 0.3f)
                            )
                        ),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Movie,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.6f),
                    modifier = Modifier.size(64.dp)
                )
            }
            
            Text(
                text = "No Upcoming Movies",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            
            Text(
                text = "Check back soon for new upcoming releases!",
                fontSize = 15.sp,
                color = Color.White.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )
        }
    }
}

@Composable
private fun MagicalUpcomingMoviesView(
    movies: List<tn.esprit.MOVIQ.Models.Movie>,
    onMovieClick: (tn.esprit.MOVIQ.Models.Movie) -> Unit
) {
    val listState = rememberLazyListState()
    
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
            itemsIndexed(movies) { index, movie ->
            key(movie.id) {
                MagicalUpcomingMovieCard(
                    movie = movie,
                    index = index,
                    onMovieClick = {
                        android.util.Log.d("FollowedActorsAndRumorsScreen", "🎬 Card clicked for movie: ${movie.title} (ID: ${movie.id})")
                        onMovieClick(movie)
                    }
                )
            }
        }
    }
}

@Composable
private fun MagicalUpcomingMovieCard(
    movie: tn.esprit.MOVIQ.Models.Movie,
    index: Int,
    onMovieClick: () -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    
    // Entry animation delay based on index
    val delay = index * 100
    var animated by remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(delay.toLong())
        animated = true
    }
    
    val translateY by animateDpAsState(
        targetValue = if (animated) 0.dp else 50.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "translateY"
    )
    
    val alpha by animateFloatAsState(
        targetValue = if (animated) 1f else 0f,
        animationSpec = tween(400),
        label = "alpha"
    )
    
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy
        ),
        label = "scale"
    )
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .offset(y = translateY)
            .alpha(alpha)
            .scale(scale)
            .shadow(
                elevation = if (isPressed) 8.dp else 24.dp,
                shape = RoundedCornerShape(24.dp),
                spotColor = Color(0xFF4DABF7).copy(alpha = 0.5f)
            )
            .clickable(
                onClick = {
                    android.util.Log.d("FollowedActorsAndRumorsScreen", "🎬 Clickable onClick triggered for movie: ${movie.title}")
                    onMovieClick()
                },
                interactionSource = interactionSource,
                indication = null
            )
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        tryAwaitRelease()
                        isPressed = false
                    },
                    onTap = {
                        android.util.Log.d("FollowedActorsAndRumorsScreen", "🎬 Tap gesture detected")
                        onMovieClick()
                    }
                )
            }
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.Transparent
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.15f),
                                Color.White.copy(alpha = 0.05f)
                            ),
                            start = Offset(0f, 0f),
                            end = Offset(1000f, 1000f)
                        )
                    )
            ) {
                // Glassmorphism effect
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Color.White.copy(alpha = 0.1f),
                            RoundedCornerShape(24.dp)
                        )
                        .blur(20.dp)
                )
                
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Movie Poster
                    Box(
                        modifier = Modifier
                            .width(100.dp)
                            .height(150.dp)
                    ) {
                        if (movie.posterUrl != null) {
                            AsyncImage(
                                model = movie.posterUrl,
                                contentDescription = movie.title,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(16.dp)),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(
                                                Color(0xFF4DABF7),
                                                Color(0xFF3B82F6)
                                            )
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = movie.title.take(2).uppercase(),
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                    
                    // Movie Info
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = movie.title,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            letterSpacing = 0.3.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        
                        if (movie.releaseDate != null) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CalendarMonth,
                                    contentDescription = null,
                                    tint = Color(0xFF4DABF7),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = formatReleaseDate(movie.releaseDate),
                                    fontSize = 14.sp,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                            }
                        }
                        
                        if (movie.rating > 0) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = Color(0xFFFFD700),
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = String.format("%.1f", movie.rating),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                        
                        if (movie.genre.isNotEmpty()) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(top = 4.dp)
                            ) {
                                movie.genre.take(2).forEach { genre ->
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                Color(0xFF4DABF7).copy(alpha = 0.2f)
                                            )
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = genre,
                                            fontSize = 11.sp,
                                            color = Color(0xFF4DABF7),
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                    }
                    
                    // Arrow icon
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = "View Details",
                        tint = Color.White.copy(alpha = 0.6f),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

private fun formatReleaseDate(dateString: String): String {
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val outputFormat = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
        val date = inputFormat.parse(dateString) ?: return dateString
        outputFormat.format(date)
    } catch (e: Exception) {
        dateString
    }
}

private fun formatRumorDate(dateString: String): String {
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
        val outputFormat = SimpleDateFormat("MMM d", Locale.getDefault())
        val date = inputFormat.parse(dateString) ?: return dateString
        outputFormat.format(date)
    } catch (e: Exception) {
        try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val outputFormat = SimpleDateFormat("MMM d", Locale.getDefault())
            val date = inputFormat.parse(dateString) ?: return dateString
            outputFormat.format(date)
        } catch (e2: Exception) {
            dateString
        }
    }
}
