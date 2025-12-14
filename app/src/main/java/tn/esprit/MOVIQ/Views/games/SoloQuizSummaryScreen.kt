package tn.esprit.MOVIQ.Views.solo

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.*
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import tn.esprit.MOVIQ.ModelViews.games.SoloQuizSummaryViewModel
import tn.esprit.MOVIQ.Views.shared.AnimatedBackground
import tn.esprit.MOVIQ.R

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun SoloQuizSummaryScreen(
    score: Int,
    correctCount: Int,
    totalQuestions: Int,
    timeSpentSeconds: Int,
    difficulty: String,
    userId: String,
    viewModel: SoloQuizSummaryViewModel = viewModel(),
    onRetry: () -> Unit = {},
    onBackToGames: () -> Unit = {}
) {
    // Save score ONCE
    LaunchedEffect(Unit) {
        viewModel.submitScore(
            userId = userId,
            difficulty = difficulty,
            score = score,
            correctCount = correctCount,
            totalQuestions = totalQuestions,
            timeSpentSeconds = timeSpentSeconds
        )
    }

    val percent = if (totalQuestions != 0) (correctCount * 100) / totalQuestions else 0

    val titleText = when {
        percent >= 90 -> "Great Job!"
        percent >= 60 -> "Amazing!"
        percent >= 30 -> "Nice Try!"
        else -> "You Can Do Better!"
    }

    // -----------------------------------------------------
    // 🎉 CONFETTI (LOOPS)
    // -----------------------------------------------------
    val confettiComposition by rememberLottieComposition(
        LottieCompositionSpec.RawRes(R.raw.confetti)
    )
    val confettiProgress by animateLottieCompositionAsState(
        confettiComposition,
        iterations = LottieConstants.IterateForever,
        speed = 1.1f
    )

    // -----------------------------------------------------
    // 🏆 TROPHY (PLAY ONCE then FREEZE FRAME)
    // -----------------------------------------------------
    val trophyComposition by rememberLottieComposition(
        LottieCompositionSpec.RawRes(R.raw.trophy_animation)
    )
    var trophyProgress by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(trophyComposition) {
        while (trophyProgress < 1f) {
            delay(16)
            trophyProgress += 0.018f
        }
        trophyProgress = 1f // freeze on last frame
    }

    Box(modifier = Modifier.fillMaxSize()) {

        AnimatedBackground()

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Black.copy(alpha = 0.25f), Color.Transparent)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {

            Spacer(modifier = Modifier.height(50.dp))

            // -----------------------------------------------------
            // 🎉 CONFETTI BEHIND TROPHY
            // -----------------------------------------------------
            Box(modifier = Modifier.size(200.dp), contentAlignment = Alignment.Center) {

                // Confetti
                LottieAnimation(
                    composition = confettiComposition,
                    progress = { confettiProgress },
                    modifier = Modifier.fillMaxSize()
                )

                // Trophy
                LottieAnimation(
                    composition = trophyComposition,
                    progress = { trophyProgress },
                    modifier = Modifier
                        .size(160.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = titleText,
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(12.dp))

            // SCORE
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color.White.copy(alpha = 0.12f))
                    .padding(horizontal = 40.dp, vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$score pts",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White
                    )
                    
                    // XP Display
                    val gamificationResult = viewModel.gamificationResult
                    if (gamificationResult != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        tn.esprit.MOVIQ.Components.SimpleXpDisplay(xp = gamificationResult.xpGained)
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // -----------------------------------------------------
            // 📊 STATS
            // -----------------------------------------------------
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SummaryStatCard(
                    title = "Correct",
                    value = "$correctCount/$totalQuestions",
                    modifier = Modifier.weight(1f)
                )
                SummaryStatCard(
                    title = "Time",
                    value = formatTime(timeSpentSeconds),
                    modifier = Modifier.weight(1f)
                )
            }


            
            // -----------------------------------------------------
            // GAMIFICATION POPUP
            // -----------------------------------------------------
            val gamificationResult = viewModel.gamificationResult
            if (gamificationResult != null) {
                var showRewardDialog by remember { mutableStateOf(true) }
                
                if (showRewardDialog) {
                    tn.esprit.MOVIQ.Components.GamificationRewardDialog(
                        result = gamificationResult,
                        onDismiss = { showRewardDialog = false }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // -----------------------------------------------------
            // 🔄 RETRY
            // -----------------------------------------------------
            Button(
                onClick = onRetry,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(26.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFA259FF)
                )
            ) {
                Text("Retry Quiz", color = Color.White)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // -----------------------------------------------------
            // ⬅ BACK
            // -----------------------------------------------------
            Button(
                onClick = onBackToGames,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(26.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White.copy(alpha = 0.12f),
                    contentColor = Color.White
                )
            ) {
                Text("Go Back")
            }
        }
    }
}

@Composable
fun SummaryStatCard(title: String, value: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.1f))
            .padding(vertical = 14.dp, horizontal = 16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, color = Color.White.copy(alpha = 0.7f))
            Text(value, color = Color.White)
        }
    }
}

private fun formatTime(s: Int): String {
    val m = s / 60
    val ss = s % 60
    return "%02d:%02d".format(m, ss)
}


// -------------------------------------------------------------
// 🔍 PREVIEW — Solo Quiz Summary Screen
// -------------------------------------------------------------
@Preview(
    showBackground = true,
    backgroundColor = 0xFF000000,
    widthDp = 412,     // Pixel 6 width
    heightDp = 830     // Pixel 6 height
)
@Composable
fun SoloQuizSummaryScreenPreview() {
    SoloQuizSummaryScreen(
        score = 320,
        correctCount = 8,
        totalQuestions = 10,
        timeSpentSeconds = 48,
        difficulty = "medium",
        userId = "preview_user",
        onRetry = {},
        onBackToGames = {}
    )
}
