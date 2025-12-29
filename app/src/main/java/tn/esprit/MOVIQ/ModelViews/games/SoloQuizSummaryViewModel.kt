package tn.esprit.MOVIQ.ModelViews.games

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import tn.esprit.MOVIQ.Models.games.CreateScoreDto
import tn.esprit.MOVIQ.services.games.ScoreService
import tn.esprit.MOVIQ.utils.TokenManager
import tn.esprit.MOVIQ.Models.gamification.GamificationGameResult

class SoloQuizSummaryViewModel(application: Application) : AndroidViewModel(application) {

    private val service = ScoreService()
    private val tokenManager = TokenManager(application)

    var gamificationResult by mutableStateOf<GamificationGameResult?>(null)
        private set

    fun submitScore(
        userId: String,
        difficulty: String,
        score: Int,
        correctCount: Int,
        totalQuestions: Int,
        timeSpentSeconds: Int
    ) {
        viewModelScope.launch {
            try {
                val token = tokenManager.getAccessToken()
                if (token == null) {
                    println("❌ No access token found for score submission")
                    return@launch
                }
                
                val finalUserId = tokenManager.getUserId() ?: userId

                // Capitalize difficulty to match backend expectations (Easy, Medium, Hard)
                val capitalizedDifficulty = difficulty.replaceFirstChar { 
                    if (it.isLowerCase()) it.titlecase() else it.toString() 
                }

                val dto = CreateScoreDto(
                    userId = finalUserId,
                    username = "Player",
                    gameMode = "solo-quiz",
                    totalScore = score,
                    difficulty = capitalizedDifficulty,
                    baseScore = score,
                    difficultyMultiplier = 1.0,
                    timeBonus = 0,
                    timeTaken = timeSpentSeconds,
                    correctAnswers = correctCount,
                    totalQuestions = totalQuestions
                )

                val response = service.submitScore(token, dto)

                if (response != null) {
                    println("✅ SCORE SAVED: Response ID ${response.id}")
                    gamificationResult = response.gamification
                    
                    if (gamificationResult != null) {
                        println("🎮 GAMIFICATION RECEIVED: XP=${gamificationResult?.xpGained}, Level=${gamificationResult?.currentLevel}")
                    } else {
                        println("⚠️ No gamification data in response")
                    }
                } else {
                    println("❌ FAILED TO SAVE SCORE")
                }

            } catch (e: Exception) {
                e.printStackTrace()
                println("🔥 ERROR IN submitScore(): ${e.message}")
            }
        }
    }
}
