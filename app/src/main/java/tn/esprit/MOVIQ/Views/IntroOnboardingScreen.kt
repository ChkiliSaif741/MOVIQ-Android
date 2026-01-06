package tn.esprit.MOVIQ.Views

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.accompanist.pager.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.Models.IntroPage
import tn.esprit.MOVIQ.Models.introPages
import tn.esprit.MOVIQ.ui.theme.PrimaryPurple
import tn.esprit.MOVIQ.Views.Components.AuroraBackground

@OptIn(ExperimentalPagerApi::class)
@Composable
fun IntroOnboardingScreen(
    onComplete: () -> Unit
) {
    val pagerState = rememberPagerState()
    val scope = rememberCoroutineScope()

    // Improved auto-advance with proper animation
    LaunchedEffect(Unit) {
        while (true) {
            delay(4000) // 4 seconds per page
            val nextPage = (pagerState.currentPage + 1) % introPages.size

            if (nextPage == 0) {
                // Completed the intro
                onComplete()
                break
            } else {
                // Smooth animation with custom duration
                pagerState.animateScrollToPage(
                    page = nextPage,
                    animationSpec = tween(
                        durationMillis = 600,
                        easing = FastOutSlowInEasing
                    )
                )
            }
        }
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // Aurora Background
        AuroraBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 80.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Spacer(modifier = Modifier.height(60.dp))

            // Logo MOVIQ
            Text(
                text = "MOVIQ",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(bottom = 30.dp)
            )

            // Pager avec les pages
            HorizontalPager(
                count = introPages.size,
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) { page ->
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    // Key is important for proper recomposition
                    IntroPageContent(
                        page = introPages[page],
                        key = page
                    )
                }
            }

            // Indicateurs de page
            HorizontalPagerIndicator(
                pagerState = pagerState,
                activeColor = PrimaryPurple,
                inactiveColor = Color.White.copy(alpha = 0.3f),
                indicatorWidth = 8.dp,
                indicatorHeight = 8.dp,
                spacing = 8.dp,
                modifier = Modifier.padding(16.dp)
            )

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun IntroPageContent(page: IntroPage, key: Int) {
    // Use key to reset animation state when page changes
    var animate by remember(key) { mutableStateOf(false) }

    LaunchedEffect(key) {
        animate = false
        delay(100) // Small delay before animating in
        animate = true
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Icon avec animation
        AnimatedIcon(
            iconName = page.iconName,
            animate = animate
        )

        Spacer(modifier = Modifier.height(40.dp))

        // Title
        AnimatedVisibility(
            visible = animate,
            enter = fadeIn(
                animationSpec = tween(durationMillis = 600, delayMillis = 200)
            ) + slideInVertically(
                initialOffsetY = { 20 },
                animationSpec = tween(durationMillis = 600, delayMillis = 200)
            )
        ) {
            Text(
                text = page.title,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Description
        AnimatedVisibility(
            visible = animate,
            enter = fadeIn(
                animationSpec = tween(durationMillis = 600, delayMillis = 400)
            ) + slideInVertically(
                initialOffsetY = { 30 },
                animationSpec = tween(durationMillis = 600, delayMillis = 400)
            )
        ) {
            Text(
                text = page.description,
                fontSize = 15.sp,
                color = Color.White.copy(alpha = 0.9f),
                textAlign = TextAlign.Center,
                lineHeight = 22.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp)
            )
        }
    }
}

@Composable
fun AnimatedIcon(iconName: String, animate: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "glow")
    val glowScale by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowScale"
    )

    val scale by animateFloatAsState(
        targetValue = if (animate) 1f else 0.8f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "iconScale"
    )

    val alpha by animateFloatAsState(
        targetValue = if (animate) 1f else 0f,
        animationSpec = tween(600),
        label = "iconAlpha"
    )

    Box(
        modifier = Modifier.size(140.dp),
        contentAlignment = Alignment.Center
    ) {
        // Outer glow
        Box(
            modifier = Modifier
                .size(160.dp)
                .scale(glowScale)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            PrimaryPurple.copy(alpha = 0.4f),
                            Color.Blue.copy(alpha = 0.2f),
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                )
                .blur(25.dp)
        )

        // Inner glow
        Box(
            modifier = Modifier
                .size(120.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            PrimaryPurple.copy(alpha = 0.3f),
                            Color.Blue.copy(alpha = 0.2f)
                        )
                    ),
                    shape = CircleShape
                )
                .blur(15.dp)
        )

        // Icon (Material Icon)
        Icon(
            imageVector = getIconForName(iconName),
            contentDescription = null,
            modifier = Modifier
                .size(70.dp)
                .scale(scale)
                .alpha(alpha),
            tint = Color.White
        )
    }
}

