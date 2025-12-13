package tn.esprit.MOVIQ.Components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import tn.esprit.MOVIQ.Models.gamification.GamificationGameResult
import tn.esprit.MOVIQ.R

@Composable
fun GamificationResultView(
    result: GamificationGameResult,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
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
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            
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
            modifier = Modifier.size(200.dp)
        )

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "LEVEL UP!",
                color = Color(0xFFFFD700),
                fontWeight = FontWeight.Black,
                fontSize = 28.sp,
                style = androidx.compose.ui.text.TextStyle(
                     shadow = androidx.compose.ui.graphics.Shadow(
                         color = Color.Black,
                         blurRadius = 4f
                     )
                )
            )
            Text(
                text = "Level $level",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
