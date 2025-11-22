package tn.esprit.MOVIQ.Views.Roulette

import androidx.compose.animation.core.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.LaunchedEffect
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
                // Forcer une analyse si on a assez de swipes
                viewModel.analyzePreferences()
            }
        }
    }
    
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "Retour",
                        tint = Color.White
                    )
                }
                
                Text(
                    text = "Mon Profil Cinéma",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                
                IconButton(
                    onClick = {
                        viewModel.analyzePreferences()
                    }
                ) {
                    Icon(
                        Icons.Default.Refresh,
                        contentDescription = "Actualiser",
                        tint = Color.White
                    )
                }
            }
            
            if (isLoadingInsights) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color(0xFF6B4CE5))
                }
            } else if (preferenceInsights == null) {
                // Pas assez de données
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "🤖",
                        fontSize = 64.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Pas assez de données",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Swipez au moins 10 films pour générer votre profil de préférences avec l'IA.",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Swipes actuels: $totalSwipes / 10",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.5f)
                    )
                }
            } else {
                // Afficher les insights
                preferenceInsights?.let { insights ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Section: Comment l'IA a analysé vos préférences (NOUVEAU - Mise en valeur du raisonnement)
                        if (insights.analysisReasoning.isNotEmpty() || insights.keyObservations.isNotEmpty()) {
                            AIAnalysisSection(insights = insights)
                        }
                        
                        // Profil de personnalité
                        if (insights.personalityProfile.isNotEmpty()) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = Color.White.copy(alpha = 0.1f)
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "🤖",
                                            fontSize = 24.sp
                                        )
                                        Text(
                                            text = "Profil de Personnalité",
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
                                title = "🎬 Genres Préférés",
                                items = insights.preferredGenres
                            )
                        }
                        
                        // Thèmes préférés
                        if (insights.preferredThemes.isNotEmpty()) {
                            PreferenceSection(
                                title = "🎭 Thèmes Préférés",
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
                                "short" -> "Court (< 90 min)"
                                "medium" -> "Moyen (90-120 min)"
                                "long" -> "Long (> 120 min)"
                                else -> "Variable"
                            }
                        )
                        
                        // Note préférée
                        PreferenceInfoCard(
                            title = "⭐ Note",
                            value = when (insights.preferredRating.lowercase()) {
                                "high" -> "Élevée (8+)"
                                "medium" -> "Moyenne (6-8)"
                                "low" -> "Basse (< 6)"
                                else -> "Toutes"
                            }
                        )
                        
                        // Époque préférée
                        if (insights.preferredEra.isNotEmpty()) {
                            PreferenceSection(
                                title = "📅 Époque",
                                items = insights.preferredEra
                            )
                        }
                        
                        // Recommandations
                        if (insights.recommendations.isNotEmpty()) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = Color(0xFF6B4CE5).copy(alpha = 0.2f)
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = "💡 Suggestions",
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
                                                color = Color(0xFF6B4CE5)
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

