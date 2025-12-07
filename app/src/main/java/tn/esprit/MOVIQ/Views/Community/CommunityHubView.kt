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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import tn.esprit.MOVIQ.ui.theme.MoviqColors

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

@Composable
fun CommunityHubView(navController: NavController) {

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
                    icon = Icons.Filled.Chat,
                    title = "Feed",
                    subtitle = "See what's trending",
                    gradient = Brush.linearGradient(
                        colors = listOf(
                            MoviqColors.PurpleGradientStart,
                            MoviqColors.PurpleGradientEnd
                        )
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    navController.navigate("CommunityFeed")
                }

                CommunityHubCard(
                    icon = Icons.Outlined.AutoAwesome,
                    title = "Memes",
                    subtitle = "AI memes from your shows",
                    gradient = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF8B5CF6),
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
                    icon = Icons.Outlined.AutoAwesome,
                    title = "AI Characters",
                    subtitle = "Chat with your heroes",
                    gradient = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF8B5CF6),
                            Color(0xFF6D28D9)
                        )
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    navController.navigate("AiCharacterHub")
                }

                CommunityHubCard(
                    icon = Icons.Outlined.AutoAwesome,
                    title = "What If?",
                    subtitle = "Explore alternate realities",
                    gradient = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFFA259FF),
                            Color(0xFFFF006E)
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
                    icon = Icons.Filled.Textsms,
                    title = "Quote Detector",
                    subtitle = "Find scene quotes",
                    gradient = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF10B981),
                            Color(0xFF059669)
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
                    icon = Icons.Filled.PlayCircleFilled,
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
                    icon = Icons.Filled.PlayCircleFilled,
                    title = "Movie Reviews",
                    subtitle = "Curated video reviews",
                    gradient = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFFFF006E),
                            Color(0xFFC0008B)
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

@Composable
private fun CommunityHubCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    gradient: Brush,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(160.dp)
            .shadow(16.dp, RoundedCornerShape(24.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(gradient),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.Start
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = subtitle,
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }
        }
    }
}
