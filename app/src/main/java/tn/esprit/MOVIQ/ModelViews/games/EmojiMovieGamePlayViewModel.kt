package tn.esprit.MOVIQ.viewmodels.games

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

data class EmojiMovieQuestion(
    val emojis: String,
    val answer: String
)

data class EmojiMovieAnswerResult(
    val question: EmojiMovieQuestion,
    val userAnswer: String,
    val isCorrect: Boolean
)

class EmojiMovieGamePlayViewModel : ViewModel() {

    // Questions & gameplay state
    var questions by mutableStateOf<List<EmojiMovieQuestion>>(emptyList())
        private set

    var currentIndex by mutableStateOf(0)
        private set

    var userAnswer by mutableStateOf("")
        private set

    var score by mutableStateOf(0)
        private set

    var isLoading by mutableStateOf(true)
        private set

    var isAnswerSubmitted by mutableStateOf(false)
        private set

    var lastAnswerCorrect by mutableStateOf<Boolean?>(null)
        private set

    var showSummary by mutableStateOf(false)
        private set

    var showConfetti by mutableStateOf(false)
        private set

    var results by mutableStateOf<List<EmojiMovieAnswerResult>>(emptyList())
        private set

    init {
        loadQuestions()
    }

    fun loadQuestions() {
        isLoading = true

        val sample = listOf(
            EmojiMovieQuestion("🦁👑", "The Lion King"),
            EmojiMovieQuestion("🚢💔🌊", "Titanic"),
            EmojiMovieQuestion("🧙‍♂️💍", "The Lord of the Rings"),
            EmojiMovieQuestion("🕷️🧑‍⚕️", "Spider-Man"),
            EmojiMovieQuestion("👽🚲🌕", "E.T."),
            EmojiMovieQuestion("🤖🚀", "Wall-E"),
            EmojiMovieQuestion("👦🐉", "How to Train Your Dragon"),
            EmojiMovieQuestion("🧛‍♂️🩸", "Dracula")
        )

        questions = sample
        currentIndex = 0
        userAnswer = ""
        score = 0
        isAnswerSubmitted = false
        lastAnswerCorrect = null
        showSummary = false
        showConfetti = false
        results = emptyList()

        isLoading = false
    }

    fun updateUserAnswer(input: String) {
        userAnswer = input
    }

    fun submitAnswer() {
        if (userAnswer.isBlank() || isAnswerSubmitted) return

        val question = questions[currentIndex]
        val correct = normalize(userAnswer) == normalize(question.answer)

        if (correct) {
            score += 1
            lastAnswerCorrect = true
            triggerConfetti()
        } else {
            lastAnswerCorrect = false
        }

        // Save for summary
        results = results + EmojiMovieAnswerResult(
            question = question,
            userAnswer = userAnswer,
            isCorrect = correct
        )

        isAnswerSubmitted = true
    }

    private fun normalize(v: String) = v.trim().lowercase()

    private fun triggerConfetti() {
        showConfetti = true
    }

    fun clearConfetti() {
        showConfetti = false
    }

    fun nextRound(totalRounds: Int) {
        if (currentIndex + 1 >= totalRounds) {
            showSummary = true
        } else {
            currentIndex++
            userAnswer = ""
            isAnswerSubmitted = false
            lastAnswerCorrect = null
        }
    }

    fun restart(totalRounds: Int) {
        loadQuestions()
        showSummary = false
    }
}
