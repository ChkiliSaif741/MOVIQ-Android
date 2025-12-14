package tn.esprit.MOVIQ.Views

import android.net.Uri
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.Views.Components.AuroraBackground
import tn.esprit.MOVIQ.Views.Components.UltraAttractiveCard
import tn.esprit.MOVIQ.ui.theme.previewColor

@Composable
fun DiscoverScreen(navController: NavController) {
    var isAppeared by remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        delay(100)
        isAppeared = true
    }
    
    Box(modifier = Modifier.fillMaxSize()) {
        // 🌌 Aurora Background
        AuroraBackground()
        
        Column(modifier = Modifier.fillMaxSize()) {
            // Header matching RecommendationHomeScreen style
            DiscoverHeader(isAppeared)
            
            // Scrollable grid of all features
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    DiscoverGrid(navController, isAppeared)
                }
                
                item {
                    Spacer(modifier = Modifier.height(90.dp))
                }
            }
        }
    }
}

@Composable
private fun DiscoverHeader(isAppeared: Boolean) {
    // Animation de pulse pour l'icône
    val infiniteTransition = rememberInfiniteTransition(label = "headerGlow")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )
    
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                // Glow effect
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .scale(pulseScale)
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFF9C27B0).copy(alpha = glowAlpha * 0.5f),
                                    Color(0xFF9C27B0).copy(alpha = 0f)
                                )
                            ),
                            shape = CircleShape
                        )
                        .blur(8.dp)
                )
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFF9C27B0).copy(alpha = 0.2f),
                                    Color(0xFF2196F3).copy(alpha = 0.05f)
                                )
                            ),
                            shape = CircleShape
                        )
                        .shadow(6.dp, CircleShape, spotColor = Color(0xFF9C27B0).copy(alpha = 0.4f))
                )
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier
                        .size(28.dp)
                        .scale(pulseScale),
                    tint = Color.White
                )
            }

            Column {
                Text(
                    text = "Discover",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
                Text(
                    text = "Explore all MOVIQ features",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Composable
private fun DiscoverGrid(navController: NavController, isAppeared: Boolean) {
    val gradients = listOf(
        listOf(Color(0xFF6B4CE5), Color(0xFFEC4899)),      // Suggestion - Violet-Rose foncé
        listOf(Color(0xFF1E40AF), Color(0xFF0F172A)),      // AI Assistant - Bleu très foncé
        listOf(Color(0xFFFF6B35), Color(0xFFFF3333)),      // Analysis - Orange-Rouge vif
        listOf(Color(0xFF059669), Color(0xFF047857)),      // Statistics - Vert émeraude foncé
        listOf(Color(0xFFD946EF), Color(0xFF9333EA)),      // Watchlist - Magenta foncé
        listOf(Color(0xFF06B6D4), Color(0xFF0891B2)),      // Globe - Cyan foncé
        listOf(Color(0xFF22D3EE), Color(0xFFD946EF)),      // AI Roulette - Cyan-Magenta
        listOf(Color(0xFF7C3AED), Color(0xFF1E293B)),      // Roulette - Violet-Gris foncé
        listOf(Color(0xFF9333EA), Color(0xFF4F46E5)),      // CineEar - Violet-Indigo
        listOf(Color(0xFFFB7185), Color(0xFFFBBF24)),      // CineTalk - Rose-Jaune
        listOf(Color(0xFF7C3AED), Color(0xFFD946EF)),      // Search - Violet-Magenta
        listOf(Color(0xFF3B82F6), Color(0xFF2563EB)),      // Followed Actors - Bleu
        listOf(Color(0xFFFBBF24), Color(0xFF0891B2))       // Events - Jaune-Cyan
    )
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Row 1
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            UltraAttractiveCard(
                icon = Icons.Default.Psychology,
                title = "Suggestion",
                subtitle = "Personalized movie",
                gradient = gradients[0],
                onClick = { navController.navigate("suggestion") },
                modifier = Modifier.weight(1f)
            )
            UltraAttractiveCard(
                icon = Icons.Default.PhotoCamera,
                title = "Analysis",
                subtitle = "Image recognition",
                gradient = gradients[2],
                onClick = { navController.navigate("vision") },
                modifier = Modifier.weight(1f)
            )
        }
        
        // Row 2
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            UltraAttractiveCard(
                icon = Icons.Default.BarChart,
                title = "Statistics",
                subtitle = "Your trends",
                gradient = gradients[3],
                onClick = { navController.navigate("stats") },
                modifier = Modifier.weight(1f)
            )
            UltraAttractiveCard(
                icon = Icons.Default.PlaylistPlay,
                title = "Watchlist",
                subtitle = "My playlists",
                gradient = gradients[4],
                onClick = { navController.navigate("watchlist") },
                modifier = Modifier.weight(1f)
            )
        }
        
        // Row 3
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            UltraAttractiveCard(
                icon = Icons.Default.Public,
                title = "Globe",
                subtitle = "Explore by country",
                gradient = gradients[5],
                onClick = { navController.navigate("globe") },
                modifier = Modifier.weight(1f)
            )
            UltraAttractiveCard(
                icon = Icons.Default.Star,
                title = "Roulette",
                subtitle = "Swipe & discover",
                gradient = gradients[7],
                onClick = { navController.navigate("roulette_entry") },
                modifier = Modifier.weight(1f)
            )
        }
        
        // Row 4
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            UltraAttractiveCard(
                icon = Icons.Default.GraphicEq,
                title = "CineEar",
                subtitle = "Audio Analysis",
                gradient = gradients[8],
                onClick = { navController.navigate("cine_ear") },
                modifier = Modifier.weight(1f)
            )
            UltraAttractiveCard(
                icon = Icons.Default.Search,
                title = "Search",
                subtitle = "Advanced search",
                gradient = gradients[10],
                onClick = { navController.navigate("advanced_search") },
                modifier = Modifier.weight(1f)
            )
        }
        
        // Row 5
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            UltraAttractiveCard(
                icon = Icons.Default.Person,
                title = "Followed Actors",
                subtitle = "My followed actors",
                gradient = gradients[11],
                onClick = { navController.navigate("followedActors") },
                modifier = Modifier.weight(1f)
            )
            UltraAttractiveCard(
                icon = Icons.Default.EmojiEvents,
                title = "Events",
                subtitle = "Cinematic awards",
                gradient = gradients[12],
                onClick = { navController.navigate("events") },
                modifier = Modifier.weight(1f)
            )
        }
        

    }
}

@Composable
private fun DiscoverCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    gradient: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isPressed by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "cardScale"
    )
    
    val elevation by animateDpAsState(
        targetValue = if (isPressed) 4.dp else 12.dp,
        animationSpec = tween(150),
        label = "cardElevation"
    )
    
    // Animation de glow subtile
    val infiniteTransition = rememberInfiniteTransition(label = "glow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )
    
    Box(
        modifier = modifier
            .height(140.dp)
            .scale(scale)
            .shadow(elevation, RoundedCornerShape(18.dp), spotColor = gradient[0].copy(alpha = glowAlpha))
            .clip(RoundedCornerShape(18.dp))
            .background(
                brush = Brush.linearGradient(colors = gradient)
            )
            .clickable {
                scope.launch {
                    isPressed = true
                    delay(100)
                    isPressed = false
                    onClick()
                }
            }
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(34.dp),
                tint = Color.White
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            )

            Text(
                text = subtitle,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White.copy(alpha = 0.9f),
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = previewColor)
@Composable
fun PreviewDiscoverScreen() {
    DiscoverScreen(rememberNavController())
}
