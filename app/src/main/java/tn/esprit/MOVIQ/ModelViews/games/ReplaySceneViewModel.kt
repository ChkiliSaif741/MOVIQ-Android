package tn.esprit.MOVIQ.ModelViews.games

import android.util.Log
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import tn.esprit.MOVIQ.services.games.ReplaySceneApi
import tn.esprit.MOVIQ.services.games.ReplaySceneQuestion

class ReplaySceneViewModel : ViewModel() {

    var questions by mutableStateOf<List<ReplaySceneQuestion>>(emptyList())
    var currentIndex by mutableStateOf(0)
    var selectedAnswer by mutableStateOf<String?>(null)
    var score by mutableStateOf(0)
    var isLoading by mutableStateOf(false)
    var gameFinished by mutableStateOf(false)

    val currentQuestion: ReplaySceneQuestion?
        get() = questions.getOrNull(currentIndex)

    val totalQuestions: Int
        get() = questions.size

    fun loadQuestions(difficulty: String = "medium") {
        viewModelScope.launch(Dispatchers.IO) {
            isLoading = true
            try {
                val fetchedQuestions = ReplaySceneApi.generateQuestions(
                    rounds = 5,
                    difficulty = difficulty
                )
                withContext(Dispatchers.Main) {
                    questions = fetchedQuestions
                    currentIndex = 0
                    selectedAnswer = null
                    score = 0
                    gameFinished = false
                    isLoading = false
                }
            } catch (e: Exception) {
                Log.e("ReplaySceneVM", "Error loading questions", e)
                withContext(Dispatchers.Main) {
                    isLoading = false
                }
            }
        }
    }

    fun selectAnswer(answer: String) {
        if (selectedAnswer == null) {
            selectedAnswer = answer
        }
    }

    // Gamification
    var gamificationResult by mutableStateOf<tn.esprit.MOVIQ.Models.gamification.GamificationGameResult?>(null)
        private set
        
    var userId: String? = null
    var username: String? = null

    fun submitFinalScore() {
        if (userId == null) return

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val submission = tn.esprit.MOVIQ.Models.games.ScoreSubmission(
                    userId = userId!!,
                    username = username ?: "Player",
                    gameMode = "replay-scene",
                    totalScore = score,
                    difficulty = "Medium",
                    baseScore = score,
                    difficultyMultiplier = 1.0,
                    timeBonus = 0,
                    timeTaken = 0.0,
                    correctAnswers = score / 300,
                    totalQuestions = questions.size
                )

                val service = tn.esprit.MOVIQ.services.games.ScoreService()
                val response = service.submitEmojiScore(submission)

                withContext(Dispatchers.Main) {
                    if (response != null) {
                        gamificationResult = response.gamification
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun submitAnswerAndGoNext() {
        viewModelScope.launch(Dispatchers.IO) {
            val question = currentQuestion ?: return@launch
            val answer = selectedAnswer ?: return@launch

            try {
                val result = ReplaySceneApi.validateAnswer(answer, question.correctAnswer)
                
                withContext(Dispatchers.Main) {
                    if (result.correct) {
                        score += 300
                    }
                    
                    if (currentIndex < totalQuestions - 1) {
                        currentIndex++
                        selectedAnswer = null
                    } else {
                        gameFinished = true
                        submitFinalScore()
                    }
                }
            } catch (e: Exception) {
                Log.e("ReplaySceneVM", "Error validating answer", e)
            }
        }
    }
    fun restartGame() {
        loadQuestions()
        gamificationResult = null
    }
}
