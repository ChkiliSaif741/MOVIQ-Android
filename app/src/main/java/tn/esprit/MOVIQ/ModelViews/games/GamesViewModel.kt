package tn.esprit.MOVIQ.ModelViews.games

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.lifecycle.ViewModel
import tn.esprit.MOVIQ.Models.games.GameCategory

class GamesViewModel : ViewModel() {

    val categories = listOf(
        // 🔹 Emoji Movie now in the main screen (replaces Solo)
        GameCategory(
            title = "Emoji Movie",
            description = "Guess the movie from emojis.",
            icon = Icons.Default.EmojiEmotions
        ),
        GameCategory(
            title = "Multiplayer",
            description = "Challenges and quizzes against other players.",
            icon = Icons.Default.Groups
        ),
        GameCategory(
            title = "Mini Games",
            description = "Movie mini-games.",
            icon = Icons.Default.SportsEsports
        ),
        GameCategory(
            title = "Visual Quiz",
            description = "Guess the movie from images.",
            icon = Icons.Default.Movie
        )
    )
}
