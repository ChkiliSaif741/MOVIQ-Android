package tn.esprit.MOVIQ.viewmodels.games

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel

enum class MiniGameType {
    EmojiGuess,
    UnscrambleTitle,
    MovieSwipe
}

class MiniGamesViewModel : ViewModel() {

    // Navigation trigger for MainActivity
    var selectedGame = mutableStateOf<String?>(null)
        private set

    fun selectGame(type: MiniGameType) {
        selectedGame.value = when (type) {
            MiniGameType.EmojiGuess -> "emoji"
            MiniGameType.UnscrambleTitle -> "unscramble"
            MiniGameType.MovieSwipe -> "replay"
        }
    }

    fun resetSelection() {
        selectedGame.value = null
    }
}
