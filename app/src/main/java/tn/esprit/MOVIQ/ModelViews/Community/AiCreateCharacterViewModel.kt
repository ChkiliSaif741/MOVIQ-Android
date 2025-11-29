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
import tn.esprit.MOVIQ.Models.Community.MovieSearchResult
import tn.esprit.MOVIQ.Models.CreateAiCharacterRequest
import tn.esprit.MOVIQ.services.AiCharacterService
import tn.esprit.MOVIQ.services.PostIntelligenceService

class AiCreateCharacterViewModel(
    private val aiCharacterService: AiCharacterService = AiCharacterService.shared,
    private val intelligenceService: PostIntelligenceService = PostIntelligenceService.shared
) : ViewModel() {

    var movieSearchQuery by mutableStateOf("")
        private set

    var movieSearchResults by mutableStateOf<List<MovieSearchResult>>(emptyList())
        private set

    var selectedMovie by mutableStateOf<MovieSearchResult?>(null)
        private set

    var isSearchingMovies by mutableStateOf(false)
        private set

    var showMovieDropdown by mutableStateOf(false)
        private set

    var characterName by mutableStateOf("")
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
        try {
            movieSearchResults = intelligenceService.searchMovies(query)
            showMovieDropdown = movieSearchResults.isNotEmpty()
        } catch (e: Exception) {
            errorMessage = e.message
            movieSearchResults = emptyList()
            showMovieDropdown = false
        } finally {
            isSearchingMovies = false
        }
    }

    fun selectMovie(movie: MovieSearchResult) {
        selectedMovie = movie
        movieSearchQuery = movie.title
        showMovieDropdown = false
        movieSearchResults = emptyList()
    }

    fun clearMovieSelection() {
        selectedMovie = null
        movieSearchQuery = ""
        showMovieDropdown = false
        movieSearchResults = emptyList()
    }

    fun onCharacterNameChange(value: String) {
        characterName = value
    }

    val canCreate: Boolean
        get() = selectedMovie != null && characterName.trim().isNotEmpty() && !isCreating

    fun createCharacter(onSuccess: (AiCharacter) -> Unit) {
        val movie = selectedMovie ?: return
        val name = characterName.trim()
        if (name.isEmpty()) return

        viewModelScope.launch {
            try {
                isCreating = true
                errorMessage = null
                val request = CreateAiCharacterRequest(
                    name = name,
                    sourceMedia = movie.title,
                    tmdbId = movie.id
                )
                val character = aiCharacterService.createCharacter(request)
                onSuccess(character)
            } catch (e: Exception) {
                errorMessage = e.message
            } finally {
                isCreating = false
            }
        }
    }
}
