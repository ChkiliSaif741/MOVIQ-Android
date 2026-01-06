package tn.esprit.MOVIQ.Views.games

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.airbnb.lottie.compose.*
import kotlinx.coroutines.delay
import tn.esprit.MOVIQ.ModelViews.games.VisualQuizViewModel
import tn.esprit.MOVIQ.R
import tn.esprit.MOVIQ.Components.*

@Composable
fun MovieLoadingAnimation() {
    val composition by rememberLottieComposition(
        LottieCompositionSpec.RawRes(R.raw.panda_popcorn)
    )
    val progress by animateLottieCompositionAsState(
        composition = composition,
        iterations = LottieConstants.IterateForever
    )

    LottieAnimation(
        composition = composition,
        progress = { progress },
        modifier = Modifier
            .size(300.dp) // Large Panda as requested
            .padding(20.dp)
    )
}

@Composable
fun VisualQuizScreen(
    viewModel: VisualQuizViewModel,
    onQuit: () -> Unit
) {
    val context = LocalContext.current
    val question = viewModel.currentQuestion
    val isLoading = viewModel.isLoading
    val errorMessage = viewModel.errorMessage
    val totalRounds = viewModel.totalRounds

    var showExitDialog by remember { mutableStateOf(false) }
    var showRedFlash by remember { mutableStateOf(false) }

    // Feedback effects & Automatic Transitions
    LaunchedEffect(viewModel.showConfetti, viewModel.isAnswerSubmitted, viewModel.isCorrect) {
        if (viewModel.showConfetti) {
            try {
                delay(1800) // Wait for confetti
            } finally {
                viewModel.clearFeedback()
            }
            viewModel.nextQuestion()
        }
        
        if (viewModel.isAnswerSubmitted && viewModel.isCorrect == false) {
            try {
                showRedFlash = true
                // Vibrate
                val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createOneShot(500, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    vibrator.vibrate(500)
                }
                delay(1200) // Feedback delay
            } finally {
                showRedFlash = false
            }
            viewModel.nextQuestion()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF000000), Color(0xFF1E003D), Color(0xFF350066))
                )
            )
    ) {
        // CONTENT
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp)
        ) {
            
            // HEADER (Premium Style)
            if (!viewModel.isQuizFinished) {
                VisualQuizHeader(
                    onQuitClick = { showExitDialog = true },
                    round = viewModel.questionIndex + 1,
                    totalRounds = totalRounds,
                    score = viewModel.score
                )

                Spacer(Modifier.height(20.dp))

                // TIMER BAR
                val timerProgress = viewModel.timeRemaining.toFloat() / 30f
                val timerColor = when {
                    timerProgress > 0.6f -> Color(0xFF4CAF50) // Green
                    timerProgress > 0.3f -> Color(0xFFFFC107) // Amber
                    else -> Color(0xFFF44336) // Red
                }
                BELevelTimerBar(progress = timerProgress, color = timerColor)

                Spacer(Modifier.height(24.dp))
            }

            // STATES
            when {
                viewModel.isQuizFinished -> {
                    PremiumGameSummary(
                        score = viewModel.score,
                        total = totalRounds,
                        gamificationResult = viewModel.gamificationResult,
                        onRestart = { viewModel.resetQuiz() },
                        onQuit = onQuit
                    )
                }
                isLoading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        MovieLoadingAnimation()
                    }
                }
                errorMessage != null -> {
                    VisualErrorState(message = errorMessage) { viewModel.loadQuestion() }
                }
                question != null -> {
                    VisualQuizGameplayContent(viewModel = viewModel)
                }
            }
        }

        // OVERLAYS (Confetti / Flash)
        if (viewModel.showConfetti) ConfettiOverlay()
        if (showRedFlash) RedFlashOverlay()

        // EXIT DIALOG
        if (showExitDialog) {
            VisualExitDialog(
                onDismiss = { showExitDialog = false },
                onConfirm = {
                    showExitDialog = false
                    onQuit()
                }
            )
        }
    }
}

