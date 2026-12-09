package tn.esprit.MOVIQ.ModelViews

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.utils.KtorConfig
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import androidx.compose.ui.graphics.Color

// MARK: - Data Models
@Serializable
data class UserStatsData(
    val moviesWatched: Int = 0,
    val actorsDiscovered: Int = 0,
    val totalWatchTime: String = "0h 0m",
    val currentStreak: Int = 0,
    val hoursThisWeek: Int = 0,
    val averagePerDay: String = "0.0",
    val moviesTrend: Double = 0.0,
    val actorsTrend: Double = 0.0,
    val timeTrend: Double = 0.0,
    val streakTrend: Double = 0.0
)

@Serializable
data class ActivityDataPoint(
    val day: String,
    val count: Int
)

@Serializable
data class GenreDataPoint(
    val name: String,
    val count: Int,
    val percentage: Double
)

@Serializable
data class TopActorData(
    val name: String,
    val appearances: Int,
    val imageUrl: String? = null
)

data class GenreWithColor(
    val name: String,
    val count: Int,
    val percentage: Double,
    val color: Color
)

enum class TimePeriod(val displayName: String, val apiValue: String) {
    WEEK("Semaine", "week"),
    MONTH("Mois", "month"),
    YEAR("Année", "year"),
    ALL_TIME("Total", "all")
}

class StatsViewModel : ViewModel() {

    private val json = Json { 
        ignoreUnknownKeys = true
        isLenient = true
    }

    // State flows
    private val _userStats = MutableStateFlow<UserStatsData?>(null)
    val userStats: StateFlow<UserStatsData?> = _userStats.asStateFlow()

    private val _activityData = MutableStateFlow<List<ActivityDataPoint>>(emptyList())
    val activityData: StateFlow<List<ActivityDataPoint>> = _activityData.asStateFlow()

    private val _genreData = MutableStateFlow<List<GenreWithColor>>(emptyList())
    val genreData: StateFlow<List<GenreWithColor>> = _genreData.asStateFlow()

    private val _topActors = MutableStateFlow<List<TopActorData>>(emptyList())
    val topActors: StateFlow<List<TopActorData>> = _topActors.asStateFlow()

    private val _selectedPeriod = MutableStateFlow(TimePeriod.WEEK)
    val selectedPeriod: StateFlow<TimePeriod> = _selectedPeriod.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    // Genre colors
    private val genreColors = listOf(
        Color(0xFFAA00FF), // Purple
        Color(0xFFFF1744), // Red
        Color(0xFF00E5FF), // Cyan
        Color(0xFFFFD600), // Yellow
        Color(0xFF76FF03), // Green
        Color(0xFFFF6E40), // Orange
        Color(0xFFE040FB), // Pink
        Color(0xFF536DFE)  // Indigo
    )

    init {
        loadMockData() // Load mock data by default
    }

    fun selectPeriod(period: TimePeriod) {
        _selectedPeriod.value = period
        loadStatsForPeriod(period)
    }

