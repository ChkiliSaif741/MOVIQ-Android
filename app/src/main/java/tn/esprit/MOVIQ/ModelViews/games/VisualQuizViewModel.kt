package tn.esprit.MOVIQ.ModelViews.visual

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.Models.visual.VisualQuizQuestion
import tn.esprit.MOVIQ.services.games.TMDbService

class VisualQuizViewModel : ViewModel() {

    private val service = TMDbService()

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

    fun loadQuestion() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            selectedAnswer = null
            isCorrect = null

            try {
                val question = service.generateVisualQuizQuestion(usedMovieIds)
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
            return
        }
        questionIndex++
        loadQuestion()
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
        currentQuestion = null
        errorMessage = null
        loadQuestion()
    }
}