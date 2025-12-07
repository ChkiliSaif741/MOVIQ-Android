package tn.esprit.MOVIQ.Views.Roulette

import android.content.Context
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.core.*
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.zIndex
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import io.ktor.client.HttpClient
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.Models.Movie
import tn.esprit.MOVIQ.Models.SwipeAction
import tn.esprit.MOVIQ.ModelViews.Roulette.RouletteViewModel
import tn.esprit.MOVIQ.services.RecommendationService
import tn.esprit.MOVIQ.utils.TokenManager
import tn.esprit.MOVIQ.utils.ViewModelFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun MovieRouletteScreen(
    onNavigateBack: () -> Unit,
    onNavigateToDetails: (String) -> Unit,
    httpClient: HttpClient,
    tokenManager: TokenManager,
    viewModelFactory: ViewModelFactory,
    onShowSummary: () -> Unit = {},
    onShowPreferences: () -> Unit = {}
) {
    val viewModel: RouletteViewModel = viewModel(factory = viewModelFactory)
    
    val currentMovie by viewModel.currentMovie.collectAsState()
    val nextMovie by viewModel.nextMovie.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val swipeState by viewModel.swipeState.collectAsState()
    val blindMode by viewModel.blindMode.collectAsState()
    val sessionStats by viewModel.sessionStats.collectAsState()
    val totalSwipes by viewModel.totalSwipes.collectAsState()
    val progressPercentage = remember(totalSwipes) { viewModel.getProgressPercentage() }
    val preferenceInsights by viewModel.preferenceInsights.collectAsState()
    val aiRecommendations by viewModel.aiRecommendations.collectAsState()
    val isLoadingRecommendations by viewModel.isLoadingRecommendations.collectAsState()
    val aiRecommendationsErrorMessage by viewModel.aiRecommendationsErrorMessage.collectAsState()
    val watchlistMessage by viewModel.watchlistMessage.collectAsState()

    // Snackbar pour les messages
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // État pour afficher la Surprise Box
    var showSurpriseBox by remember { mutableStateOf(false) }
    var lastSurpriseBoxShown by remember { mutableStateOf(0) }
    
    // État pour savoir si on vient de swiper (pour afficher l'animation IA)
    var isSwiping by remember { mutableStateOf(false) }
    var lastSwipeAction by remember { mutableStateOf<SwipeAction?>(null) }
    
    
    // État pour afficher la notification de watchlist
    var showWatchlistNotification by remember { mutableStateOf(false) }
    var watchlistNotificationTitle by remember { mutableStateOf<String?>(null) }
    
    // Afficher la notification de watchlist
    LaunchedEffect(watchlistMessage) {
        watchlistMessage?.let { message ->
            // Extraire le titre du film du message
            val title = message.replace("✅ ", "").replace(" ajouté à 'Ma Watchlist'", "")
            watchlistNotificationTitle = title
            showWatchlistNotification = true
            // Auto-dismiss après 3 secondes
            kotlinx.coroutines.delay(3000)
            showWatchlistNotification = false
            viewModel.clearWatchlistMessage()
        }
    }

    // Gestion du bouton retour système
    androidx.activity.compose.BackHandler {
        onNavigateBack()
    }

    val showCooldown by viewModel.showCooldown.collectAsState()

    // Réinitialiser isSwiping quand le chargement est terminé et qu'un nouveau film est disponible, OU si on est en cooldown/erreur
    LaunchedEffect(isLoading, currentMovie?.id, showCooldown, errorMessage) {
        if (!isLoading && isSwiping) {
            if (currentMovie != null || showCooldown || errorMessage != null) {
                println("🎬 Réinitialisation de isSwiping: état terminé (Film=${currentMovie?.id != null}, Cooldown=$showCooldown, Error=${errorMessage != null})")
                isSwiping = false
                lastSwipeAction = null
            }
        }
    }

    // Charger les insights si assez de swipes
    LaunchedEffect(totalSwipes) {
        if (totalSwipes >= 20 && preferenceInsights == null) {
            viewModel.loadPreferenceInsights()
        }
    }
    
    val context = LocalContext.current
    
    // Haptique
    val performHaptic = remember(context) {
        {
            try {
                val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                    vibrator?.vibrate(
                        VibrationEffect.createOneShot(
                            50,
                            VibrationEffect.DEFAULT_AMPLITUDE
                        )
                    )
                } else {
                    @Suppress("DEPRECATION")
                    vibrator?.vibrate(50)
                }
            } catch (_: Exception) {
            }
        }
    }
    
    // Surprise Box tous les 20 swipes
    LaunchedEffect(sessionStats.totalSwipes) {
        val currentTotal = sessionStats.totalSwipes
        if (currentTotal > 0 && currentTotal >= 20 && currentTotal > lastSurpriseBoxShown) {
            if (currentTotal % 20 == 0) {
                lastSurpriseBoxShown = currentTotal
                // Charger les insights et recommandations
                if (preferenceInsights == null) {
                    viewModel.loadPreferenceInsights()
                }
                viewModel.loadAIRecommendations(18) // Augmenter à 8 films pour avoir plus de variété
                delay(500)
                showSurpriseBox = true
            }
        }
    }

    // Animations de swipe
    val offsetX by animateFloatAsState(
        targetValue = swipeState.offsetX,
        animationSpec = tween(300),
        label = "offsetX"
    )
    val offsetY by animateFloatAsState(
        targetValue = swipeState.offsetY,
        animationSpec = tween(300),
        label = "offsetY"
    )
    val rotation by animateFloatAsState(
        targetValue = swipeState.rotation,
        animationSpec = tween(300),
        label = "rotation"
    )

    // Fond cinéma premium : sombre, subtil, sans néon violent
    val bgTransition = rememberInfiniteTransition(label = "bgCinema")
    val bgShift by bgTransition.animateFloat(
        initialValue = 0f,
        targetValue = 700f,
        animationSpec = infiniteRepeatable(
            animation = tween(18000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bgShift"
    )
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF05040A),
                        Color(0xFF090013),
                        Color(0xFF14021E)
                    ),
                    start = Offset.Zero,
                    end = Offset(bgShift, bgShift)
                )
            )
    ) {
        // Spotlight effect (Radial Gradient) pour matcher iOS
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.15f),
                            Color.Transparent
                        ),
                        center = Offset(500f, 200f), // Simule top center
                        radius = 1200f
                    )
                )
        )
        // Légère bande plus sombre en bas (cinéma)
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(140.dp)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.9f)
                        )
                    )
                )
        )

        // Header IA & Progress
                        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 28.dp, start = 20.dp, end = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AIHeaderRibbon(
                totalSwipes = totalSwipes,
                hasInsights = preferenceInsights != null
            )

            if (totalSwipes > 0) {
                ProgressBarView(
                    progressPercentage = progressPercentage
                )
            }
        }

        // Zone centrale : cartes / états
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = 140.dp,     // espace sous le header
                    bottom = 120.dp,  // espace pour boutons
                    start = 20.dp,
                    end = 20.dp
                )
            ,
            contentAlignment = Alignment.Center
        ) {
            when {
                isSwiping -> {
                    // Afficher l'animation IA après un swipe (même si isLoading n'est pas encore true)
                    AILoadingAnimation(
                        swipeAction = lastSwipeAction
                    )
                }
                isLoading -> {
                    LoadingState()
                }

                showCooldown -> {
                    CooldownView(
                        viewModel = viewModel,
                        onShowPreferences = onShowPreferences,
                        onNavigateBack = onNavigateBack,
                        onShowSuggestions = {
                            scope.launch {
                                viewModel.loadAIRecommendations(18)
                                showSurpriseBox = true
                            }
                        }
                    )
                }

                errorMessage != null || currentMovie == null -> {
                    EmptyStateCard(
                        errorMessage = errorMessage,
                        onNavigateBack = onNavigateBack
                    )
                }

                    currentMovie != null -> {
                    // Carte suivante (derrière)
                        nextMovie?.let { movie ->
                            val nextCardScale = remember(offsetX) {
                                0.95f - (kotlin.math.min(kotlin.math.abs(offsetX) / 2000f, 0.05f))
                            }
                            val nextCardAlpha = remember(offsetX) {
                            0.35f + (kotlin.math.min(kotlin.math.abs(offsetX) / 1000f, 0.25f))
                            }
                            val nextCardOffset = remember(offsetX) {
                            20f - (kotlin.math.min(kotlin.math.abs(offsetX) / 24f, 20f))
                            }
                            
                            MovieCard(
                                movie = movie,
                                blindMode = blindMode,
                                preferenceInsights = preferenceInsights,
                                modifier = Modifier
                                .size(width = 300.dp, height = 480.dp)
                                    .scale(nextCardScale)
                                    .alpha(nextCardAlpha)
                                    .offset(y = nextCardOffset.dp)
                            )
                        }
                        
                        // Carte principale
                        currentMovie?.let { movie ->
                            LaunchedEffect(movie.id) {
                                viewModel.resetSwipeState()
                                // Réinitialiser l'état de swipe quand un nouveau film est chargé
                                isSwiping = false
                                lastSwipeAction = null
                            }
                            
                            val mainCardScale = remember(offsetX) {
                            1.0f - (kotlin.math.min(kotlin.math.abs(offsetX) / 1050f, 0.06f))
                            }
                            val mainCardAlpha = remember(offsetX) {
                            1.0f - (kotlin.math.min(kotlin.math.abs(offsetX) / 520f, 0.25f))
                            }
                            
                            MovieCard(
                                movie = movie,
                                blindMode = blindMode,
                                preferenceInsights = preferenceInsights,
                                onRevealTitle = {
                                    performHaptic()
                                },
                                modifier = Modifier
                                .size(width = 310.dp, height = 520.dp)
                                    .scale(mainCardScale)
                                    .alpha(mainCardAlpha)
                                    .pointerInput(movie.id) {
                                        detectDragGestures(
                                            onDragStart = {
                                                viewModel.updateSwipeState(0f, 0f)
                                                performHaptic()
                                            },
                                            onDragEnd = {
                                            val current = viewModel.currentMovie.value
                                            if (current != null && current.id == movie.id) {
                                                    val swipeState = viewModel.swipeState.value
                                                    // Déterminer l'action basée sur le swipe
                                                    when {
                                                        swipeState.offsetX > 100f -> {
                                                            isSwiping = true
                                                            lastSwipeAction = SwipeAction.LIKE
                                                        }
                                                        swipeState.offsetX < -100f -> {
                                                            isSwiping = true
                                                            lastSwipeAction = SwipeAction.DISLIKE
                                                        }
                                                        swipeState.offsetY < -100f -> {
                                                            isSwiping = true
                                                            lastSwipeAction = SwipeAction.SAVE_FOR_LATER
                                                        }
                                                    }
                                                    viewModel.handleSwipeEnd(movie)
                                                    performHaptic()
                                                } else {
                                                    viewModel.resetSwipeState()
                                                }
                                            }
                                        ) { change, dragAmount ->
                                            viewModel.addToSwipeState(dragAmount.x, dragAmount.y)
                                            
                                            if (kotlin.math.abs(viewModel.swipeState.value.offsetX) > 50) {
                                                performHaptic()
                                            }
                                        }
                                    }
                                        .offset(
                                    x = offsetX.dp,
                                    y = (offsetY + 50).dp   // Décale vers le bas
                                )
                                    .rotate(rotation)
                            )
                            
                        // Badge swipe overlay (LIKE / NOPE) - seulement si on n'est pas en train de charger et qu'on n'a pas swipé
                        if (kotlin.math.abs(offsetX) > 50 && !isLoading && !isSwiping) {
                            val isLike = offsetX > 0
                            SwipeBadgeOverlay(isLike = isLike)
                        }
                    }
                }
            }
        }
        
        // Bouton de retour (toujours visible)
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(top = 60.dp, start = 20.dp)
        ) {
            CircularActionButton(
                icon = Icons.Default.Home,
                bgColor = Color.Black.copy(alpha = 0.6f),
                borderColor = Color.White.copy(alpha = 0.2f),
                onClick = {
                    performHaptic()
                    onNavigateBack()
                }
            )
        }
        
        // Boutons flottants (cachés pendant le cooldown)
        if (!showCooldown) {
            // Bouton blind mode (haut gauche, sous le bouton retour)
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(top = 132.dp, start = 20.dp)
            ) {
                CircularActionButton(
                    icon = if (blindMode) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                    bgColor = Color.Black.copy(alpha = 0.6f),
                    borderColor = Color.White.copy(alpha = 0.25f),
                    onClick = {
                        performHaptic()
                        viewModel.toggleBlindMode()
                    }
                )
            }
            
            // Boutons flottants haut droite
            TopFloatingButtons(
                onShowSummary = { onShowSummary() },
                onShowPreferences = { onShowPreferences() },
                sessionStats = sessionStats,
                totalSwipes = totalSwipes,
                preferenceInsights = preferenceInsights,
                modifier = Modifier.align(Alignment.TopEnd)
            )

            // Boutons flottants bas centre
            BottomFloatingButtons(
                onDislike = {
                    currentMovie?.let {
                        performHaptic()
                        isSwiping = true
                        lastSwipeAction = SwipeAction.DISLIKE
                        viewModel.swipeMovie(it, SwipeAction.DISLIKE)
                    }
                },
                onShowDetails = {
                    currentMovie?.let {
                        performHaptic()
                        onNavigateToDetails(it.id)
                    }
                },
                onLike = {
                    currentMovie?.let {
                        performHaptic()
                        isSwiping = true
                        lastSwipeAction = SwipeAction.LIKE
                        viewModel.swipeMovie(it, SwipeAction.LIKE)
                    }
                },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        } else {
            // Pendant le cooldown, afficher seulement le bouton Psychology en haut à droite
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 60.dp, end = 20.dp)
            ) {
                CircularActionButton(
                    icon = Icons.Default.Psychology,
                    bgColor = Color(0xFFFFD700).copy(alpha = 0.7f),
                    borderColor = Color.White.copy(alpha = 0.25f),
                    onClick = {
                        performHaptic()
                        onShowPreferences()
                    }
                )
            }
        }
        
        // Surprise Box Pop-Corn
        if (showSurpriseBox) {
            PopCornSurpriseBox(
                preferenceInsights = preferenceInsights,
                recommendedMovies = if (isLoadingRecommendations) emptyList() else aiRecommendations,
                isLoadingRecommendations = isLoadingRecommendations,
                errorMessage = aiRecommendationsErrorMessage,
                onDismiss = {
                    println("🔙 MovieRouletteScreen: Fermeture de la Surprise Box")
                    showSurpriseBox = false
                },
                onAddToWatchlist = { movie ->
                    // Utiliser la fonction du ViewModel qui gère la création unique de la watchlist
                    viewModel.addMovieToWatchlist(movie.id, movie.title)
                },
                watchlistMessage = watchlistMessage // Passer le message de watchlist
            )
        }

        // Notification de watchlist (Overlay final)
        if (showWatchlistNotification && watchlistNotificationTitle != null) {
            WatchlistSuccessNotification(
                movieTitle = watchlistNotificationTitle!!,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 100.dp)
                    .zIndex(2000f)
            )
        }
    }
}

