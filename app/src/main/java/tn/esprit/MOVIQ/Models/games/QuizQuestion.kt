package tn.esprit.MOVIQ.Models.games

data class QuizQuestion(
    val question: String,
    val correctAnswer: String,
    val incorrectAnswers: List<String>,
    val answers: List<String>
)
