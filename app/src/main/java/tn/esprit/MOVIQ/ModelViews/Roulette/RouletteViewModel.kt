package tn.esprit.MOVIQ.ModelViews.Roulette

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.Models.Movie
import tn.esprit.MOVIQ.Models.SwipeAction
import tn.esprit.MOVIQ.services.RouletteService
import tn.esprit.MOVIQ.utils.TokenManager

data class SwipeState(
    val offsetX: Float = 0f,
    val offsetY: Float = 0f,
    val rotation: Float = 0f
)

class RouletteViewModel(
    private val rouletteService: RouletteService,
    private val tokenManager: TokenManager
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
    
    // Protection contre les swipes simultanés
    private var isSwiping = false
    private var lastSwipedMovieId: String? = null
    
    init {
        loadNextMovie()
    }
    
    fun loadNextMovie() {
        // Empêcher les chargements multiples simultanés
        if (_isLoading.value) return
        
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
                        _errorMessage.value = "Aucun film disponible pour le moment. Vous avez peut-être swipé tous les films disponibles !"
                        _currentMovie.value = null
                        return@fold
                    }
                    
                    // Vérifier que le film n'est pas le même que celui actuellement affiché
                    if (_currentMovie.value?.id != movie.id) {
                        _currentMovie.value = movie
                        _errorMessage.value = null // Réinitialiser l'erreur si on a un film
                        // Précharger le suivant uniquement si nextMovie est null ou identique au film actuel
                        if (_nextMovie.value == null || _nextMovie.value?.id == movie.id) {
                            loadNextMovieAsync(excluding = listOf(movie.id))
                        }
                    } else {
                        println("⚠️ Le film chargé est le même que le film actuel (${movie.id}), ignoré")
                    }
                },
                onFailure = { error ->
                    // Vérifier si c'est une erreur 404 (aucun film disponible)
                    val errorMessage = error.message ?: "Erreur inconnue"
                    if (errorMessage.contains("404") || errorMessage.contains("Not Found") || errorMessage.contains("Aucun film")) {
                        _errorMessage.value = "Aucun film disponible pour le moment. Vous avez peut-être swipé tous les films disponibles !"
                    } else {
                        _errorMessage.value = "Erreur lors du chargement du film: $errorMessage"
                    }
                    _currentMovie.value = null
                    println("Error loading movie: $errorMessage")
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
        val swipedMovieId = movie.id
        lastSwipedMovieId = swipedMovieId
        
        viewModelScope.launch {
            val token = tokenManager.getAccessToken() ?: run {
                isSwiping = false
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
                        if (_nextMovie.value == null) {
                            loadNextMovieAsync(excluding = listOf(swipedMovieId, finalMovie.id))
                        }
                    }
                },
                onFailure = { error ->
                    _errorMessage.value = "Erreur lors du swipe"
                    println("Error swiping movie: ${error.message}")
                    // En cas d'erreur, réinitialiser les flags
                    lastSwipedMovieId = null
                    resetSwipeState()
                }
            )
            
            isSwiping = false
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
}