// --- États UI ---

@Composable
private fun AILoadingAnimation(
    swipeAction: SwipeAction?
) {
    var showBadge by remember { mutableStateOf(true) }
    var showAIMessage by remember { mutableStateOf(false) }
    
    // Réinitialiser l'animation à chaque nouveau swipe
    LaunchedEffect(swipeAction) {
        println("🎬 AILoadingAnimation LaunchedEffect: swipeAction=$swipeAction")
        showBadge = true
        showAIMessage = false
        delay(400) // Afficher le badge pendant 400ms
        println("🎬 AILoadingAnimation: Badge disparaît, affichage du message IA")
        showBadge = false
        delay(200) // Pause avant d'afficher le message IA
        showAIMessage = true
        println("🎬 AILoadingAnimation: Message IA affiché")
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(1000f), // Au-dessus de tout
        contentAlignment = Alignment.Center
    ) {
        // Badge like/dislike qui disparaît rapidement
        AnimatedVisibility(
            visible = showBadge,
            enter = fadeIn(animationSpec = tween(200)) + scaleIn(initialScale = 0.8f),
            exit = fadeOut(animationSpec = tween(300)) + scaleOut(targetScale = 1.2f)
        ) {
            Box(
                modifier = Modifier
                    .size(200.dp)
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                if (swipeAction == SwipeAction.LIKE) 
                                    Color(0xFF4CAF50).copy(alpha = 0.3f)
                                else 
                                    Color(0xFFF44336).copy(alpha = 0.3f),
                                Color.Transparent
                            )
                        ),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (swipeAction == SwipeAction.LIKE) "❤️" else "👎",
                    fontSize = 80.sp,
                    modifier = Modifier.scale(1.2f)
                )
            }
        }
        
        // Message IA avec animation attractive
        AnimatedVisibility(
            visible = showAIMessage,
            enter = fadeIn(animationSpec = tween(500)) + slideInVertically(
                initialOffsetY = { it / 2 },
                animationSpec = spring(
                    dampingRatio = 0.7f,
                    stiffness = 300f
                )
            ),
            exit = fadeOut(animationSpec = tween(300))
) {
    Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 40.dp)
            ) {
                // Animation de cerveau/IA qui pulse
                val infiniteTransition = rememberInfiniteTransition(label = "aiPulse")
                val scale by infiniteTransition.animateFloat(
                    initialValue = 0.9f,
                    targetValue = 1.1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(1000, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "scale"
                )
                
                val rotation by infiniteTransition.animateFloat(
                    initialValue = -5f,
                    targetValue = 5f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(2000, easing = LinearEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "rotation"
                )
                
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .scale(scale)
                        .rotate(rotation)
            .background(
                            brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF6B4CE5).copy(alpha = 0.3f),
                                    Color(0xFF6B4CE5).copy(alpha = 0.1f),
                                    Color.Transparent
                                )
                            ),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "🧠",
                        fontSize = 60.sp
                    )
                }
                
                // Message principal
                Text(
                    text = "IA en train d'analyser\nvotre profil",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    lineHeight = 28.sp
                )
                
                // Sous-message
                Text(
                    text = "Recherche du film parfait...",
                    fontSize = 16.sp,
                    color = Color.White.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center
                )
                
                // Indicateur de chargement animé
                val dots by infiniteTransition.animateFloat(
                    initialValue = 0f,
                    targetValue = 3f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(1500, easing = LinearEasing),
                        repeatMode = RepeatMode.Restart
                    ),
                    label = "dots"
                )
                
                Text(
                    text = ".".repeat(dots.toInt().coerceAtMost(3)),
                    fontSize = 24.sp,
                    color = Color(0xFFFFC107),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun LoadingState() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp)
            .shadow(18.dp, RoundedCornerShape(20.dp))
            .background(
                color = Color(0xFF0A0715),
                shape = RoundedCornerShape(20.dp)
            )
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.12f),
                shape = RoundedCornerShape(20.dp)
            )
            .padding(vertical = 24.dp, horizontal = 18.dp)
    ) {
        CircularProgressIndicator(
            color = Color(0xFFFFD700),
            modifier = Modifier.size(38.dp)
        )
        Text(
            text = "MOVIQ analyse les films pour vous...",
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Vos préférences, votre humeur et vos tendances récentes sont prises en compte.",
            fontSize = 12.sp,
            color = Color.White.copy(alpha = 0.7f),
            textAlign = TextAlign.Center,
            lineHeight = 18.sp
        )
    }
}

