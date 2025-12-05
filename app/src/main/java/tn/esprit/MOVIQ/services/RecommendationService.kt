package tn.esprit.MOVIQ.services

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import tn.esprit.MOVIQ.Models.*
import tn.esprit.MOVIQ.Models.RottenTomatoesData
import tn.esprit.MOVIQ.utils.KtorConfig
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.get
import io.ktor.client.request.delete
import io.ktor.client.request.setBody
import io.ktor.client.request.parameter
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.URLBuilder
import io.ktor.http.encodedPath

class RecommendationService(private val httpClient: HttpClient) {
    
    private val apiBaseURL = KtorConfig.BASE_URL
    
    // MARK: - Get Personalized Recommendations
    suspend fun getRecommendations(
        mood: String? = null,
        availableTime: Int? = null,
        genres: List<String>? = null
    ): List<Movie> = withContext(Dispatchers.IO) {
        try {
            val request = RecommendationRequest(
                mood = mood,
                availableTime = availableTime,
                includeGenres = genres,
                limit = 5
            )
            
            val response = httpClient.post("$apiBaseURL/api/recommendations") {
                contentType(ContentType.Application.Json)
                setBody(request)
            }
            
            val result: RecommendationResponse = response.body()
            result.movies
        } catch (e: Exception) {
            println("❌ Error fetching recommendations: ${e.message}")
            emptyList()
        }
    }
    
    // MARK: - Get Quick Suggestion
    suspend fun getQuickSuggestion(
        mood: String? = null,
        availableTime: Int? = null
    ): QuickSuggestion? = withContext(Dispatchers.IO) {
        try {
            val request = RecommendationRequest(
                mood = mood,
                availableTime = availableTime,
                limit = 1
            )
            
            val response = httpClient.post("$apiBaseURL/api/recommendations/quick") {
                contentType(ContentType.Application.Json)
                setBody(request)
            }
            
            response.body<QuickSuggestion>()
        } catch (e: Exception) {
            println("❌ Error fetching quick suggestion: ${e.message}")
            e.printStackTrace()
            null
        }
    }
    
    // MARK: - Get User Taste Profile
    suspend fun getUserTasteProfile(): UserTasteProfile? = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.get("$apiBaseURL/api/recommendations/users/me/taste-profile")
            
