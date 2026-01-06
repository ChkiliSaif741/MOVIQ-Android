package tn.esprit.MOVIQ.Views.solo

import android.annotation.SuppressLint
import android.util.Log
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.ModelViews.games.SoloQuizViewModel
import tn.esprit.MOVIQ.Models.games.QuizQuestion
import tn.esprit.MOVIQ.Views.Components.AuroraBackground
import tn.esprit.MOVIQ.R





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
        Log.d("oo","mmm")
            viewModel.loadQuestions(difficulty)

    }

    // ⭐ Total Quiz Timer
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            viewModel.totalTimeSpent++
        }
    }

    val question = viewModel.currentQuestion
    val total = viewModel.totalQuestions.takeIf { it > 0 } ?: 10
    val number = (viewModel.currentIndex + 1).coerceAtMost(total)

    val totalTime = 30
    var timeLeft by remember(viewModel.currentIndex) { mutableStateOf(totalTime) }
    var answerLocked by remember(viewModel.currentIndex) { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    if (question == null) {
        Box(
            Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            PandaLoadingAnimation()
        }
        return
    }


    // ⭐ TIMER
    LaunchedEffect(viewModel.currentIndex) {
        answerLocked = false
        timeLeft = totalTime

        while (timeLeft > 0 && !answerLocked) {
            delay(1000)
            timeLeft--
        }

        if (timeLeft == 0) {
            answerLocked = true
            viewModel.selectedAnswer = null // no answer selected

            delay(1000)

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

        AuroraBackground()

        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Black.copy(alpha = 0.25f), Color.Transparent)
                    )
                )
        )

        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Row(Modifier.fillMaxWidth()) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = "Quit",
                    tint = Color.White,
                    modifier = Modifier
                        .size(26.dp)
                        .clickable { onQuit() }
                )
            }

            Spacer(Modifier.height(20.dp))

            Text("Question $number/$total", color = Color.White, fontWeight = FontWeight.Bold)
            Text("Score: ${viewModel.score}", color = Color.White.copy(alpha = 0.8f))

            Spacer(Modifier.height(30.dp))

            TimerCircle(timeLeft = timeLeft, totalTime = totalTime)

            Spacer(Modifier.height(35.dp))

            QuestionCard(question.question)

            Spacer(Modifier.height(30.dp))

            question.answers.forEach { answer ->
                val isCorrect = answer == question.correctAnswer
                val isSelected = viewModel.selectedAnswer == answer

                val bgColor = when {
                    !answerLocked && isSelected -> Color.White.copy(alpha = 0.22f)
                    answerLocked && isCorrect -> Color(0xFF4CAF50)
                    answerLocked && isSelected && !isCorrect -> Color(0xFFE53935)
                    else -> Color.White.copy(alpha = 0.12f)
                }

                AnswerCard(
                    text = answer,
                    backgroundColor = bgColor,
                    enabled = !answerLocked,
                    onClick = {
                        if (!answerLocked) {
                            viewModel.selectAnswer(answer)
                            answerLocked = true

                            scope.launch {
                                delay(1000)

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

                Spacer(Modifier.height(15.dp))
            }
        }
    }
}


// ---------------- TIMER -----------------

@Composable
fun TimerCircle(timeLeft: Int, totalTime: Int, size: Dp = 120.dp) {

    val progress = timeLeft.toFloat() / totalTime.toFloat()

    val startColor = Color(0xFF00E676)
    val midColor  = Color(0xFFFFC400)
    val endColor  = Color(0xFFE53935)

    val t = 1f - progress

    val firstBlend = lerp(startColor, midColor, t.coerceIn(0f, 0.5f) * 2f)
    val finalBlend = if (t < 0.5f) firstBlend else lerp(midColor, endColor, (t - 0.5f) * 2f)

    val timerColor by animateColorAsState(
        targetValue = finalBlend,
        animationSpec = tween(500),
        label = "timerSmoothColor"
    )

    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {

        Box(
            modifier = Modifier
                .size(size * 0.75f)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.10f))
        )

        CircularProgressIndicator(
            progress = progress,
            strokeWidth = 8.dp,
            color = timerColor,
            trackColor = Color.White.copy(alpha = 0.25f),
            modifier = Modifier.fillMaxSize()
        )

        // ⭐ TEXT IS ALWAYS WHITE
        Text(
            "${timeLeft}s",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = MaterialTheme.typography.headlineSmall.fontSize
        )
    }
}

fun lerp(start: Color, end: Color, fraction: Float): Color {
    return Color(
        red = (start.red + (end.red - start.red) * fraction),
        green = (start.green + (end.green - start.green) * fraction),
        blue = (start.blue + (end.blue - start.blue) * fraction),
        alpha = (start.alpha + (end.alpha - start.alpha) * fraction)
    )
}


// ---------------- UI COMPONENTS -----------------

@Composable
fun QuestionCard(text: String) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Color.White.copy(alpha = 0.12f))
            .padding(22.dp)
    ) {
        Text(text, color = Color.White, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun AnswerCard(
    text: String,
    backgroundColor: Color,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(backgroundColor)
            .clickable(enabled) { onClick() }
            .padding(18.dp)
    ) {
        Text(text, color = Color.White)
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