@Composable
private fun EmptyStateCard(
    errorMessage: String?,
    onNavigateBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .padding(32.dp)
            .shadow(18.dp, RoundedCornerShape(24.dp))
            .background(
                color = Color(0xFF0A0715),
                shape = RoundedCornerShape(24.dp)
            )
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.15f),
                shape = RoundedCornerShape(24.dp)
            )
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(
                        Color(0xFFFFD700).copy(alpha = 0.18f),
                        shape = CircleShape
                    )
            )
            Icon(
                imageVector = Icons.Default.Movie,
                contentDescription = null,
                tint = Color(0xFFFFD700),
                modifier = Modifier.size(28.dp)
            )
        }

        Text(
            text = errorMessage ?: "Aucun film disponible pour le moment",
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Text(
            text = "MOVIQ n’a plus de suggestions basées sur vos filtres actuels. Essayez plus tard ou modifiez vos critères.",
            color = Color.White.copy(alpha = 0.75f),
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            lineHeight = 18.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = onNavigateBack,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF6B4CE5)
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp)
        ) {
            Text(
                "Revenir",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(
                    vertical = 8.dp
                )
            )
        }
    }
}

// --- Bandeau IA en haut ---

@Composable
fun AIHeaderRibbon(
    totalSwipes: Int,
    hasInsights: Boolean
) {
    val label = when {
        hasInsights && totalSwipes >= 20 -> "Profil cinéphile personnalisé activé"
        totalSwipes >= 5 -> "MOVIQ apprend votre style de films"
        else -> "Commencez à swiper pour entraîner MOVIQ"
    }

    Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                Brush.horizontalGradient(
                        colors = listOf(
                        Color(0x661A0F2E),
                        Color(0x88200040),
                        Color(0x66120C22)
                    )
                ),
                RoundedCornerShape(999.dp)
            )
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.18f),
                shape = RoundedCornerShape(999.dp)
            )
            .padding(horizontal = 14.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                        .size(24.dp)
                        .background(
                            Color(0xFFFFD700).copy(alpha = 0.22f),
                            shape = CircleShape
                        )
                )
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = "AI",
                    tint = Color(0xFFFFD700),
                    modifier = Modifier.size(14.dp)
                )
            }
            Column {
                Text(
                    text = "MOVIQ · Assistant cinéma IA",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
                Text(
                    text = label,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.7f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Text(
            text = "$totalSwipes swipes",
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFFFFD700).copy(alpha = 0.9f)
        )
    }
}

