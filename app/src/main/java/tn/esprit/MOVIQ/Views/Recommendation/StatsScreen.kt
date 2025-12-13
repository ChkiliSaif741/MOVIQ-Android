package tn.esprit.MOVIQ.Views.Recommendation

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import tn.esprit.MOVIQ.Models.ViewingStatistics
import tn.esprit.MOVIQ.ModelViews.Recommendation.RecommendationViewModel
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun StatsScreen(
    navController: NavController,
    viewModel: StatsViewModel = viewModel()
) {
    val viewingStats by viewModel.viewingStats.collectAsState()
    
    LaunchedEffect(Unit) {
        viewModel.getViewingStatistics()
    }
    
    // Background Animation
    val infiniteTransition = rememberInfiniteTransition(label = "background")
    val gradientShift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(20000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "gradient"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F0F1A)) // Deep dark base
    ) {
        // Video Background (Dynamic Aurora)
        VideoBackground()
        
        // Content
        if (viewingStats != null) {
            StatsContentPremium(navController = navController, stats = viewingStats!!)
        } else {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFF6B4CE5))
            }
        }
    }
}

@Composable
fun StatsContentPremium(navController: NavController, stats: ViewingStatistics) {
    val scrollState = androidx.compose.foundation.lazy.rememberLazyListState()
    
    // Entry Animation
    var isVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { isVisible = true }

    Scaffold(
        topBar = {
            PremiumHeader(navController)
        },
        containerColor = Color.Transparent
    ) { padding ->
        LazyColumn(
            state = scrollState,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // 1. Key Metrics Grid
            item {
                AnimatedVisibilityItem(visible = isVisible, delay = 0) {
                    KeyMetricsGrid(stats)
                }
            }

            // 2. Favorite Genre & Mood (Hero Cards)
            item {
                AnimatedVisibilityItem(visible = isVisible, delay = 100) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        HeroStatCard(
                            title = "Top Genre",
                            value = stats.favoriteGenre ?: "N/A",
                            icon = Icons.Default.Category,
                            color1 = Color(0xFFFF2E93),
                            color2 = Color(0xFFFF87AB),
                            modifier = Modifier.weight(1f)
                        )
                        HeroStatCard(
                            title = "Vibe",
                            value = stats.dominantMood ?: "Neutral",
                            icon = Icons.Default.Mood,
                            color1 = Color(0xFF00C6FF),
                            color2 = Color(0xFF0072FF),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 3. Genre Radar Chart
            item {
                if (!stats.genreBreakdown.isNullOrEmpty()) {
                    AnimatedVisibilityItem(visible = isVisible, delay = 200) {
                        PremiumCardContainer(title = "Taste Profile", icon = Icons.Default.PieChart) {
                            GenreRadarChart(genres = stats.genreBreakdown!!)
                        }
                    }
                }
            }

            // 4. Mood Trend Wave
            item {
                if (!stats.moodTrend.isNullOrEmpty()) {
                    AnimatedVisibilityItem(visible = isVisible, delay = 300) {
                        PremiumCardContainer(title = "Emotional Journey", icon = Icons.Default.Timeline) {
                            MoodWaveChart(moods = stats.moodTrend!!)
                        }
                    }
                }
            }

            // 5. Monthly Activity Bar Chart
            item {
                if (stats.monthlyWatchedMovies.isNotEmpty()) {
                    AnimatedVisibilityItem(visible = isVisible, delay = 400) {
                        PremiumCardContainer(title = "Activity History", icon = Icons.Default.BarChart) {
                            MonthlyActivityChart(data = stats.monthlyWatchedMovies)
                        }
                    }
                }
            } else if (userStats != null) {
                // Main Stats Grid
                item {
                    MainStatsGrid(stats = userStats!!)
                }

                // Activity Chart
                item {
                    ActivitySection(activityData = activityData)
                }

                // Genre Distribution
                item {
                    GenreSection(genreData = genreData)
                }

                // Top Actors
                item {
                    TopActorsSection(topActors = topActors)
                }
            }
        }
    }
}

@Composable
fun AnimatedVisibilityItem(
    visible: Boolean,
    delay: Int,
    content: @Composable () -> Unit
) {
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(500, delayMillis = delay)
    )
    val offsetY by animateDpAsState(
        targetValue = if (visible) 0.dp else 50.dp,
        animationSpec = tween(500, delayMillis = delay)
    )
    
    Box(
        modifier = Modifier
            .graphicsLayer {
                this.alpha = alpha
                this.translationY = offsetY.toPx()
            }
    ) {
        content()
    }
}

@Composable
fun PremiumHeader(navController: NavController) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp, start = 20.dp, end = 20.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Back button
        IconButton(
            onClick = { navController.popBackStack() },
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.1f))
        ) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Back",
                tint = Color.White
            )
        }
        
        Text(
            text = "Your DNA",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(end = 44.dp) // Balance the layout
        )
        
        Spacer(modifier = Modifier.width(1.dp)) // Spacer to balance if needed
    }
}