@Composable
fun VisualQuizHeader(onQuitClick: () -> Unit, round: Int, totalRounds: Int, score: Int) {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(top = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        // Exit icon (Left)
        Icon(
            Icons.Default.Close,
            contentDescription = "Exit",
            tint = Color.White,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .size(32.dp)
                .clickable { onQuitClick() }
        )

        // Centered Round & Score Chips
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            VisualHeaderChip(text = "Round $round/$totalRounds", icon = "🎬", backgroundColor = Color.White.copy(0.1f))
            VisualHeaderChip(text = "$score", icon = "Score", backgroundColor = Color.White.copy(0.12f))
        }
    }
}

@Composable
fun VisualQuizGameplayContent(viewModel: VisualQuizViewModel) {
    val question = viewModel.currentQuestion ?: return

    Column(Modifier.fillMaxWidth()) {
        AsyncImage(
            model = question.imageUrl,
            contentDescription = "Movie Scene",
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .clip(RoundedCornerShape(26.dp))
                .border(2.dp, Color.White.copy(0.1f), RoundedCornerShape(26.dp)),
            contentScale = ContentScale.Crop
        )

        Spacer(Modifier.height(30.dp))

        // OPTIONS
        question.options.forEach { option ->
            val isSelected = viewModel.selectedAnswer == option
            val isAnswered = viewModel.isAnswerSubmitted
            val isCorrectOption = option == question.correctTitle
            
            val bg = when {
                isAnswered && isCorrectOption -> Color(0xFF4CAF50).copy(0.9f)
                isAnswered && isSelected && !isCorrectOption -> Color(0xFFE53935).copy(0.9f)
                isSelected -> Color.White.copy(alpha = 0.2f)
                else -> Color.White.copy(alpha = 0.1f)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(bg)
                    .border(1.dp, Color.White.copy(0.05f), RoundedCornerShape(20.dp))
                    .clickable(enabled = !isAnswered) { viewModel.selectAnswer(option) }
                    .padding(20.dp)
            ) {
                Text(
                    text = option,
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun BELevelTimerBar(progress: Float, color: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(24.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF0F001A))
            .border(1.5.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
            .padding(3.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(progress.coerceIn(0.01f, 1f))
                .clip(RoundedCornerShape(9.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(color.copy(alpha = 0.7f), color, color.copy(alpha = 0.85f))
                    )
                )
        ) {
            Box(Modifier.fillMaxWidth().height(5.dp).background(Color.White.copy(alpha = 0.25f)))
        }
    }
}

@Composable
private fun RedFlashOverlay() {
    Box(modifier = Modifier.fillMaxSize().background(
        Brush.radialGradient(0.0f to Color.Transparent, 1.0f to Color.Red.copy(alpha = 0.25f))
    ))
}

@Composable
private fun ConfettiOverlay() {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.confetti))
    val progress by animateLottieCompositionAsState(composition, iterations = LottieConstants.IterateForever)
    Box(Modifier.fillMaxSize()) { LottieAnimation(composition, { progress }, modifier = Modifier.fillMaxSize()) }
}


@Composable
fun VisualErrorState(message: String, onRetry: () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("😕", fontSize = 64.sp)
            Spacer(Modifier.height(16.dp))
            Text(text = message, color = Color.White, textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 32.dp))
            Spacer(Modifier.height(24.dp))
            Button(onClick = onRetry, colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(0.2f))) {
                Text("Try Again", color = Color.White)
            }
        }
    }
}

@Composable
fun VisualExitDialog(onDismiss: () -> Unit, onConfirm: () -> Unit) {
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF2E004F), Color(0xFF1A0033))
                    )
                )
                .border(1.2.dp, Color.White.copy(0.1f), RoundedCornerShape(28.dp))
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "Exit Visual Quiz?",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    "Your progress will not be saved. Are you sure you want to quit?",
                    color = Color.White.copy(0.7f),
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(24.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = ButtonDefaults.outlinedButtonBorder.copy(
                            brush = SolidColor(Color.White.copy(0.2f))
                        )
                    ) {
                        Text("Cancel", color = Color.White)
                    }
                    Button(
                        onClick = onConfirm,
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))
                    ) {
                        Text("Exit", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
