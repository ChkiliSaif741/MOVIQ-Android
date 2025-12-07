package tn.esprit.MOVIQ.viewmodels.games

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.services.games.EmojiMovieApi
import tn.esprit.MOVIQ.services.games.EmojiPuzzleDto
import tn.esprit.MOVIQ.services.games.ValidationResponseDto
import kotlinx.coroutines.delay
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.services.games.EmojiMovieApi
import tn.esprit.MOVIQ.services.games.EmojiPuzzleDto
import tn.esprit.MOVIQ.services.games.ValidationResponseDto
import tn.esprit.MOVIQ.services.games.ScoreService
import tn.esprit.MOVIQ.Models.games.ScoreSubmission

data class EmojiMovieQuestion(
    val emojis: String,
    val answer: String
)

data class EmojiMovieAnswerResult(
    val question: EmojiMovieQuestion,
    val userAnswer: String,
    val isCorrect: Boolean,
    val score: Int,
    val timeRemaining: Int
)

class EmojiMovieGamePlayViewModel : ViewModel() {

    // User data for score submission (needed by MainActivity)
    var userId: String? = null
    var username: String? = null
    
    // Game settings (needed by UI)
    var selectedDifficulty: String = "Easy"
        private set
    var selectedCategory: String = "All"
        private set

    // Questions & gameplay state
    var questions by mutableStateOf<List<EmojiMovieQuestion>>(emptyList())
        private set

    var questions = mutableListOf<EmojiPuzzleDto>()
        private set

    var currentIndex by mutableStateOf(0)
    var userAnswer by mutableStateOf("")

    var score by mutableStateOf(0)
        private set
    
    // Alias for backward compatibility with UI
    val totalGameScore: Int
        get() = score

    var isLoading by mutableStateOf(true)
        private set

    var isCheckingAnswer by mutableStateOf(false)
        private set

    var isAnswerSubmitted by mutableStateOf(false)

    var lastAnswerCorrect by mutableStateOf<Boolean?>(null)
    var showConfetti by mutableStateOf(false)

    var score by mutableStateOf(0)
    var showSummary by mutableStateOf(false)

    // Timer state
    var timeRemaining by mutableStateOf(30)
        private set
    
    private var timerJob: Job? = null

    init {
        // Don't load questions in init - wait for parameters from MainActivity
    }

    fun loadQuestions(rounds: Int = 5, difficulty: String = "Easy", category: String = "All") {
        // Save settings
        selectedDifficulty = difficulty
        selectedCategory = category
        
        viewModelScope.launch {
            isLoading = true
            
            try {
                println("🔥 Loading questions from backend: rounds=$rounds, difficulty=$difficulty, category=$category")
                
                val response = EmojiMovieApi.generateQuestions(
                    rounds = rounds,
                    difficulty = difficulty,
                    category = category
                )
                
                println("✅ Received ${response.size} questions from backend")
                
                // Convert EmojiPuzzleDto to EmojiMovieQuestion
                questions = response.map { dto ->
                    EmojiMovieQuestion(
                        emojis = dto.emojis,
                        answer = dto.answer
                    )
                }
                
                // Reset game state
                currentIndex = 0
                userAnswer = ""
                score = 0
                isAnswerSubmitted = false
                isCheckingAnswer = false
                lastAnswerCorrect = null
                showSummary = false
                showConfetti = false
                results = emptyList()
                
                // Start timer for first question
                startTimer()
                
            } catch (e: Exception) {
                println("❌ Error loading questions: ${e.message}")
                e.printStackTrace()
                
                // Fallback to sample questions if API fails
                questions = listOf(
                    EmojiMovieQuestion("🦁👑🌍🎵", "The Lion King"),
                    EmojiMovieQuestion("🚢💔🌊❄️", "Titanic"),
                    EmojiMovieQuestion("🧙‍♂️💍🗻🔥", "The Lord of the Rings"),
                    EmojiMovieQuestion("🕷️🕸️🏙️🦸", "Spider-Man"),
                    EmojiMovieQuestion("👽🚲🌕🌟", "E.T.")
                )
                currentIndex = 0
                userAnswer = ""
                score = 0
                isAnswerSubmitted = false
                isCheckingAnswer = false
                lastAnswerCorrect = null
                showSummary = false
                showConfetti = false
                results = emptyList()
                
                startTimer()
            } finally {
                isLoading = false
            }
        }
    }
    
    private fun startTimer() {
        timerJob?.cancel()
        timeRemaining = 30
        
        timerJob = viewModelScope.launch {
            while (timeRemaining > 0 && !isAnswerSubmitted && !isCheckingAnswer) {
                delay(1000)
                timeRemaining--
            }
            
            // Auto-submit when time runs out
            if (timeRemaining == 0 && !isAnswerSubmitted && !isCheckingAnswer) {
                submitAnswer()
            }
        }
    }

