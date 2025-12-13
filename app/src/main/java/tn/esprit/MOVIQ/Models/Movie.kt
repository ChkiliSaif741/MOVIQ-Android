package tn.esprit.MOVIQ.Models

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
import com.google.gson.annotations.SerializedName

@Serializable
data class CastMember(
    val id: Int,
    val name: String,
    val character: String = "",
    val profilePath: String? = null
) {
    val profileUrl: String?
        get() = profilePath?.let { "https://image.tmdb.org/t/p/w185$it" }
    
    val initials: String
        get() {
            val components = name.split(" ")
            return if (components.size >= 2) {
                components[0].take(1) + components[components.size - 1].take(1)
            } else {
                name.take(2)
            }
        }
    
    val backgroundColor: String
        get() {
            val colors = listOf("FF6B6B", "4DABF7", "51CF66", "FFD43B", "845EF7", "FF8787", "74C0FC", "94D82D")
            val hash = name.hashCode()
            return colors[Math.abs(hash) % colors.size]
        }
}

@Serializable
data class GenreCount(
    val genre: String,
    val count: Int,
    val percentage: Double
)

@Serializable
data class CareerMilestone(
    val year: Int,
    val title: String,
    val description: String,
    val type: String // "breakthrough", "award", "peak", "comeback"
)

@Serializable
data class DecadeStats(
    val decade: String, // "1990s", "2000s", etc.
    val movieCount: Int,
    val averageRating: Double,
    val topGenre: String,
    val bestMovie: String? = null
)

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
    val recentMovies: List<ActorMovie> = emptyList(),
    val genreDistribution: List<GenreCount> = emptyList(),
    val decadeStats: List<DecadeStats> = emptyList()
)

@Serializable
data class GenreCount(
    val genre: String,
    val count: Int,
    val percentage: Double
)

@Serializable
data class DecadeStats(
    val decade: String,
    val movieCount: Int,
    val averageRating: Double = 0.0,
    val topGenre: String = "",
    val bestMovie: String? = null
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
) {
    fun toMovie(): Movie {
        return Movie(
            id = id,
            title = title,
            posterUrl = posterUrl,
            releaseDate = releaseDate,
            rating = rating
        )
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
    val preferredDuration: Int = 120,
    val preferredTimeOfDay: String? = null,
    val preferredDayOfWeek: String? = null
)

@Serializable
data class ActorRumor(
    val id: String,
    val actorId: Int,
    val actorName: String,
    val actorProfileUrl: String? = null,
    val type: String, // "upcoming_project", "trending", "recent_release"
    val title: String,
    val content: String,
    val imageUrl: String? = null,
    val date: String,
    val source: String = "TMDB",
    val verified: Boolean = true
)

// MARK: - Recommendation Request/Response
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
    val matchScore: Double = 0.0
)

// MARK: - Movie Review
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

// MARK: - Watching History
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

// MARK: - Viewing Statistics
@Serializable
data class ViewingStatistics(
    val totalMoviesWatched: Int = 0,
    val totalHoursWatched: Double = 0.0,
    val favoriteGenre: String? = null,
    val averageRating: Double = 0.0,
    val dominantMood: String? = null,
    val mostWatchedActor: String? = null,
    val streakDays: Int,
    val genreBreakdown: Map<String, Int>? = emptyMap(),
    val moodTrend: Map<String, Int>? = emptyMap(),
    val monthlyWatchedMovies: List<Int> = emptyList()
)

// MARK: - Quick Suggestion
@Serializable
data class QuickSuggestion(
    val id: String = java.util.UUID.randomUUID().toString(),
    val movie: Movie,
    val reason: String,
    val matchPercentage: Int
)

// MARK: - Chat Message
@Serializable
data class ChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val content: String,
    val isFromUser: Boolean,
    val timestamp: Long = System.currentTimeMillis(),
    val movieSuggestions: List<Movie>? = null
)

// MARK: - Chatbot Request/Response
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

// MARK: - Image Analysis
@Serializable
data class ImageAnalysisRequest(
    val imageBase64: String,
    val analysisType: String = "ambiance" // "actor", "movie", "ambiance"
)

