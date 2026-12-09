package tn.esprit.MOVIQ.Views

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import io.ktor.client.HttpClient
import tn.esprit.MOVIQ.ModelViews.Recommendation.RecommendationViewModel
import tn.esprit.MOVIQ.services.RecommendationService
import tn.esprit.MOVIQ.ui.theme.previewColor
import tn.esprit.MOVIQ.utils.KtorConfig
import tn.esprit.MOVIQ.utils.ViewModelFactory
import androidx.compose.ui.tooling.preview.Preview
import tn.esprit.MOVIQ.Views.Recommendation.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    onShowBottomBar: (Boolean) -> Unit = {}
) {
    // Create ViewModel using factory
    val factory = ViewModelFactory(KtorConfig.client)
    val viewModel: RecommendationViewModel = viewModel(factory = factory)
    
    // Create local nav controller for recommendation screens
    val recommendationNavController = rememberNavController()
    
    // Listen to navigation changes to show/hide bottom bar
    LaunchedEffect(Unit) {
        recommendationNavController.addOnDestinationChangedListener { _, destination, _ ->
            // Hide bottom bar for all screens except home
            val shouldShowBottomBar = destination.route == "recommendation_home"
            onShowBottomBar(shouldShowBottomBar)
        }
    }
    
    // Navigation host for recommendation screens
    NavHost(
        navController = recommendationNavController,
        startDestination = "recommendation_home",
        enterTransition = { fadeIn(tween(320)) + slideInHorizontally(tween(320)) { it / 6 } },
        exitTransition = { fadeOut(tween(220)) },
        popEnterTransition = { fadeIn(tween(320)) },
        popExitTransition = { fadeOut(tween(220)) + slideOutHorizontally(tween(320)) { it / 6 } }
    ) {
        composable("recommendation_home") {
            RecommendationHomeScreen(
                navController = recommendationNavController,
                viewModel = viewModel
            )
        }
        
        composable("suggestion") {
            SuggestionScreen(
                navController = recommendationNavController,
                viewModel = viewModel
            )
        }
        
        composable("chatbot") {
            ChatbotScreen(
                navController = recommendationNavController,
                viewModel = viewModel
            )
        }
        
        composable("vision") {
            VisionScreen(
                navController = recommendationNavController,
                viewModel = viewModel
            )
        }
        
        composable("stats") {
            StatsScreen(
                navController = recommendationNavController,
                viewModel = viewModel
            )
        }
        
        composable("movieDetail/{movieId}") { backStackEntry ->
            val movieId = backStackEntry.arguments?.getString("movieId") ?: ""
            MovieDetailScreen(
                navController = recommendationNavController,
                movieId = movieId,
                viewModel = viewModel
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = previewColor)
@Composable
fun PreviewHomeScreen() {
    HomeScreen(rememberNavController())
}