    fun loadStatsForPeriod(period: TimePeriod) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            try {
                // TODO: Replace with real API call
                // getUserStats(period.apiValue)
                // For now, load mock data
                loadMockData()
            } catch (e: Exception) {
                _error.value = "Erreur lors du chargement: ${e.message}"
                loadMockData() // Fallback to mock data
            } finally {
                _isLoading.value = false
            }
        }
    }

    private suspend fun getUserStats(period: String) {
        try {
            val token = KtorConfig.tokenManager?.getAccessToken()
            val response = KtorConfig.client.get("${KtorConfig.BASE_URL}/stats/user") {
                parameter("period", period)
                if (token != null) {
                    header("Authorization", "Bearer $token")
                }
            }

            if (response.status == HttpStatusCode.OK) {
                val body = response.bodyAsText()
                val stats = json.decodeFromString<UserStatsData>(body)
                _userStats.value = stats
            }
        } catch (e: Exception) {
            println("❌ Error fetching user stats: ${e.message}")
            throw e
        }
    }

    private suspend fun getActivityData(period: String) {
        try {
            val token = KtorConfig.tokenManager?.getAccessToken()
            val response = KtorConfig.client.get("${KtorConfig.BASE_URL}/stats/activity") {
                parameter("period", period)
                if (token != null) {
                    header("Authorization", "Bearer $token")
                }
            }

            if (response.status == HttpStatusCode.OK) {
                val body = response.bodyAsText()
                val activity = json.decodeFromString<List<ActivityDataPoint>>(body)
                _activityData.value = activity
            }
        } catch (e: Exception) {
            println("❌ Error fetching activity data: ${e.message}")
        }
    }

    private suspend fun getGenreDistribution() {
        try {
            val token = KtorConfig.tokenManager?.getAccessToken()
            val response = KtorConfig.client.get("${KtorConfig.BASE_URL}/stats/genres") {
                if (token != null) {
                    header("Authorization", "Bearer $token")
                }
            }

            if (response.status == HttpStatusCode.OK) {
                val body = response.bodyAsText()
                val genres = json.decodeFromString<List<GenreDataPoint>>(body)
                _genreData.value = genres.mapIndexed { index, genre ->
                    GenreWithColor(
                        name = genre.name,
                        count = genre.count,
                        percentage = genre.percentage,
                        color = genreColors[index % genreColors.size]
                    )
                }
            }
        } catch (e: Exception) {
            println("❌ Error fetching genre data: ${e.message}")
        }
    }

    private suspend fun getTopActors() {
        try {
            val token = KtorConfig.tokenManager?.getAccessToken()
            val response = KtorConfig.client.get("${KtorConfig.BASE_URL}/stats/top-actors") {
                if (token != null) {
                    header("Authorization", "Bearer $token")
                }
            }

            if (response.status == HttpStatusCode.OK) {
                val body = response.bodyAsText()
                val actors = json.decodeFromString<List<TopActorData>>(body)
                _topActors.value = actors
            }
        } catch (e: Exception) {
            println("❌ Error fetching top actors: ${e.message}")
        }
    }

    // Mock data for testing
    private fun loadMockData() {
        _userStats.value = UserStatsData(
            moviesWatched = 127,
            actorsDiscovered = 45,
            totalWatchTime = "156h 30m",
            currentStreak = 7,
            hoursThisWeek = 12,
            averagePerDay = "1.8",
            moviesTrend = 15.0,
            actorsTrend = 8.0,
            timeTrend = -5.0,
            streakTrend = 12.0
        )

        _activityData.value = listOf(
            ActivityDataPoint("Mon", 2),
            ActivityDataPoint("Tue", 4),
            ActivityDataPoint("Wed", 1),
            ActivityDataPoint("Thu", 6),
            ActivityDataPoint("Fri", 5),
            ActivityDataPoint("Sat", 3),
            ActivityDataPoint("Sun", 2)
        )

        _genreData.value = listOf(
            GenreWithColor("Action", 45, 32.1, genreColors[0]),
            GenreWithColor("Drama", 38, 27.1, genreColors[1]),
            GenreWithColor("Comedy", 25, 17.9, genreColors[2]),
            GenreWithColor("Thriller", 15, 10.7, genreColors[3]),
            GenreWithColor("Sci-Fi", 12, 8.6, genreColors[4]),
            GenreWithColor("Horror", 5, 3.6, genreColors[5])
        )

        _topActors.value = listOf(
            TopActorData("Leonardo DiCaprio", 12),
            TopActorData("Scarlett Johansson", 10),
            TopActorData("Tom Hanks", 9),
            TopActorData("Meryl Streep", 8),
            TopActorData("Denzel Washington", 7)
        )
    }

    fun clearError() {
        _error.value = null
    }
}
