package tn.esprit.MOVIQ.services.games

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import io.ktor.client.*
import io.ktor.client.call.body
import io.ktor.client.request.*
import io.ktor.utils.io.charsets.Charsets
import tn.esprit.MOVIQ.Models.visual.VisualQuizQuestion

class TMDbService(
    private val client: HttpClient = HttpClient()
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
    suspend fun fetchPopularMovies(forceRefresh: Boolean = false): List<TMDBMovie> {
        // Return cached if available
        if (!forceRefresh && cachedMovies != null) {
            return cachedMovies!!
        }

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

        cachedMovies = allMovies
            .distinctBy { it.id }
            .filter { it.posterPath != null || it.backdropPath != null }

        return cachedMovies!!
    }


    // ---------------------------------------------------------
    // GENERATE VISUAL QUIZ QUESTION — Guarantees unique movies
    // ---------------------------------------------------------
    suspend fun generateVisualQuizQuestion(excluding: Set<Int> = emptySet()): VisualQuizQuestion? {

        val movies = fetchPopularMovies()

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