package tn.esprit.MOVIQ.viewmodels.games

import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.services.games.EmojiMovieApi
import tn.esprit.MOVIQ.services.games.EmojiPuzzleDto
import tn.esprit.MOVIQ.services.games.ValidationResponseDto
import tn.esprit.MOVIQ.services.games.NineGuessApi
import tn.esprit.MOVIQ.services.games.NineGuessQuestion
import java.util.UUID

// ---------------------------------------------------------
// 👥 TEAM / GROUP MODEL
// ---------------------------------------------------------
data class PlayerGroup(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val members: MutableList<String>,
    val color: Color
)

class LocalMultiplayerViewModel : ViewModel() {

    // ---------------------------------------------------------
    // 👥 TEAMS (GROUPS)
    // ---------------------------------------------------------
    var groups = mutableStateListOf<PlayerGroup>()
        private set

    var groupError by mutableStateOf<String?>(null)
    var currentEditingGroup by mutableStateOf<PlayerGroup?>(null) // For UI creating a new group

    // Predefined color palette for groups (matching iOS)
    private val colorPalette = listOf(
        Color(0xFF64C2f3), // Sky Blue
        Color(0xFFFF9966), // Coral
        Color(0xFF99E699), // Mint Green
        Color(0xFFF2C466), // Gold
        Color(0xFFD98CD9), // Lavender
        Color(0xFF66D9D9), // Turquoise
        Color(0xFFFFB3B3), // Pink
        Color(0xFFB3D966)  // Lime
    )

    fun createGroup(name: String): Boolean {
        val trimmed = name.trim()
        
        if (trimmed.isEmpty()) {
            groupError = "Group name cannot be empty"
            return false
        }
        
        if (groups.size >= 4) {
            groupError = "Maximum 4 teams allowed"
            return false
        }
        
        if (groups.any { it.name.equals(trimmed, ignoreCase = true) }) {
            groupError = "This group name already exists"
            return false
        }
        
        val color = colorPalette[groups.size % colorPalette.size]
        val newGroup = PlayerGroup(name = trimmed, members = mutableListOf(), color = color)
        currentEditingGroup = newGroup
        groupError = null
        return true
    }
    
    fun addMemberToCurrentGroup(name: String) {
        val group = currentEditingGroup ?: return
        val trimmed = name.trim()
        
        if (trimmed.isEmpty()) {
            groupError = "Member name cannot be empty"
            return
        }
        
        if (group.members.any { it.equals(trimmed, ignoreCase = true) }) {
            groupError = "This member already exists in the group"
            return
        }
        
        if (group.members.size >= 4) {
            groupError = "Maximum 4 members per group"
            return
        }
        
        // We need to create a new object to trigger recomposition if we were observing the list directly,
        // but here we are modifying a property of a state object. 
        // Better to update the list in place if possible, but for editing logic:
        group.members.add(trimmed)
        groupError = null
    }
    
    fun finishEditingGroup() {
        val group = currentEditingGroup ?: return
        
        if (group.members.isEmpty()) {
            groupError = "Group must have at least 1 member"
            return
        }
        
        groups.add(group)
        currentEditingGroup = null
        groupError = null
    }
    
    fun cancelEditingGroup() {
        currentEditingGroup = null
        groupError = null
    }

    fun removeGroup(group: PlayerGroup) {
        groups.remove(group)
    }

    fun clearGroups() {
        groups.clear()
        currentEditingGroup = null
        groupError = null
    }
    
    // Helper to get raw players list if needed (for compatibility or simple lists)
    val allPlayers: List<String>
        get() = groups.flatMap { it.members }

    // ---------------------------------------------------------
    // 🧩 SETTINGS
    // ---------------------------------------------------------
    val roundsOptions = listOf(5, 10, 15, 20)
    var selectedRounds by mutableStateOf(5)

    val difficulties = listOf("Easy", "Medium", "Hard")
    var selectedDifficulty by mutableStateOf("Easy")

    val categories = listOf("All", "Action", "Comedy", "Animation", "Sci-Fi", "Horror")
    var selectedCategory by mutableStateOf("All")
    
    // Game selection
    val availableGames = listOf("Emoji Movie Game", "Nine Guesses")
    var selectedGame by mutableStateOf("Emoji Movie Game")
    
    // Nine Guess categories
    val nineGuessCategories = listOf("general", "actors", "directors", "movies", "characters")
    var selectedNineGuessCategory by mutableStateOf("general")

    // ---------------------------------------------------------
    // 🎮 GAME STATE
    // ---------------------------------------------------------
    var questions by mutableStateOf<List<EmojiPuzzleDto>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
    var isSubmitting by mutableStateOf(false)

    var currentRoundIndex by mutableStateOf(0)
    var currentPlayerIndex by mutableStateOf(0) // Now tracks current GROUP index

    var userAnswer by mutableStateOf("")
    var showSummary by mutableStateOf(false)

    var scores by mutableStateOf<Map<String, Int>>(emptyMap()) // Key is Group Name
    var history by mutableStateOf<List<LocalAnswerResult>>(emptyList())
    
    // Nine Guess specific state
    var nineGuessQuestions by mutableStateOf<List<NineGuessQuestion>>(emptyList())
        private set
    