// --- Progress bar IA ---

@Composable
fun ProgressBarView(
    progressPercentage: Float,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
                    .fillMaxWidth()
            .background(
                Color(0xFF0A0715),
                RoundedCornerShape(18.dp)
            )
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.15f),
                shape = RoundedCornerShape(18.dp)
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
            Text(
                    text = "Profil cinéma en construction",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White.copy(alpha = 0.95f)
                )
                Text(
                    text = "Plus vous swypez, plus les recommandations s’affinent.",
                    fontSize = 9.sp,
                fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.7f)
            )
            }
            Text(
                text = "${(progressPercentage * 100).toInt()}%",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFFD700)
            )
        }
        
            Box(
                modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(
                    Color.White.copy(alpha = 0.08f)
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progressPercentage.coerceIn(0f, 1f))
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFFFFD700),
                                Color(0xFFFF9800)
                            )
                        )
                    )
            )
        }
    }
}

// --- Top Floating Buttons ---


@Composable
fun TopFloatingButtons(
    onShowSummary: () -> Unit,
    onShowPreferences: () -> Unit,
    sessionStats: RouletteViewModel.SessionStats,
    totalSwipes: Int,
    preferenceInsights: tn.esprit.MOVIQ.Models.PreferenceInsights?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .padding(top = 60.dp, end = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        
        if (sessionStats.totalSwipes > 0 || totalSwipes > 0) {
            CircularActionButton(
                icon = Icons.Default.BarChart,
                bgColor = Color(0xFF6B4CE5).copy(alpha = 0.35f),
                borderColor = Color(0xFF6B4CE5).copy(alpha = 0.7f),
                onClick = onShowSummary
            )
        }
        
        if (totalSwipes >= 20) {
            CircularActionButton(
                icon = Icons.Default.Psychology,
                bgColor = (if (preferenceInsights != null) Color(0xFFFFD700) else Color.Black)
                    .copy(alpha = 0.7f),
                borderColor = Color.White.copy(alpha = 0.25f),
                onClick = onShowPreferences
            )
        }
    }
}

