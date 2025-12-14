package tn.esprit.MOVIQ.Models.games

data class VisualQuizQuestion(
    val imageUrl: String,
    val correctTitle: String,
    val options: List<String>,
    val correctMovieId: Int
)