    fun updateUserAnswer(input: String) {
        userAnswer = input
    }

    // ------------------------------------
    // VALIDATE USER ANSWER
    // ------------------------------------
    fun submitAnswer() {
        if (userAnswer.isBlank() || isAnswerSubmitted || isCheckingAnswer) return

        viewModelScope.launch {
            isCheckingAnswer = true
            
            // Stop timer while checking
            timerJob?.cancel()
            
            val question = questions[currentIndex]
            var correct = false
            
            try {
                // If answer is blank (e.g. timeout), it's wrong
                if (userAnswer.isBlank()) {
                    correct = false
                } else {
                    // 1. Try simple local normalization first for speed
                    if (normalize(userAnswer) == normalize(question.answer)) {
                        correct = true
                    } else {
                        // 2. If no exact match, use AI verification
                        println("🤔 verifying with AI: '${userAnswer}' vs '${question.answer}'")
                        val validation = EmojiMovieApi.validateAnswer(userAnswer, question.answer)
                        correct = validation.correct
                        println("🤖 AI said: correct=$correct (similarity=${validation.similarity})")
                    }
                }
            } catch (e: Exception) {
                println("❌ Error validating answer: ${e.message}")
                // Fallback to local check
                correct = normalize(userAnswer) == normalize(question.answer)
            }
            
            var questionScore = 0

            if (correct) {
                questionScore = calculateQuestionScore()
                score += questionScore
                lastAnswerCorrect = true
                triggerConfetti()
            } else {
                lastAnswerCorrect = false
            }

            // Save for summary
            results = results + EmojiMovieAnswerResult(
                question = question,
                userAnswer = userAnswer,
                isCorrect = correct,
                score = questionScore,
                timeRemaining = timeRemaining
            )

            isAnswerSubmitted = true
            isCheckingAnswer = false
        }
    }



    fun nextRound(totalRounds: Int) {
        timerJob?.cancel()
        
        if (currentIndex + 1 >= totalRounds) {
            submitFinalScore()
            showSummary = true
        } else {
            currentIndex++
            userAnswer = ""
            isAnswerSubmitted = false
            lastAnswerCorrect = null
            
            // Start timer for next question
            startTimer()
        }
    }

    private fun submitFinalScore() {
        if (userId == null) return
        
        viewModelScope.launch {
            try {
                val correctCount = results.count { it.isCorrect }
                val totalTimeTaken = results.sumOf { 30 - it.timeRemaining }
                val totalTimeBonus = results.sumOf { 
                    val timeRatio = it.timeRemaining.toDouble() / 30.0
                    (50.0 * timeRatio).toInt()
                }
                
                val difficultyMultiplier = when (selectedDifficulty) {
                    "Easy" -> 1.0
                    "Medium" -> 1.5
                    "Hard" -> 2.0
                    "Expert" -> 2.5
                    else -> 1.0
                }
                
                val submission = ScoreSubmission(
                    userId = userId!!,
                    username = username ?: "Player",
                    gameMode = "emoji-movie",
                    totalScore = score,
                    difficulty = selectedDifficulty,
                    baseScore = correctCount * 100, // 100 base points per correct answer
                    difficultyMultiplier = difficultyMultiplier,
                    timeBonus = totalTimeBonus,
                    timeTaken = totalTimeTaken.toDouble(),
                    correctAnswers = correctCount,
                    totalQuestions = questions.size
                )
                
                println("🚀 Submitting score for $userId: $score points")
                val service = ScoreService()
                service.submitEmojiScore(submission)
                
            } catch (e: Exception) {
                e.printStackTrace()
                println("❌ Error in submitFinalScore: ${e.message}")
            }
        }
    }

    fun restart(totalRounds: Int, difficulty: String = "Easy", category: String = "All") {
        loadQuestions(totalRounds, difficulty, category)
        showSummary = false
    }

    private fun calculateQuestionScore(): Int {
        val difficultyMultiplier = when (selectedDifficulty) {
            "Easy" -> 1.0
            "Medium" -> 1.5
            "Hard" -> 2.0
            "Expert" -> 2.5
            else -> 1.0
        }
        
        // Base Points: 100 points per correct answer
        val baseScore = 100.0
        
        // Time Bonus: Up to 50 bonus points based on answer speed
        // Formula: 50 * (TimeRemaining / TotalTime 30s)
        val timeRatio = timeRemaining.toDouble() / 30.0
        val timeBonus = 50.0 * timeRatio
        
        val total = (baseScore * difficultyMultiplier) + timeBonus
        return total.toInt()
    }
}

data class EmojiMovieAnswerResult(
    val question: EmojiPuzzleDto,
    val userAnswer: String,
    val isCorrect: Boolean
)
