package tn.esprit.MOVIQ.Views.Roulette

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import tn.esprit.MOVIQ.Models.Movie
import tn.esprit.MOVIQ.Models.SwipeAction
import tn.esprit.MOVIQ.ModelViews.Roulette.RouletteViewModel
import tn.esprit.MOVIQ.services.RouletteService
import tn.esprit.MOVIQ.utils.TokenManager
import tn.esprit.MOVIQ.utils.ViewModelFactory
import io.ktor.client.HttpClient
import androidx.compose.ui.geometry.Offset
import android.os.Vibrator
import android.os.VibrationEffect
import android.content.Context
import kotlinx.coroutines.delay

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
    
    // Charger les insights au montage si on a assez de swipes
    LaunchedEffect(totalSwipes) {
        if (totalSwipes >= 10 && preferenceInsights == null) {
            viewModel.loadPreferenceInsights()
        }
    }
    
    val context = LocalContext.current
    
    // Fonction helper pour le feedback haptique (stabilisée avec remember)
    val performHaptic = remember(context) {
        {
            try {
                val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                    vibrator?.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator?.vibrate(50)
                }
            } catch (e: Exception) {
                // Ignore si le vibrator n'est pas disponible
            }
        }
    }
    
    // Afficher le résumé après 10 swipes (automatiquement)
    var lastSummaryShown by remember { mutableStateOf(0) }
    LaunchedEffect(sessionStats.totalSwipes) {
        val currentTotal = sessionStats.totalSwipes
        println("📊 Résumé check: currentTotal=$currentTotal, lastSummaryShown=$lastSummaryShown")
        // Afficher le résumé tous les 10 swipes
        if (currentTotal > 0 && currentTotal >= 10 && currentTotal > lastSummaryShown) {
            // Vérifier si c'est un multiple de 10
            if (currentTotal % 10 == 0) {
                println("✅ Affichage du résumé pour $currentTotal swipes")
                lastSummaryShown = currentTotal
                // Délai pour éviter l'affichage immédiat
                kotlinx.coroutines.delay(800)
                onShowSummary()
            }
        }
    }
    
    // Animations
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
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF6B4CE5),
                        Color(0xFF1a1a2e)
                    )
                )
            )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Bouton retour (gauche)
                IconButton(
                    onClick = { 
                        println("🔙 Bouton retour cliqué - appel de onNavigateBack()")
                        performHaptic()
                        try {
                            onNavigateBack()
                            println("✅ onNavigateBack() appelé avec succès")
                        } catch (e: Exception) {
                            println("❌ Erreur lors de onNavigateBack(): ${e.message}")
                        }
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "Retour",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                
                // Titre (centre)
                Text(
                    text = "Movie Roulette",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                
                // Boutons d'action (droite)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Bouton pour afficher le résumé (AVANT l'icône œil)
                    if (sessionStats.totalSwipes > 0 || totalSwipes > 0) {
                        IconButton(
                            onClick = { 
                                performHaptic()
                                println("📊 Bouton résumé cliqué - totalSwipes: $totalSwipes, sessionStats.totalSwipes: ${sessionStats.totalSwipes}")
                                println("📊 Likes: ${sessionStats.likes}, Dislikes: ${sessionStats.dislikes}")
                                try {
                                    onShowSummary()
                                    println("✅ onShowSummary() appelé avec succès")
                                } catch (e: Exception) {
                                    println("❌ Erreur lors de onShowSummary(): ${e.message}")
                                }
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                Icons.Default.BarChart,
                                contentDescription = "Résumé de session",
                                tint = Color(0xFF6B4CE5),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    
                    // Toggle Blind Mode (icône œil)
                    IconButton(
                        onClick = { 
                            println("👁️ Toggle Blind Mode cliqué - état actuel: $blindMode")
                            performHaptic()
                            viewModel.toggleBlindMode()
                            println("✅ Blind Mode changé - nouvel état: ${viewModel.blindMode.value}")
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            if (blindMode) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = "Mode Blind",
                            tint = if (blindMode) Color(0xFF6B4CE5) else Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    
                    // Bouton pour voir le profil de préférences IA (remplace Settings)
                    if (totalSwipes >= 10) {
                        IconButton(
                            onClick = { 
                                performHaptic()
                                println("🤖 Profil IA cliqué - totalSwipes: $totalSwipes")
                                viewModel.loadPreferenceInsights()
                                onShowPreferences()
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                Icons.Default.Info,
                                contentDescription = "Profil IA",
                                tint = if (preferenceInsights != null) Color(0xFF6B4CE5) else Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
            
            // Zone des cartes
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                when {
                    isLoading -> {
                        CircularProgressIndicator(color = Color.White)
                    }
                    errorMessage != null || currentMovie == null -> {
                        // Afficher un message d'erreur avec un bouton pour revenir
                        Column(
                            modifier = Modifier.padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                Icons.Default.Movie,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.7f),
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = errorMessage ?: "Aucun film disponible",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Vous avez peut-être swipé tous les films disponibles !",
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 14.sp,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(24.dp))
                            Button(
                                onClick = onNavigateBack,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF6B4CE5)
                                )
                            ) {
                                Text("Retour", color = Color.White)
                            }
                        }
                    }
                    currentMovie != null -> {
                        // Carte suivante (en arrière)
                        nextMovie?.let { movie ->
                            MovieCard(
                                movie = movie,
                                blindMode = blindMode,
                                preferenceInsights = preferenceInsights,
                                modifier = Modifier
                                    .size(width = 320.dp, height = 580.dp)
                                    .scale(0.95f)
                                    .alpha(0.7f)
                                    .offset(y = 20.dp)
                            )
                        }
                        
                        // Carte principale
                        currentMovie?.let { movie ->
                            // Réinitialiser l'offset quand le film change
                            LaunchedEffect(movie.id) {
                                viewModel.resetSwipeState()
                            }
                            
                            MovieCard(
                                movie = movie,
                                blindMode = blindMode,
                                preferenceInsights = preferenceInsights,
                                onRevealTitle = {
                                    performHaptic()
                                },
                                modifier = Modifier
                                    .size(width = 320.dp, height = 580.dp)
                                    .pointerInput(movie.id) {
                                        detectDragGestures(
                                            onDragStart = {
                                                // Réinitialiser l'offset au début d'un nouveau geste de drag
                                                viewModel.updateSwipeState(0f, 0f)
                                                performHaptic()
                                                println("🎯 Drag started for movie: ${movie.id}")
                                            },
                                            onDragEnd = {
                                                println("🎯 Drag ended. OffsetX: ${viewModel.swipeState.value.offsetX}, OffsetY: ${viewModel.swipeState.value.offsetY}")
                                                // Vérifier que le film correspond toujours au film actuel avant de traiter le swipe
                                                val currentMovie = viewModel.currentMovie.value
                                                if (currentMovie != null && currentMovie.id == movie.id) {
                                                    viewModel.handleSwipeEnd(movie)
                                                    performHaptic()
                                                } else {
                                                    // Si le film a changé pendant le drag, réinitialiser
                                                    viewModel.resetSwipeState()
                                                }
                                            }
                                        ) { change, dragAmount ->
                                            // Ajouter le déplacement relatif à l'offset actuel (accumulation)
                                            viewModel.addToSwipeState(dragAmount.x, dragAmount.y)
                                            
                                            // Feedback haptique pendant le drag si on dépasse le seuil
                                            if (kotlin.math.abs(viewModel.swipeState.value.offsetX) > 50) {
                                                performHaptic()
                                            }
                                        }
                                    }
                                    .offset(x = offsetX.dp, y = offsetY.dp)
                                    .rotate(rotation)
                            )
                            
                            // Badge LIKE/NOPE
                            if (kotlin.math.abs(offsetX) > 50) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .offset(
                                            x = if (offsetX > 0) 120.dp else (-120).dp,
                                            y = (-200).dp
                                        )
                                ) {
                                    Text(
                                        text = if (offsetX > 0) "LIKE ❤️" else "NOPE 👎",
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (offsetX > 0) Color.Green else Color.Red,
                                        modifier = Modifier
                                            .background(
                                                Color.White.copy(alpha = 0.9f),
                                                RoundedCornerShape(10.dp)
                                            )
                                            .padding(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            
            // Jauge de progression
            if (totalSwipes > 0) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🔥 Ton profil cinéma se précise…",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Text(
                            text = "${(progressPercentage * 100).toInt()}%",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.8f),
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = progressPercentage,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = Color(0xFF6B4CE5),
                        trackColor = Color.White.copy(alpha = 0.2f)
                    )
                }
            }
            
            // Actions rapides
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 40.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        currentMovie?.let {
                            performHaptic()
                            viewModel.swipeMovie(it, SwipeAction.DISLIKE)
                        }
                    },
                    modifier = Modifier.size(60.dp)
                ) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Dislike",
                        tint = Color.Red,
                        modifier = Modifier.size(50.dp)
                    )
                }
                
                Spacer(modifier = Modifier.width(40.dp))
                
                IconButton(
                    onClick = {
                        currentMovie?.let {
                            performHaptic()
                            onNavigateToDetails(it.id)
                        }
                    },
                    modifier = Modifier.size(50.dp)
                ) {
                    Icon(
                        Icons.Default.Info,
                        contentDescription = "Détails",
                        tint = Color.Blue,
                        modifier = Modifier.size(40.dp)
                    )
                }
                
                Spacer(modifier = Modifier.width(40.dp))
                
                IconButton(
                    onClick = {
                        currentMovie?.let {
                            performHaptic()
                            viewModel.swipeMovie(it, SwipeAction.LIKE)
                        }
                    },
                    modifier = Modifier.size(60.dp)
                ) {
                    Icon(
                        Icons.Default.Favorite,
                        contentDescription = "Like",
                        tint = Color.Green,
                        modifier = Modifier.size(50.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun MovieCard(
    movie: Movie,
    modifier: Modifier = Modifier,
    blindMode: Boolean = false,
    onRevealTitle: () -> Unit = {},
    preferenceInsights: tn.esprit.MOVIQ.Models.PreferenceInsights? = null
) {
    var isTitleRevealed by remember(movie.id, blindMode) { mutableStateOf(!blindMode) }
    
    // Réinitialiser l'état de révélation quand le mode blind change ou le film change
    LaunchedEffect(blindMode, movie.id) {
        isTitleRevealed = !blindMode
    }
    
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column {
            // Poster
            Box(modifier = Modifier.fillMaxWidth()) {
                AsyncImage(
                    model = movie.posterUrl,
                    contentDescription = movie.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(480.dp)
                        .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
                    contentScale = ContentScale.Crop
                )
                
                // Tags émotionnels en overlay
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    getEmotionalTags(movie, preferenceInsights).take(3).forEach { tag ->
                        Text(
                            text = tag,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier
                                .background(
                                    Color(0xFF6B4CE5).copy(alpha = 0.85f),
                                    RoundedCornerShape(12.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
            
            // Infos
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1a1a2e))
                    .padding(16.dp)
            ) {
                // Phrase d'accroche IA
                Text(
                    text = generateHookPhrase(movie, preferenceInsights),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF6B4CE5),
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                
                // Titre (masqué en mode Blind)
                if (blindMode && !isTitleRevealed) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "???",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier
                                .clickable {
                                    isTitleRevealed = true
                                    onRevealTitle()
                                }
                        )
                        Text(
                            text = "(Cliquez pour révéler)",
                            fontSize = 10.sp,
                            color = Color.White.copy(alpha = 0.6f)
                        )
                    }
                } else {
                    Text(
                        text = movie.title,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Genres + Durée
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            movie.genres.take(2).forEach { genre ->
                                Text(
                                    text = genre,
                                    fontSize = 12.sp,
                                    color = Color.White,
                                    modifier = Modifier
                                        .background(
                                            Color.White.copy(alpha = 0.2f),
                                            RoundedCornerShape(8.dp)
                                        )
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Text(
                            text = "${movie.duration} min",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                    
                    // Rating
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Default.Star,
                            contentDescription = "Rating",
                            tint = Color.Yellow,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = String.format("%.1f", movie.rating),
                            fontSize = 14.sp,
                            color = Color.White
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Synopsis
                Text(
                    text = movie.overview,
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.8f),
                    maxLines = 2
                )
            }
        }
    }
}

// Fonction pour générer les tags émotionnels basés sur le film et les insights IA
fun getEmotionalTags(movie: Movie, insights: tn.esprit.MOVIQ.Models.PreferenceInsights? = null): List<String> {
    val tags = mutableListOf<String>()
    
    // Si on a des insights IA, prioriser les genres préférés
    if (insights != null && insights.preferredGenres.isNotEmpty()) {
        movie.genres.forEach { genre ->
            if (insights.preferredGenres.any { it.equals(genre, ignoreCase = true) }) {
                when (genre.lowercase()) {
                    "action", "adventure" -> tags.add("⚡ Épique")
                    "romance", "drama" -> tags.add("💕 Romantique")
                    "comedy" -> tags.add("😄 Feel-good")
                    "thriller", "horror" -> tags.add("🧠 Mind-blowing")
                    "sci-fi", "fantasy" -> tags.add("🚀 Futuriste")
                    "drama" -> tags.add("🎭 Intense")
                }
            }
        }
        
        // Ajouter un tag basé sur la tonalité préférée
        when (insights.preferredTone.lowercase()) {
            "feel-good" -> tags.add("😊 Feel-good")
            "dark" -> tags.add("🌑 Sombre")
            "intense" -> tags.add("🔥 Intense")
            "light" -> tags.add("✨ Léger")
        }
    }
    
    // Basé sur les genres (fallback si pas d'insights)
    if (tags.isEmpty()) {
        movie.genres.forEach { genre ->
            when (genre.lowercase()) {
                "action", "adventure" -> tags.add("⚡ Épique")
                "romance", "drama" -> tags.add("💕 Romantique")
                "comedy" -> tags.add("😄 Feel-good")
                "thriller", "horror" -> tags.add("🧠 Mind-blowing")
                "sci-fi", "fantasy" -> tags.add("🚀 Futuriste")
                "drama" -> tags.add("🎭 Intense")
            }
        }
    }
    
    // Basé sur la note
    when {
        movie.rating >= 8.0 -> tags.add("⭐ Exceptionnel")
        movie.rating >= 7.0 -> tags.add("✨ Recommandé")
        movie.rating < 5.0 -> tags.add("🎲 Surprise")
    }
    
    // Tags par défaut si aucun
    if (tags.isEmpty()) {
        tags.addAll(listOf("🎬 À découvrir", "🔥 Populaire", "💫 Unique"))
    }
    
    return tags.distinct().take(3)
}

// Fonction pour générer une phrase d'accroche basée sur le film et les insights IA
fun generateHookPhrase(movie: Movie, insights: tn.esprit.MOVIQ.Models.PreferenceInsights? = null): String {
    val phrases = mutableListOf<String>()
    
    // Si on a des insights IA, personnaliser la phrase
    if (insights != null) {
        // Vérifier si le film correspond aux genres préférés
        val matchesPreferredGenres = movie.genres.any { genre ->
            insights.preferredGenres.any { it.equals(genre, ignoreCase = true) }
        }
        
        if (matchesPreferredGenres) {
            when {
                insights.preferredTone.lowercase() == "feel-good" -> 
                    phrases.add("Un film feel-good qui correspond à vos goûts !")
                insights.preferredTone.lowercase() == "dark" -> 
                    phrases.add("Un film sombre qui devrait vous plaire.")
                insights.preferredTone.lowercase() == "intense" -> 
                    phrases.add("Une expérience intense qui correspond à vos préférences.")
                else -> 
                    phrases.add("Un film qui correspond à vos goûts !")
            }
        }
        
        // Utiliser les thèmes préférés
        if (insights.preferredThemes.isNotEmpty()) {
            val matchingTheme = insights.preferredThemes.firstOrNull { theme ->
                movie.genres.any { genre -> genre.equals(theme, ignoreCase = true) || genre.contains(theme, ignoreCase = true) }
            }
            if (matchingTheme != null) {
                phrases.add("Un film ${matchingTheme.lowercase()} qui devrait vous plaire.")
            }
        }
    }
    
    // Phrases basées sur les genres (fallback ou complément)
    movie.genres.forEach { genre ->
        when (genre.lowercase()) {
            "thriller" -> phrases.add("Un thriller qui va jouer avec vos nerfs.")
            "romance" -> phrases.add("Une histoire d'amour qui vous touchera.")
            "comedy" -> phrases.add("Un film qui vous fera rire aux éclats.")
            "action" -> phrases.add("De l'action à chaque seconde.")
            "horror" -> phrases.add("Préparez-vous à frissonner.")
            "drama" -> phrases.add("Une émotion intense vous attend.")
            "sci-fi" -> phrases.add("Un voyage dans le futur.")
        }
    }
    
    // Phrases basées sur la note
    when {
        movie.rating >= 8.5 -> phrases.add("Un chef-d'œuvre à ne pas manquer.")
        movie.rating >= 7.5 -> phrases.add("Un film qui vaut le détour.")
        movie.rating >= 6.5 -> phrases.add("Une surprise agréable vous attend.")
    }
    
    // Phrase par défaut
    if (phrases.isEmpty()) {
        phrases.add("Découvrez ce film qui pourrait vous plaire.")
    }
    
    return phrases.first()
}

