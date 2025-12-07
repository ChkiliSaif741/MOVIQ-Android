package tn.esprit.MOVIQ.Models

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
import com.google.gson.annotations.SerializedName

@Serializable
enum class EventStatus {
    @SerialName("À venir")
    UPCOMING,
    
    @SerialName("En cours")
    ONGOING,
    
    @SerialName("Terminé")
    FINISHED
}

@Serializable
enum class EventType {
    @SerialName("Oscars")
    OSCARS,
    
    @SerialName("Golden Globes")
    GOLDEN_GLOBES,
    
    @SerialName("César")
    CESAR,

    @SerialName("Festival de Cannes")
    CANNES,

    @SerialName("Mostra de Venise")
    VENICE,

    @SerialName("Berlinale")
    BERLIN
}

@Serializable
enum class CategoryType {
    @SerialName("Meilleur Film")
    BEST_FILM,
    
    @SerialName("Meilleur Acteur")
    BEST_ACTOR,
    
    @SerialName("Meilleure Actrice")
    BEST_ACTRESS,
    
    @SerialName("Meilleur Réalisateur")
    BEST_DIRECTOR,
    
    @SerialName("Meilleur Acteur dans un Second Rôle")
    BEST_SUPPORTING_ACTOR,
    
    @SerialName("Meilleure Actrice dans un Second Rôle")
    BEST_SUPPORTING_ACTRESS,
    
    @SerialName("Meilleur Scénario")
    BEST_SCREENPLAY,
    
    @SerialName("Meilleure Photographie")
    BEST_CINEMATOGRAPHY,
    
    @SerialName("Meilleure Musique")
    BEST_MUSIC,
    
    @SerialName("Meilleur Montage")
    BEST_EDITING,
    
    @SerialName("Autre")
    OTHER
}

@Serializable
data class Event(
    @SerialName("_id")
    @SerializedName("_id")
    val id: String?,
    val type: EventType,
    val name: String,
    val edition: Int,
    val description: String,
    val history: String? = null,
    @SerialName("officialLink")
    @SerializedName("officialLink")
    val officialLink: String? = null,
    @SerialName("startDate")
    @SerializedName("startDate")
    val startDate: String,
    @SerialName("endDate")
    @SerializedName("endDate")
    val endDate: String,
    val status: EventStatus? = EventStatus.UPCOMING,
    @SerialName("logoUrl")
    @SerializedName("logoUrl")
    val logoUrl: String? = null,
    @SerialName("bannerUrl")
    @SerializedName("bannerUrl")
    val bannerUrl: String? = null,
    @SerialName("totalParticipants")
    @SerializedName("totalParticipants")
    val totalParticipants: Int = 0,
    @SerialName("totalPredictions")
    @SerializedName("totalPredictions")
    val totalPredictions: Int = 0
)

@Serializable
data class AwardCategory(
    @SerialName("_id")
    @SerializedName("_id")
    val id: String,
    @SerialName("eventId")
    @SerializedName("eventId")
    val eventId: String,
    val type: CategoryType,
    val name: String,
    val description: String? = null,
    @SerialName("pointsValue")
    @SerializedName("pointsValue")
    val pointsValue: Int = 10
)

@Serializable
data class MovieData(
    val id: String,
    val title: String,
    @SerialName("posterUrl")
    @SerializedName("posterUrl")
    val posterUrl: String? = null,
    @SerialName("tmdbId")
    @SerializedName("tmdbId")
    val tmdbId: Int? = null
)

@Serializable
data class AwardNomination(
    @SerialName("_id")
    @SerializedName("_id")
    val id: String,
    @SerialName("eventId")
    @SerializedName("eventId")
    val eventId: String,
    @SerialName("categoryId")
    @SerializedName("categoryId")
    val categoryId: String,
    @SerialName("nomineeName")
    @SerializedName("nomineeName")
    val nomineeName: String,
    @SerialName("movieId")
    @SerializedName("movieId")
    val movieId: String? = null,
    @SerialName("movieData")
    @SerializedName("movieData")
    val movieData: MovieData? = null,
    @SerialName("isWinner")
    @SerializedName("isWinner")
    val isWinner: Boolean = false,
    @SerialName("predictionCount")
    @SerializedName("predictionCount")
    val predictionCount: Int = 0
)

