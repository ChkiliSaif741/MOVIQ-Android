package tn.esprit.MOVIQ.Views.Community

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Textsms
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import tn.esprit.MOVIQ.ui.theme.MoviqColors
import androidx.compose.animation.core.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.Views.Components.UltraAttractiveCard
import tn.esprit.MOVIQ.Views.Components.AuroraBackground
import kotlin.random.Random

@Composable
fun CommunityHubView(navController: NavController) {

    Box(modifier = Modifier.fillMaxSize()) {
        AuroraBackground()
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
        // Header
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "MOVIQ",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                )

                Spacer(modifier = Modifier.weight(1f))

                Surface(
                    color = Color.White.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = "Settings",
                            tint = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            Text(
                text = "Community Hub",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = MoviqColors.TextPrimary
            )

            Text(
                text = "Connect, share, and compete with friends",
                fontSize = 16.sp,
                color = MoviqColors.TextSecondary
            )
        }

        // Grid
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Row 1: Feed and Memes
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CommunityHubCard(
                    icon = Icons.Filled.Message,
                    title = "Feed",
                    subtitle = "See what's trending",
                    gradient = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF9333EA),
                            Color(0xFF7E22CE)
                        )
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    navController.navigate("CommunityFeed")
                }

                CommunityHubCard(
                    icon = Icons.Filled.EmojiEmotions,
                    title = "Memes",
                    subtitle = "AI memes from your shows",
                    gradient = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF9333EA),
                            Color(0xFFEC4899)
                        )
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    navController.navigate("Memes")
                }
            }

            // Row 2: AI Characters and What If
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CommunityHubCard(
                    icon = Icons.Filled.AutoAwesome,
                    title = "AI Characters",
                    subtitle = "Chat with your heroes",
                    gradient = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF9333EA),
                            Color(0xFF6B21A8)
                        )
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    navController.navigate("AiCharacterHub")
                }

                CommunityHubCard(
                    icon = Icons.Filled.Layers,
                    title = "What If?",
                    subtitle = "Explore alternate realities",
                    gradient = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF9333EA),
                            Color(0xFFDB2777)
                        )
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    navController.navigate("WhatIf")
                }
            }

            // Row 3: News and Quote Detector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CommunityHubCard(
                    icon = Icons.Filled.Newspaper,
                    title = "News",
                    subtitle = "Latest updates",
                    gradient = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF3B82F6),
                            Color(0xFF1E40AF)
                        )
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    navController.navigate("CommunityNews")
                }

                CommunityHubCard(
                    icon = Icons.Filled.FormatQuote,
                    title = "Quote Detector",
                    subtitle = "Find scene quotes",
                    gradient = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF10B981),
                            Color(0xFF047857)
                        )
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    navController.navigate("QuoteDetector")
                }
            }

            // Row 4: Series Recaps and Movie Reviews
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CommunityHubCard(
                    icon = Icons.Filled.PlayArrow,
                    title = "Series Recaps",
                    subtitle = "Catch up quickly",
                    gradient = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFFEC4899),
                            Color(0xFFBE185D)
                        )
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    navController.navigate("SeriesRecaps")
                }

                CommunityHubCard(
                    icon = Icons.Filled.PlayCircle,
                    title = "Movie Reviews",
                    subtitle = "Curated video reviews",
                    gradient = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFFDB2777),
                            Color(0xFF9F1239)
                        )
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    navController.navigate("MovieReviews")
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }

        Spacer(modifier = Modifier.height(48.dp))
        }
    }

}

@Composable
private fun CommunityHubCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    gradient: Brush,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    // Extract colors from Brush for UltraAttractiveCard
    // Using DARK and SATURATED colors for rich appearance
    val gradientColors = when {
        // Dark saturated gradients matching the card definitions
        title.contains("Feed") -> listOf(Color(0xFF9333EA), Color(0xFF7E22CE))
        title.contains("Memes") -> listOf(Color(0xFF9333EA), Color(0xFFEC4899))
        title.contains("AI Characters") -> listOf(Color(0xFF9333EA), Color(0xFF6B21A8))
        title.contains("What If") -> listOf(Color(0xFF9333EA), Color(0xFFDB2777))
        title.contains("News") -> listOf(Color(0xFF3B82F6), Color(0xFF1E40AF))
        title.contains("Quote") -> listOf(Color(0xFF10B981), Color(0xFF047857))
        title.contains("Series") -> listOf(Color(0xFFEC4899), Color(0xFFBE185D))
        title.contains("Movie") -> listOf(Color(0xFFDB2777), Color(0xFF9F1239))
        else -> listOf(Color(0xFF9333EA), Color(0xFF7E22CE))
    }
    
    // Simply use UltraAttractiveCard for perfect consistency
    UltraAttractiveCard(
        icon = icon,
        title = title,
        subtitle = subtitle,
        gradient = gradientColors,
        onClick = onClick,
        modifier = modifier
    )
}
