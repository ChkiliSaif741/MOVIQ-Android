package tn.esprit.MOVIQ.Views.solo

import android.annotation.SuppressLint
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.*
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import tn.esprit.MOVIQ.ModelViews.games.SoloQuizSummaryViewModel
import tn.esprit.MOVIQ.Views.shared.AnimatedBackground
import tn.esprit.MOVIQ.R

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun SoloQuizSummaryScreen(
    score: Int,
    correctCount: Int,
    totalQuestions: Int,
    timeSpentSeconds: Int,
    difficulty: String,
    category: String,
    amount: Int,
    userId: String,
    viewModel: SoloQuizSummaryViewModel = viewModel(),
    onRetry: () -> Unit = {},
    onBackToGames: () -> Unit = {}
) {
    // Intercept system back button to navigate to Games screen
    BackHandler {
        onBackToGames()
    }

    // Save score ONCE
    LaunchedEffect(Unit) {
        viewModel.submitScore(
            userId = userId,
            difficulty = difficulty,
            score = score,
            correctCount = correctCount,
            totalQuestions = totalQuestions,
            timeSpentSeconds = timeSpentSeconds
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedBackground()

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF000000), Color(0xFF1E003D), Color(0xFF350066))
                    )
                )
        )

        tn.esprit.MOVIQ.Components.PremiumGameSummary(
            score = score,
            total = totalQuestions,
            gamificationResult = viewModel.gamificationResult,
            onRestart = onRetry,
            onQuit = onBackToGames
        )
    }
}



// -------------------------------------------------------------
// 🔍 PREVIEW — Solo Quiz Summary Screen
// -------------------------------------------------------------
@Preview(
    showBackground = true,
    backgroundColor = 0xFF000000,
    widthDp = 412,     // Pixel 6 width
    heightDp = 830     // Pixel 6 height
)
@Composable
fun SoloQuizSummaryScreenPreview() {
    SoloQuizSummaryScreen(
        score = 320,
        correctCount = 8,
        totalQuestions = 10,
        timeSpentSeconds = 48,
        difficulty = "medium",
        category = "All Genres",
        amount = 10,
        userId = "preview_user",
        onRetry = {},
        onBackToGames = {}
    )
}
