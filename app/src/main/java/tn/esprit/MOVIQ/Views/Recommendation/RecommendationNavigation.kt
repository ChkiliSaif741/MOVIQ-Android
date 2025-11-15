package tn.esprit.MOVIQ.Views.Recommendation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navigation
import io.ktor.client.HttpClient
import tn.esprit.MOVIQ.ModelViews.Recommendation.RecommendationViewModel
import tn.esprit.MOVIQ.utils.ViewModelFactory

/**
 * Composable pour la navigation des écrans de recommandation
 * À intégrer dans le NavGraph principal de l'application
 */
@Composable
fun RecommendationNavigation(
    navController: NavController,
    httpClient: HttpClient
) {
    val factory = ViewModelFactory(httpClient)
    val viewModel: RecommendationViewModel = viewModel(factory = factory)
    
    val recommendationNavController = rememberNavController()
    
    androidx.navigation.compose.NavHost(
        navController = recommendationNavController,
        startDestination = "recommendation_home"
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

/**
 * Extension pour ajouter la navigation des recommandations au NavGraph principal
 * Utilisation dans MainActivity:
 * 
 * navGraphBuilder.navigation(
 *     startDestination = "recommendation_home",
 *     route = "recommendations"
 * ) {
 *     addRecommendationNavigation(navController, httpClient)
 * }
 */
fun NavGraphBuilder.addRecommendationNavigation(
    navController: NavController,
    httpClient: HttpClient
) {
    val factory = ViewModelFactory(httpClient)
    val viewModel = RecommendationViewModel(
        recommendationService = tn.esprit.MOVIQ.services.RecommendationService(httpClient)
    )
    
    composable("recommendation_home") {
        RecommendationHomeScreen(
            navController = navController,
            viewModel = viewModel
        )
    }
    
    composable("suggestion") {
        SuggestionScreen(
            navController = navController,
            viewModel = viewModel
        )
    }
    
    composable("chatbot") {
        ChatbotScreen(
            navController = navController,
            viewModel = viewModel
        )
    }
    
    composable("vision") {
        VisionScreen(
            navController = navController,
            viewModel = viewModel
        )
    }
    
    composable("stats") {
        StatsScreen(
            navController = navController,
            viewModel = viewModel
        )
    }
    
    composable("movieDetail/{movieId}") { backStackEntry ->
        val movieId = backStackEntry.arguments?.getString("movieId") ?: ""
        MovieDetailScreen(
            navController = navController,
            movieId = movieId,
            viewModel = viewModel
        )
    }
}
