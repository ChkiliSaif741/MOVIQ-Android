package tn.esprit.MOVIQ.ModelViews.Recommendation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.Models.*
import tn.esprit.MOVIQ.services.RecommendationService
import tn.esprit.MOVIQ.services.AuthService
import io.ktor.client.HttpClient

class RecommendationViewModel(
    private val recommendationService: RecommendationService
) : ViewModel() {
    
    // MARK: - State Management
    private val _recommendations = MutableStateFlow<List<Movie>>(emptyList())
    val recommendations: StateFlow<List<Movie>> = _recommendations
    
    private val _userTasteProfile = MutableStateFlow<UserTasteProfile?>(null)
    val userTasteProfile: StateFlow<UserTasteProfile?> = _userTasteProfile
    
    private val _viewingStats = MutableStateFlow<ViewingStatistics?>(null)
    val viewingStats: StateFlow<ViewingStatistics?> = _viewingStats
    
    private val _trendingMovies = MutableStateFlow<List<Movie>>(emptyList())
    val trendingMovies: StateFlow<List<Movie>> = _trendingMovies
    
    private val _personalizedMovies = MutableStateFlow<List<Movie>>(emptyList())
    val personalizedMovies: StateFlow<List<Movie>> = _personalizedMovies
    
    private val _userProfile = MutableStateFlow<UserProfile?>(null)
    val userProfile: StateFlow<UserProfile?> = _userProfile
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading
    
    private val _isTrendingLoading = MutableStateFlow(false)
    val isTrendingLoading: StateFlow<Boolean> = _isTrendingLoading
    
    private val _isPersonalizedLoading = MutableStateFlow(false)
    val isPersonalizedLoading: StateFlow<Boolean> = _isPersonalizedLoading
    
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage
    
    private val _selectedMood = MutableStateFlow("all")
    val selectedMood: StateFlow<String> = _selectedMood
    
    private val _selectedDuration = MutableStateFlow<Int?>(null)
    val selectedDuration: StateFlow<Int?> = _selectedDuration
    
    private val _suggestionHistory = MutableStateFlow<List<Movie>>(emptyList())
    val suggestionHistory: StateFlow<List<Movie>> = _suggestionHistory
    
    // MARK: - Get Personalized Recommendations
    fun getRecommendations(
        mood: String? = null,
        availableTime: Int? = null,
        genres: List<String>? = null
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            
            try {
                val movies = recommendationService.getRecommendations(mood, availableTime, genres)
                _recommendations.value = movies
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Erreur lors du chargement des recommandations"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    // MARK: - Get Quick Suggestion
    fun getQuickSuggestion(mood: String? = null, availableTime: Int? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            
            try {
                val suggestion = recommendationService.getQuickSuggestion(mood, availableTime)
                if (suggestion != null) {
                    _recommendations.value = listOf(suggestion.movie)
                }
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Erreur lors du chargement de la suggestion"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    // MARK: - Get User Taste Profile
    fun getUserTasteProfile() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            
            try {
                val profile = recommendationService.getUserTasteProfile()
                _userTasteProfile.value = profile
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Erreur lors du chargement du profil"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    // MARK: - Get Viewing Statistics
    fun getViewingStatistics() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            
            try {
                val stats = recommendationService.getViewingStatistics()
                _viewingStats.value = stats
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Erreur lors du chargement des statistiques"
                println("❌ Error fetching viewing stats: ${e.message}")
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    // MARK: - Get User Profile
    fun getUserProfile() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            
            try {
                val profile = recommendationService.getUserProfile()
                _userProfile.value = profile
                println("✅ Loaded user profile: ${profile?.username}")
                
                // Load personalized recommendations
                getPersonalizedRecommendations(limit = 20)
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Erreur lors du chargement du profil utilisateur"
                println("❌ Error fetching user profile: ${e.message}")
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    // MARK: - Get Personalized Recommendations
    fun getPersonalizedRecommendations(limit: Int = 20) {
        viewModelScope.launch {
            _isPersonalizedLoading.value = true
            _errorMessage.value = null
            
            try {
                val movies = recommendationService.getPersonalizedRecommendations(limit)
                _personalizedMovies.value = movies
                println("✅ Loaded ${movies.size} personalized movies")
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Erreur lors du chargement des recommandations personnalisées"
                println("❌ Error fetching personalized recommendations: ${e.message}")
            } finally {
                _isPersonalizedLoading.value = false
            }
        }
    }
    
    // MARK: - Get Trending Movies
    fun getTrendingMovies(timeframe: String = "week", limit: Int = 5) {
        viewModelScope.launch {
            _isTrendingLoading.value = true
            _errorMessage.value = null
            
            try {
                val movies = recommendationService.getTrendingMovies(timeframe, limit)
                _trendingMovies.value = movies
                println("✅ Loaded ${movies.size} trending movies")
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Erreur lors du chargement des tendances"
                println("❌ Error fetching trending movies: ${e.message}")
            } finally {
                _isTrendingLoading.value = false
            }
        }
    }
    
    // MARK: - Get Similar Movies
    fun getSimilarMovies(movieId: String, limit: Int = 10): StateFlow<List<Movie>> {
        val similarMovies = MutableStateFlow<List<Movie>>(emptyList())
        
        viewModelScope.launch {
            try {
                val movies = recommendationService.getSimilarMovies(movieId, limit)
                similarMovies.value = movies
            } catch (e: Exception) {
                println("❌ Error fetching similar movies: ${e.message}")
            }
        }
        
        return similarMovies
    }
    
    // MARK: - Get Movie Details
    fun getMovieDetails(movieId: String): StateFlow<Movie?> {
        val movieDetails = MutableStateFlow<Movie?>(null)
        
        viewModelScope.launch {
            try {
                val movie = recommendationService.getMovieDetails(movieId)
                movieDetails.value = movie
            } catch (e: Exception) {
                println("❌ Error fetching movie details: ${e.message}")
            }
        }
        
        return movieDetails
    }
    
    // MARK: - Add Movie Review
    fun addMovieReview(movieId: String, rating: Double, emotion: String, review: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            
            try {
                val success = recommendationService.addMovieReview(movieId, rating, emotion, review)
                if (success) {
                    // Refresh stats and profile after adding review
                    getViewingStatistics()
                    getUserTasteProfile()
                }
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Erreur lors de l'ajout de l'avis"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    // MARK: - Analyze Image for Visual Search
    fun analyzeImage(imageBase64: String, analysisType: String = "ambiance") {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            
            try {
                val response = recommendationService.analyzeImage(imageBase64, analysisType)
                if (response != null) {
                    _recommendations.value = response.recommendedMovies
                }
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Erreur lors de l'analyse de l'image"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    // MARK: - Update Selected Mood
    fun setSelectedMood(mood: String) {
        _selectedMood.value = mood
    }
    
    // MARK: - Update Selected Duration
    fun setSelectedDuration(duration: Int?) {
        _selectedDuration.value = duration
    }
    
    // MARK: - Get Suggestion History
    fun getSuggestionHistory(limit: Int = 4) {
        viewModelScope.launch {
            try {
                val history = recommendationService.getSuggestionHistory(limit)
                // Extract movies from QuickSuggestion objects
                val movies = history.map { it.movie }
                _suggestionHistory.value = movies
                println("✅ Loaded ${movies.size} suggestion history items")
            } catch (e: Exception) {
                println("❌ Error fetching suggestion history: ${e.message}")
                _suggestionHistory.value = emptyList()
            }
        }
    }
    
    // MARK: - Clear Error
    fun clearError() {
        _errorMessage.value = null
    }
}
