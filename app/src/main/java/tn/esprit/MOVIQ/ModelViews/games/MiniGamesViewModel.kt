package tn.esprit.MOVIQ.viewmodels.games

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import tn.esprit.MOVIQ.models.games.MiniGame
import tn.esprit.MOVIQ.models.games.MiniGameType

class MiniGamesViewModel : ViewModel() {

    // List of mini-games (updated)
    val miniGames = listOf(
        MiniGame(type = MiniGameType.SoloQuiz),
        MiniGame(type = MiniGameType.UnscrambleTitle),
        MiniGame(type = MiniGameType.ReplayScene)
    )

    var selectedGame = mutableStateOf<MiniGameType?>(null)
        private set

    fun select(game: MiniGameType) {
        selectedGame.value = game
    }

    fun reset() {
        selectedGame.value = null
    }
}
