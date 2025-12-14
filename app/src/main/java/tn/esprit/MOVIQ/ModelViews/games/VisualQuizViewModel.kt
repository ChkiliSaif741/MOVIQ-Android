package tn.esprit.MOVIQ.ModelViews.visual

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.Models.gamification.GamificationGameResult
import tn.esprit.MOVIQ.Models.games.CreateScoreDto
import tn.esprit.MOVIQ.Models.games.VisualQuizQuestion
import tn.esprit.MOVIQ.services.games.ScoreService
import tn.esprit.MOVIQ.services.games.TMDbService
import tn.esprit.MOVIQ.utils.TokenManager

class VisualQuizViewModel(application: Application) : AndroidViewModel(application) {

    private val tmdbService = TMDbService()
    private val scoreService = ScoreService()
    private val tokenManager = TokenManager(application)

    var currentQuestion by mutableStateOf<VisualQuizQuestion?>(null)
        private set
    var isLoading by mutableStateOf(true)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set

    // Track ALL used movie IDs (correct answers + wrong options)
    private val usedMovieIds = mutableSetOf<Int>()

    var score by mutableIntStateOf(0)
        private set
    var questionIndex by mutableIntStateOf(1)
        private set
    val maxQuestions = 10

    var selectedAnswer by mutableStateOf<String?>(null)
        private set
    var isCorrect by mutableStateOf<Boolean?>(null)
        private set

    // Track if quiz is finished
    var isQuizFinished by mutableStateOf(false)
        private set
        
    var gamificationResult by mutableStateOf<GamificationGameResult?>(null)
        private set

    fun loadQuestion() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            selectedAnswer = null
            isCorrect = null

            try {
                val question = tmdbService.generateVisualQuizQuestion(usedMovieIds)
                if (question != null) {
                    currentQuestion = question
                    // Add the correct movie ID to used set
                    usedMovieIds.add(question.correctMovieId)
                } else {
                    errorMessage = "Couldn't load quiz. Please check your connection."
                }
            } catch (e: Exception) {
                errorMessage = e.message ?: "An unexpected error occurred"
            }

            isLoading = false
        }
    }

    fun selectAnswer(answer: String) {
        if (selectedAnswer != null) return

        selectedAnswer = answer
        val question = currentQuestion ?: return
        isCorrect = answer == question.correctTitle

        if (isCorrect == true) score++
    }

    fun nextQuestion() {
        if (questionIndex >= maxQuestions) {
            isQuizFinished = true
            submitScore()
            return
        }
        questionIndex++
        loadQuestion()
    }
    
    private fun submitScore() {
        viewModelScope.launch {
            val token = tokenManager.getAccessToken() ?: return@launch
            val userId = tokenManager.getUserId() ?: "unknown"
            
            val dto = CreateScoreDto(
                userId = userId,
                username = "Player", // Should fetch from profile if needed
                gameMode = "visual-quiz",
                totalScore = score * 10,
                difficulty = "NORMAL",
                baseScore = score * 10,
                difficultyMultiplier = 1.0,
                timeBonus = 0,
                timeTaken = 0,
                correctAnswers = score,
                totalQuestions = maxQuestions
            )
            
            try {
                val response = scoreService.submitScore(token, dto)
                gamificationResult = response?.gamification
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun retry() {
        loadQuestion()
    }

    // Reset quiz to play again
    fun resetQuiz() {
        usedMovieIds.clear()
        score = 0
        questionIndex = 1
        isQuizFinished = false
        gamificationResult = null
        currentQuestion = null
        errorMessage = null
        loadQuestion()
    }
}