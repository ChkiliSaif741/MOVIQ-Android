package tn.esprit.MOVIQ.utils

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import io.ktor.client.HttpClient
import tn.esprit.MOVIQ.ModelViews.Recommendation.RecommendationViewModel
import tn.esprit.MOVIQ.ModelViews.Recommendation.VisionViewModel
import tn.esprit.MOVIQ.ModelViews.Recommendation.WatchlistViewModel
import tn.esprit.MOVIQ.ModelViews.Recommendation.AdvancedSearchViewModel
import tn.esprit.MOVIQ.ModelViews.Roulette.RouletteViewModel
import tn.esprit.MOVIQ.ModelViews.Events.EventsViewModel
import tn.esprit.MOVIQ.services.RecommendationService
import tn.esprit.MOVIQ.services.RouletteService
import tn.esprit.MOVIQ.services.CineEarService
import tn.esprit.MOVIQ.services.EventsService
import tn.esprit.MOVIQ.ViewModel.CineEarViewModel
import tn.esprit.MOVIQ.utils.TokenManager


class ViewModelFactory(
    private val client: HttpClient,
    private val tokenManager: TokenManager? = null,
    private val movieId: String? = null,
    private val movieTitle: String? = null
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RecommendationViewModel::class.java)) {
            return RecommendationViewModel(RecommendationService(client)) as T
        }
        if (modelClass.isAssignableFrom(VisionViewModel::class.java)) {
            return VisionViewModel() as T
        }
        if (modelClass.isAssignableFrom(WatchlistViewModel::class.java)) {
            val tm = tokenManager ?: throw IllegalArgumentException("TokenManager required for WatchlistViewModel")
            return WatchlistViewModel(RecommendationService(client), tm) as T
        }
        if (modelClass.isAssignableFrom(RouletteViewModel::class.java)) {
            val tm = tokenManager ?: throw IllegalArgumentException("TokenManager required for RouletteViewModel")
            return RouletteViewModel(RouletteService(client), tm) as T
        }
        if (modelClass.isAssignableFrom(tn.esprit.MOVIQ.ViewModel.CineTalkViewModel::class.java)) {
            val tm = tokenManager ?: throw IllegalArgumentException("TokenManager required for CineTalkViewModel")
            return tn.esprit.MOVIQ.ViewModel.CineTalkViewModel(client, tm, movieId, movieTitle) as T
        }
        if (modelClass.isAssignableFrom(CineEarViewModel::class.java)) {
            return CineEarViewModel(CineEarService(client)) as T
        }
        if (modelClass.isAssignableFrom(AdvancedSearchViewModel::class.java)) {
            return AdvancedSearchViewModel(RecommendationService(client)) as T
        }
        if (modelClass.isAssignableFrom(EventsViewModel::class.java)) {
            val tm = tokenManager
            return EventsViewModel(EventsService.getInstance(client), tm) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