@Serializable
data class CategoryWithNominations(
    val category: AwardCategory,
    val nominations: List<AwardNomination>
)

@Serializable
data class EventDetails(
    val event: Event,
    val categories: List<CategoryWithNominations>,
    @SerialName("totalCategories")
    @SerializedName("totalCategories")
    val totalCategories: Int,
    @SerialName("totalNominations")
    @SerializedName("totalNominations")
    val totalNominations: Int
)

@Serializable
data class Prediction(
    @SerialName("categoryId")
    @SerializedName("categoryId")
    val categoryId: String,
    @SerialName("categoryName")
    @SerializedName("categoryName")
    val categoryName: String,
    @SerialName("nominationId")
    @SerializedName("nominationId")
    val nominationId: String,
    @SerialName("nomineeName")
    @SerializedName("nomineeName")
    val nomineeName: String?,
    @SerialName("predictedAt")
    @SerializedName("predictedAt")
    val predictedAt: String,
    @SerialName("isCorrect")
    @SerializedName("isCorrect")
    val isCorrect: Boolean? = null,
    @SerialName("pointsEarned")
    @SerializedName("pointsEarned")
    val pointsEarned: Int = 0
)

@Serializable
data class UserPredictions(
    val predictions: List<Prediction>,
    @SerialName("totalPoints")
    @SerializedName("totalPoints")
    val totalPoints: Int,
    @SerialName("correctPredictions")
    @SerializedName("correctPredictions")
    val correctPredictions: Int,
    @SerialName("totalPredictions")
    @SerializedName("totalPredictions")
    val totalPredictions: Int,
    val rank: Int = 0
)

@Serializable
data class UserEventParticipation(
    @SerialName("_id")
    @SerializedName("_id")
    val id: String? = null,
    @SerialName("userId")
    @SerializedName("userId")
    val userId: String,
    @SerialName("eventId")
    @SerializedName("eventId")
    val eventId: String,
    @SerialName("totalPoints")
    @SerializedName("totalPoints")
    val totalPoints: Int = 0,
    @SerialName("correctPredictions")
    @SerializedName("correctPredictions")
    val correctPredictions: Int = 0,
    @SerialName("totalPredictions")
    @SerializedName("totalPredictions")
    val totalPredictions: Int = 0,
    val rank: Int = 0,
    @SerialName("earnedBadges")
    @SerializedName("earnedBadges")
    val earnedBadges: List<String> = emptyList(),
    @SerialName("joinedAt")
    @SerializedName("joinedAt")
    val joinedAt: String? = null
)

@Serializable
data class LeaderboardEntry(
    @SerialName("userId")
    @SerializedName("userId")
    val userId: String, // Changed to String as it's likely just an ID or name in simple list
    @SerialName("totalPoints")
    @SerializedName("totalPoints")
    val totalPoints: Int,
    @SerialName("correctPredictions")
    @SerializedName("correctPredictions")
    val correctPredictions: Int,
    @SerialName("totalPredictions")
    @SerializedName("totalPredictions")
    val totalPredictions: Int,
    val rank: Int,
    @SerialName("earnedBadges")
    @SerializedName("earnedBadges")
    val earnedBadges: List<String> = emptyList()
)

@Serializable
data class MakePredictionRequest(
    @SerialName("eventId")
    @SerializedName("eventId")
    val eventId: String,
    @SerialName("categoryId")
    @SerializedName("categoryId")
    val categoryId: String,
    @SerialName("nominationId")
    @SerializedName("nominationId")
    val nominationId: String
)

@Serializable
data class RefreshResult(
    val event: String,
    val status: String,
    val error: String? = null
)