@Composable
fun getIconForName(iconName: String): ImageVector {
    return when (iconName) {
        "movie" -> Icons.Default.Theaters
        "psychology" -> Icons.Default.LightMode
        "camera" -> Icons.Default.Camera
        "chat" -> Icons.Default.Chat
        "groups" -> Icons.Default.Groups
        "games" -> Icons.Default.VideogameAsset
        else -> Icons.Default.Star
    }
}

@Composable
fun SimpleMovieBackground() {
    // Animated background similar to iOS SimpleMovieBackground
    val infiniteTransition = rememberInfiniteTransition(label = "background")

    val offset1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(30000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "offset1"
    )

    val offset2 by infiniteTransition.animateFloat(
        initialValue = 500f,
        targetValue = -500f,
        animationSpec = infiniteRepeatable(
            animation = tween(35000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "offset2"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1a1a2e),
                        Color(0xFF16213e),
                        Color(0xFF0f3460)
                    )
                )
            )
    ) {
        // Column 1 - Left side
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .width(100.dp)
                .offset(x = (-30).dp, y = offset1.dp)
                .alpha(0.25f),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            repeat(10) { index ->
                Box(
                    modifier = Modifier
                        .size(90.dp, 140.dp)
                        .background(
                            brush = Brush.linearGradient(
                                colors = when (index % 4) {
                                    0 -> listOf(Color(0xFF9B59B6), Color(0xFF8E44AD))
                                    1 -> listOf(Color(0xFF3498DB), Color(0xFF2980B9))
                                    2 -> listOf(Color(0xFF1ABC9C), Color(0xFF16A085))
                                    else -> listOf(Color(0xFFE74C3C), Color(0xFFC0392B))
                                }
                            ),
                            shape = MaterialTheme.shapes.medium
                        )
                )
            }
        }

        // Column 2 - Right side
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .width(100.dp)
                .align(Alignment.TopEnd)
                .offset(x = 30.dp, y = offset2.dp)
                .alpha(0.25f),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            repeat(10) { index ->
                Box(
                    modifier = Modifier
                        .size(90.dp, 140.dp)
                        .background(
                            brush = Brush.linearGradient(
                                colors = when (index % 4) {
                                    0 -> listOf(Color(0xFF3498DB), Color(0xFF2980B9))
                                    1 -> listOf(Color(0xFFE74C3C), Color(0xFFC0392B))
                                    2 -> listOf(Color(0xFF9B59B6), Color(0xFF8E44AD))
                                    else -> listOf(Color(0xFF1ABC9C), Color(0xFF16A085))
                                }
                            ),
                            shape = MaterialTheme.shapes.medium
                        )
                )
            }
        }

        // Column 3 - Far right (partially off-screen)
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .width(100.dp)
                .align(Alignment.TopEnd)
                .offset(x = 130.dp, y = (-offset1 + 300).dp)
                .alpha(0.2f),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            repeat(10) { index ->
                Box(
                    modifier = Modifier
                        .size(90.dp, 140.dp)
                        .background(
                            brush = Brush.linearGradient(
                                colors = when (index % 4) {
                                    0 -> listOf(Color(0xFF1ABC9C), Color(0xFF16A085))
                                    1 -> listOf(Color(0xFF9B59B6), Color(0xFF8E44AD))
                                    2 -> listOf(Color(0xFFE74C3C), Color(0xFFC0392B))
                                    else -> listOf(Color(0xFF3498DB), Color(0xFF2980B9))
                                }
                            ),
                            shape = MaterialTheme.shapes.medium
                        )
                )
            }
        }

        // Dark overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.6f))
        )
    }
}