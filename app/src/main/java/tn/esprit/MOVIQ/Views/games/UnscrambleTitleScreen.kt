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
import tn.esprit.MOVIQ.Components.*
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
                try {
                    showConfetti = true
                    kotlinx.coroutines.delay(2000)
                } finally {
                    showConfetti = false
                }
                vm.nextQuestion()
            } else {
                try {
                    showRedFlash = true
                    kotlinx.coroutines.delay(800)
                } finally {
                    showRedFlash = false
                }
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

// Extension for modifier alpha
fun Modifier.alpha(alpha: Float) = this.then(Modifier.graphicsLayer(alpha = alpha))
