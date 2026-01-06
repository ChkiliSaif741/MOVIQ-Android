package tn.esprit.MOVIQ.Views.games


import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.airbnb.lottie.compose.*
import kotlinx.coroutines.delay
import tn.esprit.MOVIQ.ModelViews.games.ReplaySceneViewModel
import tn.esprit.MOVIQ.Components.*

@Composable
fun ReplaySceneScreen(
    onBack: () -> Unit,
    vm: ReplaySceneViewModel = viewModel()
) {
    LaunchedEffect(Unit) {
        vm.loadQuestions()
    }

    // Feedback States
    var showRedFlash by remember { mutableStateOf(false) }
    var showConfetti by remember { mutableStateOf(false) }
    var showExitDialog by remember { mutableStateOf(false) }

    // Feedback Logic
    LaunchedEffect(vm.isAnswerCorrect) {
        if (vm.isAnswerCorrect == true) {
            try {
                showConfetti = true
                delay(1500)
            } finally {
                showConfetti = false
            }
        } else if (vm.isAnswerCorrect == false) {
            try {
                showRedFlash = true
                delay(800)
            } finally {
                showRedFlash = false
            }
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
        if (vm.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = Color.White
            )
        } else if (vm.gameFinished) {
            PremiumGameSummary(
                score = vm.score,
                total = vm.totalQuestions,
                gamificationResult = vm.gamificationResult,
                onRestart = { vm.restartGame() },
                onQuit = onBack
            )
        } else {
            vm.currentQuestion?.let { question ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    
                    // HEADER (Premium Style)
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        // Exit icon (Left)
                        Icon(
                            Icons.Default.ChevronLeft,
                            contentDescription = "Exit",
                            tint = Color.White,
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .size(32.dp)
                                .clickable { showExitDialog = true }
                        )

                        // Centered Round & Score Chips
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            VisualHeaderChip(
                                text = "Round ${vm.currentIndex + 1}/${vm.totalQuestions}",
                                icon = "🎬",
                                backgroundColor = Color.White.copy(0.08f)
                            )
                            VisualHeaderChip(
                                text = "Score ${vm.score}",
                                icon = "",
                                backgroundColor = Color.White.copy(0.08f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Text(
                        text = "Identify the Movie",
                        color = Color.White.copy(0.7f),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Question Card (Description)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f) // Flexible height
                            .heightIn(max = 280.dp)
                            .clip(RoundedCornerShape(26.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(Color.White.copy(0.1f), Color.White.copy(0.03f))
                                )
                            )
                            .border(1.dp, Color.White.copy(0.15f), RoundedCornerShape(26.dp))
                            .padding(24.dp)
                            .verticalScroll(rememberScrollState()),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "From which movie is this scene?",
                                color = Color(0xFFD178FF),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )
                            Text(
                                text = "\"${question.description}\"",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                lineHeight = 30.sp
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.Yellow.copy(0.2f))
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "Year: ${question.year}",
                                    color = Color.Yellow,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Options List
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(bottom = 30.dp)
                    ) {
                        question.options.forEach { option ->
                            // Logic for coloring
                            val isCorrectAnswer = (option == question.correctAnswer)
                            val isSelected = (vm.selectedAnswer == option)
                            val isSubmitted = (vm.isAnswerCorrect != null)
                            
                            val backgroundColor = when {
                                isSubmitted && isCorrectAnswer -> Brush.horizontalGradient(listOf(Color(0xFF4CAF50).copy(0.8f), Color(0xFF2E7D32).copy(0.8f)))
                                isSubmitted && isSelected && !isCorrectAnswer -> Brush.horizontalGradient(listOf(Color(0xFFEF5350).copy(0.8f), Color(0xFFC62828).copy(0.8f)))
                                else -> Brush.horizontalGradient(listOf(Color.White.copy(0.08f), Color.White.copy(0.04f)))
                            }
                            
                            val borderColor = when {
                                isSubmitted && isCorrectAnswer -> Color(0xFF4CAF50)
                                isSubmitted && isSelected && !isCorrectAnswer -> Color(0xFFEF5350)
                                isSelected -> Color(0xFFD178FF)
                                else -> Color.White.copy(0.1f)
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(60.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(backgroundColor)
                                    .border(1.2.dp, borderColor, RoundedCornerShape(18.dp))
                                    .clickable(enabled = !isSubmitted) {
                                        vm.selectAnswer(option)
                                        vm.submitAnswerAndGoNext()
                                    },
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Text(
                                    text = option,
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
        
        // OVERLAYS
        if (showConfetti) ConfettiOverlay()
        if (showRedFlash) RedFlashOverlay()
        
        if (showExitDialog) {
            ReplayExitDialog(
                onDismiss = { showExitDialog = false },
                onConfirm = onBack
            )
        }
    }
}

// PRIVATE HELPERS (Duplicated to ensure standalone functionality)

@Composable
private fun ConfettiOverlay() {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(tn.esprit.MOVIQ.R.raw.confetti))
    val progress by animateLottieCompositionAsState(composition, iterations = LottieConstants.IterateForever)
    Box(Modifier.fillMaxSize()) { LottieAnimation(composition, { progress }, modifier = Modifier.fillMaxSize()) }
}

@Composable
private fun RedFlashOverlay() {
    Box(modifier = Modifier.fillMaxSize().background(
        Brush.radialGradient(0.0f to Color.Transparent, 1.0f to Color.Red.copy(alpha = 0.25f))
    ))
}

@Composable
private fun ReplayExitDialog(onDismiss: () -> Unit, onConfirm: () -> Unit) {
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
                    "Exit Replay Scene?",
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
                        Text("Quit", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