@Composable
fun KeyMetricsGrid(stats: ViewingStatistics) {
    Column(
        modifier = Modifier.padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MetricCard(
                icon = Icons.Default.Movie,
                value = stats.totalMoviesWatched.toString(),
                label = "Movies",
                color = Color(0xFF7F5AF0),
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                icon = Icons.Default.Schedule,
                value = String.format("%.1f", stats.totalHoursWatched),
                label = "Hours",
                color = Color(0xFF2CB67D),
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MetricCard(
                icon = Icons.Default.Star,
                value = stats.averageRating.toString(),
                label = "Avg Rating",
                color = Color(0xFFFF8906),
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                icon = Icons.Default.LocalFireDepartment,
                value = "${stats.streakDays}d",
                label = "Streak",
                color = Color(0xFFFF3D00),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun VideoBackground() {
    val infiniteTransition = rememberInfiniteTransition(label = "background_anim")
    
    // Animate color phases for a "live" feel
    val color1 by infiniteTransition.animateColor(
        initialValue = Color(0xFF0F0F1A),
        targetValue = Color(0xFF2A1B3D),
        animationSpec = infiniteRepeatable(tween(5000, easing = LinearEasing), RepeatMode.Reverse),
        label = "color1"
    )
    val color2 by infiniteTransition.animateColor(
        initialValue = Color(0xFF1A1A2E),
        targetValue = Color(0xFF16213E),
        animationSpec = infiniteRepeatable(tween(7000, easing = LinearEasing), RepeatMode.Reverse),
        label = "color2"
    )

    // Animated Offset for a subtle "drift" effect
    val offsetVal by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(10000, easing = LinearEasing), RepeatMode.Reverse),
        label = "drift"
    )

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF0F0F1A))) {
        // Layer 1: Base Gradient
        Spacer(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(color1, color2)
                    )
                )
        )
        
        // Layer 2: "Northern Lights" effect using a very large blurry shape (approximated)
        // We use a Box with a gradient background that moves/fades to simulate video motion without "circles"
        Spacer(
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.3f)
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color.Transparent, Color(0xFF6B4CE5), Color.Transparent),
                        start = Offset(0f, 0f),
                        end = Offset(1000f, 2000f)
                    )
                )
        )
        
        // Layer 3: Subtle Noise/Texture Overlay (Optional, simple gradient here)
        Spacer(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.6f)),
                        center = Offset.Zero,
                        radius = 2000f
                    )
                )
        )
    }
}

@Composable
fun MetricCard(
    icon: ImageVector,
    value: String,
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(100.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.1f),
                        Color.White.copy(alpha = 0.05f)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(100f, 100f)
                )
            )
            .padding(12.dp) // Reduced padding
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Simplified Icon Container
            Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(24.dp)
            )
            
            Column {
                Text(
                    text = value,
                    fontSize = 20.sp, // Slightly smaller font
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = label,
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.6f)
                )
            }
        }
    }
}

@Composable
fun HeroStatCard(
    title: String,
    value: String,
    icon: ImageVector,
    color1: Color,
    color2: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(140.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(color1, color2),
                    start = Offset(0f, 0f),
                    end = Offset(300f, 300f)
                )
            )
            .padding(20.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.3f),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(60.dp)
                .offset(x = 10.dp, y = (-10).dp)
        )
        
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Bottom
        ) {
            Text(
                text = title.uppercase(),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = 0.8f),
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                lineHeight = 24.sp
            )
        }
    }
}

@Composable
fun PremiumCardContainer(
    title: String,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 12.dp, start = 4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.7f),
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                color = Color.White.copy(alpha = 0.9f),
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF16213E).copy(alpha = 0.5f)) // Darker, more opaque background for readability
                .padding(24.dp)
        ) {
            content()
        }
    }
}