            response.body<UserTasteProfile>()
        } catch (e: Exception) {
            println("❌ Error fetching taste profile: ${e.message}")
            null
        }
    }
    
    // MARK: - Get Viewing Statistics
    suspend fun getViewingStatistics(): ViewingStatistics? = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.get("$apiBaseURL/api/recommendations/users/me/statistics")
            
            response.body<ViewingStatistics>()
        } catch (e: Exception) {
            println("❌ Error fetching viewing statistics: ${e.message}")
            null
        }
    }
    
    // MARK: - Get User Profile
    suspend fun getUserProfile(): UserProfile? = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.get("$apiBaseURL/api/user/me")
            
            response.body<UserProfile>()
        } catch (e: Exception) {
            println("❌ Error fetching user profile: ${e.message}")
            null
        }
    }
    
    // MARK: - Get Personalized Recommendations Advanced
    suspend fun getPersonalizedRecommendations(limit: Int = 20): List<Movie> = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.get("$apiBaseURL/api/recommendations/personalized/advanced?limit=$limit")
            
            response.body<List<Movie>>()
        } catch (e: Exception) {
            println("❌ Error fetching personalized recommendations: ${e.message}")
            emptyList()
        }
    }
    
    // MARK: - Get Trending Movies
    suspend fun getTrendingMovies(timeframe: String = "week", limit: Int = 5): List<Movie> = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.get("$apiBaseURL/api/recommendations/movies/trending?timeframe=$timeframe&limit=$limit")
            
            response.body<List<Movie>>()
        } catch (e: Exception) {
            println("❌ Error fetching trending movies: ${e.message}")
            emptyList()
        }
    }
    
    // MARK: - Get Upcoming Movies
    suspend fun getUpcomingMovies(limit: Int = 20): List<Movie> = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.get("$apiBaseURL/api/recommendations/movies/upcoming?limit=$limit")
            
            response.body<List<Movie>>()
        } catch (e: Exception) {
            println("❌ Error fetching upcoming movies: ${e.message}")
            emptyList()
        }
    }
    
    // MARK: - Get Movies by Actor
    suspend fun getMoviesByActor(actorName: String, limit: Int? = null): List<Movie> = withContext(Dispatchers.IO) {
        try {
            val encodedActorName = java.net.URLEncoder.encode(actorName, "UTF-8")
            val limitParam = if (limit != null && limit > 0) "&limit=$limit" else "&limit=0"
            val response = httpClient.get("$apiBaseURL/api/recommendations/movies/by-actor?actorName=$encodedActorName$limitParam")
            
            response.body<List<Movie>>()
        } catch (e: Exception) {
            println("❌ Error fetching movies by actor: ${e.message}")
            emptyList()
        }
    }
    
    // MARK: - Get Actor Details
    suspend fun getActorDetails(actorId: Int): ActorDetails? = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.get("$apiBaseURL/api/recommendations/actor/$actorId")
            response.body<ActorDetails>()
        } catch (e: Exception) {
            println("❌ Error fetching actor details: ${e.message}")
            null
        }
    }
    
    // MARK: - Search Actor Details
    suspend fun searchActorDetails(actorName: String): ActorDetails? = withContext(Dispatchers.IO) {
        try {
            val encodedActorName = java.net.URLEncoder.encode(actorName, "UTF-8")
            val response = httpClient.get("$apiBaseURL/api/recommendations/actor/search/$encodedActorName")
            response.body<ActorDetails>()
        } catch (e: Exception) {
            println("❌ Error searching actor details: ${e.message}")
            null
        }
    }
    
    // MARK: - Get Actor Rumors
    suspend fun getActorRumors(actorIds: List<Int>): List<tn.esprit.MOVIQ.Models.ActorRumor> = withContext(Dispatchers.IO) {
        try {
            val idsParam = actorIds.joinToString(",")
            val response = httpClient.get("$apiBaseURL/api/recommendations/actor/rumors?actorIds=$idsParam")
            response.body<List<tn.esprit.MOVIQ.Models.ActorRumor>>()
        } catch (e: Exception) {
            println("❌ Error fetching actor rumors: ${e.message}")
            emptyList()
        }
    }
    
    // MARK: - Get Movies by Country
    suspend fun getMoviesByCountry(country: String, limit: Int = 10): List<Movie> = withContext(Dispatchers.IO) {
        try {
            val encodedCountry = java.net.URLEncoder.encode(country, "UTF-8")
            val response = httpClient.get("$apiBaseURL/api/recommendations/movies/by-country?country=$encodedCountry&limit=$limit")
            
            response.body<List<Movie>>()
        } catch (e: Exception) {
            println("❌ Error fetching movies by country: ${e.message}")
            emptyList()
        }
    }
    
    // MARK: - Get Similar Movies
    suspend fun getSimilarMovies(movieId: String, limit: Int = 10): List<Movie> = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.get("$apiBaseURL/api/recommendations/similar/$movieId?limit=$limit")
            
            response.body<List<Movie>>()
        } catch (e: Exception) {
            println("❌ Error fetching similar movies: ${e.message}")
            emptyList()
        }
    }
    
    // MARK: - Get Movie Details
    suspend fun getMovieDetails(movieId: String): Movie? = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.get("$apiBaseURL/api/recommendations/details/$movieId")
            
            response.body<Movie>()
        } catch (e: Exception) {
            println("❌ Error fetching movie details: ${e.message}")
            null
        }
    }
    
    // MARK: - Get Watch Providers
    suspend fun getWatchProviders(movieId: String): WatchProvidersResponse? = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.get("$apiBaseURL/api/recommendations/watch-providers/$movieId")
            val result = response.body<WatchProvidersResponse>()
            android.util.Log.d("WatchProviders", "🎬 Watch providers for movie $movieId: rent=${result.rent.size}, buy=${result.buy.size}, flatrate=${result.flatrate.size}")
            if (result.rent.isNotEmpty()) {
                result.rent.forEach { provider ->
                    android.util.Log.d("WatchProviders", "  Rent: ${provider.name} - price=${provider.price}, currency=${provider.currency}, formatted=${provider.formattedPrice}, displayPrice=${provider.displayPrice}")
                }
            }
            if (result.buy.isNotEmpty()) {
                result.buy.forEach { provider ->
                    android.util.Log.d("WatchProviders", "  Buy: ${provider.name} - price=${provider.price}, currency=${provider.currency}, formatted=${provider.formattedPrice}, displayPrice=${provider.displayPrice}")
                }
            }
            result
        } catch (e: Exception) {
            android.util.Log.e("WatchProviders", "❌ Error fetching watch providers: ${e.message}")
            null
        }
    }
    
    // MARK: - Get Rotten Tomatoes Reviews
    suspend fun getRottenTomatoesReviews(movieTitle: String, year: Int? = null): RottenTomatoesData? = withContext(Dispatchers.IO) {
        try {
            val encodedTitle = java.net.URLEncoder.encode(movieTitle, "UTF-8")
            val yearParam = if (year != null) "&year=$year" else ""
            val endpoint = "$apiBaseURL/api/recommendations/reviews/rotten-tomatoes?movieTitle=$encodedTitle$yearParam"
            
            val response = httpClient.get(endpoint)
            val result = response.body<RottenTomatoesData>()
            android.util.Log.d("RottenTomatoes", "✅ Loaded RT reviews for \"$movieTitle\": Critics=${result.rottenTomatoesScore}%, Audience=${result.audienceScore}%, Reviews=${result.reviews.size}")
            result
        } catch (e: Exception) {
            android.util.Log.e("RottenTomatoes", "❌ Error fetching Rotten Tomatoes reviews: ${e.message}")
            null
        }
    }
    
    // MARK: - Get Movie Videos/Trailers
    suspend fun getMovieVideos(movieId: String): MovieVideosResponse? = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.get("$apiBaseURL/api/recommendations/videos/$movieId")
            val result = response.body<MovieVideosResponse>()
            android.util.Log.d("MovieVideos", "✅ Loaded videos for movie $movieId: ${result.videos.size} videos, ${result.trailers.size} trailers")
            result
        } catch (e: Exception) {
            android.util.Log.e("MovieVideos", "❌ Error fetching movie videos: ${e.message}")
            null
        }
    }
    
    // MARK: - Get Daily Trailers
    suspend fun getDailyTrailers(limit: Int = 10): List<DailyTrailer> = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.get("$apiBaseURL/api/recommendations/trailers/daily?limit=$limit")
            val result = response.body<List<DailyTrailer>>()
            android.util.Log.d("DailyTrailers", "✅ Loaded ${result.size} daily trailers")
            result
        } catch (e: Exception) {
            android.util.Log.e("DailyTrailers", "❌ Error fetching daily trailers: ${e.message}")
            emptyList()
        }
    }
    
    // MARK: - Add Movie Review
    suspend fun addMovieReview(
        movieId: String,
        rating: Double,
        emotion: String,
        review: String
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val reviewData = mapOf(
                "movieId" to movieId,
                "rating" to rating,
                "emotion" to emotion,
                "review" to review,
                "watchedAt" to System.currentTimeMillis()
            )
            
            httpClient.post("$apiBaseURL/api/recommendations/reviews") {
                contentType(ContentType.Application.Json)
                setBody(reviewData)
            }
            
            true
        } catch (e: Exception) {
            println("❌ Error adding movie review: ${e.message}")
            false
        }
    }
    
    // MARK: - Analyze Image for Visual Search
    suspend fun analyzeImage(
        imageData: String,
        mimeType: String? = null,
        description: String? = null,
        analysisType: String = "ambiance"
    ): tn.esprit.MOVIQ.ModelViews.Recommendation.VisionAnalysisResult = withContext(Dispatchers.IO) {
        try {
            val request = mapOf(
                "imageData" to imageData,
                "mimeType" to (mimeType ?: "image/jpeg"),
                "description" to (description ?: ""),
                "analysisType" to analysisType
            )
            
            val response = httpClient.post("$apiBaseURL/api/vision/analyze") {
                contentType(ContentType.Application.Json)
                setBody(request)
            }
            
            response.body<tn.esprit.MOVIQ.ModelViews.Recommendation.VisionAnalysisResult>()
        } catch (e: Exception) {
            println("❌ Error analyzing image: ${e.message}")
            throw e
        }
    }
    
    // MARK: - Detect Film Subjects with Gemini
    suspend fun detectFilmSubjects(
        imageData: String,
        mimeType: String = "image/jpeg"
    ): tn.esprit.MOVIQ.ModelViews.Recommendation.GeminiFilmDetectionResult = withContext(Dispatchers.IO) {
        try {
            val request = mapOf(
                "imageData" to imageData,
                "mimeType" to mimeType
            )
            
            val response = httpClient.post("$apiBaseURL/api/vision/gemini/detect-film-subjects") {
                contentType(ContentType.Application.Json)
                setBody(request)
            }
            
            response.body<tn.esprit.MOVIQ.ModelViews.Recommendation.GeminiFilmDetectionResult>()
        } catch (e: Exception) {
            println("❌ Error detecting film subjects: ${e.message}")
            throw e
        }
    }
    
    // MARK: - Search Movies by Title
    suspend fun searchMoviesByTitle(movieTitle: String, limit: Int = 50): List<Movie> = withContext(Dispatchers.IO) {
        try {
            // Get trending movies and filter by title similarity
            val allMovies = getTrendingMovies(timeframe = "week", limit = limit)
            
            // Simple title matching
            val searchTitleLower = movieTitle.lowercase()
            val keyWords = searchTitleLower
                .replace(Regex("[0-9]"), "")
                .replace(Regex("[^a-z ]"), "")
                .trim()
                .split(" ")
                .filter { it.length > 2 }
            
            val moviesWithScores = allMovies.mapNotNull { movie ->
                val movieTitleLower = movie.title.lowercase()
                var score = 0.0
                
                // Exact match
                if (movieTitleLower.contains(searchTitleLower) || searchTitleLower.contains(movieTitleLower)) {
                    score = 1.0
                } else {
                    // Keyword matching
                    var matchingWords = 0
                    for (keyword in keyWords) {
                        if (movieTitleLower.contains(keyword)) {
                            matchingWords++
                        }
                    }
                    if (keyWords.isNotEmpty()) {
                        score = matchingWords.toDouble() / keyWords.size
                    }
                }
                
                if (score > 0.5) {
                    movie to score
                } else {
                    null
                }
            }.sortedByDescending { it.second }
            
            moviesWithScores.take(1).map { it.first }
        } catch (e: Exception) {
            println("❌ Error searching movies by title: ${e.message}")
            emptyList()
        }
    }
    
    // MARK: - Get Top Genres
    suspend fun getTopGenres(limit: Int = 5): Map<String, Int> = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.get("$apiBaseURL/api/recommendations/users/me/top-genres?limit=$limit")
            
            response.body<Map<String, Int>>()
        } catch (e: Exception) {
            println("❌ Error fetching top genres: ${e.message}")
            emptyMap()
        }
    }
    
    // MARK: - Get Mood Distribution
    suspend fun getMoodDistribution(): Map<String, Int> = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.get("$apiBaseURL/api/recommendations/users/me/mood-distribution")
            
            response.body<Map<String, Int>>()
        } catch (e: Exception) {
            println("❌ Error fetching mood distribution: ${e.message}")
            emptyMap()
        }
    }
    
    // MARK: - Get Suggestion History
    suspend fun getSuggestionHistory(limit: Int = 10): List<QuickSuggestion> = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.get("$apiBaseURL/api/recommendations/quick/history?limit=$limit")
            
            response.body<List<QuickSuggestion>>()
        } catch (e: Exception) {
            println("❌ Error fetching suggestion history: ${e.message}")
            emptyList()
        }
    }
    
    // MARK: - Get Analysis History
    suspend fun getAnalysisHistory(limit: Int = 10): List<tn.esprit.MOVIQ.ModelViews.Recommendation.VisionAnalysisHistory> = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.get("$apiBaseURL/api/vision/history?limit=$limit")
            
            response.body<List<tn.esprit.MOVIQ.ModelViews.Recommendation.VisionAnalysisHistory>>()
        } catch (e: Exception) {
            println("❌ Error fetching analysis history: ${e.message}")
            emptyList()
        }
    }
    
    // MARK: - Delete Analysis
    suspend fun deleteAnalysis(analysisId: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.post("$apiBaseURL/api/vision/history/$analysisId") {
                contentType(ContentType.Application.Json)
            }
            
            val result: Map<String, Boolean> = response.body()
            result["success"] ?: false
        } catch (e: Exception) {
            println("❌ Error deleting analysis: ${e.message}")
            false
        }
    }

    // MARK: - Register Validated Face Token
    suspend fun registerValidatedFaceToken(faceToken: String, actorName: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val request = mapOf(
                "faceToken" to faceToken,
                "actorName" to actorName
            )
            
            val response = httpClient.post("$apiBaseURL/api/vision/register-face-token") {
                contentType(ContentType.Application.Json)
                setBody(request)
            }
            
            val result: Map<String, Any> = response.body()
            (result["success"] as? Boolean) ?: false
        } catch (e: Exception) {
            println("❌ Error registering face token: ${e.message}")
            false
        }
    }

    // MARK: - Get Validated Tokens
    suspend fun getValidatedTokens(): List<tn.esprit.MOVIQ.ModelViews.Recommendation.ValidatedFaceToken> = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.get("$apiBaseURL/api/vision/validated-tokens")
            
            val result: Map<String, List<tn.esprit.MOVIQ.ModelViews.Recommendation.ValidatedFaceToken>> = response.body()
            result["tokens"] ?: emptyList()
        } catch (e: Exception) {
            println("❌ Error fetching validated tokens: ${e.message}")
            emptyList()
        }
    }

    // MARK: - Clear Validated Tokens
    suspend fun clearValidatedTokens(): Boolean = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.post("$apiBaseURL/api/vision/clear-validated-tokens") {
                contentType(ContentType.Application.Json)
            }
            
            val result: Map<String, Any> = response.body()
            (result["success"] as? Boolean) ?: false
        } catch (e: Exception) {
            println("❌ Error clearing validated tokens: ${e.message}")
            false
        }
    }
    
    // MARK: - Watchlist Methods
    suspend fun createWatchlist(request: CreateWatchlistRequest): Watchlist = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.post("$apiBaseURL/api/recommendations/watchlist") {
                contentType(ContentType.Application.Json)
                setBody(request)
            }
            
            response.body<Watchlist>()
        } catch (e: Exception) {
            println("❌ Error creating watchlist: ${e.message}")
            throw e
        }
    }
    
    suspend fun getUserWatchlists(): List<Watchlist> = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.get("$apiBaseURL/api/recommendations/watchlist")
            
            response.body<List<Watchlist>>()
        } catch (e: Exception) {
            println("❌ Error fetching watchlists: ${e.message}")
            emptyList()
        }
    }
    
    suspend fun getWatchlistById(watchlistId: String): Watchlist? = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.get("$apiBaseURL/api/recommendations/watchlist/$watchlistId")
            
            response.body<Watchlist>()
        } catch (e: Exception) {
            println("❌ Error fetching watchlist: ${e.message}")
            null
        }
    }
    
    suspend fun addMovieToWatchlist(token: String, request: AddToWatchlistRequest): Watchlist = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.post("$apiBaseURL/api/recommendations/watchlist/add") {
                header("Authorization", "Bearer $token")
                contentType(ContentType.Application.Json)
                setBody(request)
            }
            
            response.body<Watchlist>()
        } catch (e: Exception) {
            println("❌ Error adding movie to watchlist: ${e.message}")
            throw e
        }
    }
    
    suspend fun removeMovieFromWatchlist(request: RemoveFromWatchlistRequest): Watchlist = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.post("$apiBaseURL/api/recommendations/watchlist/remove") {
                contentType(ContentType.Application.Json)
                setBody(request)
            }
            
            response.body<Watchlist>()
        } catch (e: Exception) {
            println("❌ Error removing movie from watchlist: ${e.message}")
            throw e
        }
    }
    
    suspend fun deleteWatchlist(watchlistId: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.delete("$apiBaseURL/api/recommendations/watchlist/$watchlistId")
            
            val result: Map<String, Any> = response.body()
            (result["success"] as? Boolean) ?: false
        } catch (e: Exception) {
            println("❌ Error deleting watchlist: ${e.message}")
            false
        }
    }
    
    // MARK: - Advanced Search
    suspend fun advancedSearch(request: AdvancedSearchRequest): AdvancedSearchResponse? = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.post("$apiBaseURL/api/recommendations/search/advanced") {
                contentType(ContentType.Application.Json)
                setBody(request)
            }
            
            response.body<AdvancedSearchResponse>()
        } catch (e: Exception) {
            println("❌ Error in advanced search: ${e.message}")
            e.printStackTrace()
            null
        }
    }
    
    // MARK: - Search Suggestions
    suspend fun getSearchSuggestions(query: String, limit: Int = 10): List<SearchSuggestion> = withContext(Dispatchers.IO) {
        try {
            if (query.trim().length < 2) {
                return@withContext emptyList()
            }
            
            val response = httpClient.get("$apiBaseURL/api/recommendations/search/suggestions") {
                parameter("query", query)
                parameter("limit", limit)
            }
            
            response.body<List<SearchSuggestion>>()
        } catch (e: Exception) {
            println("❌ Error fetching search suggestions: ${e.message}")
            emptyList()
        }
    }
    
    // MARK: - Search Person (Actors/Directors)
    suspend fun searchPerson(query: String, limit: Int = 10): List<PersonSuggestion> = withContext(Dispatchers.IO) {
        try {
            if (query.trim().length < 2) {
                return@withContext emptyList()
            }
            
            val response = httpClient.get("$apiBaseURL/api/recommendations/search/person") {
                parameter("query", query)
                parameter("limit", limit)
            }
            
            response.body<List<PersonSuggestion>>()
        } catch (e: Exception) {
            println("❌ Error searching person: ${e.message}")
            emptyList()
        }
    }
    
    // MARK: - Saved Rumors
    suspend fun saveRumor(rumor: tn.esprit.MOVIQ.Models.ActorRumor): Boolean = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.post("$apiBaseURL/api/recommendations/rumors/save") {
                contentType(ContentType.Application.Json)
                setBody(rumor)
            }
            response.status.value in 200..299
        } catch (e: Exception) {
            println("❌ Error saving rumor: ${e.message}")
            false
        }
    }
    
    suspend fun removeSavedRumor(rumorId: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.delete("$apiBaseURL/api/recommendations/rumors/$rumorId")
            response.status.value in 200..299
        } catch (e: Exception) {
            println("❌ Error removing saved rumor: ${e.message}")
            false
        }
    }
    
    suspend fun getSavedRumors(): List<tn.esprit.MOVIQ.Models.ActorRumor> = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.get("$apiBaseURL/api/recommendations/rumors/saved")
            response.body<List<tn.esprit.MOVIQ.Models.ActorRumor>>()
        } catch (e: Exception) {
            println("❌ Error fetching saved rumors: ${e.message}")
            emptyList()
        }
    }
    
    suspend fun isRumorSaved(rumorId: String): Boolean = withContext(Dispatchers.IO) {
        try {
            data class SavedResponse(val saved: Boolean)
            val response = httpClient.get("$apiBaseURL/api/recommendations/rumors/$rumorId/saved")
            val result: SavedResponse = response.body()
            result.saved
        } catch (e: Exception) {
            println("❌ Error checking if rumor is saved: ${e.message}")
            false
        }
    }
    
    companion object {
        private var instance: RecommendationService? = null
        
        fun getInstance(): RecommendationService {
            return instance ?: RecommendationService(KtorConfig.client).also { instance = it }
        }
    }
    
    // ============================================
    // 🌌 CINEMATIC UNIVERSE EXPLORER
    // ============================================
    
    // MARK: - Explore by Production Company
    suspend fun exploreByProductionCompany(companyId: Int, limit: Int = 20): ProductionCompanyExploration? = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.get("$apiBaseURL/api/recommendations/universe/production-company/$companyId") {
                parameter("limit", limit)
            }
            
            response.body<ProductionCompanyExploration>()
        } catch (e: Exception) {
            println("❌ Error exploring production company: ${e.message}")
            e.printStackTrace()
            null
        }
    }
    
    // MARK: - Explore by Writer
    suspend fun exploreByWriter(writerId: Int, limit: Int = 20): WriterExploration? = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.get("$apiBaseURL/api/recommendations/universe/writer/$writerId") {
                parameter("limit", limit)
            }
            
            response.body<WriterExploration>()
        } catch (e: Exception) {
            println("❌ Error exploring writer: ${e.message}")
            e.printStackTrace()
            null
        }
    }
    
    // MARK: - Find Cinematic Cousins
    suspend fun findCinematicCousins(movieId: String, limit: Int = 10): CinematicCousins? = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.get("$apiBaseURL/api/recommendations/universe/cousins/$movieId") {
                parameter("limit", limit)
            }
            
            response.body<CinematicCousins>()
        } catch (e: Exception) {
            println("❌ Error finding cinematic cousins: ${e.message}")
            e.printStackTrace()
            null
        }
    }
    
    // MARK: - Get Cinematic Universe Visualization
    suspend fun getCinematicUniverse(
        companyId: Int? = null,
        writerId: Int? = null,
        limit: Int = 30
    ): CinematicUniverse? = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.get("$apiBaseURL/api/recommendations/universe/visualization") {
                if (companyId != null) {
                    parameter("companyId", companyId)
                }
                if (writerId != null) {
                    parameter("writerId", writerId)
                }
                parameter("limit", limit)
            }
            
            response.body<CinematicUniverse>()
        } catch (e: Exception) {
            println("❌ Error getting cinematic universe: ${e.message}")
            e.printStackTrace()
            null
        }
    }
}
