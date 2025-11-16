package tn.esprit.MOVIQ.ModelViews.games



import androidx.compose.material.MaterialTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Groups3
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SportsEsports
import androidx.lifecycle.ViewModel
import tn.esprit.MOVIQ.Models.games.GameCategory
import tn.esprit.MOVIQ.R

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
            icon = Icons.Default.Groups3
        ),
        GameCategory(
            title = "Mini Games",
            description = "Mini-jeux rapides basés sur le cinéma.",
            icon = Icons.Default.SportsEsports
        ),
        GameCategory(
            title = "Ranking",
            description = "Classements, trophées et scores.",
            icon = Icons.Default.EmojiEvents
        )
    )
}
