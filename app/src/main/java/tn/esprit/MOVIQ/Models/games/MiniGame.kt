package tn.esprit.MOVIQ.models.games

import java.util.UUID

data class MiniGame(
    val id: String = UUID.randomUUID().toString(),
    val type: MiniGameType
)