// --- Bottom Floating Buttons ---

@Composable
fun BottomFloatingButtons(
    onDislike: () -> Unit,
    onShowDetails: () -> Unit,
    onLike: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .padding(horizontal = 28.dp)
            .padding(bottom = 32.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        CircularActionButton(
            icon = Icons.Default.Close,
            bgColor = Color(0xFFB71C1C),
            borderColor = Color(0xFFFF5252),
            onClick = onDislike
        )
        
        CircularActionButton(
            icon = Icons.Default.Info,
            bgColor = Color.Black.copy(alpha = 0.7f),
            borderColor = Color.White.copy(alpha = 0.2f),
            onClick = onShowDetails
        )
        
        CircularActionButton(
            icon = Icons.Default.Favorite,
            bgColor = Color(0xFF2E7D32),
            borderColor = Color(0xFF81C784),
            onClick = onLike
        )
    }
}

// --- Bouton rond style MOVIQ ---

@Composable
fun CircularActionButton(
    icon: ImageVector,
    bgColor: Color,
    borderColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isPressed by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.9f else 1f,
        animationSpec = tween(50),
        label = "buttonScale"
    )
    
    Box(
        modifier = modifier
            .size(56.dp)
            .scale(scale)
            .clickable {
                isPressed = true
                onClick()
                scope.launch {
                    delay(50)
                    isPressed = false
                }
            }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(bgColor, CircleShape)
                .border(
                    width = 1.dp,
                    color = borderColor,
                    shape = CircleShape
                )
                .shadow(10.dp, CircleShape)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier
                    .size(22.dp)
                    .align(Alignment.Center)
            )
        }
    }
}

