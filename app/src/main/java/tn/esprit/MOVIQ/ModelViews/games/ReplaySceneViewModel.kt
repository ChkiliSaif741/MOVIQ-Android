package tn.esprit.MOVIQ.ModelViews.games

import android.util.Log
import androidx.compose.runtime.*
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import tn.esprit.MOVIQ.services.games.ReplaySceneApi
import tn.esprit.MOVIQ.services.games.ReplaySceneQuestion
import tn.esprit.MOVIQ.utils.TokenManager

class ReplaySceneViewModel(application: Application) : AndroidViewModel(application) {

    var questions by mutableStateOf<List<ReplaySceneQuestion>>(emptyList())
    var currentIndex by mutableStateOf(0)
    var correctCount by mutableStateOf(0)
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
                    correctCount = 0
                    selectedAnswer = null
                    isAnswerCorrect = null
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
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val tokenManager = TokenManager(getApplication())
                val uId = userId ?: tokenManager.getUserId() ?: "unknown"
                val uName = username ?: "Player"

                val submission = tn.esprit.MOVIQ.Models.games.ScoreSubmission(
                    userId = uId,
                    username = uName,
                    gameMode = "replay-scene",
                    totalScore = score,
                    difficulty = "Medium",
                    baseScore = score,
                    difficultyMultiplier = 1.0,
                    timeBonus = 0,
                    timeTaken = 0.0,
                    correctAnswers = correctCount,
                    totalQuestions = questions.size
                )

                val service = tn.esprit.MOVIQ.services.games.ScoreService()
                val token = tokenManager.getAccessToken()
                
                val response = service.submitEmojiScore(submission, token)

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

    var isAnswerCorrect by mutableStateOf<Boolean?>(null)

    fun submitAnswerAndGoNext() {
        viewModelScope.launch {
            if (isAnswerCorrect != null) return@launch // Prevent double submission

            val question = currentQuestion ?: return@launch
            val answer = selectedAnswer ?: return@launch

            // Optimistic check or API check? 
            // Since we use API to validate, we do it in IO but strict UI updates on Main
            try {
                val result = withContext(Dispatchers.IO) {
                    ReplaySceneApi.validateAnswer(answer, question.correctAnswer)
                }
                
                isAnswerCorrect = result.correct
                
                if (result.correct) {
                    score += 300
                    correctCount++
                }
                
                // Show feedback for 1.5 seconds
                kotlinx.coroutines.delay(1500)
                
                if (currentIndex < totalQuestions - 1) {
                    currentIndex++
                    selectedAnswer = null
                    isAnswerCorrect = null
                } else {
                    gameFinished = true
                    submitFinalScore()
                }
                
            } catch (e: Exception) {
                Log.e("ReplaySceneVM", "Error validating", e)
                // In case of error, maybe just advance or show error?
                // For now, let's force advance to avoid getting stuck
                if (currentIndex < totalQuestions - 1) {
                    currentIndex++
                    selectedAnswer = null
                    isAnswerCorrect = null
                } else {
                    gameFinished = true
                }
            }
        }
    }
    fun restartGame() {
        // Reset state immediately to force UI update
        gameFinished = false
        score = 0
        currentIndex = 0
        correctCount = 0
        selectedAnswer = null
        gamificationResult = null
        // Trigger loading state immediately
        isLoading = true
        loadQuestions()
    }
}
