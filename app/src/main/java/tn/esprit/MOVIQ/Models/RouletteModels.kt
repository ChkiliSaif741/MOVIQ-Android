package tn.esprit.MOVIQ.Models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import com.google.gson.annotations.SerializedName

@Serializable
data class RouletteMovieResponse(
    val movie: Movie,
    @SerialName("hasMore")
    @SerializedName("hasMore")
    val hasMore: Boolean,
    @SerialName("remainingCount")
    @SerializedName("remainingCount")
    val remainingCount: Int? = null
)

@Serializable
data class SwipeMovieRequest(
    @SerialName("movieId")
    @SerializedName("movieId")
    val movieId: String,
    val action: SwipeAction
)

@Serializable
enum class SwipeAction(val value: String) {
    @SerialName("like")
    LIKE("like"),
    
    @SerialName("dislike")
    DISLIKE("dislike"),
    
    @SerialName("save_for_later")
    SAVE_FOR_LATER("save_for_later");
    
    // Pour Gson : utiliser la valeur au lieu du nom de l'enum
    override fun toString(): String = value
}

@Serializable
data class RouletteStats(
    @SerialName("totalLikes")
    @SerializedName("totalLikes")
    val totalLikes: Int,
    @SerialName("totalDislikes")
    @SerializedName("totalDislikes")
    val totalDislikes: Int,
    @SerialName("preferredGenres")
    @SerializedName("preferredGenres")
    val preferredGenres: Map<String, Int> = emptyMap(),
    @SerialName("preferredDuration")
    @SerializedName("preferredDuration")
    val preferredDuration: Int? = null,
    @SerialName("lastSwipeAt")
    @SerializedName("lastSwipeAt")
    val lastSwipeAt: String? = null
)

@Serializable
data class ConfidenceScores(
    @SerialName("genres")
    @SerializedName("genres")
    val genres: Int = 0,
    @SerialName("themes")
    @SerializedName("themes")
    val themes: Int = 0,
    @SerialName("tone")
    @SerializedName("tone")
    val tone: Int = 0,
    @SerialName("overall")
    @SerializedName("overall")
    val overall: Int = 0
)

@Serializable
data class DataPoints(
    @SerialName("totalSwipes")
    @SerializedName("totalSwipes")
    val totalSwipes: Int? = null,
    @SerialName("likes")
    @SerializedName("likes")
    val likes: Int? = null,
    @SerialName("dislikes")
    @SerializedName("dislikes")
    val dislikes: Int? = null,
    @SerialName("averageRating")
    @SerializedName("averageRating")
    val averageRating: Double? = null,
    @SerialName("mostLikedGenre")
    @SerializedName("mostLikedGenre")
    val mostLikedGenre: String? = null
)

@Serializable
data class PreferenceInsights(
    @SerialName("preferredGenres")
    @SerializedName("preferredGenres")
    val preferredGenres: List<String> = emptyList(),
    @SerialName("preferredThemes")
    @SerializedName("preferredThemes")
    val preferredThemes: List<String> = emptyList(),
    @SerialName("preferredTone")
    @SerializedName("preferredTone")
    val preferredTone: String = "balanced",
    @SerialName("preferredDuration")
    @SerializedName("preferredDuration")
    val preferredDuration: String = "medium",
    @SerialName("preferredRating")
    @SerializedName("preferredRating")
    val preferredRating: String = "any",
    @SerialName("preferredEra")
    @SerializedName("preferredEra")
    val preferredEra: List<String> = emptyList(),
    @SerialName("personalityProfile")
    @SerializedName("personalityProfile")
    val personalityProfile: String = "",
    @SerialName("recommendations")
    @SerializedName("recommendations")
    val recommendations: List<String> = emptyList(),
    // Nouveaux champs pour le raisonnement
    @SerialName("analysisReasoning")
    @SerializedName("analysisReasoning")
    val analysisReasoning: String = "",
    @SerialName("keyObservations")
    @SerializedName("keyObservations")
    val keyObservations: List<String> = emptyList(),
    @SerialName("confidenceScores")
    @SerializedName("confidenceScores")
    val confidenceScores: ConfidenceScores? = null,
    @SerialName("dataPoints")
    @SerializedName("dataPoints")
    val dataPoints: DataPoints? = null
)

@Serializable
data class AnalyzePreferencesResponse(
    @SerialName("success")
    @SerializedName("success")
    val success: Boolean = true,
    @SerialName("message")
    @SerializedName("message")
    val message: String = "",
    @SerialName("insights")
    @SerializedName("insights")
    val insights: PreferenceInsights
)

