package tn.esprit.MOVIQ.Models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import com.google.gson.annotations.SerializedName

@Serializable
data class CastMember(
    val id: Int,
    val name: String,
    val character: String,
    @SerialName("profilePath")
    @SerializedName("profilePath")
    val profilePath: String? = null
) {
    val profileUrl: String?
        get() = profilePath?.let { path ->
            val cleanPath = if (path.startsWith("/")) path else "/$path"
            "https://image.tmdb.org/t/p/w185$cleanPath"
        }
    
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
data class ActorDetails(
    val id: Int,
    val name: String,
    val biography: String? = null,
    val birthday: String? = null,
    val deathday: String? = null,
    val placeOfBirth: String? = null,
    val knownForDepartment: String? = null,
    val profilePath: String? = null,
    val profileUrl: String? = null,
    val popularity: Double = 0.0,
    val gender: Int = 0,
    val alsoKnownAs: List<String> = emptyList(),
    val totalMovies: Int = 0,
    val averageRating: String = "0.0",
    val topGenres: List<String> = emptyList(),
    val profileImages: List<ProfileImage> = emptyList(),
    val recentMovies: List<ActorMovie> = emptyList()
)

@Serializable
data class ProfileImage(
    val url: String? = null,
    val aspectRatio: Double = 0.667,
    val height: Int = 0,
    val width: Int = 0
)

@Serializable
data class ActorMovie(
    val id: String,
    val title: String,
    val character: String = "",
    val releaseDate: String? = null,
    val posterPath: String? = null,
    val posterUrl: String? = null,
    val rating: Double = 0.0
)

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

@Serializable
data class WatchProvider(
    @SerialName("provider_id")
    @SerializedName("provider_id")
    val id: Int,
    @SerialName("provider_name")
    @SerializedName("provider_name")
    val name: String,
    @SerialName("logo_path")
    @SerializedName("logo_path")
    val logoPath: String? = null,
    val link: String? = null,
    @SerialName("display_priority")
    @SerializedName("display_priority")
    val displayPriority: Int? = null,
    val price: String? = null,
    val currency: String? = null,
    @SerialName("formattedPrice")
    @SerializedName("formattedPrice")
    val formattedPrice: String? = null
) {
    val logoUrl: String?
        get() = logoPath?.let { "https://image.tmdb.org/t/p/w300$it" }
    
    // Get platform-specific link (points to JustWatch which shows prices)
    val platformLink: String?
        get() = link
    
    // Display price if available
    val displayPrice: String?
        get() {
            // Try formattedPrice first (should have $ symbol already)
            if (!formattedPrice.isNullOrEmpty() && formattedPrice != "null") {
                return formattedPrice
            }
            
            // Build from price + currency if formattedPrice is empty
            if (!price.isNullOrEmpty() && price != "null" && !currency.isNullOrEmpty() && currency != "null") {
                val symbol = if (currency == "USD") "$" else currency
                    return "$symbol$price"
            }
            
            return null
        }
    
    // Deep link URLs for popular platforms
    fun getDeepLinkUrl(): String? {
        val providerDeepLinks = mapOf(
            "Netflix" to "nflx://",
            "Disney Plus" to "disneyplus://",
            "Amazon Prime Video" to "intent://play/",
            "Hulu" to "hulu://",
            "HBO Max" to "hbomax://",
            "Apple TV Plus" to "tv.apple.com",
            "Paramount Plus" to "paramountplus://",
            "Peacock" to "peacocktv://"
        )
        
        for ((providerName, deepLink) in providerDeepLinks) {
            if (name.contains(providerName)) {
                return deepLink
            }
        }
        
        return null
    }
}

@Serializable
data class WatchProvidersResponse(
    val flatrate: List<WatchProvider> = emptyList(),
    val rent: List<WatchProvider> = emptyList(),
    val buy: List<WatchProvider> = emptyList(),
    val link: String? = null,
    @SerialName("allRegions")
    @SerializedName("allRegions")
    val allRegions: Map<String, WatchProviderRegion>? = null
)

@Serializable
data class WatchProviderRegion(
    val link: String? = null,
    val flatrate: List<WatchProvider>? = null,
    val rent: List<WatchProvider>? = null,
    val buy: List<WatchProvider>? = null
)

@Serializable
data class RottenTomatoesReview(
    @SerialName("criticName")
    @SerializedName("criticName")
    val criticName: String,
    @SerialName("criticSource")
    @SerializedName("criticSource")
    val criticSource: String,
    @SerialName("rating")
    @SerializedName("rating")
    val rating: String = "",
    @SerialName("reviewText")
    @SerializedName("reviewText")
    val reviewText: String,
    @SerialName("url")
    @SerializedName("url")
    val url: String? = null,
    @SerialName("date")
    @SerializedName("date")
    val date: String? = null,
    @SerialName("isFresh")
    @SerializedName("isFresh")
    val isFresh: Boolean? = true
)

@Serializable
data class RottenTomatoesData(
    @SerialName("rottenTomatoesScore")
    @SerializedName("rottenTomatoesScore")
    val rottenTomatoesScore: Int = 0,
    @SerialName("audienceScore")
    @SerializedName("audienceScore")
    val audienceScore: Int = 0,
    @SerialName("reviews")
    @SerializedName("reviews")
    val reviews: List<RottenTomatoesReview> = emptyList(),
    @SerialName("url")
    @SerializedName("url")
    val url: String = "",
    @SerialName("consensus")
    @SerializedName("consensus")
    val consensus: String? = null,
    @SerialName("totalReviewsCount")
    @SerializedName("totalReviewsCount")
    val totalReviewsCount: Int? = null
)

@Serializable
data class MovieVideo(
    @SerialName("id")
    @SerializedName("id")
    val id: String,
    @SerialName("key")
    @SerializedName("key")
    val key: String,
    @SerialName("name")
    @SerializedName("name")
    val name: String,
    @SerialName("site")
    @SerializedName("site")
    val site: String = "YouTube",
    @SerialName("type")
    @SerializedName("type")
    val type: String,
    @SerialName("size")
    @SerializedName("size")
    val size: Int? = null,
    @SerialName("official")
    @SerializedName("official")
    val official: Boolean = false,
    @SerialName("publishedAt")
    @SerializedName("publishedAt")
    val publishedAt: String? = null,
    @SerialName("youtubeUrl")
    @SerializedName("youtubeUrl")
    val youtubeUrl: String? = null,
    @SerialName("thumbnailUrl")
    @SerializedName("thumbnailUrl")
    val thumbnailUrl: String? = null
) {
    val embedUrl: String
        get() = "https://www.youtube.com/embed/$key"
}

@Serializable
data class MovieVideosResponse(
    @SerialName("videos")
    @SerializedName("videos")
    val videos: List<MovieVideo> = emptyList(),
    @SerialName("trailers")
    @SerializedName("trailers")
    val trailers: List<MovieVideo> = emptyList(),
    @SerialName("teasers")
    @SerializedName("teasers")
    val teasers: List<MovieVideo> = emptyList(),
    @SerialName("mainTrailer")
    @SerializedName("mainTrailer")
    val mainTrailer: MovieVideo? = null
)

@Serializable
data class AdvancedSearchRequest(
    val query: String? = null,
    val genres: List<String>? = null,
    val actors: List<String>? = null,
    val director: String? = null,
    val yearFrom: Int? = null,
    val yearTo: Int? = null,
    val minRating: Double? = null,
    val maxRating: Double? = null,
    val minDuration: Int? = null,
    val maxDuration: Int? = null,
    val countries: List<String>? = null,
    val languages: List<String>? = null,
    val availability: String? = null,
    val minRottenTomatoesScore: Int? = null,
    val sortBy: String? = null,
    val sortOrder: String? = null,
    val page: Int? = null,
    val limit: Int? = null
)

@Serializable
data class AdvancedSearchResponse(
    val movies: List<Movie>,
    val total: Int,
    val page: Int,
    val totalPages: Int
)

@Serializable
data class SearchSuggestion(
    val id: String,
    val title: String,
    val releaseDate: String? = null,
    val posterUrl: String? = null
)

@Serializable
data class DailyTrailer(
    @SerialName("movieId")
    @SerializedName("movieId")
    val movieId: String,
    @SerialName("movieTitle")
    @SerializedName("movieTitle")
    val movieTitle: String,
    @SerialName("moviePoster")
    @SerializedName("moviePoster")
    val moviePoster: String? = null,
    @SerialName("movieBackdrop")
    @SerializedName("movieBackdrop")
    val movieBackdrop: String? = null,
    @SerialName("movieRating")
    @SerializedName("movieRating")
    val movieRating: Double = 0.0,
    @SerialName("movieReleaseDate")
    @SerializedName("movieReleaseDate")
    val movieReleaseDate: String? = null,
    @SerialName("trailerId")
    @SerializedName("trailerId")
    val trailerId: String,
    @SerialName("trailerKey")
    @SerializedName("trailerKey")
    val trailerKey: String,
    @SerialName("trailerName")
    @SerializedName("trailerName")
    val trailerName: String,
    @SerialName("trailerThumbnail")
    @SerializedName("trailerThumbnail")
    val trailerThumbnail: String,
    @SerialName("youtubeUrl")
    @SerializedName("youtubeUrl")
    val youtubeUrl: String,
    @SerialName("publishedAt")
    @SerializedName("publishedAt")
    val publishedAt: String? = null
)
