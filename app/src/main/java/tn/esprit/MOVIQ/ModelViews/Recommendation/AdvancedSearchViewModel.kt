package tn.esprit.MOVIQ.ModelViews.Recommendation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.Models.*
import tn.esprit.MOVIQ.services.RecommendationService

class AdvancedSearchViewModel(
    private val recommendationService: RecommendationService = RecommendationService.getInstance()
) : ViewModel() {
    
    // MARK: - Search Query State
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()
    
    // MARK: - Search Results State
    private val _searchResults = MutableStateFlow<List<Movie>>(emptyList())
    val searchResults: StateFlow<List<Movie>> = _searchResults.asStateFlow()
    
    private val _totalResults = MutableStateFlow(0)
    val totalResults: StateFlow<Int> = _totalResults.asStateFlow()
    
    private val _currentPage = MutableStateFlow(1)
    val currentPage: StateFlow<Int> = _currentPage.asStateFlow()
    
    private val _totalPages = MutableStateFlow(0)
    val totalPages: StateFlow<Int> = _totalPages.asStateFlow()
    
    private val _hasMorePages = MutableStateFlow(false)
    val hasMorePages: StateFlow<Boolean> = _hasMorePages.asStateFlow()
    
    // MARK: - Loading States
    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()
    
    private val _isLoadingMore = MutableStateFlow(false)
    val isLoadingMore: StateFlow<Boolean> = _isLoadingMore.asStateFlow()
    
    // MARK: - Suggestions State
    private val _suggestions = MutableStateFlow<List<SearchSuggestion>>(emptyList())
    val suggestions: StateFlow<List<SearchSuggestion>> = _suggestions.asStateFlow()
    
    private val _showSuggestions = MutableStateFlow(false)
    val showSuggestions: StateFlow<Boolean> = _showSuggestions.asStateFlow()
    
    // MARK: - Filters State
    private val _filters = MutableStateFlow(AdvancedSearchRequest())
    val filters: StateFlow<AdvancedSearchRequest> = _filters.asStateFlow()
    
    private val _activeFiltersCount = MutableStateFlow(0)
    val activeFiltersCount: StateFlow<Int> = _activeFiltersCount.asStateFlow()
    
    // MARK: - Error State
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()
    
    // MARK: - Debounce Job
    private var searchJob: Job? = null
    private var suggestionsJob: Job? = null
    
    // MARK: - Update Search Query
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        _showSuggestions.value = query.isNotEmpty()
        
        // Debounce search suggestions
        suggestionsJob?.cancel()
        suggestionsJob = viewModelScope.launch {
            delay(300) // 300ms debounce
            if (query.trim().length >= 2) {
                fetchSuggestions(query)
            } else {
                _suggestions.value = emptyList()
            }
        }
    }
    
    // MARK: - Fetch Suggestions
    private suspend fun fetchSuggestions(query: String) {
        try {
            val suggestions = recommendationService.getSearchSuggestions(query, 10)
            _suggestions.value = suggestions
        } catch (e: Exception) {
            println("Error fetching suggestions: ${e.message}")
            _suggestions.value = emptyList()
        }
    }
    
    // MARK: - Select Suggestion
    fun selectSuggestion(suggestion: SearchSuggestion) {
        _searchQuery.value = suggestion.title
        _showSuggestions.value = false
        _suggestions.value = emptyList()
        performSearch()
    }
    
    // MARK: - Update Filters
    fun updateFilters(update: (AdvancedSearchRequest) -> AdvancedSearchRequest) {
        val updated = update(_filters.value)
        _filters.value = updated
        updateActiveFiltersCount()
    }
    
    fun setGenres(genres: List<String>) {
        updateFilters { it.copy(genres = genres.takeIf { it.isNotEmpty() }) }
    }
    
    fun setActors(actors: List<String>) {
        updateFilters { it.copy(actors = actors.takeIf { it.isNotEmpty() }) }
    }
    
    fun setDirector(director: String?) {
        updateFilters { it.copy(director = director?.takeIf { it.isNotBlank() }) }
    }
    
    fun setYearRange(from: Int?, to: Int?) {
        updateFilters { it.copy(yearFrom = from, yearTo = to) }
    }
    
    fun setRatingRange(min: Double?, max: Double?) {
        updateFilters { it.copy(minRating = min, maxRating = max) }
    }
    
    fun setDurationRange(min: Int?, max: Int?) {
        updateFilters { it.copy(minDuration = min, maxDuration = max) }
    }
    
    fun setSortBy(sortBy: String, sortOrder: String = "desc") {
        updateFilters { it.copy(sortBy = sortBy, sortOrder = sortOrder) }
    }
    
    fun clearFilters() {
        _filters.value = AdvancedSearchRequest()
        updateActiveFiltersCount()
    }
    
    private fun updateActiveFiltersCount() {
        val filters = _filters.value
        var count = 0
        
        if (!filters.genres.isNullOrEmpty()) count++
        if (!filters.actors.isNullOrEmpty()) count++
        if (filters.director != null) count++
        if (filters.yearFrom != null || filters.yearTo != null) count++
        if (filters.minRating != null || filters.maxRating != null) count++
        if (filters.minDuration != null || filters.maxDuration != null) count++
        if (!filters.countries.isNullOrEmpty()) count++
        if (!filters.languages.isNullOrEmpty()) count++
        if (filters.availability != null) count++
        if (filters.minRottenTomatoesScore != null) count++
        
        _activeFiltersCount.value = count
    }
    
    // MARK: - Perform Search
    fun performSearch() {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _isSearching.value = true
            _errorMessage.value = null
            _currentPage.value = 1
            
            try {
                val request = _filters.value.copy(
                    query = _searchQuery.value.takeIf { it.isNotBlank() },
                    page = 1,
                    limit = 20
                )
                
                val response = recommendationService.advancedSearch(request)
                
                if (response != null) {
                    _searchResults.value = response.movies
                    _totalResults.value = response.total
                    _currentPage.value = response.page
                    _totalPages.value = response.totalPages
                    _hasMorePages.value = response.page < response.totalPages
                } else {
                    _searchResults.value = emptyList()
                    _totalResults.value = 0
                    _totalPages.value = 0
                    _hasMorePages.value = false
                }
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Erreur lors de la recherche"
                _searchResults.value = emptyList()
            } finally {
                _isSearching.value = false
            }
        }
    }
    
    // MARK: - Load More Results
    fun loadMoreResults() {
        if (_isLoadingMore.value || !_hasMorePages.value) return
        
        viewModelScope.launch {
            _isLoadingMore.value = true
            _errorMessage.value = null
            
            try {
                val nextPage = _currentPage.value + 1
                val request = _filters.value.copy(
                    query = _searchQuery.value.takeIf { it.isNotBlank() },
                    page = nextPage,
                    limit = 20
                )
                
                val response = recommendationService.advancedSearch(request)
                
                if (response != null) {
                    _searchResults.value = _searchResults.value + response.movies
                    _currentPage.value = response.page
                    _totalPages.value = response.totalPages
                    _hasMorePages.value = response.page < response.totalPages
                }
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Erreur lors du chargement"
            } finally {
                _isLoadingMore.value = false
            }
        }
    }
    
    // MARK: - Clear Search
    fun clearSearch() {
        _searchQuery.value = ""
        _searchResults.value = emptyList()
        _suggestions.value = emptyList()
        _showSuggestions.value = false
        _totalResults.value = 0
        _currentPage.value = 1
        _totalPages.value = 0
        _hasMorePages.value = false
        _errorMessage.value = null
    }
    
    // MARK: - Hide Suggestions
    fun hideSuggestions() {
        _showSuggestions.value = false
    }
}

