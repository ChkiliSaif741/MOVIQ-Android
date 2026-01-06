package tn.esprit.MOVIQ.ModelViews.games

import android.util.Log
import androidx.compose.runtime.*
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import tn.esprit.MOVIQ.services.games.UnscrambleTitleApi
import tn.esprit.MOVIQ.services.games.UnscrambleQuestion
import tn.esprit.MOVIQ.utils.TokenManager

data class LetterTile(
    val letter: String,
    val originalIndex: Int,
    val isUsed: Boolean = false
)

class UnscrambleTitleViewModel(application: Application) : AndroidViewModel(application) {

    var questions by mutableStateOf<List<UnscrambleQuestion>>(emptyList())
    var currentIndex by mutableStateOf(0)
    var score by mutableStateOf(0)
    var isLoading by mutableStateOf(false)
    var gameFinished by mutableStateOf(false)
    var feedbackMessage by mutableStateOf<String?>(null)
    var isCorrect by mutableStateOf(false)

    // Tile-based state
    var availableLetters by mutableStateOf<List<LetterTile>>(emptyList())
    var answerSlots by mutableStateOf<List<String?>>(emptyList())
    var selectedTileIndices by mutableStateOf<Set<Int>>(emptySet())

    val currentQuestion: UnscrambleQuestion?
        get() = questions.getOrNull(currentIndex)

    val totalQuestions: Int
        get() = questions.size

    val isAnswerComplete: Boolean
        get() = answerSlots.all { it != null }

    val currentAnswer: String
        get() = answerSlots.joinToString("") { it ?: "" }.replace(" ", "")

    fun loadQuestions(difficulty: String = "medium") {
        viewModelScope.launch(Dispatchers.IO) {
            isLoading = true
            try {
                val fetchedQuestions = UnscrambleTitleApi.generateQuestions(
                    rounds = 5,
                    difficulty = difficulty
                )
                withContext(Dispatchers.Main) {
                    questions = fetchedQuestions
                    currentIndex = 0
                    score = 0
                    gameFinished = false
                    feedbackMessage = null
                    isCorrect = false
                    isLoading = false
                    
                    // Initialize tiles for first question
                    initializeTilesForCurrentQuestion()
                }
            } catch (e: Exception) {
                Log.e("UnscrambleVM", "Error loading questions", e)
                withContext(Dispatchers.Main) {
                    isLoading = false
                }
            }
        }
    }

    private fun initializeTilesForCurrentQuestion() {
        val question = currentQuestion ?: return
        
        // Create letter tiles from available letters
        availableLetters = question.availableLetters.mapIndexed { index, letter ->
            LetterTile(letter, index, false)
        }
        
        // Create answer slots including space markers for multi-word titles
        val slots = mutableListOf<String?>()
        question.correctTitle.forEach { char ->
            if (char == ' ') {
                slots.add(" ") // Space marker (non-editable)
            } else {
                slots.add(null) // Empty slot for letter
            }
        }
        answerSlots = slots
        
        selectedTileIndices = emptySet()
    }

    fun selectLetter(tileIndex: Int) {
        if (tileIndex !in selectedTileIndices) {
            // Find the next empty slot (skip space markers)
            val nextEmptySlotIndex = answerSlots.indexOfFirst { it == null }
            
            if (nextEmptySlotIndex != -1) {
                // Add letter to the slot
                answerSlots = answerSlots.toMutableList().apply {
                    this[nextEmptySlotIndex] = availableLetters[tileIndex].letter
                }
                
                // Mark tile as used
                availableLetters = availableLetters.toMutableList().apply {
                    this[tileIndex] = this[tileIndex].copy(isUsed = true)
                }
                
                selectedTileIndices = selectedTileIndices + tileIndex
            }
        }
    }