// ---------------- CHARTS ----------------

@Composable
fun GenreRadarChart(genres: Map<String, Int>) {
    // Only take top 5 for better radar shape
    val topGenres = genres.entries.sortedByDescending { it.value }.take(5)
    val maxVal = (topGenres.maxOfOrNull { it.value } ?: 1).toFloat()
    
    val infiniteTransition = rememberInfiniteTransition(label = "radar")
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "radarPulse"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .size(200.dp)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2, size.height / 2)
                val radius = size.minDimension / 2
                val angleStep = (2 * Math.PI / 5).toFloat()
                
                // Draw Web
                val webColor = Color.White.copy(alpha = 0.1f)
                for (i in 1..4) {
                    val r = radius * (i / 4f)
                    val path = Path()
                    for (j in 0 until 5) {
                        val angle = j * angleStep - Math.PI / 2
                        val x = center.x + r * cos(angle).toFloat()
                        val y = center.y + r * sin(angle).toFloat()
                        if (j == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    path.close()
                    drawPath(path, webColor, style = Stroke(width = 1.dp.toPx()))
                }
                
                // Draw Data
                val dataPath = Path()
                val points = mutableListOf<Offset>()
                topGenres.forEachIndexed { index, entry ->
                    val value = entry.value / maxVal
                    val r = radius * value * 0.9f // Scale slightly down
                    val angle = index * angleStep - Math.PI / 2
                    val x = center.x + r * cos(angle).toFloat()
                    val y = center.y + r * sin(angle).toFloat()
                    points.add(Offset(x, y))
                    if (index == 0) dataPath.moveTo(x, y) else dataPath.lineTo(x, y)
                }
                dataPath.close()
                
                // Fill
                drawPath(
                    dataPath,
                    Brush.radialGradient(
                        colors = listOf(Color(0xFF6B4CE5).copy(alpha = 0.6f), Color(0xFF6B4CE5).copy(alpha = 0.1f)),
                        center = center,
                        radius = radius
                    )
                )
                // Stroke
                drawPath(
                    dataPath,
                    Color(0xFF6B4CE5),
                    style = Stroke(width = 2.dp.toPx() * (0.8f + progress * 0.4f)) // Breathing effect
                )
                
                // Dots
                points.forEach { pt ->
                    drawCircle(Color.White, radius = 3.dp.toPx(), center = pt)
                }
            }
        }
        
        // Legend
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            topGenres.forEachIndexed { index, entry ->
                // Simple legend item
                if (index < 3) { // Show top 3 only to avoid clutter
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF6B4CE5))
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${entry.key} (${entry.value})",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MoodWaveChart(moods: Map<String, Int>) {
    // Only take top 4 moods
    val topMoods = moods.entries.sortedByDescending { it.value }.take(4)
    val maxVal = (topMoods.maxOfOrNull { it.value } ?: 1).toFloat()

    val colors = listOf(
        Color(0xFF00C6FF), Color(0xFF0072FF), Color(0xFF9D50BB), Color(0xFF6E48AA)
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        topMoods.forEachIndexed { index, entry ->
            val percentage = entry.value / maxVal
            
            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = entry.key.replaceFirstChar { it.uppercase() },
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "${entry.value}%", // Assuming value is somewhat representative or just raw count
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 12.sp
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.White.copy(alpha = 0.1f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(percentage)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        colors[index % colors.size].copy(alpha = 0.7f),
                                        colors[index % colors.size]
                                    )
                                )
                            )
                    )
                }
            }

            // Icon
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null,
                tint = medalColor,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
fun MonthlyActivityChart(data: List<Int>) {
    val maxVal = (data.maxOrNull() ?: 1).toFloat()
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {
        data.forEachIndexed { index, value ->
            val heightFraction = (value / maxVal).coerceAtLeast(0.1f)
            
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom,
                modifier = Modifier.fillMaxHeight()
            ) {
                // Bar
                Box(
                    modifier = Modifier
                        .width(20.dp)
                        .fillMaxHeight(heightFraction)
                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFF2CB67D), Color(0xFF2CB67D).copy(alpha = 0.3f))
                            )
                        )
                )
                Spacer(modifier = Modifier.height(8.dp))
                // Label (Mock months)
                Text(
                    text = "M${index + 1}",
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 10.sp
                )
            }
        }
    }
}
