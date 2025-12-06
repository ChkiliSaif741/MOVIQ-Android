package tn.esprit.MOVIQ.viewmodels.games

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.services.games.ScoreService
import tn.esprit.MOVIQ.Models.games.LeaderboardEntry
import tn.esprit.MOVIQ.Models.games.UserStats
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

class LeaderboardViewModel : ViewModel() {

    private val scoreService = ScoreService()

    init {
        println("🎯 LeaderboardViewModel initialized")
    }

    var leaderboard by mutableStateOf<List<LeaderboardEntry>>(emptyList())
        private set

    var userStats by mutableStateOf<UserStats?>(null)
        private set

    var userRank by mutableStateOf<Int?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var isRefreshing by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    private var hasLoaded = false

    // Load leaderboard data
    fun loadLeaderboard(userId: String? = null) {
        if (hasLoaded) {
            println("⏭️ Leaderboard already loaded, skipping")
            return
        }
        
        hasLoaded = true
        viewModelScope.launch {
            isLoading = true
            errorMessage = null

            try {
                // Fetch leaderboard
                println("🔄 Fetching leaderboard...")
                val fetchedLeaderboard = scoreService.getLeaderboard("emoji-movie")
                println("✅ Fetched ${fetchedLeaderboard.size} leaderboard entries")
                
                leaderboard = fetchedLeaderboard
                println("✅ Leaderboard state updated")

                // Fetch user stats and rank if userId is provided
                if (userId != null) {
                    println("🔄 Fetching user stats for $userId...")
                    val fetchedStats = scoreService.getUserStats(userId)
                    println("✅ Fetched user stats: $fetchedStats")
                    
                    userStats = fetchedStats
                    println("✅ UserStats state updated")
                    
                    println("🔄 Fetching user rank for $userId...")
                    val fetchedRank = scoreService.getUserRank(userId, "emoji-movie")
                    println("✅ Fetched user rank: $fetchedRank")
                    
                    userRank = fetchedRank
                    println("✅ UserRank state updated")
                }

                println("✅ All data loaded successfully")
            } catch (e: Exception) {
                errorMessage = "Failed to load leaderboard: ${e.message}"
                println("❌ Error loading leaderboard: ${e.message}")
                e.printStackTrace()
            } finally {
                println("🏁 Setting isLoading = false")
                isLoading = false
                println("🏁 isLoading set to false")
            }
        }
    }

    // Refresh leaderboard
    fun refresh(userId: String? = null) {
        viewModelScope.launch {
            isRefreshing = true
            errorMessage = null

            try {
                leaderboard = scoreService.getLeaderboard("emoji-movie")

                if (userId != null) {
                    userStats = scoreService.getUserStats(userId)
                    userRank = scoreService.getUserRank(userId, "emoji-movie")
                }

                println("✅ Leaderboard refreshed")
            } catch (e: Exception) {
                errorMessage = "Failed to refresh leaderboard: ${e.message}"
                println("❌ Error refreshing leaderboard: ${e.message}")
                e.printStackTrace()
            } finally {
                isRefreshing = false
            }
        }
    }

    fun clearError() {
        errorMessage = null
    }
}
