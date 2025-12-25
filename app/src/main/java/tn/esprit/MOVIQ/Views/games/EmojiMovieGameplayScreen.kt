package tn.esprit.MOVIQ.Views.games

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.airbnb.lottie.compose.*
import kotlinx.coroutines.delay
import android.os.Vibrator
import android.os.VibrationEffect
import android.os.Build
import android.content.Context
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

    val context = LocalContext.current
    var showRedFlash by remember { mutableStateOf(false) }

    // Feedback effects & Automatic Transitions
    LaunchedEffect(vm.showConfetti, vm.lastAnswerCorrect, vm.isAnswerSubmitted) {
        if (vm.showConfetti) {
            delay(1800) // Wait for confetti to be visible
            vm.clearConfetti()
            vm.nextRound(totalRounds)
        }
        
        if (vm.isAnswerSubmitted && vm.lastAnswerCorrect == false) {
            showRedFlash = true
            // Vibrate
            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(500, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                vibrator.vibrate(500)
            }
            delay(1200) // Feedback delay
            showRedFlash = false
            vm.nextRound(totalRounds)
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
        if (!vm.showSummary) {
            // EXIT BUTTON (TOP-LEFT)
            IconButton(
                onClick = { showQuitDialog = true },
                modifier = Modifier
                    .padding(top = 16.dp, start = 8.dp)
                    .align(Alignment.TopStart)
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronLeft,
                    contentDescription = "Exit",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }

            // CENTERED ROUNDS & SCORE (UNDER CHEVRON LEVEL)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 86.dp)
                    .align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                HeaderChip(
                    text = "Round ${vm.currentIndex + 1}/$totalRounds",
                    icon = "🎯",
                    backgroundColor = Color.White.copy(0.08f)
                )

                Spacer(modifier = Modifier.width(20.dp))

                HeaderChip(
                    text = "Score: ${vm.totalGameScore}",
                    icon = "⭐",
                    backgroundColor = Color(0xFFFFD700).copy(0.15f)
                )
            }
        }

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

        if (showRedFlash) {
            RedFlashOverlay()
        }

        // CUSTOM EXIT DIALOG
        if (showQuitDialog) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.7f))
                    .pointerInput(Unit) { /* intercept touches */ },
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .padding(horizontal = 40.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xFF1F0035))
                        .border(1.5.dp, Color(0xFFB86BFF).copy(0.4f), RoundedCornerShape(24.dp))
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Quit Game?",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Are you sure you want to exit? Your progress for this game will be lost.",
                        color = Color.White.copy(0.7f),
                        fontSize = 15.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(28.dp))
                    
                    Button(
                        onClick = {
                            showQuitDialog = false
                            onExit()
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))
                    ) {
                        Text("Quit Game", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    TextButton(
                        onClick = { showQuitDialog = false }
                    ) {
                        Text("Stay & Play", color = Color.White.copy(0.6f))
                    }
                }
            }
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
        
        Spacer(modifier = Modifier.weight(0.25f)) // Pushing content down to clear top-left header

        Spacer(modifier = Modifier.weight(0.5f))

        // -----------------------------
        // TIMER PROGRESS BAR
        // -----------------------------
        if (vm.timeRemaining > 0) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    "Time Left: ${vm.timeRemaining}s",
                    color = if (vm.timeRemaining <= 5) Color(0xFFE53935) else Color.White.copy(0.9f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                
                BELevelTimerBar(
                    progress = vm.timeRemaining / 30f,
                    color = if (vm.timeRemaining <= 5) Color(0xFFE53935) else Color(0xFFD178FF)
                )
            }
        }

        Spacer(modifier = Modifier.weight(0.4f))

        // -----------------------------
        // EMOJI CARD
        // -----------------------------
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 160.dp, max = 220.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color.White.copy(0.12f), Color.White.copy(0.05f))
                    )
                )
                .border(1.dp, Color.White.copy(0.1f), RoundedCornerShape(24.dp))
                .padding(vertical = 30.dp, horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            AutoResizedEmojiText(
                text = question?.emojis ?: "🤔"
            )
        }

        Spacer(modifier = Modifier.weight(0.5f))

        // -----------------------------
        // TEXT FIELD
        // -----------------------------
        OutlinedTextField(
            value = vm.userAnswer,
            onValueChange = { vm.updateUserAnswer(it) },
            placeholder = {
                Text(
                    "What's the movie?",
                    color = Color.White.copy(alpha = 0.4f),
                    fontSize = 16.sp
                )
            },
            enabled = !vm.isAnswerSubmitted,
            singleLine = true,
            textStyle = LocalTextStyle.current.copy(
                color = Color.White,
                fontSize = 19.sp,
                fontWeight = FontWeight.Medium
            ),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color.White.copy(alpha = 0.05f)),
            shape = RoundedCornerShape(18.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFB86BFF),
                unfocusedBorderColor = Color.White.copy(alpha = 0.25f),
                cursorColor = Color(0xFFB86BFF),
                disabledBorderColor = Color.White.copy(0.1f)
            )
        )

        Spacer(modifier = Modifier.weight(0.4f))

        // -----------------------------
        // SUBMIT/NEXT BUTTON
        // -----------------------------
        val buttonGradient = if (vm.isAnswerSubmitted) {
            Brush.linearGradient(listOf(Color(0xFF4CAF50), Color(0xFF2E7D32)))
        } else {
            Brush.linearGradient(listOf(Color(0xFFD178FF), Color(0xFF8B4CFF)))
        }

        Button(
            onClick = {
                if (!vm.isAnswerSubmitted) {
                    vm.submitAnswer()
                }
            },
            enabled = !vm.isAnswerSubmitted && vm.userAnswer.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(if (vm.userAnswer.isNotBlank() && !vm.isAnswerSubmitted) buttonGradient else SolidColor(Color.White.copy(0.1f))),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, disabledContainerColor = Color.Transparent)
        ) {
            val buttonText = when {
                vm.isCheckingAnswer -> "Checking..."
                vm.isAnswerSubmitted -> if (vm.lastAnswerCorrect == true) "Correct!" else "Incorrect"
                else -> "Check Answer"
            }
            Text(
                buttonText,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }

        // -----------------------------
        // FEEDBACK SECTION (EMPTY)
        // -----------------------------
        Spacer(modifier = Modifier.weight(0.3f))
        
        // Removed explicit feedback text as requested (replaced by full-screen effects)
        Spacer(modifier = Modifier.height(38.dp))
    }
}

