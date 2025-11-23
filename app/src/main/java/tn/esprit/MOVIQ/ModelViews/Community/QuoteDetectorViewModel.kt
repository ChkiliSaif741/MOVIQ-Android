package tn.esprit.MOVIQ.ModelViews.Community

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.services.QuoteDetectorService
import tn.esprit.MOVIQ.services.SceneQuoteResult
import java.io.File

class QuoteDetectorViewModel(
    private val service: QuoteDetectorService = QuoteDetectorService.shared
) : ViewModel() {

    var query by mutableStateOf("")
        private set

    var results by mutableStateOf<List<SceneQuoteResult>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun updateQuery(value: String) {
        query = value
    }

    fun search() {
        val trimmed = query.trim()
        if (trimmed.isEmpty() || isLoading) return

        viewModelScope.launch {
            try {
                isLoading = true
                errorMessage = null
                results = service.searchQuotes(trimmed)
            } catch (e: Exception) {
                errorMessage = e.message
                results = emptyList()
            } finally {
                isLoading = false
            }
        }
    }

    fun searchWithAudio(file: File) {
        if (isLoading) return

        viewModelScope.launch {
            try {
                isLoading = true
                errorMessage = null
                results = service.searchQuotesByAudio(file)
            } catch (e: Exception) {
                errorMessage = e.message
                results = emptyList()
            } finally {
                isLoading = false
            }
        }
    }
}
