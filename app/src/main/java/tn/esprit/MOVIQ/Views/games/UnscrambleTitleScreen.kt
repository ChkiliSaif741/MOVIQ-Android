package tn.esprit.MOVIQ.Views.games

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
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.graphicsLayer
import androidx.lifecycle.viewmodel.compose.viewModel
import tn.esprit.MOVIQ.ModelViews.games.UnscrambleTitleViewModel

@Composable
fun UnscrambleTitleScreen(
    onBack: () -> Unit,
    vm: UnscrambleTitleViewModel = viewModel()
) {
    LaunchedEffect(Unit) {
        vm.loadQuestions()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1A0028),
                        Color(0xFF3C0061)
                    )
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
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White,
                            modifier = Modifier
                                .size(32.dp)
                                .clickable { onBack() }
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = "Question ${vm.currentIndex + 1}/${vm.totalQuestions}",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = "Score: ${vm.score}",
                            color = Color.Yellow,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Hint Card (at top) - Scrollable
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 180.dp) // Limit max height
                            .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                            .padding(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Text(
                                text = "HINT:",
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = question.hint,
                                color = Color.White,
                                fontSize = 16.sp,
                                lineHeight = 22.sp
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Year: ${question.year}",
                                color = Color.Yellow,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Answer Slots
                    Text(
                        text = "Your Answer:",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 14.sp,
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
                        fontSize = 14.sp,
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
                            color = if (vm.isCorrect) Color.Green else Color.Red,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    // Action Buttons Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Clear Button
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .clip(RoundedCornerShape(16.dp))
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
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (isActionEnabled) {
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color(0xFF9D4EDD),
                                                Color(0xFF7828B4)
                                            )
                                        )
                                    } else {
                                        Brush.verticalGradient(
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

                    Spacer(modifier = Modifier.height(30.dp))
                }
            }
        }
    }
}

@Composable
fun AnswerSlotsGrid(
    slots: List<String?>,
    onSlotClick: (Int) -> Unit
) {
    // Group slots by words (split by space markers)
    val words = mutableListOf<List<Pair<Int, String?>>>()
    var currentWord = mutableListOf<Pair<Int, String?>>()
    
    slots.forEachIndexed { index, letter ->
        if (letter == " ") {
            if (currentWord.isNotEmpty()) {
                words.add(currentWord.toList())
                currentWord = mutableListOf()
            }
        } else {
            currentWord.add(index to letter)
        }
    }
    if (currentWord.isNotEmpty()) {
        words.add(currentWord.toList())
    }
    
    // Display each word on its own line to prevent splitting
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        words.forEach { word ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                modifier = Modifier.fillMaxWidth()
            ) {
                word.forEach { (index, letter) ->
                    AnswerSlot(
                        letter = letter,
                        onClick = { if (letter != null) onSlotClick(index) }
                    )
                }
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
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(30.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Spacer(modifier = Modifier.weight(1f))

        Text(text = "🎯", fontSize = 80.sp)

        Text(
            text = "Game Over!",
            color = Color.White,
            fontSize = 36.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(20.dp))

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Final Score",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 18.sp
            )
            Text(
                text = "$score",
                color = Color.White,
                fontSize = 64.sp,
                fontWeight = FontWeight.Bold
            )
            
            // XP Display
            if (gamificationResult != null) {
                tn.esprit.MOVIQ.Components.SimpleXpDisplay(xp = gamificationResult.xpGained)
            }
        }

        if (gamificationResult != null) {
            var showRewardDialog by remember { mutableStateOf(true) }
            
            if (showRewardDialog) {
                tn.esprit.MOVIQ.Components.GamificationRewardDialog(
                    result = gamificationResult,
                    onDismiss = { showRewardDialog = false }
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Play Again Button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .shadow(4.dp, RoundedCornerShape(16.dp))
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF7828B4),
                            Color(0xFF50148C)
                        )
                    )
                )
                .clickable { onPlayAgain() },
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Play Again",
                    fontSize = 18.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Back Button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = 0.1f))
                .clickable { onBack() },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Back to Menu",
                fontSize = 16.sp,
                color = Color.White.copy(alpha = 0.7f),
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}
