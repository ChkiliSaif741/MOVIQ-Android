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

    var videos by mutableStateOf<List<YouTubeVideoResult>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    private var pendingSearch: Job? = null

    fun updateMovieName(value: String) {
        movieName = value
        // Optionally trigger a delayed search for live suggestions
        pendingSearch?.cancel()
        if (value.length >= 3) {
            pendingSearch = viewModelScope.launch {
                delay(400)
                search()
            }
        } else {
            clearResults()
        }
    }

    fun search() {
        if (movieName.isBlank()) {
            errorMessage = "Enter a movie name to search reviews."
            return
        }

        viewModelScope.launch {
            try {
                isLoading = true
                errorMessage = null
                videos = youtubeService.fetchMovieReviews(movieName.trim())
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

