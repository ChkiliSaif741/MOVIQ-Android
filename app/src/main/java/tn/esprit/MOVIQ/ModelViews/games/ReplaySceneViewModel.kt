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
                    }
                }
            } catch (e: Exception) {
                Log.e("ReplaySceneVM", "Error validating answer", e)
            }
        }
    }
    fun restartGame() {
        loadQuestions()
    }
}
