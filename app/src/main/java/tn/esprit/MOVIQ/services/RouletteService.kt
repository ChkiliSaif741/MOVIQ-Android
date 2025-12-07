package tn.esprit.MOVIQ.services

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import tn.esprit.MOVIQ.Models.*
import tn.esprit.MOVIQ.Models.PreferenceInsights
import tn.esprit.MOVIQ.Models.AnalyzePreferencesResponse
import tn.esprit.MOVIQ.utils.KtorConfig
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.get
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

import io.ktor.client.statement.bodyAsText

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
            
            // Si le backend retourne un cooldown, il peut le faire avec un 200 OK ou 201 Created (si swipe)
            // Mais pour getNextMovie c'est 200.
            val result: RouletteMovieResponse = response.body()
            
            println("🎬 getNextMovie response - movie: ${result.movie?.id}, cooldown: ${result.cooldown?.active}, status: ${response.status.value}")
            
            // VÉRIFIER LE COOLDOWN EN PREMIER (priorité absolue)
            if (result.cooldown != null && result.cooldown.active) {
                // Limite atteinte
                println("❌ Cooldown detected in response - remaining: ${result.cooldown.hours}h ${result.cooldown.minutes}m")
                return@withContext Result.failure(tn.esprit.MOVIQ.Models.RouletteCooldownException(result.cooldown))
            }

            if (result.movie != null) {
                Result.success(result.movie)
            } else {
                // Pas de film
                if (response.status.value == 404) {
                    Result.failure(Exception("Aucun film disponible pour le moment"))
                } else if (response.status.value == 200) {
                    // Status 200 mais pas de movie => probablement un cooldown
                    // Essayer d'obtenir les infos du cooldown via l'endpoint dédié
                    println("⚠️ Status 200 sans film - tentative de récupération du cooldown")
                    Result.failure(Exception("Daily limit reached - fetching cooldown info"))
                } else {
                    Result.failure(Exception("Erreur : aucun film retourné"))
                }
            }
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
            
            println("🎬 swipeMovie response - status: ${response.status.value}")
            
            // Essayer de parser comme une réponse normale d'abord (peut contenir cooldown)
            try {
                val result: RouletteMovieResponse = response.body()
                
                // Vérifier le cooldown même sur erreur 400
                if (result.cooldown != null && result.cooldown.active) {
                    println("❌ Cooldown detected in swipe response")
                    return@withContext Result.failure(tn.esprit.MOVIQ.Models.RouletteCooldownException(result.cooldown))
                }
                
                if (result.movie != null) {
                    Result.success(result.movie)
                } else {
                    if (response.status.value == 404) {
                        Result.failure(Exception("Aucun film disponible pour le moment"))
                    } else if (response.status.value == 400 || response.status.value == 429) {
                        // Erreur serveur, vérifier le message
                        Result.failure(Exception("Daily limit reached"))
                    } else {
                        Result.failure(Exception("Erreur : aucun film retourné"))
                    }
                }
            } catch (parseError: Exception) {
                // Si on ne peut pas parser comme RouletteMovieResponse, vérifier si c'est une erreur
                if (response.status.value == 400 || response.status.value == 429) {
                    try {
                        val errorBody: Map<String, String> = response.body()
                        val message = errorBody["message"] ?: ""
                        println("⚠️ Server error response: $message")
                        
                        if (message.contains("Limite quotidienne") || message.contains("Daily limit") || message.contains("quota")) {
                            return@withContext Result.failure(Exception("Daily limit reached - $message"))
                        }
                    } catch (e: Exception) {
                        println("Could not parse error body: ${e.message}")
                    }
                }
                Result.failure(parseError)
            }
        } catch (e: Exception) {
            println("❌ Error swiping movie: ${e.message}")
             val errorMsg = e.message ?: ""
            
            // Vérifier si c'est une erreur de limite quotidienne
            if (errorMsg.contains("Limite quotidienne") || errorMsg.contains("Daily limit") || errorMsg.contains("quota")) {
                Result.failure(Exception("Daily limit reached - $errorMsg"))
            }
            // Vérifier si c'est une erreur 404 (aucun film disponible)
            else if (errorMsg.contains("404") || errorMsg.contains("Not Found") || errorMsg.contains("Aucun film")) {
                Result.failure(Exception("Aucun film disponible pour le moment"))
            } else {
                Result.failure(e)
            }
        }
    }
    
    // MARK: - Reset Swipes
    suspend fun resetSwipes(token: String): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.post("$apiBaseURL/api/roulette/reset") {
                header("Authorization", "Bearer $token")
                contentType(ContentType.Application.Json)
            }
            
            if (response.status.value !in 200..299) {
                val errorBody = try { response.bodyAsText() } catch (e: Exception) { "" }
                return@withContext Result.failure(Exception("Erreur lors de la réinitialisation (status: ${response.status.value}) - $errorBody"))
            }
            
            val result: Map<String, Any> = response.body()
            val success = (result["success"] as? Boolean) ?: false
            Result.success(success)
        } catch (e: Exception) {
            println("❌ Error resetting swipes: ${e.message}")
            Result.failure(e)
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
    
    // MARK: - Get Cooldown Info
    suspend fun getCooldownInfo(token: String): Result<CooldownInfo> = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.get("$apiBaseURL/api/roulette/cooldown-info") {
                header("Authorization", "Bearer $token")
            }
            
            if (response.status.value == 404) {
                return@withContext Result.failure(Exception("Pas en cooldown"))
            }
            
            val result: CooldownInfo = response.body()
            Result.success(result)
        } catch (e: Exception) {
            println("❌ Error fetching cooldown info: ${e.message}")
            Result.failure(e)
        }
    }
    
    // MARK: - Get Preference Insights
    suspend fun getPreferenceInsights(token: String): Result<PreferenceInsights?> = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.get("$apiBaseURL/api/roulette/preferences/insights") {
                header("Authorization", "Bearer $token")
            }
            
            // Si 404, pas assez de données
            if (response.status.value == 404) {
                return@withContext Result.success(null)
            }
            
            if (response.status.value !in 200..299) {
                return@withContext Result.failure(Exception("Erreur lors de la récupération des insights (status: ${response.status.value})"))
            }
            
            val result: PreferenceInsights = response.body()
            Result.success(result)
        } catch (e: Exception) {
            println("❌ Error fetching preference insights: ${e.message}")
            // Si 404, retourner null au lieu d'une erreur
            if (e.message?.contains("404") == true || e.message?.contains("Not Found") == true) {
                Result.success(null)
            } else {
                Result.failure(e)
            }
        }
    }
    
    // MARK: - Analyze Preferences
    suspend fun analyzePreferences(token: String): Result<PreferenceInsights> = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.post("$apiBaseURL/api/roulette/preferences/analyze") {
                header("Authorization", "Bearer $token")
            }
            
            if (response.status.value == 404) {
                return@withContext Result.failure(Exception("Pas assez de données pour générer des insights. Swipez au moins 5 films."))
            }
            
            if (response.status.value !in 200..299) {
                return@withContext Result.failure(Exception("Erreur lors de l'analyse (status: ${response.status.value})"))
            }
            
            // Le backend retourne { success: true, message: "...", insights: {...} }
            val result: AnalyzePreferencesResponse = response.body()
            Result.success(result.insights)
        } catch (e: Exception) {
            println("❌ Error analyzing preferences: ${e.message}")
            Result.failure(e)
        }
    }
    
    // MARK: - Get AI Recommendations for Surprise Box (basées sur l'analyse IA de la roulette)
    suspend fun getAIRecommendations(token: String, limit: Int = 5): Result<List<Movie>> = withContext(Dispatchers.IO) {
        try {
            // Utiliser l'endpoint spécifique de la roulette qui utilise l'analyse IA des swipes
            val response = httpClient.get("$apiBaseURL/api/roulette/recommendations?limit=$limit") {
                header("Authorization", "Bearer $token")
            }
            
            if (response.status.value == 404) {
                return@withContext Result.failure(Exception("Pas assez de données pour générer des recommandations. Swipez au moins 5 films."))
            }
            
            if (response.status.value !in 200..299) {
                return@withContext Result.failure(Exception("Erreur lors de la récupération des recommandations (status: ${response.status.value})"))
            }
            
            val movies: List<Movie> = response.body()
            Result.success(movies)
        } catch (e: Exception) {
            println("❌ Error fetching AI recommendations: ${e.message}")
            Result.failure(e)
        }
    }
}

