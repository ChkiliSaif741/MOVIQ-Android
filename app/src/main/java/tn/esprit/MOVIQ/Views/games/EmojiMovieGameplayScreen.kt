package tn.esprit.MOVIQ.Views.games

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.airbnb.lottie.compose.*
import kotlinx.coroutines.delay
import tn.esprit.MOVIQ.viewmodels.games.EmojiMovieGamePlayViewModel
import tn.esprit.MOVIQ.viewmodels.games.EmojiMovieAnswerResult
import tn.esprit.MOVIQ.R

@Composable
fun EmojiMovieGameplayScreen(
    totalRounds: Int,
    difficulty: String,
    category: String,
    onExit: () -> Unit,
    vm: EmojiMovieGamePlayViewModel = viewModel()
)
 {
    var showQuitDialog by remember { mutableStateOf(false) }

    // Auto-clear confetti
    LaunchedEffect(vm.showConfetti) {
        if (vm.showConfetti) {
            delay(1300)
            vm.clearConfetti()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF000000),
                        Color(0xFF240027),
                        Color(0xFF3A0067)
                    )
                )
            )
    ) {

        when {
            vm.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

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
                            modifier = Modifier.size(300.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Loading questions...",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }


            vm.showSummary -> {
                EmojiGameSummary(
                    totalRounds = totalRounds,
                    score = vm.totalGameScore,
                    results = vm.results,
                    gamificationResult = vm.gamificationResult,
                    onPlayAgain = {
                        vm.loadQuestions(
                            totalRounds,
                            vm.selectedDifficulty,
                            vm.selectedCategory
                        )
                    }
                    ,
                    onBack = onExit
                )
            }
            else -> {
                EmojiGamePlayContent(
                    totalRounds = totalRounds,
                    vm = vm,
                    onExit = { showQuitDialog = true }
                )
            }
        }

        if (vm.showConfetti) {
            ConfettiOverlay()
        }

        if (showQuitDialog) {
            AlertDialog(
                onDismissRequest = { showQuitDialog = false },
                title = { Text("Quit Game?") },
                text = { Text("Are you sure you want to quit this game?") },
                confirmButton = {
                    TextButton(onClick = {
                        showQuitDialog = false
                        onExit()
                    }) {
                        Text("Quit", color = Color.Red)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showQuitDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
private fun EmojiGamePlayContent(
    totalRounds: Int,
    vm: EmojiMovieGamePlayViewModel,
    onExit: () -> Unit
) {
    val question = vm.questions.getOrNull(vm.currentIndex)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // HEADER
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onExit) {
                Icon(
                    imageVector = Icons.Default.ChevronLeft,
                    contentDescription = null,
                    tint = Color.White
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(
                "Round ${vm.currentIndex + 1}/$totalRounds",
                color = Color.White,
                fontSize = 16.sp
            )

            Spacer(modifier = Modifier.weight(1f))

            Text(
                "Score: ${vm.totalGameScore}",
                color = Color.White,
                fontSize = 16.sp
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // -----------------------------
        // TIMER PROGRESS BAR
        // -----------------------------
        if (vm.timeRemaining > 0) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Time: ${vm.timeRemaining}s",
                        color = if (vm.timeRemaining <= 5) Color(0xFFE53935) else Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "⏱️",
                        fontSize = 20.sp
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = vm.timeRemaining / 30f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = if (vm.timeRemaining <= 5) Color(0xFFE53935) else Color(0xFFD178FF),
                    trackColor = Color.White.copy(alpha = 0.2f)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // -----------------------------
        // EMOJI CARD — auto-wrapping & resizing
        // -----------------------------
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 140.dp, max = 260.dp)
                .clip(RoundedCornerShape(30.dp))
                .background(Color.White.copy(alpha = 0.10f))
                .padding(vertical = 35.dp, horizontal = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            AutoResizedEmojiText(
                text = question?.emojis ?: "🤔"
            )
        }

        Spacer(modifier = Modifier.height(30.dp))

        // -----------------------------
        // TEXT FIELD
        // -----------------------------
        OutlinedTextField(
            value = vm.userAnswer,
            onValueChange = { vm.updateUserAnswer(it) },
            placeholder = {
                Text(
                    "Type your guess...",
                    color = Color.White.copy(alpha = 0.55f),
                    fontSize = 16.sp
                )
            },
            enabled = !vm.isAnswerSubmitted, // disable after submitting
            singleLine = true,
            textStyle = LocalTextStyle.current.copy(
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium
            ),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(Color.White.copy(alpha = 0.10f))
                .padding(top = 4.dp),
            shape = RoundedCornerShape(22.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.White,
                unfocusedBorderColor = Color.White.copy(alpha = 0.45f),
                cursorColor = Color.White
            )
        )

        Spacer(modifier = Modifier.height(22.dp))

        // -----------------------------
        // SUBMIT/NEXT BUTTON
        // -----------------------------
        Button(
            onClick = {
                if (vm.isAnswerSubmitted) {
                    vm.nextRound(totalRounds)
                } else {
                    vm.submitAnswer()
                }
            },
            enabled = if (vm.isAnswerSubmitted) true else vm.userAnswer.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(0xFFD178FF),
                                Color(0xFF8B4CFF)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                val buttonText = when {
                    vm.isAnswerSubmitted -> if (vm.currentIndex + 1 >= totalRounds) "Finish" else "Next"
                    else -> "Submit"
                }
                Text(
                    buttonText,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
            }
        }

        // -----------------------------
        // FEEDBACK SECTION (Simplified)
        // -----------------------------
        if (vm.isAnswerSubmitted) {
            Spacer(modifier = Modifier.height(20.dp))

            // Simple feedback text
            Text(
                text = if (vm.lastAnswerCorrect == true) "✅ Correct!" else "❌ Wrong!",
                color = if (vm.lastAnswerCorrect == true) Color(0xFF4CAF50) else Color(0xFFE53935),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}


@Composable
fun AutoResizedEmojiText(text: String) {
    var fontSize by remember { mutableStateOf(50.sp) }  // Smaller starting size for more emojis

    BoxWithConstraints(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        val maxWidth = maxWidth

        Text(
            text = text,
            fontSize = fontSize,
            maxLines = 2,
            lineHeight = fontSize * 1.1,
            onTextLayout = { layout ->
                if (layout.didOverflowWidth) {
                    fontSize *= 0.85f
                }
            }
        )
    }
}


@Composable
private fun FeedbackCard(text: String, color: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(color.copy(alpha = 0.30f))
            .padding(18.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            color = Color.White,
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun ConfettiOverlay() {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.confetti))
    val progress by animateLottieCompositionAsState(
        composition = composition,
        iterations = LottieConstants.IterateForever
    )

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LottieAnimation(
            composition,
            { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
        )
    }
}


@Composable
private fun EmojiGameSummary(
    totalRounds: Int,
    score: Int,
    results: List<EmojiMovieAnswerResult>,
    gamificationResult: tn.esprit.MOVIQ.Models.gamification.GamificationGameResult?,
    onPlayAgain: () -> Unit,
    onBack: () -> Unit
) {
    val correctCount = results.count { it.isCorrect }
    val accuracy = if (totalRounds > 0) {
        (correctCount.toFloat() / totalRounds.toFloat()) * 100f
    } else 0f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Quiz Summary",
            color = Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        val feedback = when {
            accuracy >= 90f -> "🔥 Movie genius! Incredible score."
            accuracy >= 70f -> "🎬 Great job! You really know your movies."
            accuracy >= 40f -> "⭐ Not bad! Keep practicing."
            else -> "💪 Don’t give up! Try again."
        }

        Text(
            text = feedback,
            color = Color.White.copy(alpha = 0.8f),
            fontSize = 16.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Score card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Color.White.copy(alpha = 0.08f))
                .padding(18.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "$score Points", // Display points properly
                    color = Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Accuracy: ${accuracy.toInt()}% ($correctCount/$totalRounds)",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 16.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                // XP Display (White)
                if (gamificationResult != null) {
                    tn.esprit.MOVIQ.Components.SimpleXpDisplay(xp = gamificationResult.xpGained)
                    Spacer(modifier = Modifier.height(10.dp))
                }

                // Accuracy bar
                Box(
                    modifier = Modifier
                        .width(220.dp)
                        .height(8.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.15f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(220.dp * (accuracy.coerceIn(0f, 100f) / 100f))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xFFE484FF),
                                        Color(0xFF9B5CFF)
                                    )
                                )
                            )
                    )
                }
            }
        }

        // -----------------------------
        // GAMIFICATION POPUP
        // -----------------------------
        if (gamificationResult != null) {
            var showRewardDialog by remember { mutableStateOf(true) }
            
            if (showRewardDialog) {
                tn.esprit.MOVIQ.Components.GamificationRewardDialog(
                    result = gamificationResult,
                    onDismiss = { showRewardDialog = false }
                )
            }
        }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Answers list
        Text(
            text = "Your answers",
            color = Color.White.copy(alpha = 0.9f),
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(24.dp))
                .background(Color.Black.copy(alpha = 0.35f))
                .padding(12.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                androidx.compose.foundation.lazy.LazyColumn {
                    items(results.size) { index ->
                        val result = results[index]
                        ResultRow(result = result)
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onPlayAgain,
            modifier = Modifier
                .fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFB86BFF)
            )
        ) {
            Text("Play Again", color = Color.White, fontWeight = FontWeight.SemiBold)
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = Color.White
            ),
            border = ButtonDefaults.outlinedButtonBorder.copy(
                width = 1.dp
            )
        ) {
            Text("Back", color = Color.White)
        }
    }
}

@Composable
private fun ResultRow(result: EmojiMovieAnswerResult) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .padding(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = result.question.emojis,
            fontSize = 26.sp
        )
        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = result.question.answer,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )

            if (result.isCorrect) {
                Text(
                    text = "Correct",
                    color = Color(0xFF4CAF50),
                    fontSize = 14.sp
                )
            } else {
                Text(
                    text = "Your answer: ${result.userAnswer.ifBlank { "—" }}",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 14.sp
                )
            }
        }

        val icon = if (result.isCorrect) "✔" else "✘"
        val color = if (result.isCorrect) Color(0xFF4CAF50) else Color(0xFFE53935)

        Text(
            text = icon,
            color = color,
            fontSize = 18.sp
        )
    }
}