@Composable
private fun HeaderChip(text: String, icon: String, backgroundColor: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(backgroundColor)
            .border(1.2.dp, Color.White.copy(0.15f), RoundedCornerShape(14.dp))
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(icon, fontSize = 16.sp)
            Spacer(Modifier.width(8.dp))
            Text(
                text = text,
                color = Color.White,
                fontSize = 16.sp,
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
private fun BELevelTimerBar(progress: Float, color: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(24.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF0F001A)) // Dark background container
            .border(1.5.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
            .padding(3.dp)
    ) {
        // Progress Fill
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(progress.coerceIn(0.01f, 1f))
                .clip(RoundedCornerShape(9.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(
                            color.copy(alpha = 0.7f), // Top gloss
                            color,                      // Mid base
                            color.copy(alpha = 0.85f)   // Bottom shadow
                        )
                    )
                )
        ) {
            // Light top highlight for beveled look
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .background(Color.White.copy(alpha = 0.25f))
            )
        }
    }
}

@Composable
private fun RedFlashOverlay() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    0.0f to Color.Transparent,
                    0.5f to Color.Red.copy(alpha = 0.05f),
                    1.0f to Color.Red.copy(alpha = 0.25f)
                )
            )
    )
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
        contentAlignment = Alignment.Center
    ) {
        LottieAnimation(
            composition,
            { progress },
            modifier = Modifier.fillMaxSize()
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
            .padding(horizontal = 24.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.weight(0.15f))

        Text(
            text = "Quiz Summary",
            color = Color.White,
            fontSize = 32.sp,
            fontWeight = FontWeight.ExtraBold
        )

        Spacer(modifier = Modifier.height(10.dp))

        val feedback = when {
            accuracy >= 90f -> "🔥 Movie genius! Incredible score."
            accuracy >= 70f -> "🎬 Great job! You really know your movies."
            accuracy >= 40f -> "⭐ Not bad! Keep practicing."
            else -> "💪 Don’t give up! Try again."
        }

        Text(
            text = feedback,
            color = Color.White.copy(alpha = 0.8f),
            fontSize = 17.sp,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.weight(0.1f))

        // OVERLAPPING SECTION: Badge behind Card
        Box(
            modifier = Modifier.fillMaxWidth().weight(1f),
            contentAlignment = Alignment.TopCenter
        ) {
            // DYNAMIC ACHIEVEMENT BADGE (Background Layer)
            val badgeRes = when {
                accuracy >= 90f -> R.raw.gold_badge
                accuracy >= 70f -> R.raw.silver_badge
                else -> R.raw.bronze_badge
            }

            val badgeComposition by rememberLottieComposition(LottieCompositionSpec.RawRes(badgeRes))
            val badgeProgress by animateLottieCompositionAsState(
                composition = badgeComposition,
                iterations = 1 // Play once
            )

            LottieAnimation(
                composition = badgeComposition,
                progress = { badgeProgress },
                modifier = Modifier
                    .size(380.dp)
                    .offset(y = (-60).dp) // Move badge up slightly more
            )

            // Premium Score Card (Foreground Layer - Liquid Glass)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 160.dp) // Lowered a bit for better balance
                    .clip(RoundedCornerShape(28.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.22f), // High gloss top
                                Color.White.copy(alpha = 0.08f), // Mid translucency
                                Color.White.copy(alpha = 0.04f)  // Soft bottom
                            )
                        )
                    )
                    .border(
                        1.2.dp, 
                        Brush.verticalGradient(
                            listOf(Color.White.copy(0.4f), Color.White.copy(0.1f))
                        ), 
                        RoundedCornerShape(28.dp)
                    )
                    .padding(24.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "$score Points",
                        color = Color.White,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Accuracy: ${accuracy.toInt()}% ($correctCount/$totalRounds)",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // XP Display
                    if (gamificationResult != null) {
                        tn.esprit.MOVIQ.Components.SimpleXpDisplay(xp = gamificationResult.xpGained)
                        Spacer(modifier = Modifier.height(18.dp))
                    }

                    // Accuracy bar (Modernized)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.85f)
                            .height(8.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White.copy(alpha = 0.1f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(accuracy.coerceIn(0f, 100f) / 100f)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFFD178FF), Color(0xFF8B4CFF))
                                    )
                                )
                        )
                    }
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

        Spacer(modifier = Modifier.weight(0.3f))

        Button(
            onClick = onPlayAgain,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFB86BFF)
            )
        ) {
            Text("Play Again", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = Color.White
            ),
            border = ButtonDefaults.outlinedButtonBorder.copy(
                width = 1.2.dp,
                brush = SolidColor(Color.White.copy(0.3f))
            )
        ) {
            Text("Back To Main Menu", color = Color.White, fontSize = 16.sp)
        }
    }
}
