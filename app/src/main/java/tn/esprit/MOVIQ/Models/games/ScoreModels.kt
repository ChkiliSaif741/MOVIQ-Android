package tn.esprit.MOVIQ.Models.games

import tn.esprit.MOVIQ.Models.gamification.GamificationGameResult

data class CreateScoreDto(
    val userId: String,
    val username: String,
    val gameMode: String,
    val totalScore: Int,
    val difficulty: String,
    val baseScore: Int,
    val difficultyMultiplier: Double,
    val timeBonus: Int,
    val timeTaken: Int,
    val correctAnswers: Int,
    val totalQuestions: Int
)

data class ScoreResponse(
    val id: String,
    val userId: String,
    val totalScore: Int,
    val gamification: GamificationGameResult?
)

data class ScoreSubmission(
    val userId: String,
    val username: String,
    val gameMode: String,
    val totalScore: Int,
    val difficulty: String,
    val baseScore: Int,
    val difficultyMultiplier: Double,
    val timeBonus: Int,
    val timeTaken: Double,
    val correctAnswers: Int,
    val totalQuestions: Int
)

data class LeaderboardEntry(
    val userId: String,
    val username: String,
    val totalScore: Int,
    val rank: Int,
    val avatarUrl: String? = null,
    val gamesPlayed: Int = 0
)

// Renamed to distinguish from Gamification UserStats if needed, or kept as UserStats
data class UserStats(
    val userId: String,
    val totalScore: Int,
    val gamesPlayed: Int,
    val rank: Int,
    val highestScore: Int
)
