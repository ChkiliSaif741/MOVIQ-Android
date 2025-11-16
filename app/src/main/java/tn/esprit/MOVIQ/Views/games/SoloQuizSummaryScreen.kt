package tn.esprit.MOVIQ.Views.solo

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import tn.esprit.MOVIQ.ModelViews.games.SoloQuizSummaryViewModel
import tn.esprit.MOVIQ.Views.shared.AnimatedBackground
import tn.esprit.MOVIQ.R

@Composable
fun SoloQuizSummaryScreen(
    score: Int,
    correctCount: Int,
    totalQuestions: Int,
    timeSpentSeconds: Int,
    difficulty: String,
    userId: String,
    viewModel: SoloQuizSummaryViewModel = SoloQuizSummaryViewModel(),
    onRetry: () -> Unit = {},
    onBackToGames: () -> Unit = {}
) {
    // 🔁 Save score in DB once when the screen appears
    LaunchedEffect(score, correctCount, totalQuestions, timeSpentSeconds, difficulty, userId) {
        viewModel.submitScore(
            userId = userId,
            difficulty = difficulty,
            score = score,
            correctCount = correctCount,
            totalQuestions = totalQuestions,
            timeSpentSeconds = timeSpentSeconds
        )
    }

    // Compute percentage
    val percent = if (totalQuestions > 0) {
        (correctCount * 100) / totalQuestions
    } else 0

    // Medal + message logic
    val titleText = when {
        percent in 90..100 -> "Great Job!"
        percent in 60..89 -> "Amazing!"
        percent in 30..59 -> "Nice Try!"
        else -> "You can do better!"
    }

    // For now always the same medal image
    val medalPainter = painterResource(id = R.drawable.gold_medal)

    Box(modifier = Modifier.fillMaxSize()) {

        AnimatedBackground()

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.25f),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {

            Spacer(modifier = Modifier.height(40.dp))

            // 🥇 Medal
            androidx.compose.foundation.Image(
                painter = medalPainter,
                contentDescription = "Medal",
                modifier = Modifier
                    .size(140.dp)
                    .clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Title (Great Job!)
            Text(
                text = titleText,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Big score
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color.White.copy(alpha = 0.1f))
                    .padding(horizontal = 40.dp, vertical = 16.dp)
            ) {
                Text(
                    text = "$score pts",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Stats row: Correct / Time
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SummaryStatCard(
                    title = "Correct",
                    value = "$correctCount/$totalQuestions",
                    modifier = Modifier.weight(1f)
                )
                SummaryStatCard(
                    title = "Time",
                    value = formatTime(timeSpentSeconds),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(40.dp))

            // Retry button
            Button(
                onClick = onRetry,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFA259FF),
                    contentColor = Color.White
                )
            ) {
                Text(text = "Retry Quiz", fontWeight = FontWeight.SemiBold)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Go back button
            Button(
                onClick = onBackToGames,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Black.copy(alpha = 0.5f),
                    contentColor = Color.White
                )
            ) {
                Text(text = "Go Back", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun SummaryStatCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.12f))
            .padding(vertical = 14.dp, horizontal = 16.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.7f)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
        }
    }
}

private fun formatTime(seconds: Int): String {
    val minutes = seconds / 60
    val secs = seconds % 60
    return String.format("%02d:%02d", minutes, secs)
}

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
fun SoloQuizSummaryPreview() {
    SoloQuizSummaryScreen(
        score = 300,
        correctCount = 1,
        totalQuestions = 10,
        timeSpentSeconds = 33,
        difficulty = "easy",
        userId = "previewUserId",
        onRetry = {},
        onBackToGames = {}
    )
}
