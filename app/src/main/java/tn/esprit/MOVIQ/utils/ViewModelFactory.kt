package tn.esprit.MOVIQ.utils

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import io.ktor.client.HttpClient
import tn.esprit.MOVIQ.ModelViews.Recommendation.RecommendationViewModel
import tn.esprit.MOVIQ.services.RecommendationService

class ViewModelFactory(
    private val httpClient: HttpClient
) : ViewModelProvider.Factory {
    
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when (modelClass) {
            RecommendationViewModel::class.java -> {
                val recommendationService = RecommendationService(httpClient)
                RecommendationViewModel(recommendationService) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
