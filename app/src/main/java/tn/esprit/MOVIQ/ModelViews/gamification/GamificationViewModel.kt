package tn.esprit.MOVIQ.ModelViews.gamification

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.Models.gamification.*
import tn.esprit.MOVIQ.services.GamificationService
import tn.esprit.MOVIQ.utils.TokenManager

class GamificationViewModel(application: Application) : AndroidViewModel(application) {
    private val service = GamificationService()
    private val tokenManager = TokenManager(application)

    var profile by mutableStateOf<GamificationProfile?>(null)
        private set

    var allAchievements by mutableStateOf<List<Achievement>>(emptyList())
        private set

    var allBadges by mutableStateOf<List<Badge>>(emptyList())
        private set

    var allCards by mutableStateOf<List<Card>>(emptyList())
        private set

    var allCollectionSets by mutableStateOf<List<CollectionSet>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun getUnlockedAchievements(): List<Achievement> {
        val userAchievements = profile?.achievements ?: emptyList()
        val unlockedIds = userAchievements.map { it.id }.toSet()
        return allAchievements.filter { it.id in unlockedIds }
    }

    fun getLockedAchievements(): List<Achievement> {
        val userAchievements = profile?.achievements ?: emptyList()
        val unlockedIds = userAchievements.map { it.id }.toSet()
        return allAchievements.filter { it.id !in unlockedIds }
    }

    fun loadData() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            
            val token = tokenManager.getAccessToken()
            if (token == null) {
                errorMessage = "Not authenticated"
                isLoading = false
                return@launch
            }

            try {
                // Parallel fetching if possible, but sequential is safer for error handling
                profile = service.getProfile(token)
                allAchievements = service.getAllAchievements(token)
                allBadges = service.getAllBadges(token)
                
                // Fetch collection sets which contain cards
                val sets = service.getCollection(token)
                allCollectionSets = sets
                
                // Flatten cards for easy access if needed
                val cards = mutableListOf<Card>()
                sets.forEach { set ->
                    set.cards?.let { cards.addAll(it) }
                }
                allCards = cards

            } catch (e: Exception) {
                errorMessage = e.message ?: "Failed to load gamification data"
                e.printStackTrace()
            } finally {
                isLoading = false
            }
        }
    }

    fun equipBadge(badgeId: String) {
        viewModelScope.launch {
            val token = tokenManager.getAccessToken() ?: return@launch
            val userId = tokenManager.getUserId() ?: return@launch
            
            try {
                val success = service.equipBadge(token, userId, badgeId)
                if (success) {
                    // Update local state immediately without full reload
                    val newBadge = allBadges.find { it.id == badgeId } 
                                 ?: profile?.badges?.find { it.id == badgeId }
                    
                    if (newBadge != null) {
                        profile = profile?.copy(equippedBadge = newBadge)
                    } else {
                        // Fallback if badge details not found locally
                        loadData()
                    }
                } else {
                    errorMessage = "Failed to equip badge"
                }
            } catch (e: Exception) {
                errorMessage = "Failed to equip badge: ${e.message}"
            }
        }
    }
}