    fun removeLetter(slotIndex: Int) {
        val letter = answerSlots[slotIndex]
        // Don't allow removing space markers
        if (letter == null || letter == " ") return
        
        // Find the tile index that was used for this slot
        val tileIndex = availableLetters.indexOfFirst { 
            it.letter == letter && it.isUsed && it.originalIndex in selectedTileIndices
        }
        
        if (tileIndex != -1) {
            // Remove letter from slot and shift remaining letters left (skipping spaces)
            answerSlots = answerSlots.toMutableList().apply {
                this[slotIndex] = null
                // Shift letters left, preserving space markers
                var writeIndex = slotIndex
                for (readIndex in (slotIndex + 1) until size) {
                    if (this[readIndex] != " " && this[readIndex] != null) {
                        // Find next empty slot
                        while (writeIndex < size && this[writeIndex] != null) {
                            writeIndex++
                        }
                        if (writeIndex < size) {
                            this[writeIndex] = this[readIndex]
                            this[readIndex] = null
                        }
                    }
                }
            }
            
            // Mark tile as available again
            availableLetters = availableLetters.toMutableList().apply {
                this[tileIndex] = this[tileIndex].copy(isUsed = false)
            }
            
            selectedTileIndices = selectedTileIndices - availableLetters[tileIndex].originalIndex
        }
    }

    fun clearAnswer() {
        answerSlots = answerSlots.map { if (it == " ") " " else null }
        availableLetters = availableLetters.map { it.copy(isUsed = false) }
        selectedTileIndices = emptySet()
    }

    fun submitAnswer() {
        viewModelScope.launch(Dispatchers.IO) {
            val question = currentQuestion ?: return@launch
            val answer = currentAnswer
            
            try {
                val result = UnscrambleTitleApi.validateAnswer(answer, question.correctTitle)
                
                withContext(Dispatchers.Main) {
                    isCorrect = result.correct
                    if (result.correct) {
                        score += 300
                        feedbackMessage = "Correct! ${question.correctTitle}"
                    } else {
                        feedbackMessage = "Incorrect. It was ${question.correctTitle}"
                    }
                }
            } catch (e: Exception) {
                Log.e("UnscrambleVM", "Error validating answer", e)
            }
        }
    }

    // Gamification & Scoring
    var gamificationResult by mutableStateOf<tn.esprit.MOVIQ.Models.gamification.GamificationGameResult?>(null)
        private set
    
    // Dependencies to be injected or set from UI
    var userId: String? = null
    var username: String? = null

    // Helper for submission
    fun submitFinalScore() {
        if (userId == null) return

        viewModelScope.launch {
            try {
                // Calculate score based on correct answers
                // Assuming simple scoring for now as game logic tracks total score
                
                val submission = tn.esprit.MOVIQ.Models.games.ScoreSubmission(
                    userId = userId!!,
                    username = username ?: "Player",
                    gameMode = "unscramble-title",
                    totalScore = score,
                    difficulty = "Medium", // Or track actual difficulty
                    baseScore = score,
                    difficultyMultiplier = 1.0,
                    timeBonus = 0,
                    timeTaken = 0.0, // Track time if possible
                    correctAnswers = score / 300, // Approx based on 300 pts per question
                    totalQuestions = questions.size
                )

                println("🚀 Submitting Unscramble score for $userId: $score points")
                println("🚀 Submitting Unscramble score for $userId: $score points")
                val service = tn.esprit.MOVIQ.services.games.ScoreService()
                
                // Get token from TokenManager
                val tokenManager = TokenManager(getApplication())
                val token = tokenManager.getAccessToken()
                
                val response = service.submitEmojiScore(submission, token) // Reuse generic submission or ensure proper endpoint

                if (response != null) {
                    println("✅ Unscramble Score submitted successfully")
                    gamificationResult = response.gamification
                }

            } catch (e: Exception) {
                e.printStackTrace()
                println("❌ Error in submitFinalScore: ${e.message}")
            }
        }
    }

    fun nextQuestion() {
        if (currentIndex < totalQuestions - 1) {
            currentIndex++
            feedbackMessage = null
            isCorrect = false
            initializeTilesForCurrentQuestion()
        } else {
            gameFinished = true
            submitFinalScore()
        }
    }

    fun restartGame() {
        loadQuestions()
        gamificationResult = null
    }
}
