package tn.esprit.MOVIQ.services

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import tn.esprit.MOVIQ.Models.*
import tn.esprit.MOVIQ.utils.KtorConfig
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.get
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

class RouletteService(private val httpClient: HttpClient) {
    
    private val apiBaseURL = KtorConfig.BASE_URL
    
    // MARK: - Get Next Movie
    suspend fun getNextMovie(token: String, excludeMovieId: String? = null): Result<Movie> = withContext(Dispatchers.IO) {
        try {
            val url = if (excludeMovieId != null) {
                "$apiBaseURL/api/roulette/next?exclude=$excludeMovieId"
            } else {
                "$apiBaseURL/api/roulette/next"
            }
            
            val response = httpClient.get(url) {
                header("Authorization", "Bearer $token")
            }
            
            // Vérifier le code de statut HTTP AVANT de décoder le body
            if (response.status.value == 404) {
                val errorMessage = "Aucun film disponible pour le moment"
                println("❌ No movies available: 404")
                return@withContext Result.failure(Exception(errorMessage))
            }
            
            // Vérifier aussi si le status est dans la plage 2xx
            if (response.status.value !in 200..299) {
                val errorMessage = "Erreur lors de la récupération du film (status: ${response.status.value})"
                println("❌ Error fetching next movie: ${response.status.value}")
                return@withContext Result.failure(Exception(errorMessage))
            }
            
            val result: RouletteMovieResponse = response.body()
            Result.success(result.movie)
        } catch (e: Exception) {
            println("❌ Error fetching next movie: ${e.message}")
            // Vérifier si l'erreur contient 404 ou "Not Found"
            val errorMsg = e.message ?: ""
            if (errorMsg.contains("404") || errorMsg.contains("Not Found") || errorMsg.contains("Aucun film")) {
                Result.failure(Exception("Aucun film disponible pour le moment"))
            } else {
                Result.failure(e)
            }
        }
    }
    
    // MARK: - Swipe Movie
    suspend fun swipeMovie(token: String, movieId: String, action: SwipeAction): Result<Movie> = withContext(Dispatchers.IO) {
        try {
            val request = SwipeMovieRequest(movieId = movieId, action = action)
            
            val response = httpClient.post("$apiBaseURL/api/roulette/swipe") {
                header("Authorization", "Bearer $token")
                contentType(ContentType.Application.Json)
                setBody(request)
            }
            
            // Vérifier le code de statut HTTP AVANT de décoder le body
            if (response.status.value == 404) {
                val errorMessage = "Aucun film disponible pour le moment"
                println("❌ No movies available after swipe: 404")
                return@withContext Result.failure(Exception(errorMessage))
            }
            
            // Vérifier aussi si le status est dans la plage 2xx
            if (response.status.value !in 200..299) {
                val errorMessage = "Erreur lors du swipe (status: ${response.status.value})"
                println("❌ Error swiping movie: ${response.status.value}")
                return@withContext Result.failure(Exception(errorMessage))
            }
            
            val result: RouletteMovieResponse = response.body()
            Result.success(result.movie)
        } catch (e: Exception) {
            println("❌ Error swiping movie: ${e.message}")
            // Vérifier si l'erreur contient 404 ou "Not Found"
            val errorMsg = e.message ?: ""
            if (errorMsg.contains("404") || errorMsg.contains("Not Found") || errorMsg.contains("Aucun film")) {
                Result.failure(Exception("Aucun film disponible pour le moment"))
            } else {
                Result.failure(e)
            }
        }
    }
    
    // MARK: - Get Stats
    suspend fun getStats(token: String): Result<RouletteStats> = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.get("$apiBaseURL/api/roulette/stats") {
                header("Authorization", "Bearer $token")
            }
            
            val result: RouletteStats = response.body()
            Result.success(result)
        } catch (e: Exception) {
            println("❌ Error fetching stats: ${e.message}")
            Result.failure(e)
        }
    }
}

