package tn.esprit.MOVIQ.Views.Roulette

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.draw.clip
import tn.esprit.MOVIQ.ModelViews.Roulette.RouletteViewModel

@Composable
fun RouletteSessionSummaryScreen(
    viewModel: RouletteViewModel,
    onContinue: () -> Unit,
    onViewSelection: () -> Unit,
    onViewPreferences: () -> Unit
) {
    val sessionStats by viewModel.sessionStats.collectAsState()
    val totalLikes by viewModel.totalLikes.collectAsState()
    val totalSwipes by viewModel.totalSwipes.collectAsState()
    val badge = remember(sessionStats.totalSwipes, totalLikes) { viewModel.getBadge() }
    val preferenceInsights by viewModel.preferenceInsights.collectAsState()
    val isLoadingInsights by viewModel.isLoadingInsights.collectAsState()
    
    // Charger les insights au montage si on a assez de swipes
    LaunchedEffect(totalSwipes) {
        if (totalSwipes >= 10 && preferenceInsights == null && !isLoadingInsights) {
            viewModel.loadPreferenceInsights()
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
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Icône de célébration
            Text(
                text = "🎉",
                fontSize = 80.sp
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "Session terminée !",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Statistiques
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White.copy(alpha = 0.1f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    StatRow(
                        icon = "❤️",
                        label = "Films likés",
                        value = "${sessionStats.likes}"
                    )
                    
                    StatRow(
                        icon = "❌",
                        label = "Films dislikés",
                        value = "${sessionStats.dislikes}"
                    )
                    
                    if (sessionStats.saved > 0) {
                        StatRow(
                            icon = "💾",
                            label = "Ajoutés à la liste",
                            value = "${sessionStats.saved}"
                        )
                    }
                    
                    StatRow(
                        icon = "🎬",
                        label = "Total swipé",
                        value = "${sessionStats.totalSwipes}"
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Badge obtenu
            badge?.let {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF6B4CE5).copy(alpha = 0.3f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = it,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
            
            // Nouveau genre identifié
            if (sessionStats.preferredGenres.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Nouveau genre identifié : ${sessionStats.preferredGenres.firstOrNull() ?: ""}",
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center
                )
            }
            
            // Insights IA des préférences
            preferenceInsights?.let { insights ->
                Spacer(modifier = Modifier.height(24.dp))
                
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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "🤖 Profil IA",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            TextButton(onClick = onViewPreferences) {
                                Text(
                                    text = "Voir plus",
                                    fontSize = 12.sp,
                                    color = Color(0xFF6B4CE5)
                                )
                            }
                        }
                        
                        // Profil de personnalité
                        if (insights.personalityProfile.isNotEmpty()) {
                            Text(
                                text = insights.personalityProfile,
                                fontSize = 13.sp,
                                color = Color.White.copy(alpha = 0.9f),
                                lineHeight = 18.sp
                            )
                        }
                        
                        // Genres préférés
                        if (insights.preferredGenres.isNotEmpty()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Genres préférés:",
                                    fontSize = 12.sp,
                                    color = Color.White.copy(alpha = 0.7f)
                                )
                                insights.preferredGenres.take(3).forEach { genre ->
                                    Text(
                                        text = genre,
                                        fontSize = 11.sp,
                                        color = Color.White,
                                        modifier = Modifier
                                            .background(
                                                Color(0xFF6B4CE5).copy(alpha = 0.5f),
                                                RoundedCornerShape(8.dp)
                                            )
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                        
                        // Recommandations
                        if (insights.recommendations.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "💡 Suggestions:",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                                insights.recommendations.forEach { rec ->
                                    Text(
                                        text = "• $rec",
                                        fontSize = 11.sp,
                                        color = Color.White.copy(alpha = 0.7f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            
            if (isLoadingInsights && preferenceInsights == null) {
                Spacer(modifier = Modifier.height(24.dp))
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = Color(0xFF6B4CE5)
                )
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            // Boutons d'action
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onViewSelection,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF6B4CE5)
                    )
                ) {
                    Text(
                        text = "Voir ma sélection",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                
                OutlinedButton(
                    onClick = {
                        viewModel.resetSessionStats()
                        onContinue()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "Continuer",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun StatRow(
    icon: String,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = icon,
                fontSize = 24.sp
            )
            Text(
                text = label,
                fontSize = 16.sp,
                color = Color.White
            )
        }
        
        Text(
            text = value,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF6B4CE5)
        )
    }
}

