package tn.esprit.MOVIQ.utils

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import io.ktor.client.HttpClient
import tn.esprit.MOVIQ.ModelViews.Recommendation.RecommendationViewModel
import tn.esprit.MOVIQ.ModelViews.Recommendation.VisionViewModel
import tn.esprit.MOVIQ.ModelViews.Recommendation.WatchlistViewModel
import tn.esprit.MOVIQ.services.RecommendationService

class ViewModelFactory(private val client: HttpClient) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RecommendationViewModel::class.java)) {
            return RecommendationViewModel(RecommendationService(client)) as T
        }
        if (modelClass.isAssignableFrom(VisionViewModel::class.java)) {
            return VisionViewModel() as T
        }
        if (modelClass.isAssignableFrom(WatchlistViewModel::class.java)) {
            return WatchlistViewModel(RecommendationService(client)) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
