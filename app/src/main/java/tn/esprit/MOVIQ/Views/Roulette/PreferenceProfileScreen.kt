package tn.esprit.MOVIQ.Views.Roulette

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import tn.esprit.MOVIQ.ModelViews.Roulette.RouletteViewModel

@Composable
fun PreferenceProfileScreen(
    viewModel: RouletteViewModel,
    onNavigateBack: () -> Unit
) {
    val preferenceInsights by viewModel.preferenceInsights.collectAsState()
    val isLoadingInsights by viewModel.isLoadingInsights.collectAsState()
    val totalSwipes by viewModel.totalSwipes.collectAsState()

    // Charger les insights au montage
    LaunchedEffect(Unit) {
        if (preferenceInsights == null && !isLoadingInsights) {
            if (totalSwipes >= 10) {
                viewModel.loadPreferenceInsights()
            } else {
                viewModel.analyzePreferences()
            }
        }
    }

    // Fond "cinéma premium" identique à MovieRouletteScreen
    val bgTransition = rememberInfiniteTransition(label = "bgCinemaProfile")
    val shift by bgTransition.animateFloat(
        initialValue = 0f,
        targetValue = 700f,
        animationSpec = infiniteRepeatable(
            tween(16000, easing = LinearEasing),
            RepeatMode.Reverse
        ),
        label = "bgShiftProfile"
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
                    end = Offset(shift, shift)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 32.dp)
        ) {
            // Header avec back + titre + refresh
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "MOVIQ · Profil cinéma IA",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                    Text(
                        text = "Analyse de vos préférences",
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }

                IconButton(
                    onClick = { viewModel.analyzePreferences() }
                ) {
                    Icon(
                        Icons.Default.Refresh,
                        contentDescription = "Refresh",
                        tint = Color.White
                    )
                }
            }

            // Bandeau IA identique à la roulette
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                AIHeaderRibbon(
                    totalSwipes = totalSwipes,
                    hasInsights = preferenceInsights != null
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            when {
                isLoadingInsights -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Color(0xFFFFD700))
                    }
                }

                preferenceInsights == null -> {
                    // Pas assez de données
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 32.dp)
                            .shadow(18.dp, RoundedCornerShape(22.dp))
                            .background(Color(0xFF0A0715), RoundedCornerShape(22.dp))
                            .border(
                                width = 1.dp,
                                color = Color.White.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(22.dp)
                            )
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("🎬", fontSize = 48.sp)
                        Text(
                            text = "Profil encore en construction",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Swypez au moins 10 films pour que MOVIQ puisse construire un vrai profil cinéma personnalisé.",
                            fontSize = 14.sp,
                            color = Color.White.copy(alpha = 0.75f),
                            textAlign = TextAlign.Center,
                            lineHeight = 20.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Swipes actuels : $totalSwipes / 10",
                            fontSize = 12.sp,
                            color = Color(0xFFFFD700)
                        )
                    }
                }

                else -> {
                    // Affichage complet des insights
                    preferenceInsights?.let { insights ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Bloc analyse IA
                            if (insights.analysisReasoning.isNotEmpty() ||
                                insights.keyObservations.isNotEmpty()
                            ) {
                                AIAnalysisSection(insights = insights)
                            }

                            // Profil de personnalité
                            if (insights.personalityProfile.isNotEmpty()) {
                                CinemaCard {
                                    Column(
                                        modifier = Modifier.padding(20.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "🧬",
                                                fontSize = 26.sp
                                            )
                                            Text(
                                                text = "Profil de personnalité",
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        }

                                        Text(
                                            text = insights.personalityProfile,
                                            fontSize = 14.sp,
                                            color = Color.White.copy(alpha = 0.9f),
                                            lineHeight = 20.sp
                                        )
                                    }
                                }
                            }

                            // Genres préférés
                            if (insights.preferredGenres.isNotEmpty()) {
                                PreferenceSection(
                                    title = "🎬 Genres préférés",
                                    items = insights.preferredGenres
                                )
                            }

                            // Thèmes préférés
                            if (insights.preferredThemes.isNotEmpty()) {
                                PreferenceSection(
                                    title = "🎭 Thèmes récurrents",
                                    items = insights.preferredThemes
                                )
                            }

                            // Tonalité préférée
                            PreferenceInfoCard(
                                title = "🎨 Tonalité",
                                value = when (insights.preferredTone.lowercase()) {
                                    "feel-good" -> "Feel-good 😊"
                                    "dark" -> "Sombre 🌑"
                                    "intense" -> "Intense 🔥"
                                    "light" -> "Léger ✨"
                                    else -> "Équilibré ⚖️"
                                }
                            )

                            // Durée préférée
                            PreferenceInfoCard(
                                title = "⏱️ Durée",
                                value = when (insights.preferredDuration.lowercase()) {
                                    "short" -> "Courts métrages (< 90 min)"
                                    "medium" -> "Classique (90–120 min)"
                                    "long" -> "Longs films (> 120 min)"
                                    else -> "Variable"
                                }
                            )

                            // Rating préféré
                            PreferenceInfoCard(
                                title = "⭐ Niveau de notes",
                                value = when (insights.preferredRating.lowercase()) {
                                    "high" -> "Vous aimez les films très bien notés (8+)"
                                    "medium" -> "Vous explorez les films entre 6 et 8"
                                    "low" -> "Vous êtes curieux, même sous 6"
                                    else -> "Tous niveaux"
                                }
                            )

                            // Époques préférées
                            if (insights.preferredEra.isNotEmpty()) {
                                PreferenceSection(
                                    title = "📅 Périodes appréciées",
                                    items = insights.preferredEra
                                )
                            }

                            // Suggestions IA
                            if (insights.recommendations.isNotEmpty()) {
                                CinemaCard {
                                    Column(
                                        modifier = Modifier.padding(20.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Text(
                                            text = "💡 Conseils de MOVIQ",
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )

                                        insights.recommendations.forEach { rec ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "•",
                                                    fontSize = 16.sp,
                                                    color = Color(0xFFFFD700)
                                                )
                                                Text(
                                                    text = rec,
                                                    fontSize = 14.sp,
                                                    color = Color.White.copy(alpha = 0.9f)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(32.dp))
                        }
                    }
                }
            }
        }
    }
}

