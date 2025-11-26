package tn.esprit.MOVIQ.ModelViews.games

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.Models.games.ScoreRequest
import tn.esprit.MOVIQ.services.games.ScoreService

class SoloQuizSummaryViewModel : ViewModel() {

    private val service = ScoreService()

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
                val request = ScoreRequest(
                    userId = userId,
                    difficulty = difficulty,
                    score = score,
                    correctCount = correctCount,
                    totalQuestions = totalQuestions,
                    timeSpentSeconds = timeSpentSeconds
                )

                val success = service.submitScore(request)

                if (success) {
                    println("✅ SCORE SAVED SUCCESSFULLY")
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
