package tn.esprit.MOVIQ.ModelViews.Recommendation

import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.Models.*
import tn.esprit.MOVIQ.services.RecommendationService

class CinematicUniverseViewModel(
    private val recommendationService: RecommendationService = RecommendationService.getInstance()
) : ViewModel() {
    
    // MARK: - Universe State
    private val _universe = MutableStateFlow<CinematicUniverse?>(null)
    val universe: StateFlow<CinematicUniverse?> = _universe.asStateFlow()
    
    private val _productionCompanyExploration = MutableStateFlow<ProductionCompanyExploration?>(null)
    val productionCompanyExploration: StateFlow<ProductionCompanyExploration?> = _productionCompanyExploration.asStateFlow()
    
    private val _writerExploration = MutableStateFlow<WriterExploration?>(null)
    val writerExploration: StateFlow<WriterExploration?> = _writerExploration.asStateFlow()
    
    private val _cinematicCousins = MutableStateFlow<CinematicCousins?>(null)
    val cinematicCousins: StateFlow<CinematicCousins?> = _cinematicCousins.asStateFlow()
    
    // MARK: - Selected Node State
    private val _selectedNode = MutableStateFlow<UniverseNode?>(null)
    val selectedNode: StateFlow<UniverseNode?> = _selectedNode.asStateFlow()
    
    // MARK: - Loading States
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()
    
    // MARK: - View State (Zoom, Pan)
    private val _zoomLevel = MutableStateFlow(1f)
    val zoomLevel: StateFlow<Float> = _zoomLevel.asStateFlow()
    
    private val _panOffset = MutableStateFlow(Offset.Zero)
    val panOffset: StateFlow<Offset> = _panOffset.asStateFlow()
    
    private val _showFilters = MutableStateFlow(false)
    val showFilters: StateFlow<Boolean> = _showFilters.asStateFlow()
    
    // MARK: - Filter State
    private val _selectedGenres = MutableStateFlow<Set<String>>(emptySet())
    val selectedGenres: StateFlow<Set<String>> = _selectedGenres.asStateFlow()
    
    private val _minRating = MutableStateFlow<Float?>(null)
    val minRating: StateFlow<Float?> = _minRating.asStateFlow()
    
    private val _yearRange = MutableStateFlow<Pair<Int?, Int?>>(null to null)
    val yearRange: StateFlow<Pair<Int?, Int?>> = _yearRange.asStateFlow()
    
    // MARK: - Load Universe by Production Company
    fun loadUniverseByCompany(companyId: Int, limit: Int = 30) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            
            try {
                val exploration = recommendationService.exploreByProductionCompany(companyId, limit)
                _productionCompanyExploration.value = exploration
                
                // Also load the full universe visualization
                val universe = recommendationService.getCinematicUniverse(companyId = companyId, limit = limit)
                _universe.value = universe
            } catch (e: Exception) {
                _errorMessage.value = "Erreur lors du chargement: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    // MARK: - Load Universe by Writer
    fun loadUniverseByWriter(writerId: Int, limit: Int = 30) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            
            try {
                val exploration = recommendationService.exploreByWriter(writerId, limit)
                _writerExploration.value = exploration
                
                // Also load the full universe visualization
                val universe = recommendationService.getCinematicUniverse(writerId = writerId, limit = limit)
                _universe.value = universe
            } catch (e: Exception) {
                _errorMessage.value = "Erreur lors du chargement: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    // MARK: - Find Cinematic Cousins
    fun findCousins(movieId: String, limit: Int = 10) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            
            try {
                val cousins = recommendationService.findCinematicCousins(movieId, limit)
                _cinematicCousins.value = cousins
            } catch (e: Exception) {
                _errorMessage.value = "Erreur lors de la recherche: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    // MARK: - Node Selection
    fun selectNode(nodeId: String) {
        val node = _universe.value?.nodes?.find { it.id == nodeId }
        _selectedNode.value = node
    }
    
    fun clearSelection() {
        _selectedNode.value = null
    }
    
    // MARK: - Zoom Controls
    fun zoomIn() {
        _zoomLevel.value = (_zoomLevel.value * 1.2f).coerceAtMost(5f)
    }
    
    fun zoomOut() {
        _zoomLevel.value = (_zoomLevel.value / 1.2f).coerceAtLeast(0.5f)
    }
    
    fun resetZoom() {
        _zoomLevel.value = 1f
        _panOffset.value = Offset.Zero
    }
    
    fun setZoom(zoom: Float) {
        _zoomLevel.value = zoom.coerceIn(0.5f, 5f)
    }
    
    // MARK: - Pan Controls
    fun pan(offset: Offset) {
        _panOffset.value = offset
    }
    
    fun resetPan() {
        _panOffset.value = Offset.Zero
    }
    
    // MARK: - Filter Controls
    fun toggleFilters() {
        _showFilters.value = !_showFilters.value
    }
    
    fun setSelectedGenres(genres: Set<String>) {
        _selectedGenres.value = genres
    }
    
    fun setMinRating(rating: Float?) {
        _minRating.value = rating
    }
    
    fun setYearRange(min: Int?, max: Int?) {
        _yearRange.value = min to max
    }
    
    fun clearFilters() {
        _selectedGenres.value = emptySet()
        _minRating.value = null
        _yearRange.value = null to null
    }
    
    // MARK: - Get Filtered Nodes
    fun getFilteredNodes(): List<UniverseNode> {
        val universe = _universe.value ?: return emptyList()
        var nodes = universe.nodes
        
        // Filter by genres
        val selectedGenres = _selectedGenres.value
        if (selectedGenres.isNotEmpty()) {
            nodes = nodes.filter { node ->
                node.genres.any { it in selectedGenres }
            }
        }
        
        // Filter by rating
        val minRating = _minRating.value
        if (minRating != null) {
            nodes = nodes.filter { node ->
                (node.rating ?: 0.0) >= minRating
            }
        }
        
        // Filter by year range
        val (minYear, maxYear) = _yearRange.value
        if (minYear != null || maxYear != null) {
            nodes = nodes.filter { node ->
                val year = node.year ?: return@filter false
                (minYear == null || year >= minYear) && (maxYear == null || year <= maxYear)
            }
        }
        
        return nodes
    }
    
    // MARK: - Get Available Genres
    fun getAvailableGenres(): Set<String> {
        return _universe.value?.nodes?.flatMap { it.genres }?.toSet() ?: emptySet()
    }
    
    // MARK: - Get Year Range from Universe
    fun getUniverseYearRange(): Pair<Int, Int> {
        val stats = _universe.value?.stats
        return if (stats != null) {
            stats.yearRange.min to stats.yearRange.max
        } else {
            2000 to 2024
        }
    }
}

