package tn.esprit.MOVIQ.Models.games

data class EmojiPuzzleDto(
    val emojis: String,
    val answer: String
)

data class PlayerAnswerDto(
    val round: Int,
    val answer: String,
    val isCorrect: Boolean,
    val timestamp: String
)

data class CreateMatchRequest(
    val userId: String,
    val userName: String,
    val difficulty: String,
    val category: String,
    val rounds: Int,
    val isPrivate: Boolean = false
)

data class JoinPrivateMatchRequest(
    val userId: String,
    val userName: String,
    val joinCode: String
)

data class SubmitAnswerRequest(
    val userId: String,
    val matchId: String,
    val answer: String,
    val round: Int,
    val timeRemaining: Int
)

data class CancelMatchRequest(
    val matchId: String,
    val userId: String
)

data class MatchStatusResponse(
    val matchId: String,
    val player1Id: String,
    val player1Name: String?,
    val player1Score: Int,
    val player2Id: String?,
    val player2Name: String?,
    val player2Score: Int,
    val currentRound: Int,
    val totalRounds: Int,
    val status: String,
    val questions: List<EmojiPuzzleDto>,
    val player1Answers: List<PlayerAnswerDto>,
    val player2Answers: List<PlayerAnswerDto>,
    val winnerId: String?,
    val isPrivate: Boolean = false,
    val joinCode: String? = null
)

data class SubmitAnswerResponse(
    val isCorrect: Boolean,
    val matchFinished: Boolean,
    val winnerId: String?,
    val currentRound: Int,
    val totalRounds: Int,
    val player1Score: Int,
    val player2Score: Int
)

data class OnlineMatchState(
    val matchId: String? = null,
    val player1Id: String = "",
    val player1Name: String = "",
    val player1Score: Int = 0,
    val player2Id: String? = null,
    val player2Name: String? = null,
    val player2Score: Int = 0,
    val currentRound: Int = 0,
    val totalRounds: Int = 5,
    val status: String = "idle", // idle, searching, waiting, active, finished
    val questions: List<EmojiPuzzleDto> = emptyList(),
    val player1Answers: List<PlayerAnswerDto> = emptyList(),
    val player2Answers: List<PlayerAnswerDto> = emptyList(),
    val winnerId: String? = null,
    val joinCode: String? = null
)