    // Helper to get the correct question for the current turn (handling round * team rotation)
    val currentNineGuessQuestion: NineGuessQuestion?
        get() {
            if (groups.isEmpty()) return null
            val index = (currentRoundIndex * groups.size) + currentPlayerIndex
            return nineGuessQuestions.getOrNull(index)
        }

    // ---------------------------------------------------------
    // 🚀 START GAME
    // ---------------------------------------------------------
    fun startLocalGame() {
        if (groups.isEmpty() || selectedRounds <= 0) return

        println("🔥 VM → startLocalGame()")
        println("🔧 Settings: rounds=$selectedRounds, diff=$selectedDifficulty, cat=$selectedCategory")
        println("👥 Groups: ${groups.joinToString { "${it.name} (${it.members.size})" }}")

        viewModelScope.launch {
            isLoading = true
            showSummary = false
            currentRoundIndex = 0
            currentPlayerIndex = 0
            userAnswer = ""
            history = emptyList()
            scores = groups.associate { it.name to 0 }

            try {
                if (selectedGame == "Nine Guesses") {
                    // Load Nine Guess questions
                    // Total questions needed = Rounds * Teams
                    val totalQuestionsNeeded = selectedRounds * groups.size
                    
                    val generated = NineGuessApi.generateQuestions(
                        rounds = totalQuestionsNeeded,
                        difficulty = selectedDifficulty.lowercase(),
                        category = selectedNineGuessCategory
                    )
                    
                    println("🧩 NINE GUESS QUESTIONS RECEIVED: ${generated.size}")
                    
                    nineGuessQuestions = generated
                } else {
                    // Load Emoji Movie questions
                    val generated = EmojiMovieApi.generateQuestions(
                        rounds = selectedRounds,
                        difficulty = selectedDifficulty,
                        category = selectedCategory
                    )

                    println("🧩 QUESTIONS RECEIVED: ${generated.size}")
                    
                    questions = generated
                }
            } catch (e: Exception) {
                e.printStackTrace()
                questions = emptyList()
                nineGuessQuestions = emptyList()
            }

            isLoading = false
        }
    }

    // ---------------------------------------------------------
    // ✅ SUBMIT ANSWER → NEXT TEAM / NEXT ROUND
    // ---------------------------------------------------------
    fun submitAnswerAndNext() {
        val question = questions.getOrNull(currentRoundIndex) ?: return
        val group = groups.getOrNull(currentPlayerIndex) ?: return
        val answer = userAnswer.trim()

        println("🚀 SUBMIT → group=${group.name}, answer=$answer")

        viewModelScope.launch {
            isSubmitting = true

            try {
                val isCorrect =
                    if (answer.isNotEmpty()) {
                        val response: ValidationResponseDto =
                            EmojiMovieApi.validateAnswer(answer, question.answer)

                        // 🎯 IMPROVED ACCURACY: Trust backend 'correct' flag OR high similarity
                        response.correct || response.similarity >= 0.75
                    } else false

                // Save history
                history = history + LocalAnswerResult(
                    groupName = group.name,
                    roundIndex = currentRoundIndex,
                    question = question,
                    userAnswer = answer,
                    isCorrect = isCorrect
                )

                // Update score
                if (isCorrect) {
                    val updated = scores.toMutableMap()
                    // ⭐️ 100 POINTS per correct answer (instead of 1)
                    updated[group.name] = (updated[group.name] ?: 0) + 100
                    scores = updated
                }

                userAnswer = ""
                advanceTurn()

            } catch (e: Exception) {
                e.printStackTrace()

                history = history + LocalAnswerResult(
                    groupName = group.name,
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
        if (currentPlayerIndex < groups.lastIndex) {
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
    // 🧹 RESET ONLY GAME (keep groups & settings)
    // ---------------------------------------------------------
    fun resetGameState() {
        questions = emptyList()
        nineGuessQuestions = emptyList()
        isLoading = false
        isSubmitting = false
        currentRoundIndex = 0
        currentPlayerIndex = 0
        userAnswer = ""
        showSummary = false
        scores = emptyMap()
        history = emptyList()
    }
    
    // Nine Guess: Rotate to next team (phone holder) and advance round logic
    fun advanceNineGuessRound() {
        // In 9 Guess logic from iOS:
        // We just rotate the "Start Team" (Phone Holder) for the round?
        // Or strictly Round 1 = Team A holds, Round 2 = Team B holds?
        
        // My Logic:
        // currentPlayerIndex tracks the "Phone Holder".
        // Round ends -> Pass phone to next team.
        
        if (currentPlayerIndex < groups.lastIndex) {
            currentPlayerIndex++
        } else {
            currentPlayerIndex = 0 // Loop back
            
            // Only advance round after ALL teams have played
            if (currentRoundIndex < selectedRounds - 1) {
                currentRoundIndex++
            } else {
                showSummary = true
            }
        }
    }
}

data class LocalAnswerResult(
    val groupName: String,
    val roundIndex: Int,
    val question: EmojiPuzzleDto,
    val userAnswer: String,
    val isCorrect: Boolean
)
