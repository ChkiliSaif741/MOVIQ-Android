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

    var seriesSearchResults by mutableStateOf<List<tn.esprit.MOVIQ.Models.TvdbMediaResult>>(emptyList())
        private set

    var selectedSeries by mutableStateOf<tn.esprit.MOVIQ.Models.TvdbMediaResult?>(null)
        private set

    var season by mutableStateOf(1)
        private set

    var episode by mutableStateOf<Int?>(null)
        private set

    var availableSeasons by mutableStateOf<List<Int>>(emptyList())
        private set

    var availableEpisodes by mutableStateOf<List<Int>>(emptyList())
        private set

    var videos by mutableStateOf<List<YouTubeVideoResult>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    private var searchJob: kotlinx.coroutines.Job? = null
    private var seriesDetails: tn.esprit.MOVIQ.Models.TvdbSeriesDetails? = null

    fun updateSeriesName(value: String) {
        seriesName = value
        if (value.length >= 2) {
            searchSeries(value)
        } else {
            seriesSearchResults = emptyList()
        }
    }

    private fun searchSeries(query: String) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            kotlinx.coroutines.delay(400) // Debounce
            try {
                val results = tn.esprit.MOVIQ.services.TvdbService.shared.search(query)
                seriesSearchResults = results.filter { it.type == "series" }
            } catch (e: Exception) {
                println("Series search error: ${e.message}")
            }
        }
    }

    fun selectSeries(series: tn.esprit.MOVIQ.Models.TvdbMediaResult) {
        selectedSeries = series
        seriesName = series.name
        seriesSearchResults = emptyList()
        
        viewModelScope.launch {
            try {
                isLoading = true
                seriesDetails = tn.esprit.MOVIQ.services.TvdbService.shared.getSeriesDetails(series.id)
                availableSeasons = seriesDetails?.seasons?.map { it.seasonNumber } ?: emptyList()
                
                // Default to first season
                if (availableSeasons.isNotEmpty()) {
                    updateSeason(availableSeasons.first())
                } else {
                    // Fallback
                    availableSeasons = (1..20).toList()
                    availableEpisodes = (1..25).toList()
                    season = 1
                }
            } catch (e: Exception) {
                errorMessage = "Failed to load series details: ${e.message}"
                // Fallback
                availableSeasons = (1..20).toList()
                availableEpisodes = (1..25).toList()
            } finally {
                isLoading = false
            }
        }
    }

    fun updateSeason(value: Int) {
        season = value
        val seasonData = seriesDetails?.seasons?.find { it.seasonNumber == value }
        if (seasonData != null) {
            availableEpisodes = (1..seasonData.episodeCount).toList()
        } else {
            availableEpisodes = (1..25).toList() // Fallback
        }
        episode = null
    }

    fun updateEpisode(value: Int?) {
        episode = value
    }

    fun search() {
        val searchQuery = selectedSeries?.name ?: seriesName
        
        if (searchQuery.isBlank()) {
            errorMessage = "Please provide a series name."
            return
        }

        viewModelScope.launch {
            try {
                isLoading = true
                errorMessage = null
                videos = youtubeService.fetchSeriesRecaps(searchQuery.trim(), season, episode)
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
        selectedSeries = null
        seriesSearchResults = emptyList()
    }
}

