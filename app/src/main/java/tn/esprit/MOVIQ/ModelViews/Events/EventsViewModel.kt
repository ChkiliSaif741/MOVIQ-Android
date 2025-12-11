package tn.esprit.MOVIQ.ModelViews.Events

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.Models.*
import tn.esprit.MOVIQ.services.EventsService
import tn.esprit.MOVIQ.utils.KtorConfig
import tn.esprit.MOVIQ.utils.TokenManager

class EventsViewModel(
    private val eventsService: EventsService = EventsService.getInstance(),
    private val tokenManager: TokenManager? = null
) : ViewModel() {
    
    // MARK: - Events State
    private val _events = MutableStateFlow<List<Event>>(emptyList())
    val events: StateFlow<List<Event>> = _events.asStateFlow()
    
    private val _upcomingEvents = MutableStateFlow<List<Event>>(emptyList())
    val upcomingEvents: StateFlow<List<Event>> = _upcomingEvents.asStateFlow()
    
    private val _ongoingEvents = MutableStateFlow<List<Event>>(emptyList())
    val ongoingEvents: StateFlow<List<Event>> = _ongoingEvents.asStateFlow()
    
    private val _finishedEvents = MutableStateFlow<List<Event>>(emptyList())
    val finishedEvents: StateFlow<List<Event>> = _finishedEvents.asStateFlow()
    
    // MARK: - Selected Event State
    private val _selectedEvent = MutableStateFlow<Event?>(null)
    val selectedEvent: StateFlow<Event?> = _selectedEvent.asStateFlow()
    
    private val _eventDetails = MutableStateFlow<EventDetails?>(null)
    val eventDetails: StateFlow<EventDetails?> = _eventDetails.asStateFlow()
    
    // MARK: - Categories and Nominations
    private val _categories = MutableStateFlow<List<AwardCategory>>(emptyList())
    val categories: StateFlow<List<AwardCategory>> = _categories.asStateFlow()
    
    private val _nominations = MutableStateFlow<List<AwardNomination>>(emptyList())
    val nominations: StateFlow<List<AwardNomination>> = _nominations.asStateFlow()
    
    // MARK: - User Predictions
    private val _userPredictions = MutableStateFlow<UserPredictions?>(null)
    val userPredictions: StateFlow<UserPredictions?> = _userPredictions.asStateFlow()
    
    private val _userParticipation = MutableStateFlow<UserEventParticipation?>(null)
    val userParticipation: StateFlow<UserEventParticipation?> = _userParticipation.asStateFlow()
    
    // MARK: - Leaderboard
    private val _leaderboard = MutableStateFlow<List<LeaderboardEntry>>(emptyList())
    val leaderboard: StateFlow<List<LeaderboardEntry>> = _leaderboard.asStateFlow()
    
    // MARK: - Loading States
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _isLoadingDetails = MutableStateFlow(false)
    val isLoadingDetails: StateFlow<Boolean> = _isLoadingDetails.asStateFlow()
    
    private val _isLoadingPredictions = MutableStateFlow(false)
    val isLoadingPredictions: StateFlow<Boolean> = _isLoadingPredictions.asStateFlow()
    
    private val _isLoadingLeaderboard = MutableStateFlow(false)
    val isLoadingLeaderboard: StateFlow<Boolean> = _isLoadingLeaderboard.asStateFlow()
    
    private val _isMakingPrediction = MutableStateFlow(false)
    val isMakingPrediction: StateFlow<Boolean> = _isMakingPrediction.asStateFlow()
    
    // MARK: - Error State
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()
    
    // MARK: - Filter State
    private val _selectedEventType = MutableStateFlow<EventType?>(null)
    val selectedEventType: StateFlow<EventType?> = _selectedEventType.asStateFlow()
    
    // MARK: - Get Token
    private suspend fun getToken(): String? {
        return tokenManager?.getAccessToken() ?: KtorConfig.tokenManager?.getAccessToken()
    }
    
    // MARK: - Load All Events
    fun loadAllEvents(type: EventType? = null, limit: Int? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _selectedEventType.value = type
            
            try {
                val token = getToken()
                // Load all events without limit to get all available events
                val eventsList = eventsService.getAllEvents(status = null, type = type, limit = limit, token = token)
                _events.value = eventsList
                
                // Debug: Print event statuses
                eventsList.forEach { event ->
                    println("📋 Event: ${event.name}, Status: ${event.status} (${event.status?.name})")
                }
                
                // Filtrer par statut calculé basé sur les dates
                // Au lieu de se fier uniquement au statut de l'API, on vérifie les dates
                _upcomingEvents.value = eventsList.filter { 
                    it.calculatedStatus == EventStatus.UPCOMING 
                }
                _ongoingEvents.value = eventsList.filter { 
                    it.calculatedStatus == EventStatus.ONGOING 
                }
                _finishedEvents.value = eventsList.filter { 
                    it.calculatedStatus == EventStatus.FINISHED 
                }
                
                println("📊 Loaded ${eventsList.size} events")
                println("📊 Upcoming: ${_upcomingEvents.value.size}, Ongoing: ${_ongoingEvents.value.size}, Finished: ${_finishedEvents.value.size}")
            } catch (e: Exception) {
                _errorMessage.value = "Error loading events: ${e.message}"
                println("❌ Error loading events: ${e.message}")
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    // MARK: - Refresh Events (Scraping)
    fun refreshEvents() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            
            try {
                val token = getToken()
                val results = eventsService.refreshEvents(token)
                println("🔄 Refresh results: $results")
                // After refreshing from source, reload the list
                loadAllEvents(type = _selectedEventType.value)
            } catch (e: Exception) {
                _errorMessage.value = "Failed to refresh events: ${e.message}"
                println("❌ Error refreshing events: ${e.message}")
                _isLoading.value = false
            }
        }
    }
    
    // MARK: - Load Events by Status
    fun loadEventsByStatus(status: EventStatus, type: EventType? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            
            try {
                val token = getToken()
                // If type filter is active, use getAllEvents with both filters
                val eventsList = if (type != null) {
                    eventsService.getAllEvents(status = status, type = type, token = token)
                } else {
                    eventsService.getEventsByStatus(status, token)
                }
                
                // Filtrer côté client par statut calculé basé sur les dates
                // pour s'assurer que les dates correspondent au statut demandé
                val filteredEvents = eventsList.filter { it.calculatedStatus == status }
                
                when (status) {
                    EventStatus.UPCOMING -> _upcomingEvents.value = filteredEvents
                    EventStatus.ONGOING -> _ongoingEvents.value = filteredEvents
                    EventStatus.FINISHED -> _finishedEvents.value = filteredEvents
                }
            } catch (e: Exception) {
                _errorMessage.value = "Erreur lors du chargement: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    // MARK: - Load Event Details
    fun loadEventDetails(eventId: String) {
        viewModelScope.launch {
            _isLoadingDetails.value = true
            _errorMessage.value = null
            
            try {
                val token = getToken()
                val event = eventsService.getEventById(eventId, token)
                _selectedEvent.value = event
                
                val details = eventsService.getEventDetails(eventId, token)
                _eventDetails.value = details
                
                details?.let {
                    _categories.value = it.categories.map { cat -> cat.category }
                    _nominations.value = it.categories.flatMap { cat -> cat.nominations }
                }
            } catch (e: Exception) {
                _errorMessage.value = "Erreur lors du chargement des détails: ${e.message}"
            } finally {
                _isLoadingDetails.value = false
            }
        }
    }
    
    // MARK: - Load Categories
    fun loadCategories(eventId: String) {
        viewModelScope.launch {
            try {
                val token = getToken()
                val categoriesList = eventsService.getCategoriesByEvent(eventId, token)
                _categories.value = categoriesList
            } catch (e: Exception) {
                _errorMessage.value = "Erreur lors du chargement des catégories: ${e.message}"
            }
        }
    }
    
    // MARK: - Load Nominations
    fun loadNominations(categoryId: String) {
        viewModelScope.launch {
            try {
                val token = getToken()
                val nominationsList = eventsService.getNominationsByCategory(categoryId, token)
                _nominations.value = nominationsList
            } catch (e: Exception) {
                _errorMessage.value = "Erreur lors du chargement des nominations: ${e.message}"
            }
        }
    }
    
    // MARK: - Make Prediction
    fun makePrediction(eventId: String, categoryId: String, nominationId: String) {
        viewModelScope.launch {
            _isMakingPrediction.value = true
            _errorMessage.value = null
            
            try {
                val token = getToken()
                if (token == null) {
                    _errorMessage.value = "Vous devez être connecté pour faire une prédiction"
                    return@launch
                }
                
                val request = MakePredictionRequest(
                    eventId = eventId,
                    categoryId = categoryId,
                    nominationId = nominationId
                )
                
                val participation = eventsService.makePrediction(request, token)
                if (participation != null) {
                    _userParticipation.value = participation
                    // Reload predictions
                    loadUserPredictions(eventId)
                }
            } catch (e: Exception) {
                _errorMessage.value = "Erreur lors de la prédiction: ${e.message}"
            } finally {
                _isMakingPrediction.value = false
            }
        }
    }
    
    // MARK: - Load User Predictions
    fun loadUserPredictions(eventId: String) {
        viewModelScope.launch {
            _isLoadingPredictions.value = true
            _errorMessage.value = null
            
            try {
                val token = getToken()
                if (token == null) {
                    _userPredictions.value = null
                    return@launch
                }
                
                val predictions = eventsService.getMyPredictions(eventId, token)
                _userPredictions.value = predictions
            } catch (e: Exception) {
                _errorMessage.value = "Erreur lors du chargement des prédictions: ${e.message}"
            } finally {
                _isLoadingPredictions.value = false
            }
        }
    }
    
    // MARK: - Load Leaderboard
    fun loadLeaderboard(eventId: String, limit: Int = 50) {
        viewModelScope.launch {
            _isLoadingLeaderboard.value = true
            _errorMessage.value = null
            
            try {
                val token = getToken()
                val leaderboardList = eventsService.getEventLeaderboard(eventId, limit, token)
                _leaderboard.value = leaderboardList
            } catch (e: Exception) {
                _errorMessage.value = "Erreur lors du chargement du classement: ${e.message}"
            } finally {
                _isLoadingLeaderboard.value = false
            }
        }
    }
    
    // MARK: - Load User Participation
    fun loadUserParticipation(eventId: String) {
        viewModelScope.launch {
            try {
                val token = getToken()
                if (token == null) {
                    _userParticipation.value = null
                    return@launch
                }
                
                val participation = eventsService.getMyParticipation(eventId, token)
                _userParticipation.value = participation
            } catch (e: Exception) {
                _errorMessage.value = "Erreur lors du chargement de la participation: ${e.message}"
            }
        }
    }
    
    // MARK: - Select Event
    fun selectEvent(event: Event) {
        _selectedEvent.value = event
        val eventId = event.id
        if (eventId != null && eventId.isNotBlank()) {
            loadEventDetails(eventId)
        } else {
            _errorMessage.value = "Event ID is missing"
        }
    }
    
    // MARK: - Clear Selection
    fun clearSelection() {
        _selectedEvent.value = null
        _eventDetails.value = null
        _categories.value = emptyList()
        _nominations.value = emptyList()
    }
    
    // MARK: - Clear Error
    fun clearError() {
        _errorMessage.value = null
    }
}