/**
 * Carte générique style "cinéma" (mêmes couleurs que la roulette).
 */
@Composable
fun CinemaCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(18.dp, shape)
            .background(Color(0xFF0A0715), shape)
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.15f),
                shape = shape
            )
    ) {
        Column(
            modifier = Modifier.padding(1.dp),
            content = content
        )
    }
}

/**
 * Ancienne "NeonCard" adaptée au style cinéma (on l’utilise encore pour quelques blocs).
 */
@Composable
fun NeonCard(
    modifier: Modifier = Modifier,
    colors: List<Color> = listOf(
        Color(0xFF0A0715),
        Color(0xFF12001C)
    ),
    shape: Shape = RoundedCornerShape(22.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(18.dp, shape)
            .background(
                Brush.verticalGradient(colors),
                shape
            )
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.18f),
                shape = shape
            )
    ) {
        Column(
            modifier = Modifier.padding(1.dp),
            content = content
        )
    }
}

@Composable
fun AIAnalysisSection(insights: tn.esprit.MOVIQ.Models.PreferenceInsights) {
    var isExpanded by remember { mutableStateOf(true) }
    val animatedAlpha by animateFloatAsState(
        targetValue = if (isExpanded) 1f else 0.95f,
        animationSpec = tween(300),
        label = "alpha"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "shine")
    val shineAlpha by infiniteRepeatableFloat(
        transition = infiniteTransition,
        initial = 0.25f,
        target = 0.55f,
        duration = 2200,
        label = "shineAlpha"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(animatedAlpha),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFF6B4CE5).copy(alpha = shineAlpha),
                            Color(0xFF9C27B0).copy(alpha = shineAlpha),
                            Color(0xFF6B4CE5).copy(alpha = shineAlpha)
                        )
                    ),
                    shape = RoundedCornerShape(24.dp)
                )
                .padding(2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Color(0xFF0A0715),
                        shape = RoundedCornerShape(22.dp)
                    )
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val pulseTransition = rememberInfiniteTransition(label = "pulse")
                        val scale by pulseTransition.animateFloat(
                            initialValue = 1f,
                            targetValue = 1.08f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(1200, easing = FastOutSlowInEasing),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "pulseScale"
                        )
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .background(
                                    Color(0xFF6B4CE5).copy(alpha = 0.4f),
                                    shape = RoundedCornerShape(14.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "🧠",
                                fontSize = 30.sp,
                                modifier = Modifier.scale(scale)
                            )
                        }
                        Column {
                            Text(
                                text = "Analyse intelligente",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Text(
                                text = "Comment MOVIQ comprend votre goût",
                                fontSize = 12.sp,
                                color = Color(0xFFFFD700).copy(alpha = 0.9f),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    IconButton(
                        onClick = { isExpanded = !isExpanded },
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = if (isExpanded) "Réduire" else "Afficher",
                            tint = Color(0xFFFFD700),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                // Scores de confiance
                insights.confidenceScores?.let { scores ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ConfidenceBadge("Genres", scores.genres, modifier = Modifier.weight(1f))
                        ConfidenceBadge("Thèmes", scores.themes, modifier = Modifier.weight(1f))
                        ConfidenceBadge("Tonalité", scores.tone, modifier = Modifier.weight(1f))
                    }
                }

                // Raisonnement IA
                if (insights.analysisReasoning.isNotEmpty()) {
                    CinemaCard(
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "💡",
                                    fontSize = 24.sp
                                )
                                Text(
                                    text = "Raisonnement de MOVIQ",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFFFFD700)
                                )
                            }
                            Text(
                                text = insights.analysisReasoning,
                                fontSize = 14.sp,
                                color = Color.White,
                                lineHeight = 20.sp
                            )
                        }
                    }
                }

                // Observations clés
                if (isExpanded && insights.keyObservations.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🔍",
                            fontSize = 22.sp
                        )
                        Text(
                            text = "Points clés retenus",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFFFD700)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    insights.keyObservations.forEachIndexed { index, observation ->
                        ObservationItem(
                            index = index + 1,
                            text = observation,
                            delay = index * 120
                        )
                    }
                }

                // Données analysées
                insights.dataPoints?.let { data ->
                    if (isExpanded) {
                        Spacer(modifier = Modifier.height(8.dp))
                        CinemaCard(
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "📊",
                                        fontSize = 22.sp
                                    )
                                    Text(
                                        text = "Données analysées",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    data.totalSwipes?.let {
                                        DataPoint("Swipes", it.toString())
                                    }
                                    data.likes?.let {
                                        DataPoint("Likes", it.toString())
                                    }
                                    data.dislikes?.let {
                                        DataPoint("Dislikes", it.toString())
                                    }
                                }
                                data.averageRating?.let {
                                    Text(
                                        text = "⭐ Note moyenne : ${String.format("%.1f", it)}/10",
                                        fontSize = 13.sp,
                                        color = Color(0xFFFFD700),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                data.mostLikedGenre?.let {
                                    Text(
                                        text = "🎬 Genre dominant : $it",
                                        fontSize = 13.sp,
                                        color = Color(0xFFFFD700),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ConfidenceBadge(label: String, score: Int, modifier: Modifier = Modifier) {
    val color = when {
        score >= 80 -> Color(0xFF4CAF50)
        score >= 60 -> Color(0xFFFFC107)
        else -> Color(0xFFFF9800)
    }

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.18f)
        )
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = "$score%",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = label,
                fontSize = 11.sp,
                color = Color.White.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
fun ObservationItem(index: Int, text: String, delay: Int) {
    val animatedAlpha by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(300, delayMillis = delay),
        label = "observation_alpha"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(animatedAlpha)
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .background(
                    Color(0xFF6B4CE5),
                    shape = RoundedCornerShape(11.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = index.toString(),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
        Text(
            text = text,
            fontSize = 14.sp,
            color = Color.White.copy(alpha = 0.9f),
            modifier = Modifier.weight(1f),
            lineHeight = 20.sp
        )
    }
}

@Composable
fun DataPoint(label: String, value: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
            text = label,
            fontSize = 10.sp,
            color = Color.White.copy(alpha = 0.7f)
        )
    }
}

@Composable
fun PreferenceSection(
    title: String,
    items: List<String>
) {
    CinemaCard(
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    Text(
                        text = item,
                        fontSize = 12.sp,
                        color = Color.White,
                        modifier = Modifier
                            .background(
                                Color.White.copy(alpha = 0.08f),
                                RoundedCornerShape(8.dp)
                            )
                            .border(
                                width = 0.5.dp,
                                color = Color.White.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun PreferenceInfoCard(
    title: String,
    value: String
) {
    CinemaCard(
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )

            Text(
                text = value,
                fontSize = 13.sp,
                color = Color(0xFFFFD700),
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

/**
 * Helper pour animer un float en boucle.
 */
@Composable
private fun infiniteRepeatableFloat(
    transition: InfiniteTransition,
    initial: Float,
    target: Float,
    duration: Int,
    label: String
): State<Float> {
    return transition.animateFloat(
        initialValue = initial,
        targetValue = target,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = duration, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = label
    )
}
