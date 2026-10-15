package tn.esprit.MOVIQ.services.games

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import io.ktor.client.*
import io.ktor.client.call.body
import io.ktor.client.request.*
import io.ktor.utils.io.charsets.Charsets
import tn.esprit.MOVIQ.Models.games.VisualQuizQuestion

class TMDbService(
    private val client: HttpClient = if (tn.esprit.MOVIQ.utils.DemoMode.enabled) HttpClient(tn.esprit.MOVIQ.utils.DemoMode.engine()) else HttpClient()
) {
    private val apiKey = "1e37cfc820cd3fd1100e13bcb642f3a0"
    private val baseUrl = "https://api.themoviedb.org/3"
    private val imageBaseUrl = "https://image.tmdb.org/t/p/w500"

    private val gson = Gson()

    // Cache movies to avoid repeated API calls
    private var cachedMovies: List<TMDBMovie>? = null

    // ---------------------------------------------------------
    // FETCH POPULAR MOVIES — Manual JSON Parsing (Fast, Safe)
    // ---------------------------------------------------------
    suspend fun fetchPopularMovies(
        forceRefresh: Boolean = false,
        genreId: Int? = null,
        companyId: Int? = null
    ): List<TMDBMovie> {
        // Build a cache key based on filters
        val cacheKey = "movies_${genreId ?: 0}_${companyId ?: 0}"
        
        // Simple memory cache for results
        // For simplicity in this task, we will fetch if filters are present
        // to ensure accuracy, or just skip global cache if filtered.

        val allMovies = mutableListOf<TMDBMovie>()

        for (page in 1..2) {   // ~40 movies max
            try {
                val responseBytes = client.get("$baseUrl/discover/movie") {
                    url {
                        parameters.append("api_key", apiKey)
                        parameters.append("sort_by", "popularity.desc")
                        parameters.append("include_adult", "false")
                        parameters.append("language", "en-US")
                        parameters.append("page", page.toString())
                        if (genreId != null) parameters.append("with_genres", genreId.toString())
                        if (companyId != null) parameters.append("with_companies", companyId.toString())
                    }
                }.body<ByteArray>()

                val json = responseBytes.toString(Charsets.UTF_8)
                val parsed = gson.fromJson(json, TMDBResponse::class.java)

                if (parsed?.results != null) {
                    allMovies.addAll(parsed.results)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        val filtered = allMovies
            .distinctBy { it.id }
            .filter { it.posterPath != null || it.backdropPath != null }

        return filtered
    }


    // ---------------------------------------------------------
    // GENERATE VISUAL QUIZ QUESTION — Guarantees unique movies
    // ---------------------------------------------------------
    suspend fun generateVisualQuizQuestion(
        excluding: Set<Int> = emptySet(),
        genreId: Int? = null,
        companyId: Int? = null
    ): VisualQuizQuestion? {

        val movies = fetchPopularMovies(genreId = genreId, companyId = companyId)

        // Filter out already-used movies
        val availableMovies = movies.filter { it.id !in excluding }

        // Need at least 4 unique movies for a question (1 correct + 3 wrong)
        if (availableMovies.size < 4) {
            return null
        }

        // Pick 4 random unique movies
        val selection = availableMovies.shuffled().take(4)
        val correct = selection.first()

        val imageUrl = when {
            correct.backdropPath != null -> "$imageBaseUrl${correct.backdropPath}"
            correct.posterPath != null -> "$imageBaseUrl${correct.posterPath}"
            else -> ""
        }

        return VisualQuizQuestion(
            imageUrl = imageUrl,
            correctTitle = correct.title,
            options = selection.map { it.title }.shuffled(),
            correctMovieId = correct.id
        )
    }


    // ---------------------------------------------------------
    // TMDB MODELS - Fixed with @SerializedName annotations
    // ---------------------------------------------------------
    data class TMDBMovie(
        val id: Int,
        val title: String,
        @SerializedName("backdrop_path")
        val backdropPath: String?,
        @SerializedName("poster_path")
        val posterPath: String?
    )

    data class TMDBResponse(
        val results: List<TMDBMovie>?
    )
}