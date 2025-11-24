package tn.esprit.MOVIQ.Models.games

data class ScoreRequest(
    val score: Int,
    val correctCount: Int,
    val totalQuestions: Int,
    val timeSpentSeconds: Int,
    val difficulty: String,
    val userId: String
)
