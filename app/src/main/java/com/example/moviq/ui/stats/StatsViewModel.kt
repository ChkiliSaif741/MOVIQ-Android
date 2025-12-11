package com.example.moviq.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

enum class StatsPeriod {
    WEEK, MONTH, YEAR, ALL_TIME
}

data class UserStats(
    val moviesWatched: Int = 0,
    val actorsDiscovered: Int = 0,
    val totalWatchTime: String = "0h",
    val currentStreak: Int = 0,
    val hoursThisWeek: Int = 0,
    val averagePerDay: String = "0h",
    val moviesTrend: Double = 0.0,
    val actorsTrend: Double = 0.0,
    val timeTrend: Double = 0.0,
    val streakTrend: Double = 0.0
)

data class ActivityDataItem(
    val day: String,
    val count: Int
)

data class GenreDataItem(
    val name: String,
    val count: Int,
    val percentage: Double
)

data class TopActorItem(
    val name: String,
    val moviesCount: Int,
    val rank: Int
)

class StatsViewModel : ViewModel() {
    
    private val _stats = MutableStateFlow(UserStats())
    val stats: StateFlow<UserStats> = _stats.asStateFlow()
    
    private val _activityData = MutableStateFlow<List<ActivityDataItem>>(emptyList())
    val activityData: StateFlow<List<ActivityDataItem>> = _activityData.asStateFlow()
    
    private val _genreData = MutableStateFlow<List<GenreDataItem>>(emptyList())
    val genreData: StateFlow<List<GenreDataItem>> = _genreData.asStateFlow()
    
    private val _topActors = MutableStateFlow<List<TopActorItem>>(emptyList())
    val topActors: StateFlow<List<TopActorItem>> = _topActors.asStateFlow()
    
    private val _watchTimeProgress = MutableStateFlow(0.0)
    val watchTimeProgress: StateFlow<Double> = _watchTimeProgress.asStateFlow()
    
    private var currentPeriod: StatsPeriod = StatsPeriod.WEEK
    
    fun loadStats() {
        viewModelScope.launch {
            // Simuler un chargement
            delay(500)
            loadMockData()
        }
    }
    
    fun changePeriod(period: StatsPeriod) {
        currentPeriod = period
        loadStats()
    }
    
    private fun loadMockData() {
        // Stats principales
        _stats.value = UserStats(
            moviesWatched = 127,
            actorsDiscovered = 45,
            totalWatchTime = "156h 30m",
            currentStreak = 7,
            hoursThisWeek = 12,
            averagePerDay = "1h 45m",
            moviesTrend = 15.5,
            actorsTrend = 8.3,
            timeTrend = -5.2,
            streakTrend = 12.0
        )
        
        // Données d'activité (7 derniers jours)
        _activityData.value = listOf(
            ActivityDataItem("Lun", 2),
            ActivityDataItem("Mar", 3),
            ActivityDataItem("Mer", 1),
            ActivityDataItem("Jeu", 4),
            ActivityDataItem("Ven", 5),
            ActivityDataItem("Sam", 3),
            ActivityDataItem("Dim", 2)
        )
        
        // Genres préférés
        _genreData.value = listOf(
            GenreDataItem("Action", 35, 0.75),
            GenreDataItem("Comédie", 28, 0.60),
            GenreDataItem("Drame", 25, 0.53),
            GenreDataItem("Science-Fiction", 20, 0.43),
            GenreDataItem("Thriller", 19, 0.40)
        )
        
        // Top acteurs
        _topActors.value = listOf(
            TopActorItem("Leonardo DiCaprio", 12, 1),
            TopActorItem("Margot Robbie", 10, 2),
            TopActorItem("Tom Hardy", 9, 3),
            TopActorItem("Scarlett Johansson", 8, 4),
            TopActorItem("Ryan Gosling", 7, 5)
        )
        
        // Progression du temps de visionnage (objectif: 20h/semaine)
        _watchTimeProgress.value = (_stats.value.hoursThisWeek / 20.0).coerceAtMost(1.0)
    }
    
    // Fonction pour charger les vraies données depuis l'API
    fun loadStatsFromAPI() {
        viewModelScope.launch {
            try {
                // TODO: Implémenter l'appel API
                // val response = statsRepository.getUserStats(currentPeriod)
                // _stats.value = response.stats
                // etc.
                
                // Pour l'instant, utiliser les données mock
                loadMockData()
            } catch (e: Exception) {
                // Gérer l'erreur
                e.printStackTrace()
                loadMockData()
            }
        }
    }
}
