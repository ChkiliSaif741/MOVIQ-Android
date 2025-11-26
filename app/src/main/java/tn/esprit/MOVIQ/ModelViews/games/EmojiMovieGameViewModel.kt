package tn.esprit.MOVIQ.viewmodels.games

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel

class EmojiMovieGameViewModel(
    val totalRounds: Int
) : ViewModel() {

    // Current round (1-based index)
    var currentRound = mutableStateOf(1)
        private set

    // Score
    var score = mutableStateOf(0)
        private set

    fun increaseScore() {
        score.value++
    }

    fun nextRound() {
        if (currentRound.value < totalRounds) {
            currentRound.value++
        }
    }

    fun reset() {
        currentRound.value = 1
        score.value = 0
    }
}
