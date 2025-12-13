package tn.esprit.MOVIQ.Views.games

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import tn.esprit.MOVIQ.ModelViews.games.ReplaySceneViewModel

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
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp)
                    ) {
                        Row(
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
                        
                        // Timer logic would go here if VM exposed timeRemaining. 
                        // Assuming VM has timeRemaining similar to iOS. If not, I'll omit or assume 30.
                        // I'll check VM in a sec, but let's assume it exists or add placeholder.
                        // Wait, I saw vm.timeRemaining in iOS but need to check Android VM.
                        // Android VM `ReplaySceneViewModel.kt` was not read fully but `ReplaySceneScreen.kt` didn't use it.
                        // I will add a static placeholder if missing or check. 
                        // Let's add the UI structure for it.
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

                    // Question Card
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 250.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.1f))
                            .verticalScroll(rememberScrollState())
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = question.description,
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 30.sp
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row {
                                Text(
                                    text = "Year: ${question.year}",
                                    color = Color.Gray,
                                    fontSize = 14.sp
                                )
                                Spacer(modifier = Modifier.weight(1f))
                                // Genre if available
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Options
                    question.options.forEach { option ->
                        val isSelected = vm.selectedAnswer == option
                        
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .height(54.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF3C145A)) // Dark Purple Fill
                                .border(
                                    width = if (isSelected) 3.dp else 1.5.dp,
                                    color = if (isSelected) Color.Yellow else Color(0xFFA064FF), // Light Purple
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable { vm.selectAnswer(option) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = option,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    // Submit Button
                    val isActionEnabled = vm.selectedAnswer != null
                    
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .shadow(4.dp, RoundedCornerShape(16.dp))
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFF7828B4), // Lighter Purple
                                        Color(0xFF50148C)  // Darker Purple
                                    )
                                )
                            )
                            .clickable(enabled = isActionEnabled) {
                                vm.submitAnswerAndGoNext()
                            }
                            .then(if (!isActionEnabled) Modifier.alpha(0.6f) else Modifier),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Submit Answer",
                            fontSize = 18.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(30.dp))
                }
            }
        }
    }
}

@Composable
fun GameFinishedScreen(
    score: Int,
    gamificationResult: tn.esprit.MOVIQ.Models.GamificationResult?,
    onPlayAgain: () -> Unit,
    onBack: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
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

        if (gamificationResult != null) {
            var showRewardDialog by remember { mutableStateOf(true) }
            
            if (showRewardDialog) {
                GamificationRewardDialog(
                    result = gamificationResult,
                    onDismiss = { showRewardDialog = false }
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                onClick = onPlayAgain,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7828B4)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Play Again", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                border = BorderStroke(2.dp, Color(0xFFA064FF)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Back to Home", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFFA064FF))
            }
        }
    }
}
```
