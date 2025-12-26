package tn.esprit.MOVIQ.Components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import tn.esprit.MOVIQ.Models.gamification.GamificationGameResult
import tn.esprit.MOVIQ.Models.gamification.Card
import tn.esprit.MOVIQ.R

@Composable
fun GamificationResultView(
    result: GamificationGameResult,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(320.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF7828B4).copy(alpha = 0.8f),
                        Color(0xFF50148C).copy(alpha = 0.9f)
                    )
                )
            )
            .padding(20.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.verticalScroll(rememberScrollState())
        ) {
            
            // 1. XP GAIN ANIMATION
            XpGainAnimation(xpGained = result.xpGained)

            Spacer(modifier = Modifier.height(16.dp))

            // 2. LEVEL UP (With Confetti)
            if (result.levelUp) {
                LevelUpAnimation(level = result.currentLevel)
                Spacer(modifier = Modifier.height(16.dp))
            }

            // 3. DROPS
            if (result.droppedCard != null) {
                Text("New Card Found! 🃏", color = Color.White, fontSize = 14.sp)
                Text(
                    result.droppedCard.title, 
                    color = Color(0xFFFFD700), 
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            // 4. ACHIEVEMENTS
            if (result.achievementsUnlocked.isNotEmpty()) {
                Text("Achievements Unlocked! 🏅", color = Color.White, fontSize = 14.sp)
                result.achievementsUnlocked.forEach {
                     Text(it.title, color = Color(0xFFD0BCFF), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun XpGainAnimation(xpGained: Int) {
    val infiniteTransition = rememberInfiniteTransition()
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800),
            repeatMode = RepeatMode.Reverse
        )
    )

    // Counting Animation
    var displayedXp by remember { mutableStateOf(0) }
    
    LaunchedEffect(xpGained) {
        animate(
            initialValue = 0f,
            targetValue = xpGained.toFloat(),
            animationSpec = tween(durationMillis = 1500, easing = FastOutSlowInEasing)
        ) { value, _ ->
            displayedXp = value.toInt()
        }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "+$displayedXp XP",
            color = Color(0xFFFFD700),
            fontWeight = FontWeight.Black,
            fontSize = 32.sp,
            modifier = Modifier.graphicsLayer(scaleX = pulseScale, scaleY = pulseScale)
        )
    }
}

@Composable
fun GamificationRewardDialog(
    result: GamificationGameResult,
    onDismiss: () -> Unit
) {
    // Only show if there's something interesting to show (Level up, card, or achievement)
    val hasRewards = result.levelUp || result.droppedCard != null || result.achievementsUnlocked.isNotEmpty()
    if (!hasRewards) return

    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF3B0A45),
                            Color(0xFF4B0082)
                        )
                    )
                )
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Congratulation! 🎉",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                // 1. LEVEL UP
                if (result.levelUp) {
                    LevelUpAnimation(level = result.currentLevel)
                }

                // 2. DROPS
                if (result.droppedCard != null) {
                    var cardRevealed by remember { mutableStateOf(false) }
                    
                    Text("New Card Found! 🃏", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                    Spacer(Modifier.height(12.dp))
                    
                    ScratchCardView(
                        card = result.droppedCard,
                        onRevealed = { cardRevealed = true },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // 3. ACHIEVEMENTS
                if (result.achievementsUnlocked.isNotEmpty()) {
                    Text("Achievements Unlocked! 🏅", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                    result.achievementsUnlocked.forEach {
                         Text(
                             it.title, 
                             color = Color(0xFFD0BCFF), 
                             fontSize = 18.sp, 
                             fontWeight = FontWeight.SemiBold,
                             textAlign = androidx.compose.ui.text.style.TextAlign.Center
                         )
                    }
                }

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD700)),
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                ) {
                    Text("Collect", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun SimpleXpDisplay(xp: Int) {
    Text(
        text = "+$xp XP",
        color = Color.White,
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold
    )
}

@Composable
fun LevelUpAnimation(level: Int) {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.confetti))
    val progress by animateLottieCompositionAsState(
        composition = composition,
        iterations = 1 // Play once
    )

    Box(contentAlignment = Alignment.Center) {
        // Confetti Background
        LottieAnimation(
            composition = composition,
            progress = { progress },
            modifier = Modifier.size(150.dp)
        )

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "LEVEL UP!",
                color = Color(0xFFFFD700),
                fontWeight = FontWeight.Black,
                fontSize = 24.sp
            )
            Text(
                text = "Level $level",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun ScratchCardView(
    card: Card,
    onRevealed: () -> Unit,
    modifier: Modifier = Modifier
) {
    var scratchedPercentage by remember { mutableStateOf(0f) }
    var isRevealed by remember { mutableStateOf(false) }
    val scratchPaths = remember { mutableStateListOf<Pair<Offset, Offset>>() }
    
    // Trigger callback when 60% scratched
    LaunchedEffect(scratchedPercentage) {
        if (scratchedPercentage >= 0.6f && !isRevealed) {
            isRevealed = true
            onRevealed()
        }
    }
    
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(400.dp)
            .clip(RoundedCornerShape(24.dp)),
        contentAlignment = Alignment.Center
    ) {
        // Background: The actual card content (movie poster)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF1A1A2E)),
            contentAlignment = Alignment.Center
        ) {
            // Movie poster image
            AsyncImage(
                model = card.imageUrl,
                contentDescription = card.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            
            // Overlay gradient for better text visibility
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = 0.3f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.5f)
                            )
                        )
                    )
            )
            
            // Card info overlay
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Rarity badge at top
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            when(card.rarity) {
                                "LEGENDARY" -> Color(0xFFFFD700)
                                "EPIC" -> Color(0xFF9C27B0)
                                "RARE" -> Color(0xFF2196F3)
                                else -> Color(0xFF757575)
                            }
                        )
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = card.rarity,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                Spacer(Modifier.weight(1f))
                
                // Title at bottom
                Text(
                    text = card.title,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Color.Black.copy(alpha = 0.6f),
                            RoundedCornerShape(8.dp)
                        )
                        .padding(12.dp)
                )
            }
        }
        
        // Scratch overlay
        if (!isRevealed) {
            androidx.compose.foundation.Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(alpha = 0.99f)
                    .pointerInput(Unit) {
                        detectDragGestures { change, _ ->
                            change.consume()
                            val position = change.position
                            
                            // Add multiple points for smoother scratch
                            scratchPaths.add(position to position)
                            
                            // Calculate scratched percentage
                            val totalArea = size.width * size.height
                            val scratchedArea = scratchPaths.size * 800f
                            scratchedPercentage = (scratchedArea / totalArea).coerceIn(0f, 1f)
                        }
                    }
            ) {
                // Silver scratch layer with diagonal stripes pattern
                drawRect(
                    brush = Brush.linearGradient(
                        listOf(
                            Color(0xFFD0D0D0),
                            Color(0xFFF0F0F0),
                            Color(0xFFB0B0B0)
                        )
                    )
                )
                
                // Erase scratched paths with larger radius
                scratchPaths.forEach { (point, _) ->
                    drawCircle(
                        color = Color.Transparent,
                        radius = 30f,
                        center = point,
                        blendMode = androidx.compose.ui.graphics.BlendMode.Clear
                    )
                }
            }
            
            // Overlay text (non-scratchable)
            if (scratchedPercentage < 0.3f) {
                Text(
                    text = "Scratch to Reveal",
                    color = Color(0xFF666666),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}