@Composable
fun AIAnalysisSection(insights: tn.esprit.MOVIQ.Models.PreferenceInsights) {
    var isExpanded by remember { mutableStateOf(true) } // Par défaut expanded pour montrer le raisonnement
    val animatedAlpha by animateFloatAsState(
        targetValue = if (isExpanded) 1f else 0.95f,
        animationSpec = tween(300),
        label = "alpha"
    )
    
    // Animation de brillance pour attirer l'attention
    val infiniteTransition = rememberInfiniteTransition(label = "shine")
    val shineAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shine"
    )
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(animatedAlpha),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF6B4CE5).copy(alpha = 0.4f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
    ) {
        // Bordure animée pour attirer l'attention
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
                        Color(0xFF1A1A2E),
                        shape = RoundedCornerShape(22.dp)
                    )
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Header avec animation - TRÈS VISIBLE
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Icône animée avec effet de brillance
                        val pulseTransition = rememberInfiniteTransition(label = "pulse")
                        val scale by pulseTransition.animateFloat(
                            initialValue = 1f,
                            targetValue = 1.15f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(1200, easing = FastOutSlowInEasing),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "pulse"
                        )
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            Color(0xFF6B4CE5).copy(alpha = 0.8f),
                                            Color(0xFF9C27B0).copy(alpha = 0.4f)
                                        )
                                    ),
                                    shape = RoundedCornerShape(16.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "🧠",
                                fontSize = 36.sp,
                                modifier = Modifier.scale(scale)
                            )
                        }
                        Column {
                            Text(
                                text = "🧠 Analyse Intelligente",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Text(
                                text = "Découvrez comment l'IA a analysé vos préférences",
                                fontSize = 13.sp,
                                color = Color(0xFFFFD700).copy(alpha = 0.9f), // Or pour attirer l'attention
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    
                    IconButton(
                        onClick = { isExpanded = !isExpanded },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = if (isExpanded) "Réduire" else "Développer",
                            tint = Color(0xFFFFD700), // Or pour visibilité
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            
            // Scores de confiance (si disponibles)
            insights.confidenceScores?.let { scores ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ConfidenceBadge("Genres", scores.genres, modifier = Modifier.weight(1f))
                    ConfidenceBadge("Thèmes", scores.themes, modifier = Modifier.weight(1f))
                    ConfidenceBadge("Tonalité", scores.tone, modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
            
                // Raisonnement de l'IA - SECTION PRINCIPALE TRÈS VISIBLE
                if (insights.analysisReasoning.isNotEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFF6B4CE5).copy(alpha = 0.5f)
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "💡",
                                    fontSize = 28.sp
                                )
                                Text(
                                    text = "Raisonnement de l'IA",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFFFFD700) // Or pour visibilité maximale
                                )
                            }
                            Text(
                                text = insights.analysisReasoning,
                                fontSize = 15.sp,
                                color = Color.White,
                                lineHeight = 24.sp,
                                fontWeight = FontWeight.Normal
                            )
                        }
                    }
                }
            
                // Observations clés (expandable) - Mise en valeur
                if (isExpanded && insights.keyObservations.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🔍",
                            fontSize = 24.sp
                        )
                        Text(
                            text = "Observations Clés",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFFFD700) // Or
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    insights.keyObservations.forEachIndexed { index, observation ->
                        ObservationItem(
                            index = index + 1,
                            text = observation,
                            delay = index * 100
                        )
                    }
                }
            
                // Points de données (si disponibles) - Mise en valeur
                insights.dataPoints?.let { data ->
                    if (isExpanded) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color(0xFF4A90E2).copy(alpha = 0.3f)
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "📊",
                                        fontSize = 24.sp
                                    )
                                    Text(
                                        text = "Données Analysées",
                                        fontSize = 18.sp,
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
                                        text = "⭐ Note moyenne: ${String.format("%.1f", it)}/10",
                                        fontSize = 14.sp,
                                        color = Color(0xFFFFD700),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                data.mostLikedGenre?.let {
                                    Text(
                                        text = "🎬 Genre préféré: $it",
                                        fontSize = 14.sp,
                                        color = Color(0xFFFFD700),
                                        fontWeight = FontWeight.Bold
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
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.2f)
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "$score%",
                fontSize = 18.sp,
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
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .background(
                    Color(0xFF6B4CE5),
                    shape = RoundedCornerShape(12.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = index.toString(),
                fontSize = 12.sp,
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
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = value,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
            text = label,
            fontSize = 11.sp,
            color = Color.White.copy(alpha = 0.7f)
        )
    }
}

@Composable
fun PreferenceSection(
    title: String,
    items: List<String>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.1f)
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                fontSize = 18.sp,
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
                        fontSize = 13.sp,
                        color = Color.White,
                        modifier = Modifier
                            .background(
                                Color(0xFF6B4CE5).copy(alpha = 0.5f),
                                RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 6.dp)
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
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.1f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
            
            Text(
                text = value,
                fontSize = 14.sp,
                color = Color(0xFF6B4CE5),
                fontWeight = FontWeight.Bold
            )
        }
    }
}