// --- Badge de swipe (LIKE / NOPE) ---

@Composable
private fun SwipeBadgeOverlay(isLike: Boolean) {
    Box(
    modifier = Modifier
        .offset(
            x = if (isLike) 80.dp else (-80).dp,
            y = (-180).dp
        )
)
 {
        Box(
            modifier = Modifier
                .width(150.dp)
                .height(52.dp)
                .background(
                    color = if (isLike)
                        Color(0xFF2E7D32).copy(alpha = 0.96f)
                    else
                        Color(0xFFB71C1C).copy(alpha = 0.96f),
                    shape = RoundedCornerShape(18.dp)
                )
                .border(
                    width = 1.dp,
                    color = Color.White.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(18.dp)
                )
                .shadow(12.dp, RoundedCornerShape(18.dp))
        ) {
            Text(
                text = if (isLike) "J'AIME ❤️" else "PAS POUR MOI 👎",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }
}

// --- Tag IA (réutilisable) ---

@Composable
fun AIGeneratedTag(
    text: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.Black.copy(alpha = 0.7f))
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.25f),
                shape = RoundedCornerShape(14.dp)
            )
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Star,
            contentDescription = "AI Enhanced",
            tint = Color(0xFFFFD700),
            modifier = Modifier.size(12.dp)
        )
        Text(
            text = text,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// --- Carte film principale ---

@Composable
fun MovieCard(
    movie: Movie,
    modifier: Modifier = Modifier,
    blindMode: Boolean = false,
    onRevealTitle: () -> Unit = {},
    preferenceInsights: tn.esprit.MOVIQ.Models.PreferenceInsights? = null
) {
    var isTitleRevealed by remember(movie.id, blindMode) { mutableStateOf(!blindMode) }
    
    LaunchedEffect(blindMode, movie.id) {
        isTitleRevealed = !blindMode
    }
    
    Card(
        modifier = modifier
            .shadow(18.dp, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF07040E)
        )
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            // Poster
            Box(
                modifier = Modifier
                .fillMaxWidth()
                    .height(360.dp)
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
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
                            tint = Color.White.copy(alpha = 0.5f),
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }

                // Bordure style MOVIQ
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .border(
                            width = 1.dp,
                            color = Color.White.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(20.dp)
                        )
                )

                // Tags IA en haut à gauche
                Column(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    getEmotionalTags(movie, preferenceInsights).take(2).forEach { tag ->
                        AIGeneratedTag(text = tag)
                    }
                }

                // Badge rating / match en haut à droite
                Box(
                        modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 18.dp, start = 18.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Black.copy(alpha = 0.7f))
                        .border(
                            width = 1.dp,
                            color = Color.White.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = Color(0xFFFFD700),
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = String.format("%.1f", movie.rating),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        val aiScore = getAiMatchScore(movie, preferenceInsights)
                        Text(
                            text = "${aiScore}%",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFFFD700)
                        )
                    }
                }
            }

            // Infos
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF07040E))
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val hook = generateHookPhrase(movie, preferenceInsights)
                if (hook.isNotEmpty()) {
                    Text(
                        text = hook,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White.copy(alpha = 0.75f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Titre (blind mode)
                if (blindMode && !isTitleRevealed) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "???",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            modifier = Modifier
                                .clickable {
                                    isTitleRevealed = true
                                    onRevealTitle()
                                }
                        )
                        Text(
                            text = "(toucher pour révéler le titre)",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                } else {
                    if (movie.title.isNotEmpty()) {
                        Text(
                            text = movie.title,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                
                // Genres, durée
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        movie.genres.take(2).forEach { genre ->
                            Text(
                                text = genre,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White.copy(alpha = 0.9f),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.White.copy(alpha = 0.08f))
                                    .border(
                                        width = 0.5.dp,
                                        color = Color.White.copy(alpha = 0.15f),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    
                Text(
                    text = "${movie.duration} min",
                        fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                        color = Color.White.copy(alpha = 0.8f)
                )
                }
                
                // Synopsis
                if (movie.overview.isNotEmpty()) {
                    Text(
                        text = movie.overview,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color.White.copy(alpha = 0.9f),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = "Sélection affinée en temps réel par MOVIQ.",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.6f),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

// --- Score AI simple ---

fun getAiMatchScore(
    movie: Movie,
    insights: tn.esprit.MOVIQ.Models.PreferenceInsights? = null
): Int {
    var base = (movie.rating * 10).coerceIn(0.0, 95.0)
    if (insights != null) {
        val matchesPreferredGenres = movie.genres.any { genre ->
            insights.preferredGenres.any { it.equals(genre, ignoreCase = true) }
        }
        if (matchesPreferredGenres) base += 5
    }
    return base.toInt().coerceIn(40, 99)
}

// --- Tags émotionnels IA ---

fun getEmotionalTags(
    movie: Movie,
    insights: tn.esprit.MOVIQ.Models.PreferenceInsights? = null
): List<String> {
    val tags = mutableListOf<String>()
    
    if (insights != null && insights.preferredGenres.isNotEmpty()) {
        movie.genres.forEach { genre ->
            if (insights.preferredGenres.any { it.equals(genre, ignoreCase = true) }) {
                when (genre.lowercase()) {
                    "action", "adventure" -> tags.add("Action énergique")
                    "romance", "drama" -> tags.add("Émotion forte")
                    "comedy" -> tags.add("Bonne humeur")
                    "thriller", "horror" -> tags.add("Tension & suspense")
                    "sci-fi", "fantasy" -> tags.add("Univers immersif")
                    "drama" -> tags.add("Drame intense")
                }
            }
        }

        when (insights.preferredTone.lowercase()) {
            "feel-good" -> tags.add("Feel-good")
            "dark" -> tags.add("Atmosphère sombre")
            "intense" -> tags.add("Intensité élevée")
            "light" -> tags.add("Léger & fluide")
        }
    }

    if (tags.isEmpty()) {
        movie.genres.forEach { genre ->
            when (genre.lowercase()) {
                "action", "adventure" -> tags.add("Action")
                "romance", "drama" -> tags.add("Romantique")
                "comedy" -> tags.add("Comédie")
                "thriller", "horror" -> tags.add("Thriller")
                "sci-fi", "fantasy" -> tags.add("SF / Fantasy")
                "drama" -> tags.add("Drame")
            }
        }
    }

    when {
        movie.rating >= 8.0 -> tags.add("Incontournable")
        movie.rating >= 7.0 -> tags.add("Recommandé")
        movie.rating < 5.0 -> tags.add("Curiosité")
    }

    if (tags.isEmpty()) {
        tags.addAll(listOf("À découvrir", "Tendance", "Original"))
    }
    
    return tags.distinct().take(3)
}

// --- Watchlist Success Notification ---

@Composable
fun WatchlistSuccessNotification(
    movieTitle: String,
    modifier: Modifier = Modifier
) {
    var isVisible by remember { mutableStateOf(false) }
    var scale by remember { mutableStateOf(0.8f) }
    var alpha by remember { mutableStateOf(0f) }
    
    LaunchedEffect(Unit) {
        // Animation d'apparition
        isVisible = true
        scale = 1f
        alpha = 1f
    }
    
    AnimatedVisibility(
        visible = isVisible,
        enter = slideInVertically(
            initialOffsetY = { -it },
            animationSpec = spring(
                dampingRatio = 0.7f,
                stiffness = 300f
            )
        ) + fadeIn(
            animationSpec = tween(300)
        ),
        exit = slideOutVertically(
            targetOffsetY = { -it },
            animationSpec = tween(300)
        ) + fadeOut(
            animationSpec = tween(300)
        )
    ) {
        Card(
            modifier = modifier
                .scale(scale)
                .alpha(alpha)
                .padding(horizontal = 20.dp)
                .shadow(
                    elevation = 20.dp,
                    shape = RoundedCornerShape(20.dp),
                    spotColor = Color(0xFFFFC107).copy(alpha = 0.5f)
                ),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF1A1A2E)
            ),
            border = androidx.compose.foundation.BorderStroke(
                width = 1.5.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFFFC107).copy(alpha = 0.6f),
                        Color(0xFF6B4CE5).copy(alpha = 0.4f)
                    )
                )
            )
        ) {
            Row(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Icône animée
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFFFFC107).copy(alpha = 0.3f),
                                    Color(0xFFFFC107).copy(alpha = 0.1f)
                                )
                            ),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    val rotation by animateFloatAsState(
                        targetValue = if (isVisible) 360f else 0f,
                        animationSpec = tween(800, easing = FastOutSlowInEasing),
                        label = "rotation"
                    )
                    
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color(0xFFFFC107).copy(alpha = 0.9f),
                        modifier = Modifier
                            .size(24.dp)
                            .rotate(rotation)
                    )
                }
                
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Ajouté à Ma Watchlist",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = movieTitle,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFFFC107),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                
                // Checkmark animé
                val checkmarkScale by animateFloatAsState(
                    targetValue = if (isVisible) 1f else 0f,
                    animationSpec = spring(
                        dampingRatio = 0.5f,
                        stiffness = 300f
                    ),
                    label = "checkmarkScale"
                )
                
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = Color(0xFF4CAF50),
                    modifier = Modifier
                        .size(32.dp)
                        .scale(checkmarkScale)
                )
            }
        }
    }
}

