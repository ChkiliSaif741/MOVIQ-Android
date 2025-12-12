package tn.esprit.MOVIQ.Views.games

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import tn.esprit.MOVIQ.services.games.NineGuessQuestion

@Composable
fun LocalMultiplayerGameScreen(
    vm: LocalMultiplayerViewModel,
    onExit: () -> Unit
) {
    // Start game only once
    LaunchedEffect(key1 = vm.questions.isEmpty() && vm.nineGuessQuestions.isEmpty()) {
        if (vm.questions.isEmpty() && vm.nineGuessQuestions.isEmpty()) {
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
                "Generating puzzles...",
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
    // Check which game is selected
    if (vm.selectedGame == "Nine Guesses") {
        // Nine Guess Game
        val question = vm.currentNineGuessQuestion
        
        if (question != null) {
            NineGuessGameScreen(
                viewModel = vm,
                question = question,
                onComplete = {
                    vm.advanceNineGuessRound()
                },
                onBack = onExit
            )
        } else {
            // Loading or error state
            Box(
                Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Loading question...",
                    color = Color.White,
                    fontSize = 16.sp
                )
            }
        }
    } else {
        // Emoji Movie Game (Team adaptation)
        val question = vm.questions.getOrNull(vm.currentRoundIndex)
        val totalRounds = vm.selectedRounds
        val currentRound = vm.currentRoundIndex + 1
        
        // Use groups instead of players
        val currentGroup = vm.groups.getOrNull(vm.currentPlayerIndex)
        val groupName = currentGroup?.name ?: "Team"
        val groupColor = currentGroup?.color ?: Color.White

        LaunchedEffect(vm.questions, vm.currentRoundIndex, vm.currentPlayerIndex) {
            if (vm.questions.isNotEmpty() && question != null) {
                println("🎮 TURN INFO: group=$groupName, round=${vm.currentRoundIndex + 1}/${vm.selectedRounds}")
                println("🧩 EMOJI QUESTION: ${question.emojis}")
                println("🎬 CORRECT ANSWER: ${question.answer}")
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

            // TEAM TURN INDICATOR
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(androidx.compose.foundation.shape.CircleShape)
                        .background(groupColor)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "🎮 ${groupName}'s turn",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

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

            val isLastPlayer = vm.currentPlayerIndex == vm.groups.lastIndex
            val isLastRound = vm.currentRoundIndex == (vm.selectedRounds - 1)

            val buttonLabel = when {
                isLastPlayer && isLastRound -> "Finish Game"
                isLastPlayer -> "Next Round"
                else -> "Next Team"
            }

            Button(
                onClick = {
                    println("🚀 SUBMIT pressed by $groupName → ${vm.userAnswer}")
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
            println("  [$i] ${r.groupName}: ${r.question.emojis} -> ${r.userAnswer} (${r.isCorrect})")
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFF252A40))
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Text(
                    "VICTORY",
                    color = Color(0xFF3E64FF),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
            Spacer(Modifier.height(8.dp))
            Text("Game Over", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(8.dp))

        val totalRounds = vm.selectedRounds
        Text(
            "Rounds: $totalRounds • Teams: ${vm.groups.size}",
            color = Color.White.copy(alpha = 0.8f),
            fontSize = 14.sp
        )

        Spacer(Modifier.height(18.dp))

        // LEADERBOARD
        // LEADERBOARD (PODIUM)
        if (ranking.isNotEmpty()) {
            val top3 = ranking.take(3)
            val others = ranking.drop(3)
            val teamColors = remember(vm.groups) { vm.groups.associate { it.name to it.color } }

            Spacer(Modifier.height(10.dp))

            // Podium Visualization
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp), // Increased height to fit tall bars + avatars
                contentAlignment = Alignment.BottomCenter
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.Bottom
                ) {
                    // 2nd Place (Left)
                    if (top3.size >= 2) {
                        val teamName = top3[1].key
                        PodiumSpot(
                            rank = 2,
                            name = teamName,
                            score = top3[1].value,
                            color = teamColors[teamName] ?: Color.Gray,
                            height = 140.dp
                        )
                    }

                    // 1st Place (Center - Tallest)
                    if (top3.isNotEmpty()) {
                        val teamName = top3[0].key
                        PodiumSpot(
                            rank = 1,
                            name = teamName,
                            score = top3[0].value,
                            color = teamColors[teamName] ?: Color(0xFFFFD700),
                            height = 220.dp
                        )
                    }

                    // 3rd Place (Right)
                    if (top3.size >= 3) {
                        val teamName = top3[2].key
                        PodiumSpot(
                            rank = 3,
                            name = teamName,
                            score = top3[2].value,
                            color = teamColors[teamName] ?: Color(0xFFCD7F32),
                            height = 110.dp
                        )
                    }
                }
            }
            
            Spacer(Modifier.height(24.dp))

            // Remaining Teams
            if (others.isNotEmpty()) {
                Text(
                    "Other Teams",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    others.forEachIndexed { index, entry ->
                         // Rank is index + 4 because top 3 are on podium
                        PlayerScoreRow(entry.key, entry.value, 4 + index) 
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))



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
private fun PodiumSpot(
    rank: Int,
    name: String,
    score: Int,
    color: Color,
    height: androidx.compose.ui.unit.Dp
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
        // Avatar + Name Pill
        Box(contentAlignment = Alignment.BottomCenter) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally, 
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                // Crown
                if (rank == 1) {
                    Text("👑", fontSize = 28.sp)
                    Spacer(Modifier.height(4.dp))
                } else {
                    Spacer(Modifier.height(32.dp)) // Alignment spacer
                }

                // Avatar Circle
                Box(
                    modifier = Modifier
                        .size(if (rank == 1) 80.dp else 65.dp)
                        .clip(androidx.compose.foundation.shape.CircleShape)
                        .background(color)
                        .border(3.dp, Color.White, androidx.compose.foundation.shape.CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = name.take(1).uppercase(),
                        fontSize = if (rank == 1) 32.sp else 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            // Name Pill
            Surface(
                color = color.copy(alpha = 0.9f), // Use team color for pill
                shape = RoundedCornerShape(50),
                modifier = Modifier.widthIn(max = 100.dp)
            ) {
                Text(
                    text = name,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(Modifier.height(6.dp))

        // Bar
        Box(
            modifier = Modifier
                .width(if (rank == 1) 100.dp else 85.dp)
                .height(height)
                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(color.copy(alpha = 0.8f), color.copy(alpha = 0.2f))
                    )
                ),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 16.dp)
            ) {
                Text(
                    "$score",
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 24.sp
                )
                Text(
                    "POINTS",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}

@Composable
private fun PlayerScoreRow(name: String, score: Int, rank: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .background(Color.White.copy(alpha = 0.1f), androidx.compose.foundation.shape.CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "$rank",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.width(12.dp))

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
            "$score pts",
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
