package tn.esprit.MOVIQ.ModelViews.Community

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.services.CommunityArticle
import tn.esprit.MOVIQ.services.CommunityNewsService

enum class NewsTab {
    NEWS,
    VIDEO_REVIEWS
}

class CommunityNewsViewModel(
    private val newsService: CommunityNewsService = CommunityNewsService.shared
) : ViewModel() {

    var articles by mutableStateOf<List<CommunityArticle>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var selectedTab by mutableStateOf(NewsTab.NEWS)
        private set

    init {
        fetchArticles()
    }

    fun fetchArticles() {
        viewModelScope.launch {
            try {
                isLoading = true
                errorMessage = null
                articles = newsService.getArticles()
            } catch (e: Exception) {
                errorMessage = e.message
            } finally {
                isLoading = false
            }
        }
    }

    fun selectTab(tab: NewsTab) {
        selectedTab = tab
    }
}
