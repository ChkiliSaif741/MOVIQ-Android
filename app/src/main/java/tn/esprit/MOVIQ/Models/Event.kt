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
    CESAR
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
    val id: String?,
    val type: EventType,
    val name: String,
    val edition: Int,
    val description: String,
    val history: String? = null,
    @SerializedName("officialLink")
    val officialLink: String? = null,
    @SerializedName("startDate")
    val startDate: String,
    @SerializedName("endDate")
    val endDate: String,
    val status: EventStatus? = EventStatus.UPCOMING,
    @SerializedName("logoUrl")
    val logoUrl: String? = null,
    @SerializedName("bannerUrl")
    val bannerUrl: String? = null,
    @SerializedName("totalParticipants")
    val totalParticipants: Int = 0,
    @SerializedName("totalPredictions")
    val totalPredictions: Int = 0
)

@Serializable
data class AwardCategory(
    @SerialName("_id")
    val id: String,
    @SerializedName("eventId")
    val eventId: String,
    val type: CategoryType,
    val name: String,
    val description: String? = null,
    @SerializedName("pointsValue")
    val pointsValue: Int = 10
)

@Serializable
data class MovieData(
    val id: String,
    val title: String,
    @SerializedName("posterUrl")
    val posterUrl: String? = null,
    @SerializedName("tmdbId")
    val tmdbId: Int? = null
)

@Serializable
data class AwardNomination(
    @SerialName("_id")
    val id: String,
    @SerializedName("eventId")
    val eventId: String,
    @SerializedName("categoryId")
    val categoryId: String,
    @SerializedName("nomineeName")
    val nomineeName: String,
    @SerializedName("movieId")
    val movieId: String? = null,
    @SerializedName("movieData")
    val movieData: MovieData? = null,
    @SerializedName("isWinner")
    val isWinner: Boolean = false,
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
    @SerializedName("totalCategories")
    val totalCategories: Int,
    @SerializedName("totalNominations")
    val totalNominations: Int
)

@Serializable
data class Prediction(
    @SerializedName("categoryId")
    val categoryId: String,
    @SerializedName("categoryName")
    val categoryName: String,
    @SerializedName("nominationId")
    val nominationId: String,
    @SerializedName("nomineeName")
    val nomineeName: String?,
    @SerializedName("predictedAt")
    val predictedAt: String,
    @SerializedName("isCorrect")
    val isCorrect: Boolean? = null,
    @SerializedName("pointsEarned")
    val pointsEarned: Int = 0
)

@Serializable
data class UserPredictions(
    val predictions: List<Prediction>,
    @SerializedName("totalPoints")
    val totalPoints: Int,
    @SerializedName("correctPredictions")
    val correctPredictions: Int,
    @SerializedName("totalPredictions")
    val totalPredictions: Int,
    val rank: Int = 0
)

@Serializable
data class UserEventParticipation(
    @SerialName("_id")
    val id: String? = null,
    @SerializedName("userId")
    val userId: String,
    @SerializedName("eventId")
    val eventId: String,
    @SerializedName("totalPoints")
    val totalPoints: Int = 0,
    @SerializedName("correctPredictions")
    val correctPredictions: Int = 0,
    @SerializedName("totalPredictions")
    val totalPredictions: Int = 0,
    val rank: Int = 0,
    @SerializedName("earnedBadges")
    val earnedBadges: List<String> = emptyList(),
    @SerializedName("joinedAt")
    val joinedAt: String? = null
)

@Serializable
data class LeaderboardEntry(
    @SerializedName("userId")
    val userId: Any, // Can be String or User object
    @SerializedName("totalPoints")
    val totalPoints: Int,
    @SerializedName("correctPredictions")
    val correctPredictions: Int,
    @SerializedName("totalPredictions")
    val totalPredictions: Int,
    val rank: Int,
    @SerializedName("earnedBadges")
    val earnedBadges: List<String> = emptyList()
)

@Serializable
data class MakePredictionRequest(
    @SerializedName("eventId")
    val eventId: String,
    @SerializedName("categoryId")
    val categoryId: String,
    @SerializedName("nominationId")
    val nominationId: String
)

