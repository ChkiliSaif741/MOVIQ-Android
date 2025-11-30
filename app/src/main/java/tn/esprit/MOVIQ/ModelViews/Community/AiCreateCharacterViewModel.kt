package tn.esprit.MOVIQ.ModelViews.Community

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.Models.AiCharacter
import tn.esprit.MOVIQ.Models.CreateAiCharacterRequest
import tn.esprit.MOVIQ.Models.TvdbCharacterResult
import tn.esprit.MOVIQ.Models.TvdbMediaResult
import tn.esprit.MOVIQ.services.AiCharacterService
import tn.esprit.MOVIQ.services.TvdbService

class AiCreateCharacterViewModel(
    private val aiCharacterService: AiCharacterService = AiCharacterService.shared,
    private val tvdbService: TvdbService = TvdbService.shared
) : ViewModel() {

    var movieSearchQuery by mutableStateOf("")
        private set

    var movieSearchResults by mutableStateOf<List<TvdbMediaResult>>(emptyList())
        private set

    var selectedMovie by mutableStateOf<TvdbMediaResult?>(null)
        private set

    var isSearchingMovies by mutableStateOf(false)
        private set

    var showMovieDropdown by mutableStateOf(false)
        private set

    var characters by mutableStateOf<List<TvdbCharacterResult>>(emptyList())
        private set

    var selectedCharacter by mutableStateOf<TvdbCharacterResult?>(null)
        private set

    var isLoadingCharacters by mutableStateOf(false)
        private set

    var showCharacterDropdown by mutableStateOf(false)
        private set

    var isCreating by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    private var searchJob: Job? = null

    fun onMovieSearchQueryChange(query: String) {
        movieSearchQuery = query
        searchJob?.cancel()

        if (query.trim().length < 2) {
            movieSearchResults = emptyList()
            showMovieDropdown = false
            return
        }

        searchJob = viewModelScope.launch {
            delay(400)
            searchMovies(query)
        }
    }

    private suspend fun searchMovies(query: String) {
        isSearchingMovies = true
        errorMessage = null
        try {
            val results = tvdbService.search(query)
            movieSearchResults = results
            showMovieDropdown = movieSearchResults.isNotEmpty()
        } catch (e: Exception) {
            errorMessage = e.message
            movieSearchResults = emptyList()
            showMovieDropdown = false
        } finally {
            isSearchingMovies = false
        }
    }

    fun selectMovie(movie: TvdbMediaResult) {
        selectedMovie = movie
        movieSearchQuery = movie.name
        showMovieDropdown = false
        movieSearchResults = emptyList()
        characters = emptyList()
        selectedCharacter = null
        showCharacterDropdown = false
        
        viewModelScope.launch {
            loadCharacters(movie)
        }
    }

    fun clearMovieSelection() {
        selectedMovie = null
        movieSearchQuery = ""
        showMovieDropdown = false
        movieSearchResults = emptyList()
        characters = emptyList()
        selectedCharacter = null
        showCharacterDropdown = false
    }

    fun selectCharacter(character: TvdbCharacterResult) {
        selectedCharacter = character
        showCharacterDropdown = false
    }
    
    fun toggleCharacterDropdown() {
        showCharacterDropdown = !showCharacterDropdown
    }

    private suspend fun loadCharacters(media: TvdbMediaResult) {
        isLoadingCharacters = true
        try {
            val typeParam = when (media.type?.lowercase()) {
                "series", "show", "tv" -> "series"
                else -> "movies"
            }
            characters = tvdbService.getCharacters(typeParam, media.id)
            showCharacterDropdown = characters.isNotEmpty()
        } catch (e: Exception) {
            errorMessage = e.message
            characters = emptyList()
            showCharacterDropdown = false
        } finally {
            isLoadingCharacters = false
        }
    }

    val canCreate: Boolean
        get() = selectedMovie != null && selectedCharacter != null && !isCreating

    val heroImageUrl: String?
        get() = selectedCharacter?.image ?: selectedMovie?.poster

    fun createCharacter(onSuccess: (AiCharacter) -> Unit) {
        val movie = selectedMovie ?: return
        val character = selectedCharacter ?: return
        val name = character.name ?: "Unknown Character"

        viewModelScope.launch {
            try {
                isCreating = true
                errorMessage = null
                val request = CreateAiCharacterRequest(
                    name = name,
                    sourceMedia = movie.name,
                    tmdbId = 0,
                    tvdbCharacterId = character.id,
                    avatarSourceUrl = character.image,
                    mediaType = movie.type
                )
                val createdCharacter = aiCharacterService.createCharacter(request)
                onSuccess(createdCharacter)
            } catch (e: Exception) {
                errorMessage = e.message
            } finally {
                isCreating = false
            }
        }
    }
}
