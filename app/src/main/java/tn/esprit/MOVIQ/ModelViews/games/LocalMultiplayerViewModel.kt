package tn.esprit.MOVIQ.viewmodels.games

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.services.games.EmojiMovieApi
import tn.esprit.MOVIQ.services.games.EmojiPuzzleDto
import tn.esprit.MOVIQ.services.games.ValidationResponseDto

class LocalMultiplayerViewModel : ViewModel() {

    // ---------------------------------------------------------
    // 👥 PLAYERS
    // ---------------------------------------------------------
    var players = mutableStateListOf<String>()
        private set

    var playerError by mutableStateOf<String?>(null)

    fun addPlayer(name: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) {
            playerError = "Name cannot be empty"
            return
        }

        if (players.any { it.equals(trimmed, ignoreCase = true) }) {
            playerError = "This name already exists"
            return
        }

        players.add(trimmed)
        playerError = null
    }

    fun removePlayer(name: String) {
        players.remove(name)
    }

    fun clearPlayers() {
        players.clear()
        playerError = null
    }

    // ---------------------------------------------------------
    // 🧩 SETTINGS
    // ---------------------------------------------------------
    val roundsOptions = listOf(5, 10, 15, 20)
    var selectedRounds by mutableStateOf(5)

    val difficulties = listOf("Easy", "Medium", "Hard")
    var selectedDifficulty by mutableStateOf("Easy")

    val categories = listOf("All", "Action", "Comedy", "Animation", "Sci-Fi", "Horror")
    var selectedCategory by mutableStateOf("All")

    // ---------------------------------------------------------
    // 🎮 GAME STATE
    // ---------------------------------------------------------
    var questions by mutableStateOf<List<EmojiPuzzleDto>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
    var isSubmitting by mutableStateOf(false)

    var currentRoundIndex by mutableStateOf(0)
    var currentPlayerIndex by mutableStateOf(0)

    var userAnswer by mutableStateOf("")
    var showSummary by mutableStateOf(false)

    var scores by mutableStateOf<Map<String, Int>>(emptyMap())
    var history by mutableStateOf<List<LocalAnswerResult>>(emptyList())

    // ---------------------------------------------------------
    // 🚀 START GAME
    // ---------------------------------------------------------
    fun startLocalGame() {
        if (players.isEmpty() || selectedRounds <= 0) return

        println("🔥 VM → startLocalGame()")
        println("🔧 Settings: rounds=$selectedRounds, diff=$selectedDifficulty, cat=$selectedCategory")

        viewModelScope.launch {
            isLoading = true
            showSummary = false
            currentRoundIndex = 0
            currentPlayerIndex = 0
            userAnswer = ""
            history = emptyList()
            scores = players.associateWith { 0 }

            try {
                val generated = EmojiMovieApi.generateQuestions(
                    rounds = selectedRounds,
                    difficulty = selectedDifficulty,
                    category = selectedCategory
                )

                println("🧩 QUESTIONS RECEIVED: ${generated.size}")
                generated.forEachIndexed { i, q ->
                    println("  → [$i] ${q.emojis} = ${q.answer}")
                }

                questions = generated
            } catch (e: Exception) {
                e.printStackTrace()
                questions = emptyList()
            }

            isLoading = false
        }
    }

    // ---------------------------------------------------------
    // ✅ SUBMIT ANSWER → NEXT PLAYER / NEXT ROUND
    // ---------------------------------------------------------
    fun submitAnswerAndNext() {
        val question = questions.getOrNull(currentRoundIndex) ?: return
        val player = players.getOrNull(currentPlayerIndex) ?: return
        val answer = userAnswer.trim()

        println("🚀 SUBMIT → player=$player, answer=$answer")

        viewModelScope.launch {
            isSubmitting = true

            try {
                val isCorrect =
                    if (answer.isNotEmpty()) {
                        val response: ValidationResponseDto =
                            EmojiMovieApi.validateAnswer(answer, question.answer)

                        println("🔎 Validation → similarity=${response.similarity}, correct=${response.correct}")

                        response.similarity >= 0.75
                    } else false

                // Save history
                history = history + LocalAnswerResult(
                    playerName = player,
                    roundIndex = currentRoundIndex,
                    question = question,
                    userAnswer = answer,
                    isCorrect = isCorrect
                )

                // Update score
                if (isCorrect) {
                    val updated = scores.toMutableMap()
                    updated[player] = (updated[player] ?: 0) + 1
                    scores = updated
                }

                userAnswer = ""
                advanceTurn()

            } catch (e: Exception) {
                e.printStackTrace()

                history = history + LocalAnswerResult(
                    playerName = player,
                    roundIndex = currentRoundIndex,
                    question = question,
                    userAnswer = answer,
                    isCorrect = false
                )

                userAnswer = ""
                advanceTurn()
            }

            isSubmitting = false
        }
    }

    // ---------------------------------------------------------
    // 🔁 TURN LOGIC
    // ---------------------------------------------------------
    private fun advanceTurn() {
        if (currentPlayerIndex < players.lastIndex) {
            currentPlayerIndex++
        } else {
            if (currentRoundIndex < selectedRounds - 1) {
                currentRoundIndex++
                currentPlayerIndex = 0
            } else {
                println("🏁 Game finished — showing summary")
                showSummary = true
            }
        }
    }

    // ---------------------------------------------------------
    // 🧹 RESET ONLY GAME (keep players & settings)
    // ---------------------------------------------------------
    fun resetGameState() {
        questions = emptyList()
        isLoading = false
        isSubmitting = false
        currentRoundIndex = 0
        currentPlayerIndex = 0
        userAnswer = ""
        showSummary = false
        scores = emptyMap()
        history = emptyList()
    }
}

data class LocalAnswerResult(
    val playerName: String,
    val roundIndex: Int,
    val question: EmojiPuzzleDto,
    val userAnswer: String,
    val isCorrect: Boolean
)