// --- Phrase hook IA ---

fun generateHookPhrase(
    movie: Movie,
    insights: tn.esprit.MOVIQ.Models.PreferenceInsights? = null
): String {
    val phrases = mutableListOf<String>()
    
    if (insights != null) {
        val matchesPreferredGenres = movie.genres.any { genre ->
            insights.preferredGenres.any { it.equals(genre, ignoreCase = true) }
        }
        
        if (matchesPreferredGenres) {
            when (insights.preferredTone.lowercase()) {
                "feel-good" -> phrases.add("MOVIQ a repéré un film qui devrait vous faire du bien.")
                "dark" -> phrases.add("Sélectionné pour votre goût des ambiances plus sombres.")
                "intense" -> phrases.add("Un film à forte intensité choisi pour vous.")
                else -> phrases.add("Aligné avec votre profil cinéma.")
            }
        }
        
        if (insights.preferredThemes.isNotEmpty()) {
            val matchingTheme = insights.preferredThemes.firstOrNull { theme ->
                movie.genres.any { genre ->
                    genre.equals(theme, ignoreCase = true) ||
                            genre.contains(theme, ignoreCase = true)
                }
            }
            if (matchingTheme != null) {
                phrases.add("MOVIQ a relevé votre attrait pour les histoires de ${matchingTheme.lowercase()}.")
            }
        }
    }
    
    movie.genres.forEach { genre ->
        when (genre.lowercase()) {
            "thriller" -> phrases.add("Un thriller qui devrait vous tenir en haleine.")
            "romance" -> phrases.add("Une histoire d’amour qui pourrait vous toucher.")
            "comedy" -> phrases.add("Une comédie sélectionnée pour vous faire sourire.")
            "action" -> phrases.add("Un concentré d’action du début à la fin.")
            "horror" -> phrases.add("Préparez-vous à quelques frissons.")
            "drama" -> phrases.add("Un drame porté par des personnages forts.")
            "sci-fi" -> phrases.add("Un voyage de science-fiction taillé pour votre curiosité.")
        }
    }

    when {
        movie.rating >= 8.5 -> phrases.add("Un film mis en avant comme un incontournable par MOVIQ.")
        movie.rating >= 7.5 -> phrases.add("Un film très bien noté qui mérite votre attention.")
        movie.rating >= 6.5 -> phrases.add("Une découverte intéressante choisie pour vous.")
    }

    return phrases.firstOrNull() ?: "Un film que MOVIQ pense que vous apprécierez."
}

