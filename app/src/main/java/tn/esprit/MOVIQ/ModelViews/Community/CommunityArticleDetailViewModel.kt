package tn.esprit.MOVIQ.ModelViews.Community

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.services.CommunityArticleDetail
import tn.esprit.MOVIQ.services.CommunityNewsService

class CommunityArticleDetailViewModel(
    private val newsService: CommunityNewsService = CommunityNewsService.shared
) : ViewModel() {

    var detail by mutableStateOf<CommunityArticleDetail?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun load(articleId: String) {
        viewModelScope.launch {
            try {
                isLoading = true
                errorMessage = null
                detail = newsService.getArticleDetail(articleId)
            } catch (e: Exception) {
                errorMessage = e.message
            } finally {
                isLoading = false
            }
        }
    }
}
