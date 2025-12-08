package tn.esprit.MOVIQ.Models.games

import kotlinx.serialization.Serializable

@Serializable
data class ScoreSubmission(
    val userId: String,
    val username: String,
    val gameMode: String,
    val totalScore: Int,
    val difficulty: String,
    val baseScore: Int,
    val difficultyMultiplier: Double,
    val timeBonus: Int,
    val timeTaken: Double? = null,
    val correctAnswers: Int,
    val totalQuestions: Int
)

@Serializable
data class LeaderboardEntry(
    val rank: Int = 0,
    val userId: String = "",
    val username: String = "Unknown",
    val totalScore: Int = 0,
    val gamesPlayed: Int = 0,
    val bestScore: Int = 0,
    val lastPlayed: String = ""
)

@Serializable
data class UserStats(
    val userId: String = "",
    val username: String? = null,
    val totalScore: Int = 0,
    val gamesPlayed: Int = 0,
    val averageScore: Int = 0,
    val bestScore: Int = 0,
    val totalCorrectAnswers: Int = 0,
    val totalQuestions: Int = 0,
    val accuracy: Int = 0
)

@Serializable
data class UserRankResponse(
    val userId: String,
    val rank: Int?
)
