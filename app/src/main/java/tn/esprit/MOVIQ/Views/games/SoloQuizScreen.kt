package tn.esprit.MOVIQ.Views.solo

import android.annotation.SuppressLint
import android.util.Log
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.ModelViews.games.SoloQuizViewModel
import tn.esprit.MOVIQ.Models.games.QuizQuestion
import tn.esprit.MOVIQ.Views.shared.AnimatedBackground
import tn.esprit.MOVIQ.R
import tn.esprit.MOVIQ.Components.VisualHeaderChip

@Composable
fun PandaLoadingAnimation() {
    val composition by rememberLottieComposition(
        LottieCompositionSpec.RawRes(R.raw.panda_popcorn)
    )

    LottieAnimation(
        composition = composition,
        iterations = LottieConstants.IterateForever,
        modifier = Modifier
            .size(400.dp)
            .padding(20.dp)
    )
}

@Composable
fun SoloQuizScreen(
    difficulty: String = "easy",
    category: String = "All Genres",
    amount: Int = 10,
    viewModel: SoloQuizViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    onQuit: () -> Unit = {},
    onFinished: (
        Int,
        Int,
        Int,
        Int
    ) -> Unit = { _,_,_,_ -> }
)
{
    LaunchedEffect(Unit) {
        viewModel.loadQuestions(difficulty, category, amount)
    }

    // ⭐ Total Quiz Timer
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            viewModel.totalTimeSpent++
        }
    }

    val question = viewModel.currentQuestion
    val total = viewModel.totalQuestions.takeIf { it > 0 } ?: amount
    val number = (viewModel.currentIndex + 1).coerceAtMost(total)

    val totalTime = 30
    var timeLeft by remember(viewModel.currentIndex) { mutableStateOf(totalTime) }
    var answerLocked by remember(viewModel.currentIndex) { mutableStateOf(false) }
    var showExitDialog by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    var showConfetti by remember { mutableStateOf(false) }
    var showRedFlash by remember { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current

    if (question == null) {
        Box(
            Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            AnimatedBackground() // Base Background
            
            // Premium Dark Overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF000000), Color(0xFF1E003D), Color(0xFF350066))
                        )
                    )
            )

            PandaLoadingAnimation()
        }
        return
    }


    // ⭐ TIMER
    LaunchedEffect(viewModel.currentIndex) {
        answerLocked = false
        timeLeft = totalTime
        showConfetti = false
        showRedFlash = false

        while (timeLeft > 0 && !answerLocked) {
            delay(1000)
            timeLeft--
        }

        if (timeLeft == 0) {
            answerLocked = true
            viewModel.selectedAnswer = null // no answer selected
            
            // Timeout -> Red Flash
            showRedFlash = true
            val vibrator = context.getSystemService(android.content.Context.VIBRATOR_SERVICE) as android.os.Vibrator
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                vibrator.vibrate(android.os.VibrationEffect.createOneShot(500, android.os.VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                vibrator.vibrate(500)
            }

            delay(1500)
            showRedFlash = false

            val finished = viewModel.submitAnswerAndGoNext()

            if (finished) {
                onFinished(
                    viewModel.score,
                    viewModel.currentIndex,
                    viewModel.totalQuestions,
                    viewModel.totalTimeSpent
                )
            }
        }
    }

    Box(Modifier.fillMaxSize()) {

        // 1. Base Background
        AnimatedBackground()

        // 2. Premium Dark Overlay (Aurora Theme)
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF000000), Color(0xFF1E003D), Color(0xFF350066))
                    )
                )
        )

        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // ---------------- HEADER ----------------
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
                    tint = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .size(32.dp)
                        .clickable { showExitDialog = true }
                        .background(Color.White.copy(0.1f), CircleShape)
                        .padding(6.dp)
                )

                // Centered Round & Score Chips
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    VisualHeaderChip(text = "Round $number/$total", icon = "🎬", backgroundColor = Color.White.copy(0.1f))
                    VisualHeaderChip(text = "${viewModel.score}", icon = "pts", backgroundColor = Color(0xFFFFD700).copy(0.2f))
                }
            }

            Spacer(Modifier.height(20.dp))

            // ---------------- LINEAR TIMER ----------------
            val timerProgress = timeLeft.toFloat() / totalTime.toFloat()
            val timerColor = when {
                timerProgress > 0.6f -> Color(0xFF4CAF50) // Green
                timerProgress > 0.3f -> Color(0xFFFFC107) // Amber
                else -> Color(0xFFF44336) // Red
            }

            SoloQuizTimerBar(progress = timerProgress, color = timerColor)
            
            Spacer(Modifier.height(30.dp))

            // ---------------- QUESTION CARD ----------------
            // Similar styling to ReplayScene description card
            Box(
                Modifier
                    .fillMaxWidth()
                    .weight(0.8f) // Give it substantial space but allow flex
                    .clip(RoundedCornerShape(26.dp))
                    .background(Color.White.copy(alpha = 0.1f))
                    .border(1.dp, Color.White.copy(0.15f), RoundedCornerShape(26.dp))
                    .padding(28.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = question.question,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    lineHeight = 32.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(Modifier.height(30.dp))

            // ---------------- OPTIONS LIST ----------------
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(bottom = 40.dp)
            ) {
                question.answers.forEach { answer ->
                    // Logic for coloring
                    val isCorrect = (answer == question.correctAnswer)
                    val isSelected = (viewModel.selectedAnswer == answer)
                    
                    // Determine Background Gradient
                    val gradientColors = when {
                        answerLocked && isCorrect -> listOf(Color(0xFF4CAF50).copy(0.8f), Color(0xFF2E7D32).copy(0.8f))
                        answerLocked && isSelected && !isCorrect -> listOf(Color(0xFFEF5350).copy(0.8f), Color(0xFFC62828).copy(0.8f))
                        !answerLocked && isSelected -> listOf(Color(0xFFD178FF).copy(0.6f), Color(0xFF8B4CFF).copy(0.6f))
                        else -> listOf(Color.White.copy(0.08f), Color.White.copy(0.04f))
                    }

                    val borderColor = when {
                        answerLocked && isCorrect -> Color(0xFF4CAF50)
                        answerLocked && isSelected && !isCorrect -> Color(0xFFEF5350)
                        !answerLocked && isSelected -> Color(0xFFD178FF)
                        else -> Color.White.copy(0.1f)
                    }

                    SoloAnswerOption(
                        text = answer,
                        backgroundGradient = gradientColors,
                        borderColor = borderColor,
                        enabled = !answerLocked,
                        onClick = {
                            if (!answerLocked) {
                                viewModel.selectAnswer(answer)
                                answerLocked = true

                                // Trigger Effects
                                val correct = (answer == question.correctAnswer)
                                if (correct) {
                                    showConfetti = true
                                } else {
                                    showRedFlash = true
                                    // Vibrate on Error
                                    val vibrator = context.getSystemService(android.content.Context.VIBRATOR_SERVICE) as android.os.Vibrator
                                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                                        vibrator.vibrate(android.os.VibrationEffect.createOneShot(500, android.os.VibrationEffect.DEFAULT_AMPLITUDE))
                                    } else {
                                        vibrator.vibrate(500)
                                    }
                                }

                                scope.launch {
                                    delay(2000) // Wait for animation
                                    showConfetti = false
                                    showRedFlash = false
                                    
                                    val finished = viewModel.submitAnswerAndGoNext()
                                    if (finished) {
                                        onFinished(
                                            viewModel.score,
                                            viewModel.currentIndex,
                                            viewModel.totalQuestions,
                                            viewModel.totalTimeSpent
                                        )
                                    }
                                }
                            }
                        }
                    )
                }
            }
        }
        
        // Overlays
        if (showRedFlash) {
            RedFlashOverlay()
        }
        
        if (showConfetti) {
           ConfettiOverlay()
        }

        if (showExitDialog) {
            SoloExitDialog(
                onDismiss = { showExitDialog = false },
                onConfirm = onQuit
            )
        }
    }
}


