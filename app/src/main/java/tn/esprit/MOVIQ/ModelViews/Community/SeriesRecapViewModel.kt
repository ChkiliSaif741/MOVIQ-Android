package tn.esprit.MOVIQ.ModelViews.Community

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.services.YouTubeVideoResult
import tn.esprit.MOVIQ.services.YoutubeService

class SeriesRecapViewModel(
    private val youtubeService: YoutubeService = YoutubeService.shared
) : ViewModel() {

    var seriesName by mutableStateOf("")
        private set

    var season by mutableStateOf(1)
        private set

    var episode by mutableStateOf<Int?>(null)
        private set

    var videos by mutableStateOf<List<YouTubeVideoResult>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun updateSeriesName(value: String) {
        seriesName = value
    }

    fun updateSeason(value: Int) {
        season = value
    }

    fun updateEpisode(value: Int?) {
        episode = value
    }

    fun search() {
        if (seriesName.isBlank()) {
            errorMessage = "Please provide a series name."
            return
        }

        viewModelScope.launch {
            try {
                isLoading = true
                errorMessage = null
                videos = youtubeService.fetchSeriesRecaps(seriesName.trim(), season, episode)
                if (videos.isEmpty()) {
                    errorMessage = "No recaps found for this selection."
                }
            } catch (e: Exception) {
                errorMessage = e.message ?: "Unable to load recaps."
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

