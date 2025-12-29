package tn.esprit.MOVIQ.ModelViews.games

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.Models.games.*
import tn.esprit.MOVIQ.services.UserService
import tn.esprit.MOVIQ.services.games.OnlineMultiplayerAPI
import tn.esprit.MOVIQ.utils.TokenManager

data class OnlinePlayerAnswer(
    val round: Int,
    val answer: String,
    val isCorrect: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

class OnlineMultiplayerViewModel(
    private val tokenManager: TokenManager,
    private val userService: UserService = UserService()
) : ViewModel() {

    // Match State
    private val _matchId = MutableStateFlow<String?>(null)
    val matchId: StateFlow<String?> = _matchId.asStateFlow()

    private val _matchStatus = MutableStateFlow<String>("idle") // idle, searching, waiting, active, finished
    val matchStatus: StateFlow<String> = _matchStatus.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _joinCode = MutableStateFlow<String?>(null)
    val joinCode: StateFlow<String?> = _joinCode.asStateFlow()

    // Players
    private val _player1Id = MutableStateFlow("")
    val player1Id: StateFlow<String> = _player1Id.asStateFlow()

    private val _player1Name = MutableStateFlow("")
    val player1Name: StateFlow<String> = _player1Name.asStateFlow()

    private val _player1Score = MutableStateFlow(0)
    val player1Score: StateFlow<Int> = _player1Score.asStateFlow()

    private val _player2Id = MutableStateFlow<String?>(null)
    val player2Id: StateFlow<String?> = _player2Id.asStateFlow()

    private val _player2Name = MutableStateFlow<String?>(null)
    val player2Name: StateFlow<String?> = _player2Name.asStateFlow()

    private val _player2Score = MutableStateFlow(0)
    val player2Score: StateFlow<Int> = _player2Score.asStateFlow()

    private val _myPlayerId = MutableStateFlow("")
    val myPlayerId: StateFlow<String> = _myPlayerId.asStateFlow()

    private val _myPlayerName = MutableStateFlow("")
    val myPlayerName: StateFlow<String> = _myPlayerName.asStateFlow()

    private val _isPlayer1 = MutableStateFlow(true)
    val isPlayer1: StateFlow<Boolean> = _isPlayer1.asStateFlow()

    // Game State
    private val _questions = MutableStateFlow<List<EmojiPuzzleDto>>(emptyList())
    val questions: StateFlow<List<EmojiPuzzleDto>> = _questions.asStateFlow()

    private val _currentRound = MutableStateFlow(0)
    val currentRound: StateFlow<Int> = _currentRound.asStateFlow()

    private val _totalRounds = MutableStateFlow(5)
    val totalRounds: StateFlow<Int> = _totalRounds.asStateFlow()

    private val _userAnswer = MutableStateFlow("")
    val userAnswer: StateFlow<String> = _userAnswer.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _myAnswers = MutableStateFlow<List<OnlinePlayerAnswer>>(emptyList())
    val myAnswers: StateFlow<List<OnlinePlayerAnswer>> = _myAnswers.asStateFlow()

    private val _opponentAnswers = MutableStateFlow<List<OnlinePlayerAnswer>>(emptyList())
    val opponentAnswers: StateFlow<List<OnlinePlayerAnswer>> = _opponentAnswers.asStateFlow()

    private val _winnerId = MutableStateFlow<String?>(null)
    val winnerId: StateFlow<String?> = _winnerId.asStateFlow()

    private val _showResults = MutableStateFlow(false)
    val showResults: StateFlow<Boolean> = _showResults.asStateFlow()

    // Settings
    val roundsOptions = listOf(5, 10, 15, 20)
    private val _selectedRounds = MutableStateFlow(5)
    val selectedRounds: StateFlow<Int> = _selectedRounds.asStateFlow()

    val difficulties = listOf("Easy", "Medium", "Hard")
    private val _selectedDifficulty = MutableStateFlow("Easy")
    val selectedDifficulty: StateFlow<String> = _selectedDifficulty.asStateFlow()

    val categories = listOf("All", "Action", "Comedy", "Animation", "Sci-Fi", "Horror")
    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    // Polling
    private var statusPollJob: Job? = null
    
    // Error throttling
    private var lastError: String? = null
    private var lastErrorTime: Long = 0
    private val ERROR_COOLDOWN_MS = 10000L // Only log same error once per 10 seconds

    fun updateSelectedRounds(rounds: Int) {
        _selectedRounds.value = rounds
    }

    fun updateSelectedDifficulty(difficulty: String) {
        _selectedDifficulty.value = difficulty
    }

    fun updateSelectedCategory(category: String) {
        _selectedCategory.value = category
    }

    fun updateUserAnswer(answer: String) {
        _userAnswer.value = answer
    }

    fun findMatch(isPrivate: Boolean = false) {
        viewModelScope.launch {
            val userId = tokenManager.getUserId()
            if (userId == null) {
                _errorMessage.value = "Please log in to play online"
                return@launch
            }

            _matchStatus.value = "searching"
            _isLoading.value = true
            _errorMessage.value = null

            try {
                // Get user profile for username
                val accessToken = tokenManager.getAccessToken()
                if (accessToken == null) {
                    _errorMessage.value = "Please log in to play online"
                    _matchStatus.value = "idle"
                    _isLoading.value = false
                    return@launch
                }

                val profile = userService.getUserProfile(accessToken)
                val userName = profile?.username ?: profile?.email ?: "Player"

                _myPlayerId.value = userId
                _myPlayerName.value = userName

                val response = OnlineMultiplayerAPI.findOrCreateMatch(
                    userId = userId,
                    userName = userName,
                    difficulty = _selectedDifficulty.value,
                    category = _selectedCategory.value,
                    rounds = _selectedRounds.value,
                    isPrivate = isPrivate
                )

                _matchId.value = response.matchId
                _joinCode.value = response.joinCode
                _player1Id.value = response.player1Id
                _player1Name.value = response.player1Name ?: userName // Default to my name if I'm P1
                _player1Score.value = response.player1Score
                _player2Id.value = response.player2Id
                _player2Name.value = response.player2Name
                _player2Score.value = response.player2Score
                _currentRound.value = response.currentRound
                _totalRounds.value = if (response.totalRounds > 0) response.totalRounds else 5
                _isPlayer1.value = (response.player1Id == userId)

                if (response.status == "waiting") {
                    _matchStatus.value = "waiting"
                    startPollingStatus()
                } else if (response.status == "active") {
                    _matchStatus.value = "active"
                    _questions.value = response.questions
                    stopPollingStatus()
                }

                _isLoading.value = false
            } catch (e: Exception) {
                println("❌ ERROR finding match: ${e.message}")
                _errorMessage.value = "Failed to find match. Please try again."
                _matchStatus.value = "idle"
                _isLoading.value = false
            }
        }
    }

    fun joinPrivateGame(code: String) {
        viewModelScope.launch {
            val userId = tokenManager.getUserId()
            if (userId == null) {
                _errorMessage.value = "Please log in"
                return@launch
            }
            
            _matchStatus.value = "searching"
            _isLoading.value = true
            _errorMessage.value = null

            try {
                val accessToken = tokenManager.getAccessToken()
                val profile = userService.getUserProfile(accessToken!!)
                val userName = profile?.username ?: "Player"

                _myPlayerId.value = userId
                _myPlayerName.value = userName

                // Call Join API
                val response = OnlineMultiplayerAPI.joinPrivateMatch(
                    userId = userId,
                    userName = userName,
                    joinCode = code
                )

                _matchId.value = response.matchId
                _joinCode.value = response.joinCode
                _player1Id.value = response.player1Id
                _player1Name.value = response.player1Name ?: "Opponent"
                _player1Score.value = response.player1Score
                _player2Id.value = response.player2Id ?: userId
                _player2Name.value = response.player2Name ?: userName
                _player2Score.value = response.player2Score
                _currentRound.value = response.currentRound
                _totalRounds.value = if (response.totalRounds > 0) response.totalRounds else 5
                
                // For a joiner, we are always Player 2
                _isPlayer1.value = false 
                _myPlayerId.value = userId
                _myPlayerName.value = userName

                if (response.status == "waiting") {
                    _matchStatus.value = "waiting"
                    startPollingStatus()
                } else if (response.status == "active") {
                    println("✅ Private match joined and ACTIVE. Navigation should happen.")
                    _matchStatus.value = "active"
                    _questions.value = response.questions
                    startPollingStatus() // Ensure polling is ON for the game
                }

                _isLoading.value = false

            } catch (e: Exception) {
                println("❌ ERROR joining match: ${e.message}")
                _errorMessage.value = "Invalid code or match not available"
                _matchStatus.value = "idle"
                _isLoading.value = false
            }
        }
    }

    private fun startPollingStatus() {
        stopPollingStatus()
        statusPollJob = viewModelScope.launch {
            while (true) {
                delay(3000) // Poll every 3 seconds (optimized from 2s)
                checkMatchStatus()
            }
        }
    }

    fun stopPollingStatus() {
        statusPollJob?.cancel()
        statusPollJob = null
    }

    fun checkMatchStatus() {
        viewModelScope.launch {
            val matchId = _matchId.value
            if (matchId == null) return@launch

            // SMART POLLING: Skip polling if it's my turn and I haven't answered yet in an active match
            // The round cannot advance until I move, so status checking is redundant for round progression.
            if (_matchStatus.value == "active" && !_isSubmitting.value) {
                val myCurrentAnswers = if (_isPlayer1.value) _myAnswers.value else _opponentAnswers.value // Wait, logic check
                // Let's use the local state which is more reliable
                val myAnswersList = _myAnswers.value
                val hasIAnswered = myAnswersList.any { it.round == _currentRound.value }
                
                if (!hasIAnswered && _currentRound.value < _totalRounds.value) {
                    // It's my turn, I haven't answered yet. 
                    // CRITICAL: Stop polling now to avoid "flickering" state where an old status
                    // from the server (saying I haven't answered) clobbers my local "submitting" UI.
                    return@launch 
                }
            }
            
            println("🔍 Polling Match Status: MatchId=$matchId, UserId=${_myPlayerId.value}")

            try {
                val response = OnlineMultiplayerAPI.getMatchStatus(
                    matchId = matchId,
                    userId = _myPlayerId.value
                )

                // Reset error tracking on success
                lastError = null
                updateMatchState(response)
            } catch (e: Exception) {
                val errorMsg = e.message ?: "Unknown error"
                val currentTime = System.currentTimeMillis()
                
                // Only log if error is different or cooldown has passed
                if (errorMsg != lastError || (currentTime - lastErrorTime) > ERROR_COOLDOWN_MS) {
                    // println("❌ ERROR checking match status: $errorMsg") // Silencing noisy network errors
                    lastError = errorMsg
                    lastErrorTime = currentTime
                }
            }
        }
    }

    private fun updateMatchState(response: MatchStatusResponse) {
        val oldRound = _currentRound.value
        val oldStatus = _matchStatus.value
        val oldP1Score = _player1Score.value
        val oldP2Score = _player2Score.value
        
        _matchStatus.value = response.status
        _player1Score.value = response.player1Score
        _player2Score.value = response.player2Score
        response.joinCode?.let { _joinCode.value = it }
        
        // Check for round change from server
        if (response.currentRound > _currentRound.value) {
            _currentRound.value = response.currentRound
            _userAnswer.value = ""
            // Clear submitting state if we were stuck
            _isSubmitting.value = false 
            // Restart timer for new round
             if (response.status != "finished") {
                 startTimer()
             }
        }
        
        _winnerId.value = response.winnerId
        
        // Only log when something actually changes
        if (oldRound != response.currentRound) {
            println("🔄 Round changed: $oldRound → ${response.currentRound}")
        }
        if (oldP1Score != response.player1Score || oldP2Score != response.player2Score) {
            println("📊 Scores: P1=${response.player1Score}, P2=${response.player2Score}")
        }
        if (oldStatus != response.status) {
            println("📊 Status: ${oldStatus} → ${response.status}")
        }

        if (response.status == "active" && _questions.value.isEmpty()) {
            _questions.value = response.questions
        }

        // PERSISTENCE: If we are currently "submitting", don't let old server answers 
        // (which might be empty if the server hasn't processed our post yet) clear our local state.
        if (_isSubmitting.value) {
            println("⏳ Local submission in progress... skipping answer state update to prevent reset.")
            return
        }

        // Continue polling if match is active
        if (response.status == "active") {
            startPollingStatus()
            
            // Start timer if round changed and we haven't answered yet
             val myAnswers = if (_isPlayer1.value) response.player1Answers else response.player2Answers
             val haveIAnswered = myAnswers?.any { it.round == response.currentRound } == true
             
             if (!haveIAnswered && _currentRound.value < _totalRounds.value) {
                 if (timerJob == null || timerJob?.isActive == false) {
                     startTimer()
                 }
             }
        }

        // Update IDs and Names for both players
        _player1Id.value = response.player1Id
        response.player1Name?.let { _player1Name.value = it }
        
        response.player2Id?.let { _player2Id.value = it }
        response.player2Name?.let { _player2Name.value = it }

        // Update answers
        response.player1Answers?.let { p1Answers ->
            if (_isPlayer1.value) {
                _myAnswers.value = p1Answers.map {
                    OnlinePlayerAnswer(
                        round = it.round,
                        answer = it.answer,
                        isCorrect = it.isCorrect
                    )
                }
            } else {
                _opponentAnswers.value = p1Answers.map {
                    OnlinePlayerAnswer(
                        round = it.round,
                        answer = it.answer,
                        isCorrect = it.isCorrect
                    )
                }
            }
        }

        response.player2Answers?.let { p2Answers ->
            if (_isPlayer1.value) {
                _opponentAnswers.value = p2Answers.map {
                    OnlinePlayerAnswer(
                        round = it.round,
                        answer = it.answer,
                        isCorrect = it.isCorrect
                    )
                }
            } else {
                _myAnswers.value = p2Answers.map {
                    OnlinePlayerAnswer(
                        round = it.round,
                        answer = it.answer,
                        isCorrect = it.isCorrect
                    )
                }
            }
        }

        if (response.status == "finished") {
            stopPollingStatus()
            _showResults.value = true
        }
    }

    // Timer state
    private val _timeRemaining = MutableStateFlow(30)
    val timeRemaining: StateFlow<Int> = _timeRemaining.asStateFlow()
    private var timerJob: Job? = null

    private fun startTimer() {
        timerJob?.cancel()
        _timeRemaining.value = 30
        
        timerJob = viewModelScope.launch {
            while (_timeRemaining.value > 0 && !_isSubmitting.value) {
                delay(1000)
                _timeRemaining.value -= 1
            }
            
            if (_timeRemaining.value == 0 && !_isSubmitting.value) {
                submitAnswer(isTimeout = true)
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
    }

    fun submitAnswer(isTimeout: Boolean = false) {
        viewModelScope.launch {
            val matchId = _matchId.value
            val answer = if (isTimeout) "" else _userAnswer.value.trim()

            if (matchId == null || (answer.isEmpty() && !isTimeout) || _isSubmitting.value ||
                _currentRound.value >= _questions.value.size
            ) {
                return@launch
            }

            _isSubmitting.value = true
            stopTimer()

            try {
                val submittedRound = _currentRound.value
                val remainingTime = _timeRemaining.value
                
                println("📤 Submitting Answer: Match=$matchId, User=${_myPlayerId.value}, Round=$submittedRound, Answer='$answer'")
                
                val response = OnlineMultiplayerAPI.submitAnswer(
                    userId = _myPlayerId.value,
                    matchId = matchId,
                    answer = answer,
                    round = submittedRound,
                    timeRemaining = remainingTime
                )

                // Add to my answers
                val answerObj = OnlinePlayerAnswer(
                    round = submittedRound,
                    answer = answer.ifEmpty { "(Time's up)" },
                    isCorrect = response.isCorrect
                )
                _myAnswers.value = _myAnswers.value + answerObj

                // Update scores
                _player1Score.value = response.player1Score
                _player2Score.value = response.player2Score

                // SYNC PLAY: Wait for server to advance round
                val oldRound = _currentRound.value
                
                // If the response says round advanced, update it
                if (response.currentRound > oldRound) {
                     println("✅ Round advanced via Response: $oldRound → ${response.currentRound}")
                     _currentRound.value = response.currentRound
                     _userAnswer.value = ""
                     _isSubmitting.value = false
                     startTimer()
                } else {
                    println("⏳ Waiting for opponent to finish round $oldRound...")
                    _isSubmitting.value = false
                    // Start polling to check when round advances
                    startPollingStatus() 
                }

                if (response.matchFinished) {
                    println("🏁 Match finished! Winner: ${response.winnerId}")
                    _winnerId.value = response.winnerId
                    _matchStatus.value = "finished"
                    _showResults.value = true
                    stopPollingStatus()
                }
            } catch (e: Exception) {
                println("❌ ERROR submitting answer: ${e.message}")
                _isSubmitting.value = false
                _errorMessage.value = "Submit failed: ${e.message}"
                // Restart timer if submission failed
                startTimer() 
            }
        }
    }

    fun cancelMatch() {
        viewModelScope.launch {
            val matchId = _matchId.value
            if (matchId == null) return@launch

            stopPollingStatus()

            try {
                OnlineMultiplayerAPI.cancelMatch(
                    matchId = matchId,
                    userId = _myPlayerId.value
                )
            } catch (e: Exception) {
                println("❌ ERROR canceling match: ${e.message}")
            }

            reset()
        }
    }

    fun reset() {
        stopPollingStatus()
        _matchId.value = null
        _joinCode.value = null
        _matchStatus.value = "idle"
        _isLoading.value = false
        _errorMessage.value = null
        _player1Id.value = ""
        _player1Name.value = ""
        _player1Score.value = 0
        _player2Id.value = null
        _player2Name.value = null
        _player2Score.value = 0
        _questions.value = emptyList()
        _currentRound.value = 0
        _userAnswer.value = ""
        _isSubmitting.value = false
        _myAnswers.value = emptyList()
        _opponentAnswers.value = emptyList()
        _winnerId.value = null
        _showResults.value = false
    }

    override fun onCleared() {
        super.onCleared()
        stopPollingStatus()
    }
    
    // UI Helpers
    fun hasOpponentAnsweredCurrent(): Boolean {
        val opponentAnswers = if (_isPlayer1.value) _opponentAnswers.value else _myAnswers.value // Wait, opponent answers logic check
        // _opponentAnswers is set correctly in updateMatchState based on isPlayer1
        val oppAnswers = _opponentAnswers.value
        return oppAnswers.any { it.round == _currentRound.value }
    }
}



