package tn.esprit.MOVIQ.ModelViews.Community

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.services.YouTubeVideoResult
import tn.esprit.MOVIQ.services.YoutubeService

class VideoReviewsViewModel(
    private val youtubeService: YoutubeService = YoutubeService.shared
) : ViewModel() {

    var movieName by mutableStateOf("")
        private set

    var movieSearchResults by mutableStateOf<List<tn.esprit.MOVIQ.Models.TvdbMediaResult>>(emptyList())
        private set

    var selectedMovie by mutableStateOf<tn.esprit.MOVIQ.Models.TvdbMediaResult?>(null)
        private set

    var videos by mutableStateOf<List<YouTubeVideoResult>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    private var searchJob: Job? = null

    fun updateMovieName(value: String) {
        movieName = value
        if (value.length >= 2) {
            searchMovies(value)
        } else {
            movieSearchResults = emptyList()
        }
    }

    private fun searchMovies(query: String) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(400) // Debounce
            try {
                val results = tn.esprit.MOVIQ.services.TvdbService.shared.search(query)
                movieSearchResults = results.filter { it.type == "movie" }
            } catch (e: Exception) {
                println("Movie search error: ${e.message}")
            }
        }
    }

    fun selectMovie(movie: tn.esprit.MOVIQ.Models.TvdbMediaResult) {
        selectedMovie = movie
        movieName = movie.name
        movieSearchResults = emptyList()
    }

    fun search() {
        val searchQuery = selectedMovie?.name ?: movieName
        
        if (searchQuery.isBlank()) {
            errorMessage = "Enter a movie name to search reviews."
            return
        }

        viewModelScope.launch {
            try {
                isLoading = true
                errorMessage = null
                videos = youtubeService.fetchMovieReviews(searchQuery.trim())
                if (videos.isEmpty()) {
                    errorMessage = "No reviews found for this movie."
                }
            } catch (e: Exception) {
                errorMessage = e.message ?: "Unable to load video reviews."
            } finally {
                isLoading = false
            }
        }
    }

    fun clearResults() {
        videos = emptyList()
        errorMessage = null
    }
}