@Serializable
data class ImageAnalysisResponse(
    val detectedItems: List<String> = emptyList(),
    val suggestedMovies: List<Movie> = emptyList(),
    val confidence: Double = 0.0,
    val ambiance: String? = null
)

// MARK: - Favorites List
@Serializable
data class FavoritesList(
    @SerialName("_id")
    val id: String,
    val userId: String,
    val name: String,
    val description: String? = null,
    val movies: List<String> = emptyList(),
    val createdAt: String,
    val isPublic: Boolean = false
)

// MARK: - Watchlist
@Serializable
data class Watchlist(
    @SerialName("_id")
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

// MARK: - Watchlist DTOs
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

// MARK: - Rotten Tomatoes
@Serializable
data class RottenTomatoesReview(
    val id: String = java.util.UUID.randomUUID().toString(),
    val criticName: String,
    val criticSource: String,
    val rating: String,
    val reviewText: String,
    val url: String? = null,
    val date: String? = null,
    val isFresh: Boolean? = null
)

@Serializable
data class RottenTomatoesData(
    val rottenTomatoesScore: Int,
    val audienceScore: Int,
    val reviews: List<RottenTomatoesReview> = emptyList(),
    val url: String,
    val consensus: String? = null,
    val totalReviewsCount: Int? = null
)

// MARK: - Advanced Search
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
data class PersonSuggestion(
    val id: Int,
    val name: String,
    val knownFor: String? = null, // "Acting" or "Directing"
    val profilePath: String? = null,
    val popularity: Double = 0.0
) {
    val profileUrl: String?
        get() = profilePath?.let { "https://image.tmdb.org/t/p/w185$it" }
}

// MARK: - Watch Providers
@Serializable
data class WatchProvider(
    @SerialName("provider_id")
    val id: Int,
    @SerialName("provider_name")
    val name: String,
    @SerialName("logo_path")
    val logoPath: String? = null,
    val link: String? = null,
    @SerialName("display_priority")
    val displayPriority: Int? = null,
    val price: String? = null,
    val currency: String? = null,
    val formattedPrice: String? = null
) {
    val logoUrl: String?
        get() = logoPath?.let { "https://image.tmdb.org/t/p/w300$it" }
    
    val platformLink: String?
        get() = link
    
    val displayPrice: String?
        get() {
            formattedPrice?.let { return it }
            price?.let { p -> currency?.let { c ->
                val symbol = if (c == "USD") "$" else c
                return "$symbol$p"
            }}
            return null
        }
    
    fun getDeepLinkUrl(): String? {
        link?.let { l ->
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
            
            providerDeepLinks.forEach { (providerName, deepLink) ->
                if (name.contains(providerName)) {
                    return deepLink
                }
            }
            return l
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
    val allRegions: Map<String, WatchProviderRegion>? = null
)

@Serializable
data class WatchProviderRegion(
    val link: String? = null,
    val flatrate: List<WatchProvider>? = null,
    val rent: List<WatchProvider>? = null,
    val buy: List<WatchProvider>? = null
)

// MARK: - Movie Videos
@Serializable
data class MovieVideo(
    val id: String,
    val key: String,
    val name: String,
    val site: String,
    val type: String,
    val size: Int? = null,
    val official: Boolean = false,
    val publishedAt: String? = null,
    val youtubeUrl: String? = null,
    val thumbnailUrl: String? = null
) {
    val embedUrl: String
        get() = "https://www.youtube.com/embed/$key"
}

@Serializable
data class MovieVideosResponse(
    val videos: List<MovieVideo> = emptyList(),
    val trailers: List<MovieVideo> = emptyList(),
    val teasers: List<MovieVideo> = emptyList(),
    val mainTrailer: MovieVideo? = null
)

// MARK: - Daily Trailer
@Serializable
data class DailyTrailer(
    val movieId: String,
    val movieTitle: String,
    val moviePoster: String? = null,
    val movieBackdrop: String? = null,
    val movieRating: Double = 0.0,
    val movieReleaseDate: String? = null,
    val trailerId: String,
    val trailerKey: String,
    val trailerName: String,
    val trailerThumbnail: String,
    val youtubeUrl: String,
    val publishedAt: String? = null
) {
    val id: String
        get() = movieId
}

// MARK: - Cinematic Universe Explorer Models
@Serializable
data class ProductionCompany(
    val id: Int,
    val name: String,
    @SerializedName("logoUrl")
    val logoUrl: String? = null
)

@Serializable
data class Writer(
    val id: Int,
    val name: String,
    val job: String? = null
)

@Serializable
data class MovieWithProduction(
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
    @SerializedName("productionCompanies")
    val productionCompanies: List<ProductionCompany> = emptyList(),
    val writers: List<Writer> = emptyList()
) {
    val overview: String
        get() = synopsis ?: "Aucune description disponible."
    
    val genres: List<String>
        get() = genre
}

@Serializable
data class ConstellationNode(
    val id: String,
    val title: String,
    val x: Double,
    val y: Double,
    val size: Double,
    val rating: Double? = null,
    @SerializedName("posterUrl")
    val posterUrl: String? = null,
    @SerializedName("releaseDate")
    val releaseDate: String? = null,
    @SerializedName("isCenter")
    val isCenter: Boolean = false
)

@Serializable
data class ConstellationLink(
    val source: String,
    val target: String,
    val strength: Double = 0.5
)

@Serializable
data class Constellation(
    val nodes: List<ConstellationNode>,
    val links: List<ConstellationLink>,
    val type: String
)

@Serializable
data class ProductionCompanyExploration(
    val type: String,
    val id: Int,
    val name: String,
    @SerializedName("logoUrl")
    val logoUrl: String? = null,
    val description: String? = null,
    val headquarters: String? = null,
    val movies: List<MovieWithProduction>,
    val constellation: Constellation,
    @SerializedName("totalMovies")
    val totalMovies: Int
)

@Serializable
data class WriterExploration(
    val type: String,
    val id: Int,
    val name: String,
    @SerializedName("profileUrl")
    val profileUrl: String? = null,
    val biography: String? = null,
    val movies: List<MovieWithProduction>,
    val constellation: Constellation,
    @SerializedName("totalMovies")
    val totalMovies: Int
)

@Serializable
data class CinematicCousins(
    @SerializedName("sourceMovie")
    val sourceMovie: MovieWithProduction,
    @SerializedName("primaryCompany")
    val primaryCompany: ProductionCompany,
    @SerializedName("primaryWriter")
    val primaryWriter: Writer,
    val cousins: List<MovieWithProduction>,
    @SerializedName("connectionStrength")
    val connectionStrength: String,
    val message: String
)

@Serializable
data class UniverseNode(
    val id: String,
    val title: String,
    val x: Double,
    val y: Double,
    val size: Double,
    val rating: Double? = null,
    @SerializedName("posterUrl")
    val posterUrl: String? = null,
    @SerializedName("releaseDate")
    val releaseDate: String? = null,
    val genres: List<String> = emptyList(),
    val year: Int? = null
)

@Serializable
data class UniverseLink(
    val source: String,
    val target: String,
    val type: String,
    val strength: Double = 0.3,
    @SerializedName("sharedGenres")
    val sharedGenres: List<String>? = null
)

@Serializable
data class UniverseCluster(
    val genre: String,
    @SerializedName("movieIds")
    val movieIds: List<String>,
    val size: Int
)

@Serializable
data class UniverseStats(
    @SerializedName("totalMovies")
    val totalMovies: Int,
    @SerializedName("averageRating")
    val averageRating: Double,
    @SerializedName("yearRange")
    val yearRange: YearRange
)

@Serializable
data class YearRange(
    val min: Int,
    val max: Int
)

@Serializable
data class CinematicUniverse(
    val nodes: List<UniverseNode>,
    val links: List<UniverseLink>,
    val clusters: List<UniverseCluster>,
    val stats: UniverseStats
)

