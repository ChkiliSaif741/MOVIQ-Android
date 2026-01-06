package tn.esprit.MOVIQ.Models.games

enum class MiniGameType(
    val title: String,
    val subtitle: String
) {
    SoloQuiz(
        title = "Solo Quiz",
        subtitle = "Test your movie knowledge"
    ),
    UnscrambleTitle(
        title = "Unscramble Title",
        subtitle = "Fix the scrambled movie names"
    ),
    ReplayScene(
        title = "Replay Scene",
        subtitle = "Guess the scene based on a description"
    )
}
