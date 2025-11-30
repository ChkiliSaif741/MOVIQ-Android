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
    
    // MARK: - Universe Type Tracking
    private val _universeType = MutableStateFlow<String?>(null) // "company", "writer", or "cousins"
    val universeType: StateFlow<String?> = _universeType.asStateFlow()
    
    private val _universeEntityId = MutableStateFlow<Int?>(null)
    val universeEntityId: StateFlow<Int?> = _universeEntityId.asStateFlow()
    
    // MARK: - View State (Zoom, Pan)
    private val _zoomLevel = MutableStateFlow(2.0f) // Consistent zoom for all universe types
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
            // Don't clear cousins so we can navigate back
            _universeType.value = "company"
            _universeEntityId.value = companyId
            
            try {
                val exploration = recommendationService.exploreByProductionCompany(companyId, limit)
                _productionCompanyExploration.value = exploration
                
                // Also load the full universe visualization
                val universe = recommendationService.getCinematicUniverse(companyId = companyId, limit = limit)
                _universe.value = universe
                _zoomLevel.value = 2.0f // Consistent zoom level
                _panOffset.value = Offset.Zero
            } catch (e: Exception) {
                _errorMessage.value = "Error loading universe: ${e.message}"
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
            // Don't clear cousins so we can navigate back
            _universeType.value = "writer"
            _universeEntityId.value = writerId
            
            try {
                val exploration = recommendationService.exploreByWriter(writerId, limit)
                _writerExploration.value = exploration
                
                // Also load the full universe visualization
                val universe = recommendationService.getCinematicUniverse(writerId = writerId, limit = limit)
                _universe.value = universe
                _zoomLevel.value = 2.0f // Consistent zoom level
                _panOffset.value = Offset.Zero
            } catch (e: Exception) {
                _errorMessage.value = "Error loading universe: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    // MARK: - Load Cousins Universe (Navigation)
    fun loadCousinsUniverse() {
        val cousins = _cinematicCousins.value ?: return
        
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _universeType.value = "cousins"
            _universeEntityId.value = null
            
            try {
                // Use existing data
                val universe = convertCousinsToUniverse(cousins)
                _universe.value = universe
                _zoomLevel.value = 2.0f
                _panOffset.value = Offset.Zero
            } catch (e: Exception) {
                _errorMessage.value = "Error loading cousins: ${e.message}"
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
            _universeType.value = "cousins"
            _universeEntityId.value = null
            
            try {
                val cousins = recommendationService.findCinematicCousins(movieId, limit)
                _cinematicCousins.value = cousins
                
                // Convert cousins to universe format for display
                if (cousins != null) {
                    val universe = convertCousinsToUniverse(cousins)
                    _universe.value = universe
                    _zoomLevel.value = 2.0f // Consistent zoom level
                    _panOffset.value = Offset.Zero
                }
            } catch (e: Exception) {
                _errorMessage.value = "Error finding cousins: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    // MARK: - Convert Cousins to Universe
    private fun convertCousinsToUniverse(cousins: CinematicCousins): CinematicUniverse {
        val allMovies = listOf(cousins.sourceMovie) + cousins.cousins
        val totalMovies = allMovies.size
        
        // Create nodes - source movie in center, cousins arranged in a circle
        val nodes = mutableListOf<UniverseNode>()
        
        // Source movie at center (0, 0)
        val sourceYear = cousins.sourceMovie.releaseDate?.substringBefore("-")?.toIntOrNull()
        nodes.add(
            UniverseNode(
                id = cousins.sourceMovie.id,
                title = cousins.sourceMovie.title,
                x = 0.0,
                y = 0.0,
                size = 20.0, // Encore plus grand pour le film source
                rating = cousins.sourceMovie.rating,
                posterUrl = cousins.sourceMovie.posterUrl,
                releaseDate = cousins.sourceMovie.releaseDate,
                genres = cousins.sourceMovie.genre,
                year = sourceYear
            )
        )
        
        // Cousins arranged in a circle around the source (rayon réduit pour rapprocher)
        val radius = 200.0 // Augmenté pour mieux espacer les nœuds
        val angleStep = 2 * Math.PI / cousins.cousins.size
        
        cousins.cousins.forEachIndexed { index, movie ->
            val angle = index * angleStep
            val x = radius * Math.cos(angle)
            val y = radius * Math.sin(angle)
            val year = movie.releaseDate?.substringBefore("-")?.toIntOrNull()
            
            nodes.add(
                UniverseNode(
                    id = movie.id,
                    title = movie.title,
                    x = x,
                    y = y,
                    size = 35.0, // Encore plus grand pour les cousins
                    rating = movie.rating,
                    posterUrl = movie.posterUrl,
                    releaseDate = movie.releaseDate,
                    genres = movie.genre,
                    year = year
                )
            )
        }
        
        // Create links from source to each cousin
        val links = cousins.cousins.map { cousin ->
            UniverseLink(
                source = cousins.sourceMovie.id,
                target = cousin.id,
                type = "cousin",
                strength = 0.8, // Strong connection
                sharedGenres = cousins.sourceMovie.genre.intersect(cousin.genre.toSet()).toList()
            )
        }
        
        // Calculate stats
        val ratings = allMovies.mapNotNull { it.rating }
        val averageRating = if (ratings.isNotEmpty()) ratings.average() else 0.0
        val years = allMovies.mapNotNull { it.releaseDate?.substringBefore("-")?.toIntOrNull() }
        val minYear = years.minOrNull() ?: 2000
        val maxYear = years.maxOrNull() ?: 2024
        
        val stats = UniverseStats(
            totalMovies = totalMovies,
            averageRating = averageRating,
            yearRange = YearRange(min = minYear, max = maxYear)
        )
        
        // Create clusters based on genres
        val genreGroups = allMovies.flatMap { movie ->
            movie.genre.map { genre -> genre to movie.id }
        }.groupBy { it.first }
            .map { (genre, pairs) ->
                UniverseCluster(
                    genre = genre,
                    movieIds = pairs.map { it.second }.distinct(),
                    size = pairs.size
                )
            }
        
        return CinematicUniverse(
            nodes = nodes,
            links = links,
            clusters = genreGroups,
            stats = stats
        )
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
        _zoomLevel.value = 2.0f // Consistent reset zoom level
        _panOffset.value = Offset.Zero
    }
    
    fun setZoom(zoom: Float) {
        _zoomLevel.value = zoom.coerceIn(0.5f, 8f) // Augmenté la limite max pour permettre plus de zoom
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

