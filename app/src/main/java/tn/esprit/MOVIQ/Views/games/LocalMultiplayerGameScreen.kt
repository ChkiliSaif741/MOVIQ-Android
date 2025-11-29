package tn.esprit.MOVIQ.Views.games

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tn.esprit.MOVIQ.viewmodels.games.LocalMultiplayerViewModel
import tn.esprit.MOVIQ.viewmodels.games.LocalAnswerResult

@Composable
fun LocalMultiplayerGameScreen(
    vm: LocalMultiplayerViewModel,
    onExit: () -> Unit
) {
    // Start game only once
    LaunchedEffect(key1 = vm.questions.isEmpty()) {
        if (vm.questions.isEmpty()) {
            println("🎬 First time entering → calling startLocalGame()")
            vm.startLocalGame()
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
            vm.isLoading -> LocalGameLoadingScreen()

            vm.showSummary -> {
                LocalMultiplayerSummary(vm = vm, onExit = onExit)
            }

            else -> {
                LocalMultiplayerGameContent(vm = vm, onExit = onExit)
            }
        }
    }
}

@Composable
private fun LocalGameLoadingScreen() {
    Box(
        Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = Color.White)
            Spacer(Modifier.height(12.dp))
            Text(
                "Generating emoji puzzles...",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 15.sp
            )
        }
    }
}

@Composable
private fun LocalMultiplayerGameContent(
    vm: LocalMultiplayerViewModel,
    onExit: () -> Unit
) {
    val question = vm.questions.getOrNull(vm.currentRoundIndex)
    val totalRounds = vm.selectedRounds
    val currentRound = vm.currentRoundIndex + 1
    val currentPlayerName = vm.players.getOrNull(vm.currentPlayerIndex) ?: "Player"

    LaunchedEffect(vm.questions, vm.currentRoundIndex, vm.currentPlayerIndex) {
        if (vm.questions.isNotEmpty()) {
            val q = vm.questions[vm.currentRoundIndex]
            val player = vm.players[vm.currentPlayerIndex]

            println("🎮 TURN INFO: player=$player, round=${vm.currentRoundIndex + 1}/${vm.selectedRounds}")
            println("🧩 EMOJI QUESTION: ${q.emojis}")
            println("🎬 CORRECT ANSWER: ${q.answer}")
        }
    }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onExit) {
                Icon(
                    imageVector = Icons.Default.ChevronLeft,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column {
                Text(
                    "Local Multiplayer",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    "Round $currentRound / $totalRounds",
                    color = Color.White.copy(alpha = 0.75f),
                    fontSize = 13.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            "🎮 ${currentPlayerName}'s turn",
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(Modifier.height(6.dp))

        Text(
            "Category: ${vm.selectedCategory} • Difficulty: ${vm.selectedDifficulty}",
            color = Color.White.copy(alpha = 0.8f),
            fontSize = 13.sp
        )

        Spacer(Modifier.height(28.dp))

        // EMOJI CARD
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(Color.White.copy(alpha = 0.10f))
                .padding(vertical = 36.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = question?.emojis ?: "🤔",
                fontSize = 60.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(Modifier.height(26.dp))

        OutlinedTextField(
            value = vm.userAnswer,
            onValueChange = { vm.userAnswer = it },
            placeholder = {
                Text(
                    "Type your answer...",
                    color = Color.White.copy(alpha = 0.55f)
                )
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White.copy(alpha = 0.08f)),
            shape = RoundedCornerShape(20.dp),
            textStyle = LocalTextStyle.current.copy(
                color = Color.White,
                fontSize = 16.sp
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.White,
                unfocusedBorderColor = Color.White.copy(alpha = 0.45f),
                cursorColor = Color.White,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            )
        )

        Spacer(Modifier.height(20.dp))

        val isLastPlayer = vm.currentPlayerIndex == vm.players.lastIndex
        val isLastRound = vm.currentRoundIndex == (vm.selectedRounds - 1)

        val buttonLabel = when {
            isLastPlayer && isLastRound -> "Finish Game"
            isLastPlayer -> "Next Round"
            else -> "Next Player"
        }

        Button(
            onClick = {
                println("🚀 SUBMIT pressed by $currentPlayerName → ${vm.userAnswer}")
                vm.submitAnswerAndNext()
            },
            enabled = !vm.isSubmitting && vm.userAnswer.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFB86BFF)
            )
        ) {
            if (vm.isSubmitting) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Text(buttonLabel, color = Color.White, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun LocalMultiplayerSummary(
    vm: LocalMultiplayerViewModel,
    onExit: () -> Unit
) {
    val ranking = remember(vm.scores) {
        vm.scores.entries.sortedByDescending { it.value }
    }

    LaunchedEffect(Unit) {
        println("📋 History size: ${vm.history.size}")
        vm.history.forEachIndexed { i, r ->
            println("  [$i] ${r.playerName}: ${r.question.emojis} -> ${r.userAnswer} (${r.isCorrect})")
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Game Results", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)

        Spacer(Modifier.height(8.dp))

        val totalRounds = vm.selectedRounds
        Text(
            "Rounds: $totalRounds • Players: ${vm.players.size}",
            color = Color.White.copy(alpha = 0.8f),
            fontSize = 14.sp
        )

        Spacer(Modifier.height(18.dp))

        // LEADERBOARD
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(Color.White.copy(alpha = 0.08f))
                .padding(16.dp)
        ) {
            Column {
                Text("Leaderboard", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)

                Spacer(Modifier.height(12.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ranking.forEach { entry ->
                        PlayerScoreRow(entry.key, entry.value, totalRounds)
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // DETAILED ANSWERS LIST
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(22.dp))
                .background(Color.White.copy(alpha = 0.08f))
                .padding(16.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("All Answers", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        "${vm.history.size} total",
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 12.sp
                    )
                }

                Spacer(Modifier.height(12.dp))

                if (vm.history.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "No answers recorded",
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 14.sp
                        )
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(vm.history) { result ->
                            AnswerResultCard(result)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = onExit,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB86BFF))
        ) {
            Text("Back to Games", color = Color.White, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun AnswerResultCard(result: LocalAnswerResult) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (result.isCorrect)
                    Color(0xFF2D5016).copy(alpha = 0.3f)
                else
                    Color(0xFF5C1A1A).copy(alpha = 0.3f)
            )
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Round ${result.roundIndex + 1}",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )

            Text(
                if (result.isCorrect) "✓ Correct" else "✗ Wrong",
                color = if (result.isCorrect) Color(0xFF7CFC00) else Color(0xFFFF6B6B),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(Modifier.height(8.dp))

        Text(
            result.question.emojis,
            fontSize = 28.sp,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        Text(
            "Player: ${result.playerName}",
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )

        Spacer(Modifier.height(4.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                "Answer: ",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 13.sp
            )
            Text(
                result.userAnswer.ifEmpty { "(no answer)" },
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }

        if (!result.isCorrect) {
            Spacer(Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    "Correct: ",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 13.sp
                )
                Text(
                    result.question.answer,
                    color = Color(0xFF7CFC00),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun PlayerScoreRow(name: String, score: Int, maxScore: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            name,
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Text(
            "$score / $maxScore",
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
