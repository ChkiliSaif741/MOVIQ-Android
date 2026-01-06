package tn.esprit.MOVIQ.ModelViews.games

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import tn.esprit.MOVIQ.services.games.ScoreService
import tn.esprit.MOVIQ.services.games.TMDbService
import tn.esprit.MOVIQ.utils.TokenManager
import tn.esprit.MOVIQ.Models.gamification.GamificationGameResult
import tn.esprit.MOVIQ.Models.games.CreateScoreDto
import tn.esprit.MOVIQ.Models.games.VisualQuizQuestion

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
    var questionIndex by mutableIntStateOf(0)
        private set
    var totalRounds by mutableIntStateOf(5)
        private set

    // Settings
    var selectedCategory by mutableStateOf("All")
        private set
    var selectedProducer by mutableStateOf("All")
        private set

    var selectedAnswer by mutableStateOf<String?>(null)
        private set
    var isCorrect by mutableStateOf<Boolean?>(null)
        private set

    var isAnswerSubmitted by mutableStateOf(false)
        private set

    // Track if quiz is finished
    var isQuizFinished by mutableStateOf(false)
        private set

    var showConfetti by mutableStateOf(false)
        private set

    var gamificationResult by mutableStateOf<GamificationGameResult?>(null)
        private set

    // Timer state
    var timeRemaining by mutableIntStateOf(30)
        private set
    private var timerJob: Job? = null

    // Mappings
    private val genreMap = mapOf(
        "Action" to 28, "Comedy" to 35, "Animation" to 16, "Sci-Fi" to 878, "Horror" to 27
    )
    private val producerMap = mapOf(
        "Disney" to 2, "Marvel" to 420, "Pixar" to 3, "Warner Bros" to 174, "Universal" to 33
    )

    fun startQuiz(rounds: Int, category: String, producer: String) {
        totalRounds = rounds
        selectedCategory = category
        selectedProducer = producer
        resetQuiz()
    }

    fun loadQuestion() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            selectedAnswer = null
            isCorrect = null
            isAnswerSubmitted = false
            showConfetti = false

            try {
                val gId = genreMap[selectedCategory]
                val pId = producerMap[selectedProducer]
                
                val question = tmdbService.generateVisualQuizQuestion(
                    excluding = usedMovieIds,
                    genreId = gId,
                    companyId = pId
                )
                if (question != null) {
                    currentQuestion = question
                    usedMovieIds.add(question.correctMovieId)
                    startTimer()
                } else {
                    errorMessage = "Couldn't load quiz. Please check your connection."
                }
            } catch (e: Exception) {
                errorMessage = e.message ?: "An unexpected error occurred"
            }

            isLoading = false
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        timeRemaining = 30
        timerJob = viewModelScope.launch {
            while (timeRemaining > 0 && !isAnswerSubmitted) {
                delay(1000)
                timeRemaining--
            }
            if (timeRemaining <= 0 && !isAnswerSubmitted) {
                selectAnswer("") // Auto-submit as wrong
            }
        }
    }

    fun selectAnswer(answer: String) {
        if (isAnswerSubmitted) return

        timerJob?.cancel()
        selectedAnswer = answer
        val question = currentQuestion ?: return
        isCorrect = answer == question.correctTitle
        isAnswerSubmitted = true

        if (isCorrect == true) {
            val bonus = (timeRemaining.toDouble() / 30.0 * 50).toInt()
            score += 100 + bonus
            showConfetti = true
        }
    }

    fun nextQuestion() {
        if (questionIndex + 1 >= totalRounds) {
            isQuizFinished = true
            submitScore()
            return
        }
        questionIndex++
        loadQuestion()
    }

    fun clearFeedback() {
        showConfetti = false
    }
    
    private fun submitScore() {
        viewModelScope.launch {
            val token = tokenManager.getAccessToken() ?: return@launch
            val userId = tokenManager.getUserId() ?: "unknown"
            
            val dto = CreateScoreDto(
                userId = userId,
                username = "Player",
                gameMode = "visual-quiz",
                totalScore = score,
                difficulty = "NORMAL",
                baseScore = score,
                difficultyMultiplier = 1.0,
                timeBonus = 0, // Bonus already included in score
                timeTaken = 0,
                correctAnswers = totalRounds, // This is just a placeholder in this context
                totalQuestions = totalRounds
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
        questionIndex = 0
        isQuizFinished = false
        gamificationResult = null
        currentQuestion = null
        errorMessage = null
        isAnswerSubmitted = false
        showConfetti = false
        loadQuestion()
    }
}