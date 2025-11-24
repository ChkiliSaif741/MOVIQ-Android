package tn.esprit.MOVIQ.ModelViews.games



import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups

import androidx.compose.material.icons.filled.Groups3
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SportsEsports
import androidx.lifecycle.ViewModel
import tn.esprit.MOVIQ.Models.games.GameCategory

class GamesViewModel : ViewModel() {

    val categories = listOf(
        GameCategory(
            title = "Solo",
            description = "Quiz en solo. Teste ta culture ciné.",
            icon = Icons.Default.Person
        ),
        GameCategory(
            title = "Multiplayer",
            description = "Défis et quiz contre d'autres joueurs.",
            icon = Icons.Default.Groups
        ),
        GameCategory(
            title = "Mini Games",
            description = "Mini-jeux cinématographiques.",
            icon = Icons.Default.SportsEsports
        ),
        GameCategory(
            title = "Visual Quiz",
            description = "Devine le film grâce aux images.",
            icon = Icons.Default.Movie
        )
    )
}