// --- Cooldown View ---

@Composable
fun CooldownView(
    viewModel: RouletteViewModel,
    onShowPreferences: () -> Unit,
    onNavigateBack: () -> Unit,
    onShowSuggestions: () -> Unit
) {
    Column(
        modifier = Modifier
            .padding(32.dp)
            .shadow(24.dp, RoundedCornerShape(28.dp))
            .background(
                color = Color(0xFF0A0715).copy(alpha = 0.95f),
                shape = RoundedCornerShape(28.dp)
            )
            .border(
                width = 1.dp,
                color = Color(0xFFFFD700).copy(alpha = 0.3f),
                shape = RoundedCornerShape(28.dp)
            )
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Brain Icon with Glow
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(
                        Color(0xFFFFD700).copy(alpha = 0.15f),
                        CircleShape
                    )
            )
            Icon(
                imageVector = Icons.Default.Psychology,
                contentDescription = null,
                tint = Color(0xFFFFD700),
                modifier = Modifier.size(40.dp)
            )
        }
        
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "Analysis Complete!",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = "You've swiped 20 movies.\nMOVIQ has analyzed your preferences.",
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.8f),
                textAlign = TextAlign.Center
            )
        }
        
        val cooldownTimeRemaining by viewModel.cooldownTimeRemaining.collectAsState()

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(top = 4.dp)
        ) {
            Text(
                text = "Next session in:",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White.copy(alpha = 0.6f)
            )
            
            Text(
                text = cooldownTimeRemaining ?: "--:--:--",
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFFFFD700),
                modifier = Modifier
                    .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
        
        Button(
            onClick = onShowPreferences,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFFFD700)
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Text(
                text = "View my cinema profile",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black
            )
        }
        
        Button(
            onClick = onShowSuggestions,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.White.copy(alpha = 0.15f)
            ),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Movie,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "View my suggestions",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
        }
        
        Button(
            onClick = onNavigateBack,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Back to home",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White.copy(alpha = 0.6f)
            )
        }
    }
}
