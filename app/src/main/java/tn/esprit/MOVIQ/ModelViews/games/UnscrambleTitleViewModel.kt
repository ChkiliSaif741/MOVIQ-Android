package tn.esprit.MOVIQ.ModelViews.games

import android.util.Log
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import tn.esprit.MOVIQ.services.games.UnscrambleTitleApi
import tn.esprit.MOVIQ.services.games.UnscrambleQuestion

class UnscrambleTitleViewModel : ViewModel() {

    var questions by mutableStateOf<List<UnscrambleQuestion>>(emptyList())
    var currentIndex by mutableStateOf(0)
    var userAnswer by mutableStateOf("")
    var score by mutableStateOf(0)
    var isLoading by mutableStateOf(false)
    var gameFinished by mutableStateOf(false)
    var feedbackMessage by mutableStateOf<String?>(null)

    val currentQuestion: UnscrambleQuestion?
        get() = questions.getOrNull(currentIndex)

    val totalQuestions: Int
        get() = questions.size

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
                    userAnswer = ""
                    score = 0
                    gameFinished = false
                    feedbackMessage = null
                    isLoading = false
                }
            } catch (e: Exception) {
                Log.e("UnscrambleVM", "Error loading questions", e)
                withContext(Dispatchers.Main) {
                    isLoading = false
                }
            }
        }
    }

    fun updateAnswer(text: String) {
        userAnswer = text
    }

    fun submitAnswer() {
        viewModelScope.launch(Dispatchers.IO) {
            val question = currentQuestion ?: return@launch
            
            try {
                val result = UnscrambleTitleApi.validateAnswer(userAnswer, question.correctTitle)
                
                withContext(Dispatchers.Main) {
                    if (result.correct) {
                        score += 300
                        feedbackMessage = "Correct! ${question.correctTitle}"
                        // Wait a bit then go next? Or manual next?
                        // For simplicity, let's just show feedback and user clicks next
                    } else {
                        feedbackMessage = "Incorrect. It was ${question.correctTitle}"
                    }
                }
            } catch (e: Exception) {
                Log.e("UnscrambleVM", "Error validating answer", e)
            }
        }
    }

    fun nextQuestion() {
        if (currentIndex < totalQuestions - 1) {
            currentIndex++
            userAnswer = ""
            feedbackMessage = null
        } else {
            gameFinished = true
        }
    }
}
