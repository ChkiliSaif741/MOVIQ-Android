package tn.esprit.MOVIQ.ModelViews.Roulette

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.Models.Movie
import tn.esprit.MOVIQ.Models.SwipeAction
import tn.esprit.MOVIQ.Models.PreferenceInsights
import tn.esprit.MOVIQ.Models.AddToWatchlistRequest
import tn.esprit.MOVIQ.Models.CreateWatchlistRequest
import tn.esprit.MOVIQ.services.RouletteService
import tn.esprit.MOVIQ.services.RecommendationService
import tn.esprit.MOVIQ.utils.TokenManager
import kotlinx.coroutines.Dispatchers

data class SwipeState(
    val offsetX: Float = 0f,
    val offsetY: Float = 0f,
    val rotation: Float = 0f
)

class RouletteViewModel(
    private val rouletteService: RouletteService,
    private val tokenManager: TokenManager,
    private val recommendationService: RecommendationService = RecommendationService.getInstance()
) : ViewModel() {
    
    private val _currentMovie = MutableStateFlow<Movie?>(null)
    val currentMovie: StateFlow<Movie?> = _currentMovie.asStateFlow()
    
    private val _nextMovie = MutableStateFlow<Movie?>(null)
    val nextMovie: StateFlow<Movie?> = _nextMovie.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()
    
    private val _swipeState = MutableStateFlow(SwipeState())
    val swipeState: StateFlow<SwipeState> = _swipeState.asStateFlow()
    
    // Système de progression/gamification
    private val _totalSwipes = MutableStateFlow(0)
    val totalSwipes: StateFlow<Int> = _totalSwipes.asStateFlow()
    
    private val _showCooldown = MutableStateFlow(false)
    val showCooldown: StateFlow<Boolean> = _showCooldown.asStateFlow()
    
    private val _cooldownTimeRemaining = MutableStateFlow<String?>(null)
    val cooldownTimeRemaining: StateFlow<String?> = _cooldownTimeRemaining.asStateFlow()
    
    private val _totalLikes = MutableStateFlow(0)
    val totalLikes: StateFlow<Int> = _totalLikes.asStateFlow()
    
    private val _totalDislikes = MutableStateFlow(0)
    val totalDislikes: StateFlow<Int> = _totalDislikes.asStateFlow()
    
    private val _sessionStats = MutableStateFlow(SessionStats())
    val sessionStats: StateFlow<SessionStats> = _sessionStats.asStateFlow()
    
    // Mode Blind (titre masqué)
    private val _blindMode = MutableStateFlow(false)
    val blindMode: StateFlow<Boolean> = _blindMode.asStateFlow()
    
    // Insights IA des préférences
    private val _preferenceInsights = MutableStateFlow<PreferenceInsights?>(null)
    val preferenceInsights: StateFlow<PreferenceInsights?> = _preferenceInsights.asStateFlow()
    
    private val _isLoadingInsights = MutableStateFlow(false)
    val isLoadingInsights: StateFlow<Boolean> = _isLoadingInsights.asStateFlow()
    
    // Protection contre les swipes simultanés
    private var isSwiping = false
    private var lastSwipedMovieId: String? = null
    
    data class SessionStats(
        val likes: Int = 0,
        val dislikes: Int = 0,
        val saved: Int = 0,
        val totalSwipes: Int = 0,
        val preferredGenres: List<String> = emptyList()
    )
    
    private var cooldownTimerJob: kotlinx.coroutines.Job? = null
    
    // MARK: - Cooldown Timer
    private fun startCooldownTimer(info: tn.esprit.MOVIQ.Models.CooldownInfo) {
        cooldownTimerJob?.cancel()
        
        var remainingMs = info.remainingTimeMs
        println("⏳ Starting cooldown timer: ${info.hours}h ${info.minutes}m ($remainingMs ms)")
        
        cooldownTimerJob = viewModelScope.launch {
            while (remainingMs > 0) {
                 // Format hh:mm:ss
                 val hours = remainingMs / (1000 * 60 * 60)
                 val minutes = (remainingMs % (1000 * 60 * 60)) / (1000 * 60)
                 val seconds = (remainingMs % (1000 * 60)) / 1000
                 
                 _cooldownTimeRemaining.value = String.format("%02dh %02dm %02ds", hours, minutes, seconds)
                 
                 kotlinx.coroutines.delay(1000)
                 remainingMs -= 1000
            }
            
            // Timer finished
            println("✅ Cooldown expired, reloading...")
            _showCooldown.value = false
            _cooldownTimeRemaining.value = null
            loadNextMovie()
        }
    }

    fun toggleBlindMode() {
        _blindMode.value = !_blindMode.value
    }
    
    init {
        viewModelScope.launch {
            // D'abord, charger les stats et vérifier le cooldown
            fetchStatsAndCheckCooldown()
            
            // Puis, charger le premier film seulement si pas en cooldown
            if (!_showCooldown.value) {
                loadNextMovie()
            }
        }
    }
    
    private suspend fun fetchStatsAndCheckCooldown() {
        val token = tokenManager.getAccessToken() ?: return
        
        try {
            val stats = rouletteService.getStats(token).getOrNull() ?: return
            
            // Calculer le total à partir des likes et dislikes
            val calculatedTotal = stats.totalLikes + stats.totalDislikes
            _totalSwipes.value = calculatedTotal
            
            println("📊 Stats fetched: $calculatedTotal swipes")
            
            // Toujours vérifier la limite quotidienne dès le démarrage
            println("⏳ Checking daily limit on startup...")
            
            val cooldownInfo = rouletteService.getCooldownInfo(token).getOrNull()
            if (cooldownInfo != null && cooldownInfo.active) {
                println("🛑 Daily limit reached on startup! Remaining: ${cooldownInfo.hours}h ${cooldownInfo.minutes}m")
                _showCooldown.value = true
                _currentMovie.value = null
                _errorMessage.value = null
                if (_totalSwipes.value < 20) _totalSwipes.value = 20
                startCooldownTimer(cooldownInfo)
                loadPreferenceInsights()
            } else {
                println("✅ No daily limit reached")
            }
        } catch (e: Exception) {
            println("❌ Error in fetchStatsAndCheckCooldown: ${e.message}")
        }
    }
    
    fun fetchStats() {
        viewModelScope.launch {
            val token = tokenManager.getAccessToken() ?: return@launch
            rouletteService.getStats(token).fold(
                onSuccess = { stats ->
                    // Calculer le total à partir des likes et dislikes
                    val calculatedTotal = stats.totalLikes + stats.totalDislikes
                    _totalSwipes.value = calculatedTotal
                    
                    println("📊 Stats fetched: $calculatedTotal swipes")
                },
                onFailure = { 
                    println("❌ Failed to fetch stats: ${it.message}")
                }
            )
        }
    }
    
    fun loadNextMovie() {
        // Empêcher les chargements multiples simultanés
        if (_isLoading.value) return
        
        // Ne pas recharger si on est déjà en cooldown
        if (_showCooldown.value) {
            println("⏳ Already in cooldown, skipping load")
            return
        }
        
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            
            val token = tokenManager.getAccessToken() ?: run {
                _isLoading.value = false
                return@launch
            }
            
            // Exclure le film actuellement affiché pour éviter les répétitions
            val currentMovieId = _currentMovie.value?.id
            
            rouletteService.getNextMovie(token, currentMovieId).fold(
                onSuccess = { movie ->
                    // Vérifier que le film n'est pas null
                    if (movie == null) {
                        // Si on a atteint 20 swipes ou plus, c'est un cooldown, pas juste "plus de films"
                        if (_totalSwipes.value >= 20) {
                            println("🛑 No movie + totalSwipes >= 20: Showing cooldown")
                            _showCooldown.value = true
                            _currentMovie.value = null
                            _errorMessage.value = null
                            if (_preferenceInsights.value == null) loadPreferenceInsights()
                            return@fold
                        }
                        
                        _errorMessage.value = "Aucun film disponible pour le moment. Vous avez peut-être swipé tous les films disponibles !"
                        _currentMovie.value = null
                        return@fold
                    }
                    
                    // Vérifier que le film n'est pas le même que celui actuellement affiché
                    if (_currentMovie.value?.id != movie.id) {
                        _currentMovie.value = movie
                        _errorMessage.value = null // Réinitialiser l'erreur si on a un film
                        _showCooldown.value = false // Réinitialiser le cooldown
                        
                        // Précharger le suivant uniquement si nextMovie est null ou identique au film actuel
                        if (_nextMovie.value == null || _nextMovie.value?.id == movie.id) {
                            loadNextMovieAsync(excluding = listOf(movie.id))
                        }
                    } else {
                        println("⚠️ Le film chargé est le même que le film actuel (${movie.id}), ignoré")
                    }
                },
                onFailure = { error ->
                    val errorMessage = error.message ?: "Erreur inconnue"
                    println("❌ loadNextMovie error: $errorMessage")
                    
                    // Gestion spécifique du cooldown via l'exception personnalisée
                    if (error is tn.esprit.MOVIQ.Models.RouletteCooldownException) {
                         println("🛑 Cooldown exception caught in loadNextMovie - remaining: ${error.info.hours}h ${error.info.minutes}m ${error.info.seconds}s")
                         _showCooldown.value = true
                         _currentMovie.value = null
                         _errorMessage.value = null
                         
                         if (_totalSwipes.value < 20) _totalSwipes.value = 20
                         
                         startCooldownTimer(error.info)
                         
                         if (_preferenceInsights.value == null) loadPreferenceInsights()
                         return@fold
                    }

                    // Vérifier si c'est un cas de cooldown "caché" (Daily limit reached message)
                    if (errorMessage.contains("Daily limit reached") || errorMessage.contains("fetching cooldown")) {
                        println("🛑 Cooldown message detected: $errorMessage - fetching cooldown via dedicated endpoint")
                        _showCooldown.value = true
                        _currentMovie.value = null
                        _errorMessage.value = null
                        
                        if (_totalSwipes.value < 20) _totalSwipes.value = 20
                        
                        // Charger le cooldown via l'endpoint dédié
                        rouletteService.getCooldownInfo(token).fold(
                            onSuccess = { cooldownInfo ->
                                println("⏳ Cooldown info loaded from dedicated endpoint: ${cooldownInfo.hours}h ${cooldownInfo.minutes}m")
                                startCooldownTimer(cooldownInfo)
                            },
                            onFailure = { cooldownError ->
                                println("⚠️ Could not fetch cooldown info: ${cooldownError.message}")
                                if (_preferenceInsights.value == null) loadPreferenceInsights()
                            }
                        )
                        return@fold
                    }

                    // Priorité absolue : si on a atteint 20 swipes
                    if (_totalSwipes.value >= 20) {
                        println("🛑 Limite atteinte détectée (${_totalSwipes.value}/20 swipes)")
                        _showCooldown.value = true
                        _currentMovie.value = null
                        _errorMessage.value = null
                        
                        if (_preferenceInsights.value == null) {
                            loadPreferenceInsights()
                        }
                        
                        // Charger le cooldown info
                        rouletteService.getCooldownInfo(token).fold(
                            onSuccess = { cooldownInfo ->
                                startCooldownTimer(cooldownInfo)
                            },
                            onFailure = { }
                        )
                        return@fold
                    }
                    
                    // Vérifier si c'est une erreur 404 (aucun film disponible)
                    if (errorMessage.contains("404") || errorMessage.contains("Not Found") || errorMessage.contains("Aucun film")) {
                        _errorMessage.value = "Aucun film disponible pour le moment. Vous avez peut-être swipé tous les films disponibles !"
                        _currentMovie.value = null
                    } else {
                        _errorMessage.value = "Erreur lors du chargement du film: $errorMessage"
                        _currentMovie.value = null
                    }
                }
            )
            
            _isLoading.value = false
        }
    }
    
    private fun loadNextMovieAsync(excluding: List<String> = emptyList()) {
        viewModelScope.launch {
            val token = tokenManager.getAccessToken() ?: return@launch
            
            // Exclure le film actuellement affiché pour éviter les répétitions
            val currentMovieId = _currentMovie.value?.id
            
            // Combiner les films à exclure : le film actuel + les films dans la liste
            val excludeId = if (excluding.isNotEmpty()) {
                excluding.first() // Utiliser le premier film de la liste (généralement le film actuel)
            } else {
                currentMovieId // Sinon, utiliser le film actuellement affiché
            }
            
            rouletteService.getNextMovie(token, excludeId).fold(
                onSuccess = { movie ->
                    // Vérifier que le film préchargé n'est pas dans la liste d'exclusion
                    val allExcludedIds = (excluding + listOfNotNull(currentMovieId)).distinct()
                    if (!allExcludedIds.contains(movie.id) && _currentMovie.value?.id != movie.id) {
                        _nextMovie.value = movie
                        println("✅ Film préchargé: ${movie.title} (ID: ${movie.id})")
                    } else {
                        println("⚠️ Film préchargé ${movie.id} est dans la liste d'exclusion ou identique au film actuel, ignoré")
                    }
                },
                onFailure = { error ->
                    println("Error preloading next movie: ${error.message}")
                }
            )
        }
    }
    
    fun swipeMovie(movie: Movie, action: SwipeAction) {
        // Empêcher les swipes simultanés
        if (isSwiping) {
            println("⚠️ Swipe déjà en cours, ignoré")
            return
        }
        
        // Vérifier que le film à swiper correspond bien au film actuel
        if (_currentMovie.value?.id != movie.id) {
            println("⚠️ Tentative de swipe sur un film différent du film actuel (actuel: ${_currentMovie.value?.id}, swipé: ${movie.id})")
            resetSwipeState()
            return
        }
        
        // Vérifier que le film n'a pas déjà été swipé récemment
        if (lastSwipedMovieId == movie.id) {
            println("⚠️ Film ${movie.id} déjà swipé récemment, ignoré")
            resetSwipeState()
            return
        }
        
        isSwiping = true
        _isLoading.value = true
        val swipedMovieId = movie.id
        lastSwipedMovieId = swipedMovieId
        
        // Mettre à jour les stats immédiatement (avant l'appel API)
        updateSessionStats(action, movie)
        
        // Si c'est un swipe vers le haut (SAVE_FOR_LATER), ajouter à la watchlist "watchlist"
        if (action == SwipeAction.SAVE_FOR_LATER) {
            addMovieToWatchlist(movie.id, movie.title)
        }
        
        // ⚡ OPTIMISATION : Afficher immédiatement le film préchargé si disponible
        val preloaded = _nextMovie.value
        if (preloaded != null && preloaded.id != swipedMovieId) {
            // Afficher le film préchargé instantanément
            _currentMovie.value = preloaded
            _nextMovie.value = null
            resetSwipeState()
            
            // Arrêter l'animation immédiatement
            isSwiping = false
            _isLoading.value = false
            
            // Appeler l'API en arrière-plan pour enregistrer le swipe et précharger
            viewModelScope.launch(Dispatchers.IO) {
                val token = tokenManager.getAccessToken() ?: return@launch
                
                rouletteService.swipeMovie(token, swipedMovieId, action).fold(
                    onSuccess = { next ->
                        // Précharger le film suivant
                        if (next != null) {
                            _nextMovie.value = next
                        } else {
                            loadNextMovieAsync(excluding = listOf(swipedMovieId, preloaded.id))
                        }
                        
                        // Load insights if we have enough swipes
                        if (_totalSwipes.value >= 20 && _preferenceInsights.value == null) {
                            loadPreferenceInsights()
                        }
                    },
                    onFailure = { error ->
                        println("⚠️ Erreur lors de l'enregistrement du swipe en arrière-plan: ${error.message}")
                        
                        // Vérifier le cooldown même en cas d'erreur
                        if (error is tn.esprit.MOVIQ.Models.RouletteCooldownException) {
                            _showCooldown.value = true
                            _currentMovie.value = null
                            _nextMovie.value = null
                            if (_totalSwipes.value < 20) _totalSwipes.value = 20
                            startCooldownTimer(error.info)
                            if (_preferenceInsights.value == null) loadPreferenceInsights()
                        } else {
                            // Précharger quand même un film
                            loadNextMovieAsync(excluding = listOf(swipedMovieId, preloaded.id))
                        }
                    }
                )
            }
            
            return
        }
        
        // Pas de film préchargé, utiliser l'ancienne méthode (attendre l'API)
        
        viewModelScope.launch {
            val token = tokenManager.getAccessToken() ?: run {
                isSwiping = false
                _isLoading.value = false
                return@launch
            }
            
            rouletteService.swipeMovie(token, movie.id, action).fold(
                onSuccess = { next ->
                    // Vérification de nullité
                    if (next == null) {
                        println("⚠️ Le backend a retourné un film null, rechargement...")
                        _errorMessage.value = "Erreur : aucun film retourné"
                        isSwiping = false
                        resetSwipeState()
                        loadNextMovie()
                        return@fold
                    }
                    
                    // Vérification critique : le film retourné ne doit pas être le même que celui swipé
                    if (next.id == swipedMovieId) {
                        println("⚠️ Le backend a retourné le même film que celui swipé ($swipedMovieId), chargement d'un nouveau film...")
                        
                        // Charger un nouveau film
                        rouletteService.getNextMovie(token).fold(
                            onSuccess = { newMovie ->
                                // Vérifier à nouveau que le nouveau film est différent
                                if (newMovie.id != swipedMovieId) {
                                    _currentMovie.value = newMovie
                                    _nextMovie.value = null
                                    resetSwipeState()
                                    // Précharger le suivant
                                    loadNextMovieAsync(excluding = listOf(swipedMovieId, newMovie.id))
                                } else {
                                    // Si toujours le même, utiliser nextMovie s'il existe et est différent
                                    val preloaded = _nextMovie.value
                                    if (preloaded != null && preloaded.id != swipedMovieId) {
                                        _currentMovie.value = preloaded
                                        _nextMovie.value = null
                                        resetSwipeState()
                                        loadNextMovieAsync(excluding = listOf(swipedMovieId, preloaded.id))
                                    } else {
                                        // Dernier recours : recharger depuis le début
                                        println("⚠️ Impossible de charger un nouveau film, rechargement complet...")
                                        _nextMovie.value = null
                                        resetSwipeState()
                                        loadNextMovie()
                                    }
                                }
                            },
                            onFailure = { error ->
                                println("Error loading new movie after duplicate: ${error.message}")
                                _errorMessage.value = "Erreur lors du chargement du film"
                                // Utiliser nextMovie s'il existe
                                val preloaded = _nextMovie.value
                                if (preloaded != null && preloaded.id != swipedMovieId) {
                                    _currentMovie.value = preloaded
                                    _nextMovie.value = null
                                    resetSwipeState()
                                }
                            }
                        )
                    } else {
                        // Le film retourné est différent, procéder normalement
                        // Utiliser nextMovie préchargé s'il existe et est différent du film swipé et du next retourné
                        val finalMovie = if (_nextMovie.value != null &&
                            _nextMovie.value!!.id != swipedMovieId &&
                            _nextMovie.value!!.id != next.id &&
                            _nextMovie.value!!.id != _currentMovie.value?.id) {
                            // Le film préchargé est toujours valide, l'utiliser
                            val preloaded = _nextMovie.value!!
                            _nextMovie.value = next // Le next retourné devient le nouveau nextMovie
                            preloaded
                        } else {
                            // Utiliser directement le film retourné par le serveur
                            _nextMovie.value = null // On va précharger un nouveau film
                            next
                        }
                        
                        // Mettre à jour l'affichage
                        _currentMovie.value = finalMovie
                        resetSwipeState()
                        
                        // Précharger le film suivant si nextMovie est null
                        _nextMovie.value = null // On va précharger un nouveau film
                    }
                },
                onFailure = { error ->
                    // Gestion spécifique du cooldown via l'exception personnalisée
                    if (error is tn.esprit.MOVIQ.Models.RouletteCooldownException) {
                         println("🛑 Cooldown exception caught in swipeMovie")
                         _showCooldown.value = true
                         _currentMovie.value = null
                         _errorMessage.value = null
                         
                         if (_totalSwipes.value < 20) _totalSwipes.value = 20
                         
                         startCooldownTimer(error.info)
                         
                         if (_preferenceInsights.value == null) loadPreferenceInsights()
                         
                         // En cas d'erreur de cooldown, il faut aussi reset le state
                         lastSwipedMovieId = null
                         resetSwipeState()
                         return@fold
                    }

                    val errorMessage = error.message ?: ""
                     // Backend sends 400 or 429 for limit reached
                     if (errorMessage.contains("Daily limit reached") || errorMessage.contains("429") || errorMessage.contains("400") || 
                         errorMessage.contains("limit") || errorMessage.contains("limite") || 
                         errorMessage.contains("quota") || errorMessage.contains("Limite quotidienne")) {
                         
                        println("🛑 Limite atteinte détectée au swipe via: $errorMessage")
                        _showCooldown.value = true
                        _currentMovie.value = null
                        _errorMessage.value = null
                        // Force update local stats to 20 if we hit the limit
                        if (_totalSwipes.value < 20) _totalSwipes.value = 20
                        
                        // Charger les insights si nécessaire
                        if (_preferenceInsights.value == null) {
                            loadPreferenceInsights()
                        }
                        
                        // Charger les infos du cooldown
                        val token = tokenManager.getAccessToken()
                        if (token != null) {
                            rouletteService.getCooldownInfo(token).fold(
                                onSuccess = { cooldownInfo ->
                                    println("⏳ Cooldown info loaded from swipe: ${cooldownInfo.hours}h ${cooldownInfo.minutes}m")
                                    startCooldownTimer(cooldownInfo)
                                },
                                onFailure = { cooldownError ->
                                    println("⚠️ Could not fetch cooldown info during swipe: ${cooldownError.message}")
                                }
                            )
                        }
                    } else {
                        // Afficher le message d'erreur réel pour le débogage
                        _errorMessage.value = "Erreur: $errorMessage"
                    }
                    println("Error swiping movie: ${error.message}")
                    // En cas d'erreur, réinitialiser les flags
                    lastSwipedMovieId = null
                    resetSwipeState()
                }
            )
            
            isSwiping = false
            _isLoading.value = false
        }
    }
    
    fun updateSwipeState(offsetX: Float, offsetY: Float) {
        _swipeState.value = SwipeState(
            offsetX = offsetX,
            offsetY = offsetY,
            rotation = (offsetX / 15).coerceIn(-30f, 30f)
        )
    }
    
    fun addToSwipeState(deltaX: Float, deltaY: Float) {
        val current = _swipeState.value
        val newOffsetX = current.offsetX + deltaX
        val newOffsetY = current.offsetY + deltaY
        updateSwipeState(newOffsetX, newOffsetY)
    }
    
    fun handleSwipeEnd(movie: Movie) {
        // Vérifier que le film n'est pas null et correspond au film actuel
        val currentMovie = _currentMovie.value
        if (currentMovie == null || currentMovie.id != movie.id) {
            println("⚠️ Tentative de swipe sur un film qui n'est plus actuel ou est null")
            resetSwipeState()
            return
        }
        
        // Vérifier qu'un swipe n'est pas déjà en cours
        if (isSwiping) {
            println("⚠️ Swipe déjà en cours, réinitialisation de la position")
            resetSwipeState()
            return
        }
        
        val state = _swipeState.value
        val threshold = 100f
        
        when {
            state.offsetX > threshold -> {
                swipeMovie(currentMovie, SwipeAction.LIKE)
            }
            state.offsetX < -threshold -> {
                swipeMovie(currentMovie, SwipeAction.DISLIKE)
            }
            state.offsetY < -threshold -> {
                swipeMovie(currentMovie, SwipeAction.SAVE_FOR_LATER)
            }
            else -> {
                resetSwipeState()
            }
        }
    }
    
    fun resetSwipeState() {
        _swipeState.value = SwipeState()
    }
    
    private fun updateSessionStats(action: SwipeAction, movie: Movie) {
        val current = _sessionStats.value
        val newStats = when (action) {
            SwipeAction.LIKE -> {
                _totalLikes.value++
                current.copy(
                    likes = current.likes + 1,
                    totalSwipes = current.totalSwipes + 1,
                    preferredGenres = (current.preferredGenres + movie.genres).distinct()
                )
            }
            SwipeAction.DISLIKE -> {
                _totalDislikes.value++
                current.copy(
                    dislikes = current.dislikes + 1,
                    totalSwipes = current.totalSwipes + 1
                )
            }
            SwipeAction.SAVE_FOR_LATER -> {
                current.copy(
                    saved = current.saved + 1,
                    totalSwipes = current.totalSwipes + 1
                )
            }
        }
        _totalSwipes.value++
        _sessionStats.value = newStats
        println("📊 Stats mises à jour: totalSwipes=${newStats.totalSwipes}, likes=${newStats.likes}, dislikes=${newStats.dislikes}")
    }
    
    fun resetSessionStats() {
        _sessionStats.value = SessionStats()
    }
    
    fun getBadge(): String? {
        val total = _totalSwipes.value
        val likes = _totalLikes.value
        return when {
            likes >= 50 && _sessionStats.value.preferredGenres.size >= 3 -> "🎖️ Expert Cinéphile"
            likes >= 25 -> "🏅 Explorateur"
            likes >= 10 -> "🎬 Cinéphile Débutant"
            total >= 50 -> "🔥 Passionné"
            else -> null
        }
    }
    
    fun getProgressPercentage(): Float {
        val total = _totalSwipes.value
        if (total >= 20) return 1f
        
        return when {
            total < 5 -> (total / 5f) * 0.15f
            total < 10 -> 0.15f + ((total - 5) / 5f) * 0.25f
            total < 20 -> 0.4f + ((total - 10) / 10f) * 0.6f
            else -> 1f
        }
    }
    
    /**
     * Charge les insights IA des préférences utilisateur
     */
    fun loadPreferenceInsights() {
        viewModelScope.launch {
            _isLoadingInsights.value = true
            val token = tokenManager.getAccessToken() ?: run {
                _isLoadingInsights.value = false
                return@launch
            }
            
            rouletteService.getPreferenceInsights(token).fold(
                onSuccess = { insights ->
                    _preferenceInsights.value = insights
                    _isLoadingInsights.value = false
                    println("✅ Insights chargés: ${insights?.preferredGenres?.size ?: 0} genres")
                },
                onFailure = { error ->
                    println("❌ Erreur lors du chargement des insights: ${error.message}")
                    _isLoadingInsights.value = false
                }
            )
        }
    }
    
    /**
     * Force une nouvelle analyse des préférences
     */
    fun analyzePreferences() {
        viewModelScope.launch {
            _isLoadingInsights.value = true
            val token = tokenManager.getAccessToken() ?: run {
                _isLoadingInsights.value = false
                return@launch
            }
            
            rouletteService.analyzePreferences(token).fold(
                onSuccess = { insights ->
                    _preferenceInsights.value = insights
                    _isLoadingInsights.value = false
                    println("✅ Analyse complétée: ${insights.preferredGenres.size} genres")
                },
                onFailure = { error ->
                    println("❌ Erreur lors de l'analyse: ${error.message}")
                    _isLoadingInsights.value = false
                }
            )
        }
    }
    
    // Recommandations IA pour la Surprise Box
    private val _aiRecommendations = MutableStateFlow<List<Movie>>(emptyList())
    val aiRecommendations: StateFlow<List<Movie>> = _aiRecommendations.asStateFlow()
    
    private val _isLoadingRecommendations = MutableStateFlow(false)
    val isLoadingRecommendations: StateFlow<Boolean> = _isLoadingRecommendations.asStateFlow()
    
    private val _aiRecommendationsErrorMessage = MutableStateFlow<String?>(null)
    val aiRecommendationsErrorMessage: StateFlow<String?> = _aiRecommendationsErrorMessage.asStateFlow()
    
    // Cache pour l'ID de la watchlist "watchlist" pour éviter de la recréer
    private var cachedWatchlistId: String? = null
    
    /**
     * Obtient ou crée la watchlist "watchlist" une seule fois
     * Retourne l'ID de la watchlist
     */
    private suspend fun getOrCreateWatchlist(token: String): String? {
        // Si on a déjà l'ID en cache, l'utiliser
        if (cachedWatchlistId != null) {
            return cachedWatchlistId
        }
        
        try {
            // Récupérer toutes les watchlists
            val watchlists = recommendationService.getUserWatchlists()
            
            // Chercher la watchlist "watchlist"
            val existingWatchlist = watchlists.find { it.name == "watchlist" }
            
            if (existingWatchlist != null) {
                // Si elle existe, mettre en cache son ID
                cachedWatchlistId = existingWatchlist.id
                println("✅ Watchlist 'watchlist' trouvée (ID: ${existingWatchlist.id})")
                return existingWatchlist.id
            } else {
                // Si elle n'existe pas, la créer
                val newWatchlist = recommendationService.createWatchlist(
                    CreateWatchlistRequest(name = "watchlist", description = "Ma watchlist automatique")
                )
                cachedWatchlistId = newWatchlist.id
                println("✅ Watchlist 'watchlist' créée (ID: ${newWatchlist.id})")
                return newWatchlist.id
            }
        } catch (e: Exception) {
            println("❌ Erreur lors de la récupération/création de la watchlist: ${e.message}")
            return null
        }
    }
    
    // État pour le message de succès/erreur
    private val _watchlistMessage = MutableStateFlow<String?>(null)
    val watchlistMessage: StateFlow<String?> = _watchlistMessage.asStateFlow()
    
    /**
     * Ajoute un film à la watchlist "watchlist" (créée automatiquement si nécessaire)
     */
    fun addMovieToWatchlist(movieId: String, movieTitle: String? = null) {
        viewModelScope.launch(Dispatchers.IO) {
            val token = tokenManager.getAccessToken() ?: run {
                _watchlistMessage.value = "Error: You must be logged in"
                return@launch
            }
            
            try {
                // Obtenir ou créer la watchlist "watchlist"
                val watchlistId = getOrCreateWatchlist(token)
                
                if (watchlistId != null) {
                    // Ajouter le film en utilisant l'ID de la watchlist
                    recommendationService.addMovieToWatchlist(
                        token,
                        AddToWatchlistRequest(
                            movieId = movieId,
                            watchlistId = watchlistId
                        )
                    )
                    val title = movieTitle ?: "Movie"
                    _watchlistMessage.value = "✅ $title added to 'My Watchlist'"
                    println("✅ Film ajouté à la watchlist 'watchlist' (ID: $watchlistId)")
                } else {
                    _watchlistMessage.value = "❌ Unable to add the movie"
                    println("❌ Impossible d'obtenir l'ID de la watchlist")
                }
            } catch (e: Exception) {
                _watchlistMessage.value = "❌ Error: ${e.message}"
                println("❌ Erreur lors de l'ajout à la watchlist: ${e.message}")
            }
        }
    }
    
    fun clearWatchlistMessage() {
        _watchlistMessage.value = null
    }
    
    fun loadAIRecommendations(limit: Int = 5) {
        viewModelScope.launch {
            _isLoadingRecommendations.value = true
            _aiRecommendationsErrorMessage.value = null
            val token = tokenManager.getAccessToken() ?: run {
                _isLoadingRecommendations.value = false
                _aiRecommendationsErrorMessage.value = "Erreur: Vous devez être connecté"
                return@launch
            }
            
            rouletteService.getAIRecommendations(token, limit).fold(
                onSuccess = { movies ->
                    _aiRecommendations.value = movies
                    _aiRecommendationsErrorMessage.value = null
                    _isLoadingRecommendations.value = false
                    println("✅ Recommandations IA chargées: ${movies.size} films")
                    if (movies.isNotEmpty()) {
                        println("📽️ Films recommandés: ${movies.map { it.title }.joinToString(", ")}")
                    } else {
                        println("⚠️ Aucun film recommandé retourné par le backend")
                    }
                },
                onFailure = { error ->
                    println("❌ Erreur lors du chargement des recommandations: ${error.message}")
                    _aiRecommendations.value = emptyList()
                    _isLoadingRecommendations.value = false
                    
                    // Définir un message d'erreur approprié
                    val errorMessage = when {
                        error.message?.contains("404") == true || 
                        error.message?.contains("Pas assez de données") == true ||
                        error.message?.contains("insufficient") == true -> 
                            "Vous n'avez pas encore assez de données pour les recommandations personnalisées.\nContinuez à swiper pour que MOVIQ apprenne vos préférences! (Minimum 5 swipes analysés)"
                        else -> "Erreur lors du chargement des recommandations: ${error.message}"
                    }
                    _aiRecommendationsErrorMessage.value = errorMessage
                }
            )
        }
    }
    
    /**
     * Réinitialise tous les swipes de l'utilisateur
     */
    fun resetSwipes() {
        viewModelScope.launch {
            val token = tokenManager.getAccessToken() ?: return@launch
            
            rouletteService.resetSwipes(token).fold(
                onSuccess = { success ->
                    if (success) {
                        // Réinitialiser les stats locales
                        _totalSwipes.value = 0
                        _totalLikes.value = 0
                        _totalDislikes.value = 0
                        _sessionStats.value = SessionStats()
                        _preferenceInsights.value = null
                        cachedWatchlistId = null
                        
                        // Recharger un nouveau film
                        loadNextMovie()
                        _showCooldown.value = false
                        
                        _watchlistMessage.value = "✅ Swipes réinitialisés avec succès"
                        println("✅ Swipes réinitialisés avec succès")
                    }
                },
                onFailure = { error ->
                    _watchlistMessage.value = "❌ Erreur: ${error.message}"
                    println("❌ Erreur lors de la réinitialisation: ${error.message}")
                }
            )
        }
    }
}

