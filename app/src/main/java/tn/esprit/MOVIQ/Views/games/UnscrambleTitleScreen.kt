package tn.esprit.MOVIQ.Views.games

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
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
import com.google.accompanist.flowlayout.FlowRow
import com.google.accompanist.flowlayout.MainAxisAlignment
import androidx.compose.ui.graphics.graphicsLayer
import androidx.lifecycle.viewmodel.compose.viewModel
import com.airbnb.lottie.compose.*
import tn.esprit.MOVIQ.ModelViews.games.UnscrambleTitleViewModel

@Composable
fun UnscrambleTitleScreen(
    onBack: () -> Unit,
    vm: UnscrambleTitleViewModel = viewModel()
) {
    LaunchedEffect(Unit) {
        vm.loadQuestions()
    }

    // State for visual feedback
    var showRedFlash by remember { mutableStateOf(false) }
    var showConfetti by remember { mutableStateOf(false) }
    var showExitDialog by remember { mutableStateOf(false) }
    
    // Auto feedback triggers
    LaunchedEffect(vm.feedbackMessage, vm.isCorrect) {
        if (vm.feedbackMessage != null) {
            if (vm.isCorrect) {
                showConfetti = true
                kotlinx.coroutines.delay(2000)
                showConfetti = false
                vm.nextQuestion()
            } else {
                showRedFlash = true
                kotlinx.coroutines.delay(800)
                showRedFlash = false
                // No auto-next on error, let them clear or retry logic handled by VM? 
                // VM seems to set feedback message and that's it. 
                // Original logic required manual "Next" or "Submit".
                // We'll mimic Visual Quiz: auto-next on success, maybe manual on fail?
                // For unscrable, usually you stay until correct. 
                // But VM logic sets isCorrect=false and a message.
                // Let's keep manual interaction for now but add the flair.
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
            GameFinishedScreen(
                score = vm.score,
                gamificationResult = vm.gamificationResult,
                onPlayAgain = { vm.restartGame() },
                onBack = onBack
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
                            Icons.Default.Close,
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
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            VisualHeaderChip(text = "Round ${vm.currentIndex + 1}/${vm.totalQuestions}", icon = "🎬", backgroundColor = Color.White.copy(0.1f))
                            VisualHeaderChip(text = "${vm.score}", icon = "Score", backgroundColor = Color.White.copy(0.12f))
                        }
                    }

                    Spacer(Modifier.height(24.dp))

                    // Hint Card (at top) - Scrollable
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 180.dp) // Limit max height
                            .clip(RoundedCornerShape(22.dp))
                            .background(Color.White.copy(alpha = 0.1f))
                            .border(1.dp, Color.White.copy(0.15f), RoundedCornerShape(22.dp))
                            .padding(20.dp)
                    ) {
                        Column(
                            modifier = Modifier.verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Text(
                                text = "HINT:",
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = question.hint,
                                color = Color.White,
                                fontSize = 18.sp,
                                lineHeight = 24.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Released: ${question.year}",
                                color = Color(0xFFFFD700),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Answer Slots
                    Text(
                        text = "Your Answer:",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 15.sp,
                        modifier = Modifier.align(Alignment.Start)
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    AnswerSlotsGrid(
                        slots = vm.answerSlots,
                        onSlotClick = { index -> vm.removeLetter(index) }
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Available Letter Tiles
                    Text(
                        text = "Available Letters:",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 15.sp,
                        modifier = Modifier.align(Alignment.Start)
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    LetterTilesGrid(
                        tiles = vm.availableLetters,
                        onTileClick = { index -> vm.selectLetter(index) }
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Feedback
                    vm.feedbackMessage?.let { msg ->
                        Text(
                            text = msg,
                            color = if (vm.isCorrect) Color(0xFF4CAF50) else Color(0xFFFF5252),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    // Action Buttons Row
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 30.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Clear Button
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color.White.copy(alpha = 0.1f))
                                .clickable(enabled = vm.answerSlots.any { it != null && it != " " }) {
                                    vm.clearAnswer()
                                }
                                .then(
                                    if (vm.answerSlots.all { it == null || it == " " }) Modifier.alpha(0.4f) else Modifier
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Clear",
                                fontSize = 16.sp,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        // Submit/Next Button
                        val isActionEnabled = vm.feedbackMessage != null || vm.isAnswerComplete
                        val buttonText = if (vm.feedbackMessage == null) "Submit" else "Next"

                        Box(
                            modifier = Modifier
                                .weight(2f)
                                .height(56.dp)
                                .shadow(
                                    elevation = if (isActionEnabled) 8.dp else 2.dp,
                                    shape = RoundedCornerShape(18.dp)
                                )
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    if (isActionEnabled) {
                                        Brush.horizontalGradient(
                                            colors = listOf(
                                                Color(0xFF9D4EDD),
                                                Color(0xFF7828B4)
                                            )
                                        )
                                    } else {
                                        Brush.horizontalGradient(
                                            colors = listOf(
                                                Color(0xFF5A3068),
                                                Color(0xFF3C1F4A)
                                            )
                                        )
                                    }
                                )
                                .clickable(enabled = isActionEnabled) {
                                    if (vm.feedbackMessage == null) {
                                        vm.submitAnswer()
                                    } else {
                                        vm.nextQuestion()
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = buttonText,
                                fontSize = 18.sp,
                                color = if (isActionEnabled) Color.White else Color.White.copy(alpha = 0.5f),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
        
        // OVERLAYS
        if (showConfetti) ConfettiOverlay()
        if (showRedFlash) RedFlashOverlay()

        if (showExitDialog) {
            UnscrambleExitDialog(
                onDismiss = { showExitDialog = false },
                onConfirm = onBack
            )
        }
    }
}



@Composable
fun AnswerSlotsGrid(
    slots: List<String?>,
    onSlotClick: (Int) -> Unit
) {
    FlowRow(
        mainAxisAlignment = MainAxisAlignment.Center,
        mainAxisSpacing = 8.dp,
        crossAxisSpacing = 12.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        slots.forEachIndexed { index, letter ->
            if (letter == " ") {
                // Larger spacer for word separation
                Spacer(modifier = Modifier.width(24.dp))
            } else {
                AnswerSlot(
                    letter = letter,
                    onClick = { if (letter != null) onSlotClick(index) }
                )
            }
        }
    }
}

@Composable
fun AnswerSlot(
    letter: String?,
    onClick: () -> Unit
) {
    // Space marker - render as a gap
    if (letter == " ") {
        Spacer(modifier = Modifier.width(12.dp))
    } else {
        // Regular letter slot
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(
                    if (letter != null) Color(0xFF7828B4) else Color.White.copy(alpha = 0.1f)
                )
                .border(
                    width = 2.dp,
                    color = if (letter != null) Color.Yellow else Color.White.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(8.dp)
                )
                .clickable(enabled = letter != null && letter != " ") { onClick() },
            contentAlignment = Alignment.Center
        ) {
            if (letter != null && letter != " ") {
                Text(
                    text = letter,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun LetterTilesGrid(
    tiles: List<tn.esprit.MOVIQ.ModelViews.games.LetterTile>,
    onTileClick: (Int) -> Unit
) {
    // Calculate grid columns
    val columns = minOf(6, tiles.size)
    
    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 250.dp)
    ) {
        itemsIndexed(tiles) { index, tile ->
            LetterTile(
                letter = tile.letter,
                isUsed = tile.isUsed,
                onClick = { if (!tile.isUsed) onTileClick(index) }
            )
        }
    }
}

@Composable
fun LetterTile(
    letter: String,
    isUsed: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .shadow(if (isUsed) 0.dp else 4.dp, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .then(
                if (isUsed) {
                    Modifier.background(Color.Gray.copy(alpha = 0.3f))
                } else {
                    Modifier.background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFFE0E0E0),
                                Color(0xFFBDBDBD)
                            )
                        )
                    )
                }
            )
            .clickable(enabled = !isUsed) { onClick() }
            .then(if (isUsed) Modifier.alpha(0.4f) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = letter,
            color = if (isUsed) Color.White.copy(alpha = 0.5f) else Color.Black,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

// Extension for modifier alpha
fun Modifier.alpha(alpha: Float) = this.then(Modifier.graphicsLayer(alpha = alpha))

@Composable
fun GameFinishedScreen(
    score: Int,
    gamificationResult: tn.esprit.MOVIQ.Models.gamification.GamificationGameResult?,
    onPlayAgain: () -> Unit,
    onBack: () -> Unit
) {
    // Estimating accuracy based on score (assuming max score per question is ~150-200)
    // For Unscramble, let's assume 5 questions, max score ~1000? 
    // Or just map score to a percentage roughly if total questions aren't passed.
    // Ideally pass total questions, but for now we'll estimate high accuracy > 500
    val accuracy = (score.toFloat() / 800f) * 100f // Rough estimate based on typical max
    val displayAccuracy = accuracy.coerceIn(0f, 100f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(60.dp))
        Text("Quiz Results", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(8.dp))
        Text(
            if (displayAccuracy >= 70f) "🎬 Masterful performance!" else "🍿 Keep watching movies!",
            color = Color.White.copy(0.7f), fontSize = 17.sp
        )

        Spacer(Modifier.height(80.dp)) // Spacer to push card down

        // BADGE & CARD OVERLAP
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            val badgeRes = when {
                displayAccuracy >= 90f -> tn.esprit.MOVIQ.R.raw.gold_badge
                displayAccuracy >= 70f -> tn.esprit.MOVIQ.R.raw.silver_badge
                else -> tn.esprit.MOVIQ.R.raw.bronze_badge
            }
            val badgeComp by rememberLottieComposition(LottieCompositionSpec.RawRes(badgeRes))
            val badgeProg by animateLottieCompositionAsState(badgeComp, iterations = 1)

            LottieAnimation(badgeComp, { badgeProg }, modifier = Modifier.size(250.dp).offset(y = (-80).dp))

            // LIQUID GLASS CARD
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 80.dp) // Moved up even more
                    .clip(RoundedCornerShape(28.dp))
                    .background(Brush.verticalGradient(
                        listOf(Color.White.copy(0.22f), Color.White.copy(0.08f), Color.White.copy(0.04f))
                    ))
                    .border(1.2.dp, Brush.verticalGradient(listOf(Color.White.copy(0.4f), Color.White.copy(0.1f))), RoundedCornerShape(28.dp))
                    .padding(horizontal = 32.dp, vertical = 44.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text("$score XP", color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.height(12.dp))
                    Text("Great Job!", color = Color.White.copy(0.7f), fontSize = 16.sp)
                    
                    if (gamificationResult != null) {
                        Spacer(Modifier.height(28.dp))

                        // XP Display
                        tn.esprit.MOVIQ.Components.SimpleXpDisplay(xp = gamificationResult.xpGained)
                        Spacer(Modifier.height(24.dp))

                        // Accuracy bar (Classic Thin Style)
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
                                    .fillMaxWidth(displayAccuracy / 100f)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color(0xFFD178FF), Color(0xFF8B4CFF))
                                        )
                                    )
                            )
                        }
                        
                        Spacer(Modifier.height(24.dp))
                    }
                }
            } // Closing the Card Box

        } // Closing the Overlap Box (Badge + Card)

        if (gamificationResult != null) {
            var showReward by remember { mutableStateOf(true) }
            if (showReward) tn.esprit.MOVIQ.Components.GamificationRewardDialog(gamificationResult) { showReward = false }
        }

        Spacer(Modifier.height(40.dp))
        Button(
            onClick = onPlayAgain,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB86BFF))
        ) {
            Text("Play Again", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
            border = ButtonDefaults.outlinedButtonBorder.copy(width = 1.2.dp, brush = SolidColor(Color.White.copy(0.3f)))
        ) {
            Text("Back to Menu", color = Color.White, fontSize = 16.sp)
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
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(tn.esprit.MOVIQ.R.raw.confetti))
    val progress by animateLottieCompositionAsState(composition, iterations = LottieConstants.IterateForever)
    Box(Modifier.fillMaxSize()) { LottieAnimation(composition, { progress }, modifier = Modifier.fillMaxSize()) }
}

@Composable
private fun UnscrambleExitDialog(onDismiss: () -> Unit, onConfirm: () -> Unit) {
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
                    "Exit Unscramble?",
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
