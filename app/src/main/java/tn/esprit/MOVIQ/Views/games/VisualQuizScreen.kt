package tn.esprit.MOVIQ.Views.visual

import com.airbnb.lottie.compose.*
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Brush

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import tn.esprit.MOVIQ.ModelViews.visual.VisualQuizViewModel

import tn.esprit.MOVIQ.R

@Composable
fun MovieLoadingAnimation() {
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
        modifier = Modifier
            .size(250.dp)
            .padding(20.dp)
    )
}

@Composable
fun VisualQuizScreen(
    viewModel: VisualQuizViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    onQuit: () -> Unit = {}
) {
    val question = viewModel.currentQuestion
    val isLoading = viewModel.isLoading
    val errorMessage = viewModel.errorMessage

    var showExitDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.loadQuestion() }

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

        Column(
            Modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {

            // TOP BAR
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier
                        .size(34.dp)
                        .clickable { showExitDialog = true } // 🔥 Show confirmation dialog
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Visual Quiz", color = Color.White, fontWeight = FontWeight.Bold)
                    Text("Question ${viewModel.questionIndex}/10", color = Color.White)
                }

                Text(
                    "Score: ${viewModel.score}",
                    color = Color.White,
                    modifier = Modifier
                        .background(Color.White.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            Spacer(Modifier.height(20.dp))

            // FINISHED STATE
            if (viewModel.isQuizFinished) {
                VisualQuizSummary(
                    score = viewModel.score,
                    total = viewModel.maxQuestions,
                    gamificationResult = viewModel.gamificationResult,
                    onRestart = { viewModel.resetQuiz() },
                    onQuit = onQuit
                )
                return@Column
            }

            // LOADING STATE
            if (isLoading) {
                Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    MovieLoadingAnimation()
                }
                return@Column
            }

            // ERROR STATE
            if (errorMessage != null) {
                Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("😕", fontSize = 64.sp)
                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = errorMessage,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 32.dp)
                        )
                        Spacer(Modifier.height(24.dp))
                        Button(
                            onClick = { viewModel.retry() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White.copy(alpha = 0.2f)
                            )
                        ) {
                            Text("Try Again", color = Color.White)
                        }
                    }
                }
                return@Column
            }

            // SAFELY HANDLE NULL QUESTION
            if (question == null) return@Column

            AsyncImage(
                model = question.imageUrl,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(22.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(Modifier.height(20.dp))

            // ANSWER BUTTONS
            question.options.forEach { option ->
                AnswerButton(
                    text = option,
                    isSelected = viewModel.selectedAnswer == option,
                    isCorrect = viewModel.isCorrect == true && option == question.correctTitle,
                    isWrong = viewModel.selectedAnswer == option && viewModel.isCorrect == false,
                ) {
                    viewModel.selectAnswer(option)
                }
                Spacer(Modifier.height(12.dp))
            }

            Spacer(Modifier.height(20.dp))

            Button(
                onClick = { viewModel.nextQuestion() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Next")
            }
        }

        // 🔥 EXIT CONFIRMATION DIALOG
        if (showExitDialog) {
            AlertDialog(
                onDismissRequest = { showExitDialog = false },
                title = { Text("Exit Quiz?") },
                text = { Text("Are you sure you want to quit the visual quiz?") },
                confirmButton = {
                    TextButton(onClick = {
                        showExitDialog = false
                        onQuit()
                    }) {
                        Text("Exit", color = Color.Red)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showExitDialog = false }) {
                        Text("Cancel")
                    }
                },
                containerColor = Color(0xFF1A1A1A),
                titleContentColor = Color.White,
                textContentColor = Color.White
            )
        }
    }
}

@Composable
fun AnswerButton(
    text: String,
    isSelected: Boolean,
    isCorrect: Boolean,
    isWrong: Boolean,
    onClick: () -> Unit
) {
    val bg = when {
        isCorrect -> Color(0xFF4CAF50)
        isWrong -> Color(0xFFE53935)
        isSelected -> Color.White.copy(alpha = 0.2f)
        else -> Color.White.copy(alpha = 0.12f)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(bg)
            .clickable { onClick() }
            .padding(18.dp)
    ) {
        Text(text, color = Color.White)
    }
}

@Composable
fun VisualQuizSummary(
    score: Int,
    total: Int,
    gamificationResult: tn.esprit.MOVIQ.Models.gamification.GamificationGameResult?,
    onRestart: () -> Unit,
    onQuit: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Trophy or Result Icon
        Text(
            text = if (score >= total / 2) "🏆" else "🍿",
            fontSize = 80.sp
        )
        
        Spacer(Modifier.height(24.dp))
        
        Text(
            text = "Quiz Completed!",
            color = Color.White,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(16.dp))
        
        // Score Card
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White.copy(alpha = 0.1f))
                .padding(horizontal = 40.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Your Score",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 16.sp
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "$score / $total",
                    color = Color(0xFFB86BFF),
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Black
                )
                
                // GAMIFICATION RESULTS (XP Text)
                if (gamificationResult != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    tn.esprit.MOVIQ.Components.SimpleXpDisplay(xp = gamificationResult.xpGained)
                } else {
                     // Loading gamification...
                     Spacer(modifier = Modifier.height(16.dp))
                     CircularProgressIndicator(
                         modifier = Modifier.size(24.dp),
                         color = Color(0xFFB86BFF),
                         strokeWidth = 2.dp
                     )
                }
            }
        }
        
        // RESULT POPUP
        if (gamificationResult != null) {
            var showRewardDialog by remember { mutableStateOf(true) }
            
            if (showRewardDialog) {
                tn.esprit.MOVIQ.Components.GamificationRewardDialog(
                    result = gamificationResult,
                    onDismiss = { showRewardDialog = false }
                )
            }
        }

        Spacer(Modifier.height(48.dp))

        // Buttons
        Button(
            onClick = onRestart,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFB86BFF)
            )
        ) {
            Text(
                "Play Again",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = onQuit,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.White.copy(alpha = 0.1f)
            )
        ) {
            Text(
                "Back to Menu",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
