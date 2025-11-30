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

class EmojiMovieGamePlayViewModel : ViewModel() {

    var selectedDifficulty: String = "Easy"
    var selectedCategory: String = "All"

    var questions = mutableListOf<EmojiPuzzleDto>()
        private set

    var currentIndex by mutableStateOf(0)
    var userAnswer by mutableStateOf("")

    var isLoading by mutableStateOf(false)

    // NEW — avoids the “wrong answer flash”
    var isCheckingAnswer by mutableStateOf(false)
    var isAnswerSubmitted by mutableStateOf(false)

    var lastAnswerCorrect by mutableStateOf<Boolean?>(null)
    var showConfetti by mutableStateOf(false)

    var score by mutableStateOf(0)
    var showSummary by mutableStateOf(false)

    var results = mutableListOf<EmojiMovieAnswerResult>()


    // ------------------------------------
    // LOAD QUESTIONS FROM BACKEND
    // ------------------------------------
    fun loadQuestions(rounds: Int, difficulty: String, category: String) {
        println("🔥 loadQuestions CALLED — rounds=$rounds, diff=$difficulty, cat=$category")

        // Save for replay
        selectedDifficulty = difficulty
        selectedCategory = category

        viewModelScope.launch {
            isLoading = true
            try {
                val response = EmojiMovieApi.generateQuestions(
                    rounds = rounds,
                    difficulty = difficulty,
                    category = category
                )

                println("🔥 API RESPONSE RECEIVED — size=${response.size}")
                println("🔥 API RAW DATA = $response")

                questions = response.toMutableList()

                // ✅ FULL RESET OF GAME STATE
                currentIndex = 0
                userAnswer = ""
                score = 0
                results.clear()

                showSummary = false
                isAnswerSubmitted = false
                lastAnswerCorrect = null
                showConfetti = false
                isCheckingAnswer = false

            } catch (e: Exception) {
                println("❌ ERROR in loadQuestions: ${e.message}")
                e.printStackTrace()
            }
            isLoading = false
        }
    }



    // ------------------------------------
    // VALIDATE USER ANSWER
    // ------------------------------------
    fun submitAnswer() {
        println("🔥 SUBMIT CLICKED — userAnswer=$userAnswer, index=$currentIndex")

        if (userAnswer.isBlank()) {
            println("⚠️ Blank answer ignored")
            return
        }
        if (isCheckingAnswer || isAnswerSubmitted) {
            println("⌛ Already checking / already submitted")
            return
        }

        val current = questions.getOrNull(currentIndex) ?: run {
            println("❌ No question for index $currentIndex")
            return
        }

        viewModelScope.launch {
            isCheckingAnswer = true

            try {
                val response: ValidationResponseDto =
                    EmojiMovieApi.validateAnswer(userAnswer, current.answer)

                val isCorrect = response.similarity >= 0.8 || response.correct
                lastAnswerCorrect = isCorrect

                if (isCorrect) score++

                results.add(
                    EmojiMovieAnswerResult(
                        question = current,
                        userAnswer = userAnswer,
                        isCorrect = isCorrect
                    )
                )

                if (isCorrect) {
                    showConfetti = true
                    delay(1200)
                    showConfetti = false
                }

                // ✅ feedback only after API finishes
                isAnswerSubmitted = true

            } catch (e: Exception) {
                println("❌ API ERROR: ${e.message}")
                e.printStackTrace()
            } finally {
                isCheckingAnswer = false
            }
        }
    }



    fun nextRound(total: Int) {
        if (currentIndex + 1 >= total) {
            showSummary = true
        } else {
            currentIndex++
            userAnswer = ""
            isAnswerSubmitted = false
            lastAnswerCorrect = null
        }
    }

    fun updateUserAnswer(text: String) {
        userAnswer = text
    }

    fun clearConfetti() {
        showConfetti = false
    }
}

data class EmojiMovieAnswerResult(
    val question: EmojiPuzzleDto,
    val userAnswer: String,
    val isCorrect: Boolean
)
