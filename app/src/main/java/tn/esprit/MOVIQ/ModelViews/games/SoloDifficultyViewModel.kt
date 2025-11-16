package tn.esprit.MOVIQ.ModelViews.games

import androidx.lifecycle.ViewModel
import tn.esprit.MOVIQ.Models.games.Difficulty

class SoloDifficultyViewModel : ViewModel() {

    val difficulties = listOf(
        Difficulty(
            id = "easy",
            title = "Easy",
            description = "Casual questions, no time pressure."
        ),
        Difficulty(
            id = "medium",
            title = "Medium",
            description = "A balanced challenge for most players."
        ),
        Difficulty(
            id = "hard",
            title = "Hard",
            description = "Test your limits with tough questions."
        )
    )
}
