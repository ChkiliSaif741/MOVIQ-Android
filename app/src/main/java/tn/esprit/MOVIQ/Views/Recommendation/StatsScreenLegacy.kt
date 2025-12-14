package tn.esprit.MOVIQ.Views.Recommendation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import tn.esprit.MOVIQ.ModelViews.UserStatsData
import tn.esprit.MOVIQ.ModelViews.ActivityDataPoint
import tn.esprit.MOVIQ.ModelViews.GenreWithColor
import tn.esprit.MOVIQ.ModelViews.TopActorData

@Composable
fun StatsContentLegacy(
    navController: NavController,
    userStats: UserStatsData,
    activityData: List<ActivityDataPoint>,
    genreData: List<GenreWithColor>,
    topActors: List<TopActorData>
) {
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
            // Stats cards using userStats data
            item {
                AnimatedVisibilityItem(visible = isVisible, delay = 0) {
                    KeyMetricsGridLegacy(userStats)
                }
            }

            // Activity chart
            if (activityData.isNotEmpty()) {
                item {
                    AnimatedVisibilityItem(visible = isVisible, delay = 100) {
                        PremiumCardContainer(title = "Activity", icon = Icons.Default.BarChart) {
                            ActivityChartLegacy(activityData)
                        }
                    }
                }
            }

            // Genre distribution
            if (genreData.isNotEmpty()) {
                item {
                    AnimatedVisibilityItem(visible = isVisible, delay = 200) {
                        PremiumCardContainer(title = "Genres", icon = Icons.Default.PieChart) {
                            GenreChartLegacy(genreData)
                        }
                    }
                }
            }

            // Top actors
            if (topActors.isNotEmpty()) {
                item {
                    AnimatedVisibilityItem(visible = isVisible, delay = 300) {
                        PremiumCardContainer(title = "Top Actors", icon = Icons.Default.Star) {
                            TopActorsListLegacy(topActors)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KeyMetricsGridLegacy(stats: UserStatsData) {
    Column(
        modifier = Modifier.padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MetricCard(
                icon = Icons.Default.Movie,
                value = stats.moviesWatched.toString(),
                label = "Movies",
                color = Color(0xFF7F5AF0),
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                icon = Icons.Default.Schedule,
                value = stats.totalWatchTime,
                label = "Watch Time",
                color = Color(0xFF2CB67D),
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MetricCard(
                icon = Icons.Default.Person,
                value = stats.actorsDiscovered.toString(),
                label = "Actors",
                color = Color(0xFFFF8906),
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                icon = Icons.Default.LocalFireDepartment,
                value = "${stats.currentStreak}d",
                label = "Streak",
                color = Color(0xFFFF3D00),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun ActivityChartLegacy(data: List<ActivityDataPoint>) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {
        val maxVal = (data.maxOfOrNull { it.count } ?: 1).toFloat()
        
        data.forEach { point ->
            val heightFraction = (point.count / maxVal).coerceAtLeast(0.1f)
            
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom,
                modifier = Modifier.fillMaxHeight()
            ) {
                Box(
                    modifier = Modifier
                        .width(30.dp)
                        .fillMaxHeight(heightFraction)
                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFF2CB67D), Color(0xFF2CB67D).copy(alpha = 0.3f))
                            )
                        )
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = point.day,
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Composable
fun GenreChartLegacy(data: List<GenreWithColor>) {
    Column(modifier = Modifier.fillMaxWidth()) {
        data.forEach { genre ->
            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = genre.name,
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "${genre.percentage.toInt()}%",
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
                            .fillMaxWidth((genre.percentage / 100).toFloat())
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(4.dp))
                            .background(genre.color)
                    )
                }
            }
        }
    }
}

@Composable
fun TopActorsListLegacy(actors: List<TopActorData>) {
    Column(modifier = Modifier.fillMaxWidth()) {
        actors.forEachIndexed { index, actor ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Rank
                Text(
                    text = "#${index + 1}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = when (index) {
                        0 -> Color(0xFFFFD700) // Gold
                        1 -> Color(0xFFC0C0C0) // Silver
                        2 -> Color(0xFFCD7F32) // Bronze
                        else -> Color.White.copy(alpha = 0.5f)
                    },
                    modifier = Modifier.width(40.dp)
                )
                
                Spacer(modifier = Modifier.width(12.dp))
                
                // Actor info
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = actor.name,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White
                    )
                    Text(
                        text = "${actor.appearances} movies",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}
