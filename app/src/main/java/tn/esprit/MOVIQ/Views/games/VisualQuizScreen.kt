package tn.esprit.MOVIQ.Views.visual

import com.airbnb.lottie.compose.*
import androidx.compose.foundation.background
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
import tn.esprit.MOVIQ.Views.shared.AnimatedBackground
import tn.esprit.MOVIQ.R

@Composable
fun MovieLoadingAnimation() {
    val composition by rememberLottieComposition(
        LottieCompositionSpec.RawRes(R.raw.movie_loading)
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

    Box(Modifier.fillMaxSize()) {

        AnimatedBackground()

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
