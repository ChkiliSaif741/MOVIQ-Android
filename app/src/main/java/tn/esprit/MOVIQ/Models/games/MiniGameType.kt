package tn.esprit.MOVIQ.models.games

enum class MiniGameType(
    val title: String,
    val subtitle: String,
    val icon: String
) {
    EmojiGuess(
        title = "Emoji Movie",
        subtitle = "Guess the movie from emojis",
        icon = "face" // we'll map to actual Icon in UI
    ),

    UnscrambleTitle(
        title = "Unscramble",
        subtitle = "Rebuild the movie title",
        icon = "abc"
    ),

    MovieSwipe(
        title = "Replay the Scene",
        subtitle = "Repeat the emoji sequence",
        icon = "repeat"
    );
}
