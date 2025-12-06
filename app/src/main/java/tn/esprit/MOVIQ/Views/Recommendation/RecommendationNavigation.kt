package tn.esprit.MOVIQ.Views.Recommendation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import io.ktor.client.HttpClient
import tn.esprit.MOVIQ.ModelViews.Recommendation.RecommendationViewModel
import tn.esprit.MOVIQ.ModelViews.Recommendation.VisionViewModel
import tn.esprit.MOVIQ.ModelViews.Recommendation.AdvancedSearchViewModel
import tn.esprit.MOVIQ.ModelViews.Recommendation.CinematicUniverseViewModel
import tn.esprit.MOVIQ.Views.Roulette.MovieRouletteScreen
import tn.esprit.MOVIQ.Views.Recommendation.AIRouletteScreen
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
    val context = androidx.compose.ui.platform.LocalContext.current
    val tokenManager = remember { tn.esprit.MOVIQ.utils.TokenManager(context) }
    val factory = ViewModelFactory(httpClient, tokenManager)
    val viewModel: RecommendationViewModel = viewModel(factory = factory)
    
    val recommendationNavController = rememberNavController()
    
    androidx.navigation.compose.NavHost(
        navController = recommendationNavController,
        startDestination = "recommendation_home"
    ) {
        android.util.Log.d("RecommendationNavigation", "🔧 Building navigation graph...")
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
            
            val context = androidx.compose.ui.platform.LocalContext.current
            val tokenManager = remember { tn.esprit.MOVIQ.utils.TokenManager(context) }
            // Create a unique key for the factory based on movieId to ensure ViewModel is recreated when movie changes
            val factoryKey = movieId ?: "default"
            val factory = remember(factoryKey) { 
                ViewModelFactory(httpClient, tokenManager, movieId, movieTitle) 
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
        
        composable("ai_roulette") {
            AIRouletteScreen(
                context = LocalContext.current,
                onMovieSelected = { movie ->
                    recommendationNavController.navigate("movieDetail/${movie.id}")
                }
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
                httpClient = httpClient
            )
        }
        
        composable("followedActors") {
            FollowedActorsAndRumorsScreen(
                navController = recommendationNavController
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
            val advancedSearchViewModel: AdvancedSearchViewModel = viewModel()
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
            android.util.Log.d("RecommendationNavigation", "✅ Route cinematic_universe/company registered")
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
            android.util.Log.d("RecommendationNavigation", "✅ Route cinematic_universe/writer registered")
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
            android.util.Log.d("RecommendationNavigation", "✅ Route cinematic_universe/cousins registered")
            val movieId = backStackEntry.arguments?.getString("movieId") ?: ""
            val cinematicUniverseViewModel: CinematicUniverseViewModel = viewModel()
            // Show cinematic universe with cousins for this movie
            // We'll load the universe and show cousins in the same screen
            CinematicUniverseScreen(
                navController = recommendationNavController,
                movieId = movieId, // Pass movieId to find cousins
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
        
        composable("roulette_entry") {
            tn.esprit.MOVIQ.Views.Roulette.RouletteEntryScreen(
                onStartRoulette = {
                    recommendationNavController.navigate("roulette")
                }
            )
        }
        
        composable("roulette") {
            val context = androidx.compose.ui.platform.LocalContext.current
            val tokenManager = remember { tn.esprit.MOVIQ.utils.TokenManager(context) }
            val factory = remember { ViewModelFactory(httpClient, tokenManager) }
            val viewModel: tn.esprit.MOVIQ.ModelViews.Roulette.RouletteViewModel = androidx.lifecycle.viewmodel.compose.viewModel(factory = factory)
            var showSummary by remember { mutableStateOf(false) }
            var showPreferences by remember { mutableStateOf(false) }
            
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
                            println("📊 Résumé: Continuer cliqué")
                            showSummary = false
                        },
                        onViewSelection = {
                            println("📊 Résumé: Voir ma sélection cliqué")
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
                tn.esprit.MOVIQ.Views.Roulette.MovieRouletteScreen(
                    onNavigateBack = { 
                        println("🔙 Navigation: Retour depuis roulette - Réinitialisation des swipes")
                        // Réinitialiser les swipes dans la base de données
                        println("🔙 Navigation (Main): Retour depuis roulette")
                        // Ne PAS réinitialiser les swipes ici (le reset se fait uniquement après 24h)
                        recommendationNavController.navigate("recommendation_home") {
                            popUpTo(0) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    },
                    onNavigateToDetails = { movieId: String ->
                        recommendationNavController.navigate("movieDetail/$movieId")
                    },
                    httpClient = httpClient,
                    tokenManager = tokenManager,
                    viewModelFactory = factory,
                    onShowSummary = { 
                        println("📊 onShowSummary appelé - affichage du résumé")
                        showSummary = true 
                    }
                )
            }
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

    composable("recommendation_home") {
        val parentEntry = remember(it) { navController.getBackStackEntry("recommendations") }
        val viewModel: RecommendationViewModel = viewModel(parentEntry, factory = factory)
        RecommendationHomeScreen(
            navController = navController,
            viewModel = viewModel
        )
    }

    composable("suggestion") {
        val parentEntry = remember(it) { navController.getBackStackEntry("recommendations") }
        val viewModel: RecommendationViewModel = viewModel(parentEntry, factory = factory)
        SuggestionScreen(
            navController = navController,
            viewModel = viewModel
        )
    }

    composable("chatbot") {
        val parentEntry = remember(it) { navController.getBackStackEntry("recommendations") }
        val viewModel: RecommendationViewModel = viewModel(parentEntry, factory = factory)
        ChatbotScreen(
            navController = navController,
            viewModel = viewModel
        )
    }

    composable("vision") {
        val visionViewModel: VisionViewModel = viewModel()
        VisionScreen(
            navController = navController,
            viewModel = visionViewModel
        )
    }

    composable("cine_ear") {
        val viewModel: tn.esprit.MOVIQ.ViewModel.CineEarViewModel = viewModel(factory = factory)
        tn.esprit.MOVIQ.Views.CineEar.CineEarScreen(
            viewModel = viewModel,
            onNavigateBack = { navController.popBackStack() }
        )
    }

    composable("stats") {
        val parentEntry = remember(it) { navController.getBackStackEntry("recommendations") }
        val viewModel: RecommendationViewModel = viewModel(parentEntry, factory = factory)
        StatsScreen(
            navController = navController,
            viewModel = viewModel
        )
    }

    composable("movieDetail/{movieId}") { backStackEntry ->
        val movieId = backStackEntry.arguments?.getString("movieId") ?: ""
        val parentEntry = remember(backStackEntry) { navController.getBackStackEntry("recommendations") }
        val viewModel: RecommendationViewModel = viewModel(parentEntry, factory = factory)
        MovieDetailScreen(
            navController = navController,
            movieId = movieId,
            viewModel = viewModel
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
            navController = navController,
            actor = actor
        )
    }
    
    composable("watchlist") {
        WatchlistScreen(
            navController = navController,
            httpClient = httpClient
        )
    }
    
    composable("advanced_search") {
        val advancedSearchViewModel: AdvancedSearchViewModel = viewModel()
        AdvancedSearchScreen(
            navController = navController,
            viewModel = advancedSearchViewModel
        )
    }
    
    composable("roulette_entry") {
        tn.esprit.MOVIQ.Views.Roulette.RouletteEntryScreen(
            onStartRoulette = {
                navController.navigate("roulette")
            }
        )
    }
    
    composable("roulette") {
        val context = androidx.compose.ui.platform.LocalContext.current
        val tokenManager = remember { tn.esprit.MOVIQ.utils.TokenManager(context) }
        val factory = remember { ViewModelFactory(httpClient, tokenManager) }
        val viewModel: tn.esprit.MOVIQ.ModelViews.Roulette.RouletteViewModel = androidx.lifecycle.viewmodel.compose.viewModel(factory = factory)
        var showSummary by remember { mutableStateOf(false) }
        
        if (showSummary) {
            tn.esprit.MOVIQ.Views.Roulette.RouletteSessionSummaryScreen(
                viewModel = viewModel,
                onContinue = {
                    showSummary = false
                },
                onViewSelection = {
                    navController.navigate("watchlist")
                },
                onViewPreferences = {
                    // Navigation vers préférences si nécessaire
                }
            )
        } else {
            tn.esprit.MOVIQ.Views.Roulette.MovieRouletteScreen(
                onNavigateBack = { 
                    println("🔙 Navigation (Main): Retour depuis roulette")
                    // Ne PAS réinitialiser les swipes ici (le reset se fait uniquement après 24h)
                    navController.navigate("recommendation_home") {
                        popUpTo(0) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                },
                onNavigateToDetails = { movieId: String ->
                    navController.navigate("movieDetail/$movieId")
                },
                httpClient = httpClient,
                tokenManager = tokenManager,
                viewModelFactory = factory,
                    onShowSummary = { showSummary = true }
                )
                }
            }
        }
}