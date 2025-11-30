package tn.esprit.MOVIQ.Views

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import io.ktor.client.HttpClient
import tn.esprit.MOVIQ.ModelViews.Recommendation.RecommendationViewModel
import tn.esprit.MOVIQ.ModelViews.Recommendation.VisionViewModel
import tn.esprit.MOVIQ.ModelViews.Recommendation.CinematicUniverseViewModel
import tn.esprit.MOVIQ.services.RecommendationService
import tn.esprit.MOVIQ.ui.theme.previewColor
import tn.esprit.MOVIQ.utils.KtorConfig
import tn.esprit.MOVIQ.utils.ViewModelFactory
import androidx.compose.ui.tooling.preview.Preview
import tn.esprit.MOVIQ.Views.Recommendation.*
import tn.esprit.MOVIQ.Views.Recommendation.FollowedActorsAndRumorsScreen
import tn.esprit.MOVIQ.Views.Recommendation.FollowedTab
import tn.esprit.MOVIQ.Views.Roulette.MovieRouletteScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    onShowBottomBar: (Boolean) -> Unit = {}
) {
    // Create ViewModel using factory with TokenManager
    val context = LocalContext.current
    val tokenManager = remember { tn.esprit.MOVIQ.utils.TokenManager(context) }
    val factory = ViewModelFactory(KtorConfig.client, tokenManager)
    val viewModel: RecommendationViewModel = viewModel(factory = factory)
    
    // Create local nav controller for recommendation screens
    val recommendationNavController = rememberNavController()
    
    // Listen to navigation changes to show/hide bottom bar
    LaunchedEffect(Unit) {
        // Set initial state
        onShowBottomBar(true)
        
        recommendationNavController.addOnDestinationChangedListener { _, destination, _ ->
            val route = destination.route ?: ""
            // Hide bottom bar for chat screens, movie detail screens and all screens except home
            val isChatScreen = route == "chatbot" || route.startsWith("cine_talk")
            val isMovieDetailScreen = route.startsWith("movieDetail")
            val shouldShowBottomBar = !isChatScreen && !isMovieDetailScreen && route == "recommendation_home"
            onShowBottomBar(shouldShowBottomBar)
        }
    }
    
    // Navigation host for recommendation screens
    NavHost(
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
        
        composable(
            route = "cine_talk?movieId={movieId}&movieTitle={movieTitle}",
            arguments = listOf(
                navArgument("movieId") { 
                    type = NavType.StringType 
                    nullable = true
                    defaultValue = null
                },
                navArgument("movieTitle") { 
                    type = NavType.StringType 
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val movieId = backStackEntry.arguments?.getString("movieId")
            val movieTitle = backStackEntry.arguments?.getString("movieTitle")
            
            val context = LocalContext.current
            val tokenManager = remember { tn.esprit.MOVIQ.utils.TokenManager(context) }
            // Create a unique key for the factory based on movieId to ensure ViewModel is recreated when movie changes
            val factoryKey = movieId ?: "default"
            val factory = remember(factoryKey) { 
                ViewModelFactory(KtorConfig.client, tokenManager, movieId, movieTitle) 
            }
            val cineTalkViewModel: tn.esprit.MOVIQ.ViewModel.CineTalkViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
                factory = factory,
                key = factoryKey // Use key to force recreation if needed
            )
            
            tn.esprit.MOVIQ.Views.CineTalk.CineTalkScreen(
                viewModel = cineTalkViewModel,
                onNavigateBack = { recommendationNavController.popBackStack() }
            )
        }
        
        composable("vision") {
            val visionViewModel: VisionViewModel = viewModel()
            VisionScreen(
                navController = recommendationNavController,
                viewModel = visionViewModel
            )
        }
        
        composable("cine_ear") {
            val cineEarViewModel: tn.esprit.MOVIQ.ViewModel.CineEarViewModel = viewModel(factory = factory)
            tn.esprit.MOVIQ.Views.CineEar.CineEarScreen(
                viewModel = cineEarViewModel,
                onNavigateBack = { recommendationNavController.popBackStack() }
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
                viewModel = viewModel,
                onChatClick = { mId, mTitle ->
                    val encodedTitle = java.net.URLEncoder.encode(mTitle, "UTF-8")
                    recommendationNavController.navigate("cine_talk?movieId=$mId&movieTitle=$encodedTitle")
                }
            )
        }
        
        composable(
            route = "actorDetail/{actorId}/{actorName}/{actorCharacter}/{actorProfilePath}",
            arguments = listOf(
                navArgument("actorId") { type = NavType.IntType },
                navArgument("actorName") { type = NavType.StringType },
                navArgument("actorCharacter") { type = NavType.StringType },
                navArgument("actorProfilePath") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val actorId = backStackEntry.arguments?.getInt("actorId") ?: 0
            val actorName = java.net.URLDecoder.decode(
                backStackEntry.arguments?.getString("actorName") ?: "", "UTF-8"
            )
            val actorCharacter = java.net.URLDecoder.decode(
                backStackEntry.arguments?.getString("actorCharacter") ?: "", "UTF-8"
            )
            val actorProfilePath = backStackEntry.arguments?.getString("actorProfilePath")?.let {
                java.net.URLDecoder.decode(it, "UTF-8")
            }
            
            val actor = tn.esprit.MOVIQ.Models.CastMember(
                id = actorId,
                name = actorName,
                character = actorCharacter,
                profilePath = actorProfilePath
            )
            
            ActorDetailScreen(
                navController = recommendationNavController,
                actor = actor
            )
        }
        
        composable("watchlist") {
            WatchlistScreen(
                navController = recommendationNavController,
                httpClient = KtorConfig.client
            )
        }
        
        composable("followedActors") {
            FollowedActorsAndRumorsScreen(
                navController = recommendationNavController
            )
        }
        
        composable("actorRumors") {
            // Redirect to unified screen with rumors tab selected
            FollowedActorsAndRumorsScreen(
                navController = recommendationNavController,
                initialTab = FollowedTab.RUMORS
            )
        }
        
        composable("rumorDetail/{rumorJson}") { backStackEntry ->
            val rumorJson = backStackEntry.arguments?.getString("rumorJson") ?: ""
            val rumor = try {
                val decodedJson = java.net.URLDecoder.decode(rumorJson, "UTF-8")
                com.google.gson.Gson().fromJson(decodedJson, tn.esprit.MOVIQ.Models.ActorRumor::class.java)
            } catch (e: Exception) {
                null
            }
            
            if (rumor != null) {
                ActorRumorDetailScreen(
                    navController = recommendationNavController,
                    rumor = rumor
                )
            }
        }
        
        composable("savedRumors") {
            SavedRumorsScreen(
                navController = recommendationNavController
            )
        }
        
        composable("advanced_search") {
            val advancedSearchViewModel: tn.esprit.MOVIQ.ModelViews.Recommendation.AdvancedSearchViewModel = viewModel(factory = factory)
            AdvancedSearchScreen(
                navController = recommendationNavController,
                viewModel = advancedSearchViewModel
            )
        }
        
        // 🌌 Cinematic Universe Explorer Routes
        composable(
            route = "cinematic_universe/company/{companyId}",
            arguments = listOf(
                navArgument("companyId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val companyId = backStackEntry.arguments?.getInt("companyId")
            val cinematicUniverseViewModel: CinematicUniverseViewModel = viewModel()
            CinematicUniverseScreen(
                navController = recommendationNavController,
                companyId = companyId,
                viewModel = cinematicUniverseViewModel
            )
        }
        
        composable(
            route = "cinematic_universe/writer/{writerId}",
            arguments = listOf(
                navArgument("writerId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val writerId = backStackEntry.arguments?.getInt("writerId")
            val cinematicUniverseViewModel: CinematicUniverseViewModel = viewModel()
            CinematicUniverseScreen(
                navController = recommendationNavController,
                writerId = writerId,
                viewModel = cinematicUniverseViewModel
            )
        }
        
        composable(
            route = "cinematic_universe/cousins/{movieId}",
            arguments = listOf(
                navArgument("movieId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val movieId = backStackEntry.arguments?.getString("movieId") ?: ""
            val cinematicUniverseViewModel: CinematicUniverseViewModel = viewModel()
            CinematicUniverseScreen(
                navController = recommendationNavController,
                movieId = movieId,
                viewModel = cinematicUniverseViewModel
            )
        }
        
        composable("globe") {
            tn.esprit.MOVIQ.Views.Globe.GlobeScreen(
                onMovieSelected = { movieId ->
                    recommendationNavController.navigate("movieDetail/$movieId")
                },
                onBack = {
                    recommendationNavController.popBackStack()
                }
            )
        }
        
        composable("ai_roulette") {
            AIRouletteScreen(
                context = LocalContext.current,
                onMovieSelected = { movie ->
                    recommendationNavController.navigate("movieDetail/${movie.id}")
                }
            )
        }
        
        composable("roulette_entry") {
            tn.esprit.MOVIQ.Views.Roulette.RouletteEntryScreen(
                onStartRoulette = {
                    recommendationNavController.navigate("roulette")
                }
            )
        }
        
        composable("roulette") {
            val context = LocalContext.current
            val tokenManager = remember { tn.esprit.MOVIQ.utils.TokenManager(context) }
            val factory = remember { ViewModelFactory(KtorConfig.client, tokenManager) }
            var showSummary by remember { mutableStateOf(false) }
            var showPreferences by remember { mutableStateOf(false) }
            val viewModel: tn.esprit.MOVIQ.ModelViews.Roulette.RouletteViewModel = androidx.lifecycle.viewmodel.compose.viewModel(factory = factory)
            
            when {
                showPreferences -> {
                    tn.esprit.MOVIQ.Views.Roulette.PreferenceProfileScreen(
                        viewModel = viewModel,
                        onNavigateBack = {
                            showPreferences = false
                        }
                    )
                }
                showSummary -> {
                    tn.esprit.MOVIQ.Views.Roulette.RouletteSessionSummaryScreen(
                        viewModel = viewModel,
                        onContinue = {
                            showSummary = false
                        },
                        onViewSelection = {
                            showSummary = false
                            recommendationNavController.navigate("watchlist")
                        },
                        onViewPreferences = {
                            showSummary = false
                            showPreferences = true
                        }
                    )
                }
                else -> {
                    MovieRouletteScreen(
                        onNavigateBack = { 
                            println("🔙 Navigation: Retour depuis roulette - Réinitialisation des swipes")
                            // Réinitialiser les swipes dans la base de données
                            viewModel.resetSwipes()
                            // Naviguer directement vers recommendation_home
                            recommendationNavController.navigate("recommendation_home") {
                                popUpTo("roulette") { inclusive = true }
                            }
                        },
                        onNavigateToDetails = { movieId: String ->
                            recommendationNavController.navigate("movieDetail/$movieId")
                        },
                    httpClient = KtorConfig.client,
                    tokenManager = tokenManager,
                    viewModelFactory = factory,
                    onShowSummary = { showSummary = true },
                    onShowPreferences = {
                        showSummary = false
                        showPreferences = true
                    }
                )
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = previewColor)
@Composable
fun PreviewHomeScreen() {
    HomeScreen(rememberNavController())
}