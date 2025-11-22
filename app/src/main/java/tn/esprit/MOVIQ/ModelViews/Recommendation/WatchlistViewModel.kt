package tn.esprit.MOVIQ.ModelViews.Recommendation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.Models.*
import tn.esprit.MOVIQ.services.RecommendationService
import tn.esprit.MOVIQ.utils.TokenManager

class WatchlistViewModel(
    private val recommendationService: RecommendationService,
    private val tokenManager: TokenManager
) : ViewModel() {
    
    private val _watchlists = MutableStateFlow<List<Watchlist>>(emptyList())
    val watchlists: StateFlow<List<Watchlist>> = _watchlists
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading
    
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage
    
    fun loadWatchlists() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            
            try {
                val watchlists = recommendationService.getUserWatchlists()
                _watchlists.value = watchlists
                println("✅ Loaded ${watchlists.size} watchlists")
            } catch (e: Exception) {
                _errorMessage.value = "Impossible de charger les playlists: ${e.message}"
                println("❌ Error loading watchlists: $e")
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun createWatchlist(name: String, description: String? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            
            try {
                val watchlist = recommendationService.createWatchlist(
                    CreateWatchlistRequest(name = name, description = description)
                )
                _watchlists.value = _watchlists.value + watchlist
                println("✅ Watchlist created")
            } catch (e: Exception) {
                _errorMessage.value = "Impossible de créer la playlist: ${e.message}"
                println("❌ Error creating watchlist: $e")
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun addMovieToWatchlist(movieId: String, watchlistId: String? = null, watchlistName: String? = null) {
        viewModelScope.launch {
            _errorMessage.value = null
            
            println("📝 addMovieToWatchlist called:")
            println("   movieId: $movieId")
            println("   watchlistId: $watchlistId")
            println("   watchlistName: $watchlistName")
            
            try {
                val token = tokenManager.getAccessToken() ?: run {
                    _errorMessage.value = "Vous devez être connecté pour ajouter un film à votre watchlist"
                    return@launch
                }
                val watchlist = recommendationService.addMovieToWatchlist(
                    token,
                    AddToWatchlistRequest(movieId = movieId, watchlistId = watchlistId, watchlistName = watchlistName)
                )
                
                // Update the watchlist in the list
                val index = _watchlists.value.indexOfFirst { it.id == watchlist.id }
                if (index >= 0) {
                    val updatedList = _watchlists.value.toMutableList()
                    updatedList[index] = watchlist
                    _watchlists.value = updatedList
                } else {
                    _watchlists.value = _watchlists.value + watchlist
                }
                
                println("✅ Movie added to watchlist")
            } catch (e: Exception) {
                _errorMessage.value = "Impossible d'ajouter le film: ${e.message}"
                println("❌ Error adding movie to watchlist: $e")
            }
        }
    }
    
    fun removeMovieFromWatchlist(movieId: String, watchlistId: String) {
        viewModelScope.launch {
            _errorMessage.value = null
            
            try {
                val watchlist = recommendationService.removeMovieFromWatchlist(
                    RemoveFromWatchlistRequest(movieId = movieId, watchlistId = watchlistId)
                )
                
                // Update the watchlist in the list
                val index = _watchlists.value.indexOfFirst { it.id == watchlist.id }
                if (index >= 0) {
                    val updatedList = _watchlists.value.toMutableList()
                    updatedList[index] = watchlist
                    _watchlists.value = updatedList
                }
                
                println("✅ Movie removed from watchlist")
            } catch (e: Exception) {
                _errorMessage.value = "Impossible de retirer le film: ${e.message}"
                println("❌ Error removing movie from watchlist: $e")
            }
        }
    }
    
    fun deleteWatchlist(watchlistId: String) {
        viewModelScope.launch {
            _errorMessage.value = null
            
            try {
                val success = recommendationService.deleteWatchlist(watchlistId)
                if (success) {
                    _watchlists.value = _watchlists.value.filter { it.id != watchlistId }
                    println("✅ Watchlist deleted")
                }
            } catch (e: Exception) {
                _errorMessage.value = "Impossible de supprimer la playlist: ${e.message}"
                println("❌ Error deleting watchlist: $e")
            }
        }
    }
}