// ---------------- COMPONENTS -----------------

@Composable
fun SoloExitDialog(onDismiss: () -> Unit, onConfirm: () -> Unit) {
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
                    "Exit Solo Quiz?",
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
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = ButtonDefaults.outlinedButtonBorder.copy(
                            brush = SolidColor(Color.White.copy(0.2f))
                        )
                    ) {
                        Text("Cancel", color = Color.White)
                    }
                    Button(
                        onClick = onConfirm,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))
                    ) {
                        Text("Exit", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun RedFlashOverlay() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Red.copy(alpha = 0.3f))
    )
}

@Composable
fun ConfettiOverlay() {
    val composition by rememberLottieComposition(
        LottieCompositionSpec.RawRes(R.raw.confetti)
    )
    val progress by animateLottieCompositionAsState(
        composition = composition,
        iterations = 1 
    )

    LottieAnimation(
        composition = composition,
        progress = { progress },
        modifier = Modifier.fillMaxSize(),
        contentScale = androidx.compose.ui.layout.ContentScale.FillBounds
    )
}

@Composable
fun SoloQuizTimerBar(progress: Float, color: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(12.dp) // Sleek height
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFF0F001A))
            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(progress.coerceIn(0.01f, 1f))
                .clip(RoundedCornerShape(6.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(color.copy(alpha = 0.7f), color)
                    )
                )
        )
    }
}

@Composable
fun SoloAnswerOption(
    text: String,
    backgroundGradient: List<Color>,
    borderColor: Color,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.horizontalGradient(backgroundGradient))
            .border(1.dp, borderColor, RoundedCornerShape(18.dp))
            .clickable(enabled = enabled) { onClick() }
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = text,
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}


// ---------------- PREVIEW -----------------

class FakeSoloQuizViewModel : SoloQuizViewModel() {
    init {
        questions = listOf(
            QuizQuestion(
                question = "Which movie released in 2016 features Superman and Batman?",
                correctAnswer = "Batman v Superman: Dawn of Justice",
                incorrectAnswers = listOf("Knightfall", "Black of Knight", "Apocalypse"),
                answers = listOf(
                    "Batman v Superman: Dawn of Justice",
                    "Knightfall",
                    "Black of Knight",
                    "Apocalypse"
                )
            ),
        )
        currentIndex = 0
        selectedAnswer = null
        score = 0
    }
}

@SuppressLint("ViewModelConstructorInComposable")
@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
fun SoloQuizPreview() {
    SoloQuizScreen(
        difficulty = "easy",
        viewModel = FakeSoloQuizViewModel(),
        onQuit = {},
        onFinished = { _, _, _, _ -> }
    )
}
