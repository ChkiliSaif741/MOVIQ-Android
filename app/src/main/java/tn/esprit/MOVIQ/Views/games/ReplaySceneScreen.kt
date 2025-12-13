package tn.esprit.MOVIQ.Views.games

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import tn.esprit.MOVIQ.ModelViews.games.ReplaySceneViewModel
import tn.esprit.MOVIQ.Models.gamification.GamificationGameResult
import tn.esprit.MOVIQ.Components.SimpleXpDisplay
import tn.esprit.MOVIQ.Components.GamificationRewardDialog

@Composable
fun ReplaySceneScreen(
    onBack: () -> Unit,
    vm: ReplaySceneViewModel = viewModel()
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
            ReplayGameFinishedResultScreen(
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
                            text = "Score: ${vm.score}",
                            color = Color.Yellow,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    
                    Text(
                        text = "Guess the Movie from this Scene:",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Question Card (Description)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 250.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.1f))
                            .verticalScroll(rememberScrollState())
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = question.description,
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Normal,
                                lineHeight = 28.sp
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Year: ${question.year}",
                                    color = Color.Yellow,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.weight(1f))

                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Options List
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        question.options.forEach { option ->
                            // Logic for coloring
                            // If answer submitted (isAnswerCorrect != null):
                            // - If Correct Option -> Green
                            // - If Selected Option AND Wrong -> Red
                            // - Else -> Disabled/Default
                            
                            val isCorrectAnswer = (option == question.correctAnswer)
                            val isSelected = (vm.selectedAnswer == option)
                            val isSubmitted = (vm.isAnswerCorrect != null)
                            
                            val backgroundColor = when {
                                isSubmitted && isCorrectAnswer -> Color(0xFF4CAF50).copy(alpha = 0.8f) // Green
                                isSubmitted && isSelected && !isCorrectAnswer -> Color(0xFFEF5350).copy(alpha = 0.8f) // Red
                                isSelected -> Color.White.copy(alpha = 0.2f)
                                else -> Color.White.copy(alpha = 0.1f)
                            }
                            
                            val borderColor = when {
                                isSubmitted && isCorrectAnswer -> Color(0xFF4CAF50)
                                isSubmitted && isSelected && !isCorrectAnswer -> Color(0xFFEF5350)
                                isSelected -> Color.Yellow
                                else -> Color.Transparent
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(60.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(backgroundColor)
                                    .border(1.dp, borderColor, RoundedCornerShape(16.dp))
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
                    
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ReplayGameFinishedResultScreen(
    score: Int,
    gamificationResult: GamificationGameResult?,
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

        Text(text = if (score > 600) "🏆" else "🍿", fontSize = 80.sp)

        Text(
            text = "Game Over!",
            color = Color.White,
            fontSize = 36.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Score Card
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(24.dp))
                .background(Color.White.copy(alpha = 0.1f))
                .padding(horizontal = 40.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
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
                    SimpleXpDisplay(xp = gamificationResult.xpGained)
                }
            }
        }

        if (gamificationResult != null) {
            var showRewardDialog by remember { mutableStateOf(true) }
            
            if (showRewardDialog) {
                GamificationRewardDialog(
                    result = gamificationResult,
                    onDismiss = { showRewardDialog = false }
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Actions
        Button(
            onClick = onPlayAgain,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7828B4))
        ) {
            Text("Play Again", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
        
        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onBack,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.1f))
        ) {
            Text("Back to Menu", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
        
        Spacer(modifier = Modifier.height(30.dp))
    }
}
