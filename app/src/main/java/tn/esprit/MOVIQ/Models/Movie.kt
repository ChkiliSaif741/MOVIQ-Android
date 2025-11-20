package tn.esprit.MOVIQ.Models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import com.google.gson.annotations.SerializedName

@Serializable
data class CastMember(
    val id: Int,
    val name: String,
    val character: String,
    @SerialName("profile_path")
    @SerializedName("profile_path")
    val profilePath: String? = null
) {
    val profileUrl: String?
        get() = profilePath?.let { "https://image.tmdb.org/t/p/w185$it" }
    
    val initials: String
        get() {
            val components = name.split(" ")
            return if (components.size >= 2) {
                components[0].first().toString() + components[components.size - 1].first().toString()
            } else {
                name.take(2)
            }
        }
    
    val backgroundColor: String
        get() {
            val colors = listOf(
                "FF6B6B", "4DABF7", "51CF66", "FFD43B",
                "845EF7", "FF8787", "74C0FC", "94D82D"
            )
            val hash = name.hashCode()
            return colors[kotlin.math.abs(hash) % colors.size]
        }
}

@Serializable
data class Movie(
    val id: String,
    val title: String,
    val synopsis: String? = null,
    val genre: List<String> = emptyList(),
    val duration: Int = 120,
    @SerializedName("releaseDate")
    val releaseDate: String? = null,
    @SerializedName("posterUrl")
    val posterUrl: String? = null,
    @SerializedName("backdropUrl")
    val backdropUrl: String? = null,
    val rating: Double = 0.0,
    val actors: List<String>? = null,
    val director: String? = null,
    @SerializedName("tmdbId")
    val tmdbId: Int? = null,
    @SerializedName("trailerUrl")
    val trailerUrl: String? = null,
    val cast: List<CastMember>? = null,
    @SerializedName("originalLanguage")
    val originalLanguage: String = "en",
    val language: String? = null,
    val budget: String? = null,
    val revenue: Int? = null,
    @SerializedName("dominantColor")
    val dominantColor: String? = null,
    @SerializedName("recommendationReason")
    val recommendationReason: String? = null,
    @SerializedName("relevanceScore")
    val relevanceScore: Int? = null
) {
    val overview: String
        get() = synopsis ?: "Aucune description disponible."
    
    val genres: List<String>
        get() = genre
}

@Serializable
data class UserTasteProfile(
    @SerialName("_id")
    val id: String,
    val userId: String,
    val preferredGenres: List<String>,
    val preferredActors: List<String>,
    val preferredAmbiance: List<String>,
    val dominantEmotion: List<String>,
    val watchingPreferences: WatchingPreferences,
    val createdAt: String,
    val updatedAt: String
)

@Serializable
data class WatchingPreferences(
    val maxDuration: Int? = null,
    val watchingHours: List<Int>? = null,
    val watchingDays: List<String>? = null,
    val minRating: Double? = null
)

@Serializable
data class RecommendationRequest(
    val mood: String? = null,
    val availableTime: Int? = null,
    val excludeGenres: List<String>? = null,
    val includeGenres: List<String>? = null,
    val limit: Int = 5
)

@Serializable
data class RecommendationResponse(
    val movies: List<Movie>,
    val reason: String,
    val matchScore: Double
)

@Serializable
data class MovieReview(
    @SerialName("_id")
    val id: String,
    val userId: String,
    val movieId: String,
    val rating: Double,
    val emotion: String,
    val review: String,
    val watchedAt: String,
    val duration: Int,
    val createdAt: String
)

@Serializable
data class WatchingHistory(
    @SerialName("_id")
    val id: String,
    val userId: String,
    val movieId: String,
    val movie: Movie? = null,
    val startedAt: String,
    val finishedAt: String? = null,
    val watchedPercentage: Int,
    val createdAt: String
)

@Serializable
data class ViewingStatistics(
    val totalMoviesWatched: Int,
    val totalHoursWatched: Double,
    val favoriteGenre: String? = null,
    val averageRating: Double,
    val dominantMood: String? = null,
    val mostWatchedActor: String? = null,
    val streakDays: Int,
    val genreBreakdown: Map<String, Int>,
    val moodTrend: Map<String, Int>,
    val monthlyWatchedMovies: List<Int>
)

@Serializable
data class QuickSuggestion(
    val id: String = "",
    val movie: Movie,
    val reason: String,
    val matchPercentage: Int
)

@Serializable
data class ChatMessage(
    val id: String = "",
    val content: String,
    val isFromUser: Boolean,
    val timestamp: Long,
    val movieSuggestions: List<Movie>? = null,
    val metadata: Map<String, String>? = null
)

@Serializable
data class ChatbotRequest(
    val message: String,
    val conversationId: String? = null
)

@Serializable
data class ChatbotResponse(
    val reply: String,
    val movieSuggestions: List<Movie>? = null,
    val conversationId: String,
    val action: String? = null
)

@Serializable
data class ImageAnalysisRequest(
    val imageBase64: String,
    val analysisType: String
)

@Serializable
data class ImageAnalysisResponse(
    val detectedItems: List<String>,
    val suggestedMovies: List<Movie>,
    val confidence: Double,
    val ambiance: String? = null
)

@Serializable
data class FavoritesList(
    @SerialName("_id")
    val id: String,
    val userId: String,
    val name: String,
    val description: String? = null,
    val movies: List<String>,
    val createdAt: String,
    val isPublic: Boolean = false
)

@Serializable
data class Watchlist(
    @SerialName("_id")
    @com.google.gson.annotations.SerializedName("_id")
    val id: String,
    val userId: String,
    val name: String,
    val description: String? = null,
    val movies: List<WatchlistMovie> = emptyList(),
    val isDefault: Boolean = false,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

@Serializable
data class WatchlistMovie(
    val movieId: String,
    val addedAt: String,
    val movie: Movie
)

@Serializable
data class CreateWatchlistRequest(
    val name: String,
    val description: String? = null
)

@Serializable
data class AddToWatchlistRequest(
    val movieId: String,
    val watchlistId: String? = null,
    val watchlistName: String? = null
)

@Serializable
data class RemoveFromWatchlistRequest(
    val movieId: String,
    val watchlistId: String
)
