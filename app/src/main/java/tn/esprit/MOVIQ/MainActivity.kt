package tn.esprit.MOVIQ

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.ModelViews.AppViewModel
import tn.esprit.MOVIQ.ModelViews.handleGoogleAuthCallback
import tn.esprit.MOVIQ.Views.Community.CommunityArticleDetailScreen
import tn.esprit.MOVIQ.services.AuthService
import tn.esprit.MOVIQ.services.UserService
import tn.esprit.MOVIQ.utils.GoogleAuthHelper
import tn.esprit.MOVIQ.Views.Community.CommunityFeedView
import tn.esprit.MOVIQ.Views.Community.CommunityHubView
import tn.esprit.MOVIQ.Views.Community.CommunityNewsScreen
import tn.esprit.MOVIQ.Views.Community.MovieReviewsScreen
import tn.esprit.MOVIQ.Views.Community.PostDetailView
import tn.esprit.MOVIQ.Views.Community.QuoteDetectorScreen
import tn.esprit.MOVIQ.Views.Community.SeriesRecapScreen
import tn.esprit.MOVIQ.Views.Community.AiCharacterHubScreen
import tn.esprit.MOVIQ.Views.Community.AiCharacterChatScreen
import tn.esprit.MOVIQ.Views.Community.AiCreateCharacterScreen
import tn.esprit.MOVIQ.Views.DiscoverScreen
import tn.esprit.MOVIQ.Views.EditProfileScreen
import tn.esprit.MOVIQ.Views.ForgotPasswordScreen
import tn.esprit.MOVIQ.Views.GoogleAuthWebView
import tn.esprit.MOVIQ.Views.HomeScreen
import tn.esprit.MOVIQ.Views.ImprovedOnboardingScreen
import tn.esprit.MOVIQ.Views.IntroOnboardingScreen
import tn.esprit.MOVIQ.Views.LoginScreen
import tn.esprit.MOVIQ.Views.OnboardingScreen
import tn.esprit.MOVIQ.Views.ProfileScreen
import tn.esprit.MOVIQ.Views.ResetPasswordScreen
import tn.esprit.MOVIQ.Views.SignUpScreen
import tn.esprit.MOVIQ.Views.SplashScreen
import tn.esprit.MOVIQ.Views.VerifyCodeScreen
import tn.esprit.MOVIQ.Views.Components.AuroraBackground
import tn.esprit.MOVIQ.Views.WelcomeScreen
import tn.esprit.MOVIQ.Views.games.EmojiMovieGameplayScreen
import tn.esprit.MOVIQ.Views.games.EmojiMovieStartScreen
import tn.esprit.MOVIQ.Views.games.GamesScreen
import tn.esprit.MOVIQ.Views.games.LeaderboardScreen
import tn.esprit.MOVIQ.Views.games.LocalMultiplayerGameScreen

import tn.esprit.MOVIQ.Views.games.LocalMultiplayerFlowScreen
import tn.esprit.MOVIQ.Views.games.LocalMultiplayerSettingsScreen
import tn.esprit.MOVIQ.Views.games.MiniGamesScreen
import tn.esprit.MOVIQ.Views.games.MultiplayerSelectionScreen
import tn.esprit.MOVIQ.Views.games.OnlineMultiplayerScreen
import tn.esprit.MOVIQ.Views.shared.AnimatedBackground
import tn.esprit.MOVIQ.Views.solo.SoloDifficultyScreen
import tn.esprit.MOVIQ.Views.solo.SoloQuizScreen
import tn.esprit.MOVIQ.Views.solo.SoloQuizSummaryScreen
import tn.esprit.MOVIQ.Views.gamification.AchievementsScreen
import tn.esprit.MOVIQ.Views.gamification.CollectionScreen
import tn.esprit.MOVIQ.Views.gamification.BadgeSelectionScreen
import tn.esprit.MOVIQ.Views.games.ReplaySceneScreen
import tn.esprit.MOVIQ.Views.games.UnscrambleTitleScreen
import tn.esprit.MOVIQ.Views.games.VisualQuizScreen
import tn.esprit.MOVIQ.Views.games.VisualQuizStartScreen
import tn.esprit.MOVIQ.ModelViews.games.UnscrambleTitleViewModel
import tn.esprit.MOVIQ.ModelViews.games.ReplaySceneViewModel
import tn.esprit.MOVIQ.ModelViews.games.VisualQuizViewModel
import tn.esprit.MOVIQ.viewmodels.games.MiniGamesViewModel
import tn.esprit.MOVIQ.Views.Recommendation.SuggestionScreen
import tn.esprit.MOVIQ.Views.Recommendation.ChatbotScreen
import tn.esprit.MOVIQ.Views.Recommendation.VisionScreen
import tn.esprit.MOVIQ.Views.Recommendation.StatsScreen
import tn.esprit.MOVIQ.Views.Recommendation.WatchlistScreen
import tn.esprit.MOVIQ.Views.Recommendation.AIRouletteScreen
import tn.esprit.MOVIQ.Views.Recommendation.AdvancedSearchScreen
import tn.esprit.MOVIQ.Views.Recommendation.MovieDetailScreen
import tn.esprit.MOVIQ.Views.Recommendation.ActorDetailScreen
import tn.esprit.MOVIQ.Views.Recommendation.CinematicUniverseScreen
import tn.esprit.MOVIQ.Views.Globe.GlobeScreen
import tn.esprit.MOVIQ.Views.Roulette.RouletteEntryScreen
import tn.esprit.MOVIQ.Views.Roulette.MovieRouletteScreen
import tn.esprit.MOVIQ.Views.Roulette.RouletteSessionSummaryScreen
import tn.esprit.MOVIQ.Views.Roulette.PreferenceProfileScreen
import tn.esprit.MOVIQ.Views.CineEar.CineEarScreen
import tn.esprit.MOVIQ.Views.CineTalk.CineTalkScreen
import tn.esprit.MOVIQ.ModelViews.Recommendation.RecommendationViewModel
import tn.esprit.MOVIQ.ModelViews.Recommendation.VisionViewModel
import tn.esprit.MOVIQ.ModelViews.Recommendation.WatchlistViewModel
import tn.esprit.MOVIQ.ModelViews.Recommendation.AdvancedSearchViewModel
import tn.esprit.MOVIQ.ModelViews.Recommendation.CinematicUniverseViewModel
import tn.esprit.MOVIQ.ModelViews.Roulette.RouletteViewModel
import tn.esprit.MOVIQ.ViewModel.CineEarViewModel
import tn.esprit.MOVIQ.ViewModel.CineTalkViewModel
import tn.esprit.MOVIQ.ModelViews.MemeViewModel
import tn.esprit.MOVIQ.Views.Community.ManualMemeEditorScreen
import tn.esprit.MOVIQ.Views.Community.MemesScreen
import tn.esprit.MOVIQ.Views.Community.WhatIfScreen
import tn.esprit.MOVIQ.Views.OfflineScreen
import tn.esprit.MOVIQ.ui.theme.PlanoraTheme
import tn.esprit.MOVIQ.utils.ConnectivityObserver

import tn.esprit.MOVIQ.utils.CustomBottomNavigationBar
import tn.esprit.MOVIQ.utils.CustomTopAppBar
import tn.esprit.MOVIQ.utils.KtorConfig
import tn.esprit.MOVIQ.utils.TokenManager
import tn.esprit.MOVIQ.utils.ViewModelFactory
import tn.esprit.MOVIQ.viewmodels.games.EmojiMovieGamePlayViewModel
import tn.esprit.MOVIQ.viewmodels.games.LeaderboardViewModel
import tn.esprit.MOVIQ.viewmodels.games.LocalMultiplayerViewModel

class MainActivity : ComponentActivity() {

    private var pendingNavController: NavHostController? = null
    private var pendingScope: CoroutineScope? = null
    private var pendingSnackbarHostState: SnackbarHostState? = null
    private var pendingAppViewModel: AppViewModel? = null
    private lateinit var connectivityObserver: ConnectivityObserver

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        enableEdgeToEdge()
        connectivityObserver = tn.esprit.MOVIQ.utils.NetworkConnectivityObserver(applicationContext)

        setContent {
            PlanoraTheme {
                val snackbarHostState = remember { SnackbarHostState() }
                val navController = rememberNavController()
                var showBottomBar by remember { mutableStateOf(false) }
                var showTopBar by remember { mutableStateOf(false) }
                var title by remember { mutableStateOf("News") }
                val scope = rememberCoroutineScope()
                var showAnimatedBack by remember { mutableStateOf(false) }
                val videoUri = Uri.parse("android.resource://tn.esprit.MOVIQ/raw/background_video")

                // Token manager
                val tokenManager = remember { TokenManager(applicationContext) }
                KtorConfig.tokenManager = tokenManager

                // AppViewModel
                val appViewModel = remember { AppViewModel(tokenManager) }

                val localMultiVM: LocalMultiplayerViewModel = viewModel()


                LaunchedEffect(Unit) {
                    appViewModel.initialize(applicationContext)
                }

                // Store references for deep-link handling
                LaunchedEffect(Unit) {
                    pendingNavController = navController
                    pendingScope = scope
                    pendingSnackbarHostState = snackbarHostState
                    pendingAppViewModel = appViewModel
                }

                // Handle Google OAuth deep link
                LaunchedEffect(intent) {
                    handleIntent(intent, navController, scope, snackbarHostState, appViewModel)
                }

                if (showAnimatedBack) AnimatedBackground()

                // Collect network status
                val status by connectivityObserver.observe().collectAsState(
                    initial = ConnectivityObserver.Status.Available
                )

                Box(modifier = Modifier.fillMaxSize()) {
                    AuroraBackground()

                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        bottomBar = {
                            if (showBottomBar) {
                                CustomBottomNavigationBar(navController = navController) { text ->
                                    title = text
                                }
                            }
                        },
                        topBar = {
                            if (showTopBar) {
                                CustomTopAppBar(navController)
                            }
                        },
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        containerColor = Color.Transparent,
                        contentColor = LocalContentColor.current
                    ) { innerPadding ->

                        NavHost(
                            navController = navController,
                            startDestination = "splash",
                            modifier = Modifier.padding(innerPadding)
                        ) {
                            // ✅ Splash
                            composable("splash") {
                                showBottomBar = false
                                showTopBar = false
                                showAnimatedBack = false
                                SplashScreen(navController, appViewModel)
                            }

                            // ✅ Onboarding / Auth
                            composable("introOnboarding") {
                                showBottomBar = false
                                showTopBar = false
                                showAnimatedBack = false
                                IntroOnboardingScreen(
                                    onComplete = {
                                        appViewModel.markIntroOnboardingAsSeen()
                                        navController.navigate("login") {
                                            popUpTo("introOnboarding") { inclusive = true }
                                        }
                                    }
                                )
                            }
                            composable("improvedOnboarding") {
                                showBottomBar = false
                                showTopBar = false
                                showAnimatedBack = false
                                ImprovedOnboardingScreen(
                                    appViewModel = appViewModel,
                                    onComplete = {
                                        appViewModel.onSetupComplete()
                                        navController.navigate("home") {
                                            popUpTo("improvedOnboarding") { inclusive = true }
                                        }
                                    }
                                )
                            }
                            composable("register") {
                                showBottomBar = false
                                showTopBar = false
                                showAnimatedBack = false
                                SignUpScreen(navController)
                            }
                            composable("forgot-password") {
                                showBottomBar = false
                                showTopBar = false
                                showAnimatedBack = false
                                ForgotPasswordScreen(navController)
                            }
                            composable(
                                route = "verify-code/{contact}/{isEmail}",
                                arguments = listOf(
                                    navArgument("contact") { type = NavType.StringType },
                                    navArgument("isEmail") { type = NavType.BoolType }
                                )
                            ) { entry ->
                                showBottomBar = false
                                showTopBar = false
                                showAnimatedBack = true
                                val contact = entry.arguments?.getString("contact") ?: ""
                                val isEmail = entry.arguments?.getBoolean("isEmail") ?: true
                                VerifyCodeScreen(navController, contact, isEmail)
                            }
                            composable("reset-password") {
                                showBottomBar = false
                                showTopBar = false
                                showAnimatedBack = false
                                ResetPasswordScreen(navController)
                            }
                            composable("login") {
                                showBottomBar = false
                                showTopBar = false
                                showAnimatedBack = false
                                LoginScreen(navController, appViewModel)
                            }
                            composable("googleAuth") {
                                showBottomBar = false
                                showTopBar = false
                                showAnimatedBack = false
                                GoogleAuthWebView(
                                    navController = navController,
                                    authUrl = GoogleAuthHelper.getGoogleAuthUrl(),
                                    appViewModel = appViewModel
                                )
                            }

                            // ✅ Home
                            composable("home") {
                                showBottomBar = true
                                showTopBar = false
                                showAnimatedBack = false
                                HomeScreen(
                                    navController = navController,
                                    onShowBottomBar = { shouldShow -> 
                                        showBottomBar = shouldShow
                                    }
                                )
                            }

                            // ✅ Onboarding pages
                            composable("onboarding/{username}") { entry ->
                                showBottomBar = false
                                showTopBar = false
                                showAnimatedBack = false
                                val username = entry.arguments?.getString("username") ?: ""
                                OnboardingScreen(navController, username, appViewModel)
                            }
                            composable(
                                route = "welcome/{username}/{gender}/{date}/{bio}",
                                arguments = listOf(
                                    navArgument("username") { type = NavType.StringType },
                                    navArgument("gender") { type = NavType.StringType },
                                    navArgument("date") { type = NavType.StringType },
                                    navArgument("bio") { type = NavType.StringType }
                                )
                            ) { entry ->
                                showBottomBar = false
                                showTopBar = false
                                showAnimatedBack = false
                                val username = entry.arguments?.getString("username") ?: ""
                                val gender = entry.arguments?.getString("gender") ?: ""
                                val date = entry.arguments?.getString("date") ?: ""
                                val bio = entry.arguments?.getString("bio") ?: ""

                                AnimatedBackground()
                                WelcomeScreen(navController, username, gender, date, bio, appViewModel)
                            }

                            // ✅ Profile
                            composable("profile") {
                                showBottomBar = true
                                showTopBar = false
                                showAnimatedBack = false
                                val gamificationViewModel: tn.esprit.MOVIQ.ModelViews.gamification.GamificationViewModel = viewModel()
                                ProfileScreen(navController, appViewModel, gamificationViewModel)
                            }
                            composable("followedActors") {
                                showBottomBar = false
                                showTopBar = false
                                showAnimatedBack = false
                                tn.esprit.MOVIQ.Views.Recommendation.FollowedActorsAndRumorsScreen(navController)
                            }
                            composable("savedRumors") {
                                showBottomBar = false
                                showTopBar = false
                                showAnimatedBack = true
                                tn.esprit.MOVIQ.Views.Recommendation.SavedRumorsScreen(navController)
                            }
                            composable("rumorDetail/{rumorJson}") { backStackEntry ->
                                showBottomBar = false
                                showTopBar = false
                                showAnimatedBack = true
                                val rumorJson = backStackEntry.arguments?.getString("rumorJson") ?: ""
                                val rumor = try {
                                    val decodedJson = java.net.URLDecoder.decode(rumorJson, "UTF-8")
                                    com.google.gson.Gson().fromJson(decodedJson, tn.esprit.MOVIQ.Models.ActorRumor::class.java)
                                } catch (e: Exception) {
                                    null
                                }

                                if (rumor != null) {
                                    tn.esprit.MOVIQ.Views.Recommendation.ActorRumorDetailScreen(
                                        navController = navController,
                                        rumor = rumor
                                    )
                                }
                            }
                            composable("edit-profile") {
                                showBottomBar = true
                                showTopBar = false
                                showAnimatedBack = false
                                EditProfileScreen(navController, appViewModel)
                            }
                            composable("Discover") {
                            showBottomBar = true
                            showTopBar = false
                            showAnimatedBack = false
                            DiscoverScreen(navController)
                        }

                        composable("suggestion") {
                            showBottomBar = false
                            showTopBar = false
                            showAnimatedBack = true
                            val viewModel: RecommendationViewModel = viewModel(
                                factory = ViewModelFactory(KtorConfig.client, tokenManager)
                            )
                            SuggestionScreen(navController, viewModel)
                        }

                        composable("chatbot") {
                            showBottomBar = false
                            showTopBar = false
                            showAnimatedBack = true
                            val viewModel: RecommendationViewModel = viewModel(
                                factory = ViewModelFactory(KtorConfig.client, tokenManager)
                            )
                            ChatbotScreen(navController, viewModel)
                        }

                        composable("vision") {
                            showBottomBar = false
                            showTopBar = false
                            showAnimatedBack = true
                            val viewModel: VisionViewModel = viewModel(
                                factory = ViewModelFactory(KtorConfig.client)
                            )
                            VisionScreen(navController, viewModel)
                        }

                        composable("stats") {
                            showBottomBar = false
                            showTopBar = false
                            showAnimatedBack = true
                            StatsScreen(navController)
                        }

                        composable("watchlist") {
                            showBottomBar = false
                            showTopBar = false
                            showAnimatedBack = true
                            WatchlistScreen(navController)
                        }

                        composable("globe") {
                            showBottomBar = false
                            showTopBar = false
                            showAnimatedBack = true
                            GlobeScreen(
                                onMovieSelected = { movieId ->
                                    navController.navigate("movieDetail/$movieId")
                                },
                                onBack = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable("ai_roulette") {
                            showBottomBar = false
                            showTopBar = false
                            showAnimatedBack = true
                            val context = androidx.compose.ui.platform.LocalContext.current
                            AIRouletteScreen(
                                context = context,
                                onMovieSelected = { movie ->
                                    navController.navigate("movieDetail/${movie.id}")
                                }
                            )
                        }

                        composable("roulette_entry") {
                            showBottomBar = false
                            showTopBar = false
                            showAnimatedBack = true
                            RouletteEntryScreen(
                                onStartRoulette = {
                                    navController.navigate("roulette")
                                }
                            )
                        }

                        composable("roulette") {
                            showBottomBar = false
                            showTopBar = false
                            showAnimatedBack = true
                            val factory = remember { ViewModelFactory(KtorConfig.client, tokenManager) }
                            val viewModel: RouletteViewModel = viewModel(factory = factory)
                            var showSummary by remember { mutableStateOf(false) }
                            var showPreferences by remember { mutableStateOf(false) }

                            when {
                                showPreferences -> {
                                    PreferenceProfileScreen(
                                        viewModel = viewModel,
                                        onNavigateBack = {
                                            showPreferences = false
                                        }
                                    )
                                }
                                showSummary -> {
                                    RouletteSessionSummaryScreen(
                                        viewModel = viewModel,
                                        onContinue = {
                                            showSummary = false
                                        },
                                        onViewSelection = {
                                            showSummary = false
                                            navController.navigate("watchlist")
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
                                            navController.navigate("Discover") {
                                                popUpTo("Discover") { inclusive = false }
                                                launchSingleTop = true
                                            }
                                        },
                                        onNavigateToDetails = { movieId: String ->
                                            navController.navigate("movieDetail/$movieId")
                                        },
                                        httpClient = KtorConfig.client,
                                        tokenManager = tokenManager,
                                        viewModelFactory = factory,
                                        onShowSummary = {
                                            showSummary = true
                                        },
                                        onShowPreferences = {
                                            showPreferences = true
                                        }
                                    )
                                }
                            }
                        }

                        composable("cine_ear") {
                            showBottomBar = false
                            showTopBar = false
                            showAnimatedBack = true
                            val viewModel: CineEarViewModel = viewModel(
                                factory = ViewModelFactory(KtorConfig.client)
                            )
                            CineEarScreen(viewModel, onNavigateBack = { navController.popBackStack() })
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
                            showBottomBar = false
                            showTopBar = false
                            showAnimatedBack = true
                            val movieId = backStackEntry.arguments?.getString("movieId")
                            val movieTitle = backStackEntry.arguments?.getString("movieTitle")

                            val factoryKey = movieId ?: "default"
                            val factory = remember(factoryKey) {
                                ViewModelFactory(KtorConfig.client, tokenManager, movieId, movieTitle)
                            }
                            val viewModel: CineTalkViewModel = viewModel(
                                factory = factory,
                                key = factoryKey
                            )

                            CineTalkScreen(
                                viewModel = viewModel,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        composable("advanced_search") {
                            showBottomBar = false
                            showTopBar = false
                            showAnimatedBack = true
                            val viewModel: AdvancedSearchViewModel = viewModel(
                                factory = ViewModelFactory(KtorConfig.client)
                            )
                            AdvancedSearchScreen(navController, viewModel)
                        }

                        composable("movieDetail/{movieId}") { backStackEntry ->
                            showBottomBar = false
                            showTopBar = false
                            showAnimatedBack = true
                            val movieId = backStackEntry.arguments?.getString("movieId") ?: ""
                            val viewModel: RecommendationViewModel = viewModel(
                                factory = ViewModelFactory(KtorConfig.client, tokenManager)
                            )
                            MovieDetailScreen(
                                navController = navController,
                                movieId = movieId,
                                viewModel = viewModel,
                                onChatClick = { mId, mTitle ->
                                    val encodedTitle = java.net.URLEncoder.encode(mTitle, "UTF-8")
                                    navController.navigate("cine_talk?movieId=$mId&movieTitle=$encodedTitle")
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
                            showBottomBar = false
                            showTopBar = false
                            showAnimatedBack = true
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

                        composable(
                            route = "cinematic_universe/company/{companyId}",
                            arguments = listOf(
                                navArgument("companyId") { type = NavType.IntType }
                            )
                        ) { backStackEntry ->
                            showBottomBar = false
                            showTopBar = false
                            showAnimatedBack = true
                            val companyId = backStackEntry.arguments?.getInt("companyId")
                            val viewModel: CinematicUniverseViewModel = viewModel(
                                factory = ViewModelFactory(KtorConfig.client)
                            )
                            CinematicUniverseScreen(
                                navController = navController,
                                companyId = companyId,
                                viewModel = viewModel
                            )
                        }

                        composable(
                            route = "cinematic_universe/writer/{writerId}",
                            arguments = listOf(
                                navArgument("writerId") { type = NavType.IntType }
                            )
                        ) { backStackEntry ->
                            showBottomBar = false
                            showTopBar = false
                            showAnimatedBack = true
                            val writerId = backStackEntry.arguments?.getInt("writerId")
                            val viewModel: CinematicUniverseViewModel = viewModel(
                                factory = ViewModelFactory(KtorConfig.client)
                            )
                            CinematicUniverseScreen(
                                navController = navController,
                                writerId = writerId,
                                viewModel = viewModel
                            )
                        }

                        composable(
                            route = "cinematic_universe/cousins/{movieId}",
                            arguments = listOf(
                                navArgument("movieId") { type = NavType.StringType }
                            )
                        ) { backStackEntry ->
                            showBottomBar = false
                            showTopBar = false
                            showAnimatedBack = true
                            val movieId = backStackEntry.arguments?.getString("movieId") ?: ""
                            val viewModel: CinematicUniverseViewModel = viewModel(
                                factory = ViewModelFactory(KtorConfig.client)
                            )
                            CinematicUniverseScreen(
                                navController = navController,
                                movieId = movieId,
                                viewModel = viewModel
                            )
                        }
                        composable("events") {
                            showBottomBar = false
                            showTopBar = false
                            showAnimatedBack = false
                            val context = androidx.compose.ui.platform.LocalContext.current
                            val tokenManager = remember { tn.esprit.MOVIQ.utils.TokenManager(context) }
                            val viewModel: tn.esprit.MOVIQ.ModelViews.Events.EventsViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
                                factory = ViewModelFactory(KtorConfig.client, tokenManager)
                            )
                            tn.esprit.MOVIQ.Views.Events.EventsListScreen(navController, viewModel)
                        }
                        composable(
                            route = "event_detail/{eventId}",
                            arguments = listOf(navArgument("eventId") { type = NavType.StringType })
                        ) { entry ->
                            showBottomBar = false
                            showTopBar = false
                            showAnimatedBack = true
                            val eventId = entry.arguments?.getString("eventId") ?: ""
                            val context = androidx.compose.ui.platform.LocalContext.current
                            val tokenManager = remember { tn.esprit.MOVIQ.utils.TokenManager(context) }
                            val viewModel: tn.esprit.MOVIQ.ModelViews.Events.EventsViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
                                factory = ViewModelFactory(KtorConfig.client, tokenManager)
                            )
                            tn.esprit.MOVIQ.Views.Events.EventDetailScreen(eventId, navController, viewModel)
                        }
                        composable(
                            route = "event_leaderboard/{eventId}",
                            arguments = listOf(navArgument("eventId") { type = NavType.StringType })
                        ) { entry ->
                            showBottomBar = false
                            showTopBar = false
                            showAnimatedBack = true
                            val eventId = entry.arguments?.getString("eventId") ?: ""
                            val context = androidx.compose.ui.platform.LocalContext.current
                            val tokenManager = remember { tn.esprit.MOVIQ.utils.TokenManager(context) }
                            val viewModel: tn.esprit.MOVIQ.ModelViews.Events.EventsViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
                                factory = ViewModelFactory(KtorConfig.client, tokenManager)
                            )
                            tn.esprit.MOVIQ.Views.Events.EventLeaderboardScreen(eventId, navController, viewModel)
                        }

                            // ✅ Community
                            composable("Community") {
                                showBottomBar = true
                                showTopBar = false
                                showAnimatedBack = false
                                CommunityHubView(navController)
                            }
                            composable("CommunityFeed") {
                                showBottomBar = false
                                showTopBar = false
                                showAnimatedBack = false
                                CommunityFeedView(navController)
                            }
                            composable("CommunityNews") {
                                showBottomBar = true
                                showTopBar = false
                                showAnimatedBack = false
                                CommunityNewsScreen(navController)
                            }
                            composable("MovieReviews") {
                                showBottomBar = true
                                showTopBar = false
                                showAnimatedBack = false
                                MovieReviewsScreen(navController)
                            }
                            composable("SeriesRecaps") {
                                showBottomBar = false
                                showTopBar = false
                                showAnimatedBack = false
                                SeriesRecapScreen(navController)
                            }
                            composable("QuoteDetector") {
                                showBottomBar = true
                                showTopBar = false
                                showAnimatedBack = false
                                QuoteDetectorScreen(navController)
                            }
                            composable("AiCharacterHub") {
                                showBottomBar = true
                                showTopBar = false
                                showAnimatedBack = false
                                AiCharacterHubScreen(navController)
                            }
                            composable("WhatIf") {
                                showBottomBar = false
                                showTopBar = false
                                showAnimatedBack = false
                                WhatIfScreen(navController)
                            }
                            composable("Memes") {
                                showBottomBar = false
                                showTopBar = false
                                showAnimatedBack = false
                                MemesScreen(navController)
                            }
                            composable(
                                route = "AiCharacterChat/{characterId}",
                                arguments = listOf(navArgument("characterId") { type = NavType.StringType })
                            ) { entry ->
                                showBottomBar = true
                                showTopBar = false
                                showAnimatedBack = false
                                val characterId = entry.arguments?.getString("characterId") ?: ""
                                AiCharacterChatScreen(navController, characterId)
                            }
                            composable("CreateAiCharacter") {
                                showBottomBar = true
                                showTopBar = false
                                showAnimatedBack = false
                                AiCreateCharacterScreen(navController)
                            }
                            composable(
                                route = "CommunityNewsDetail/{articleId}",
                                arguments = listOf(navArgument("articleId") { type = NavType.StringType })
                            ) { entry ->
                                showBottomBar = false
                                showTopBar = false
                                showAnimatedBack = false
                                val articleId = entry.arguments?.getString("articleId") ?: ""
                                CommunityArticleDetailScreen(navController, articleId)
                            }
                            composable(
                                route = "post/{postId}",
                                arguments = listOf(navArgument("postId") { type = NavType.StringType })
                            ) { backStackEntry ->
                                showBottomBar = false
                                showTopBar = false
                                showAnimatedBack = false

                                val postId = backStackEntry.arguments?.getString("postId") ?: ""
                                PostDetailView(postId = postId, navController = navController)
                            }

                            // 🎮 GAMES MAIN SCREEN
                            composable("Games") {
                                showBottomBar = true
                                showTopBar = false
                                showAnimatedBack = false

                                GamesScreen(onCategoryClick = { selected ->
                                    when (selected) {
                                        "Emoji Movie" -> navController.navigate("emoji_movie_start")
                                        "Visual Quiz" -> navController.navigate("visual_quiz_start")
                                        "Mini Games" -> navController.navigate("mini_games")
                                        "Multiplayer" -> navController.navigate("multiplayer_selection")
                                        "ranking" -> navController.navigate("leaderboard")
                                        else -> {}
                                    }
                                })
                            }

                            // 🏆 LEADERBOARD
                            composable("leaderboard") {
                                showBottomBar = false
                                showTopBar = false
                                showAnimatedBack = false

                                val leaderboardVm: LeaderboardViewModel = viewModel()

                                LeaderboardScreen(
                                    onBack = { navController.popBackStack() },
                                    userId = appViewModel.userProfile?.id,
                                    vm = leaderboardVm
                                )
                            }

                            // 🎬 EMOJI MOVIE START
                            composable("emoji_movie_start") {
                                showBottomBar = false
                                showTopBar = false
                                showAnimatedBack = false

                                EmojiMovieStartScreen(
                                    onBack = { navController.popBackStack() },
                                    onStartGame = { rounds, difficulty, category ->
                                        navController.navigate("emoji_movie_gameplay/$rounds/$difficulty/$category")
                                    }

                                )
                            }


                            // 🎬 EMOJI MOVIE GAMEPLAY
                            composable(
                                route = "emoji_movie_gameplay/{rounds}/{difficulty}/{category}",
                                arguments = listOf(
                                    navArgument("rounds") { type = NavType.IntType },
                                    navArgument("difficulty") { type = NavType.StringType },
                                    navArgument("category") { type = NavType.StringType }
                                )
                            ) { backStackEntry ->
                                showBottomBar = false
                                showTopBar = false
                                showAnimatedBack = false

                                val rounds = backStackEntry.arguments?.getInt("rounds") ?: 5
                                val difficulty = backStackEntry.arguments?.getString("difficulty") ?: "Easy"
                                val category = backStackEntry.arguments?.getString("category") ?: "All"

                                // Force ViewModel recreation when user changes
                                val vm: EmojiMovieGamePlayViewModel = viewModel(
                                    key = appViewModel.userProfile?.id ?: "guest"
                                )

                                // Load questions when user profile changes (ensures fresh data on account switch)
                                LaunchedEffect(appViewModel.userProfile) {
                                    vm.loadQuestions(rounds, difficulty, category)
                                }

                                EmojiMovieGameplayScreen(
                                    totalRounds = rounds,
                                    onExit = { navController.popBackStack("emoji_movie_start", false) },
                                    difficulty = difficulty,
                                    category = category,
                                    vm = vm
                                )

                                // Inject user data immediately when profile is available
                                LaunchedEffect(appViewModel.userProfile) {
                                    appViewModel.userProfile?.let { profile ->
                                        vm.userId = profile.id
                                        vm.username = profile.username
                                        Log.d("EmojiGame", "✅ User data injected: ${profile.username} (${profile.id})")
                                    }
                                }
                            }


                            // 🎮 MULTIPLAYER SELECTION
                            composable("multiplayer_selection") {
                                showBottomBar = false
                                showTopBar = false
                                showAnimatedBack = false

                                MultiplayerSelectionScreen(
                                    onBack = { navController.popBackStack() },
                                    onLocalSelected = { navController.navigate("multiplayer_local_flow") },
                                    onOnlineSelected = { navController.navigate("online_multiplayer") }
                                )
                            }

                            // 🎮 ONLINE MULTIPLAYER
                            composable("online_multiplayer") {
                                showBottomBar = false
                                showTopBar = false
                                showAnimatedBack = false

                                OnlineMultiplayerScreen(
                                    tokenManager = tokenManager,
                                    onBack = { navController.popBackStack() }
                                )
                            }



                            // 🎨 MANUAL MEME EDITOR
                            composable(
                                route = "manual_meme_editor/{templateUrl}/{templateName}/{templateId}",
                                arguments = listOf(
                                    navArgument("templateUrl") { type = NavType.StringType },
                                    navArgument("templateName") { type = NavType.StringType },
                                    navArgument("templateId") { type = NavType.StringType }
                                )
                            ) { backStackEntry ->
                                showBottomBar = false
                                showTopBar = false
                                showAnimatedBack = false

                                val templateUrl = java.net.URLDecoder.decode(backStackEntry.arguments?.getString("templateUrl") ?: "", "UTF-8")
                                val templateName = backStackEntry.arguments?.getString("templateName") ?: ""
                                val templateId = backStackEntry.arguments?.getString("templateId") ?: ""
                                val memeViewModel: MemeViewModel = viewModel()

                                ManualMemeEditorScreen(
                                    navController = navController,
                                    viewModel = memeViewModel,
                                    templateUrl = templateUrl,
                                    templateName = templateName,
                                    templateId = templateId
                                )
                            }

                            composable("multiplayer_local_flow") {
                                showBottomBar = false
                                showTopBar = false
                                showAnimatedBack = false
                                
                                LocalMultiplayerFlowScreen(
                                    vm = localMultiVM,
                                    onBack = { navController.popBackStack() }
                                )
                            }




                            // 🎯 VISUAL QUIZ START
                            composable("visual_quiz_start") {
                                showBottomBar = false
                                showTopBar = false
                                showAnimatedBack = false

                                VisualQuizStartScreen(
                                    onBack = { navController.popBackStack() },
                                    onStartGame = { rounds, category, producer ->
                                        navController.navigate("visual_quiz_gameplay/$rounds/$category/$producer")
                                    }
                                )
                            }

                            // 🎯 VISUAL QUIZ GAMEPLAY
                            composable(
                                route = "visual_quiz_gameplay/{rounds}/{category}/{producer}",
                                arguments = listOf(
                                    navArgument("rounds") { type = NavType.IntType },
                                    navArgument("category") { type = NavType.StringType },
                                    navArgument("producer") { type = NavType.StringType }
                                )
                            ) { backStackEntry ->
                                showBottomBar = false
                                showTopBar = false
                                showAnimatedBack = false

                                val rounds = backStackEntry.arguments?.getInt("rounds") ?: 5
                                val category = backStackEntry.arguments?.getString("category") ?: "All"
                                val producer = backStackEntry.arguments?.getString("producer") ?: "All"

                                val vm: VisualQuizViewModel = viewModel(
                                    key = appViewModel.userProfile?.id ?: "guest"
                                )

                                LaunchedEffect(appViewModel.userProfile) {
                                    vm.startQuiz(rounds, category, producer)
                                }

                                VisualQuizScreen(
                                    onQuit = { navController.popBackStack("visual_quiz_start", false) },
                                    viewModel = vm
                                )
                            }

                            // 🎮 MINI GAMES HUB
                            composable("mini_games") {
                                showBottomBar = false
                                showTopBar = false
                                showAnimatedBack = false

                                MiniGamesScreen(
                                    onBack = { navController.popBackStack() },
                                    onSoloQuiz = { navController.navigate("difficulty") },
                                    onUnscramble = { navController.navigate("unscramble") },
                                    onReplayScene = { navController.navigate("replayScene") }
                                )
                            }

                            // 🔤 UNSCRAMBLE GAME
                            composable("unscramble") {
                                showBottomBar = false
                                showTopBar = false
                                showAnimatedBack = false

                                val vm: UnscrambleTitleViewModel = viewModel()
                                
                                // Inject user data
                                LaunchedEffect(appViewModel.userProfile) {
                                    appViewModel.userProfile?.let { profile ->
                                        vm.userId = profile.id
                                        vm.username = profile.username
                                    }
                                }

                                UnscrambleTitleScreen(
                                    onBack = { navController.popBackStack() },
                                    vm = vm
                                )
                            }

                            // 🔁 REPLAY SCENE GAME
                            // 🔁 REPLAY SCENE GAME
                            composable("replayScene") {
                                showBottomBar = false
                                showTopBar = false
                                showAnimatedBack = false

                                val vm: ReplaySceneViewModel = viewModel()

                                // Inject user data
                                LaunchedEffect(appViewModel.userProfile) {
                                    appViewModel.userProfile?.let { profile ->
                                        vm.userId = profile.id
                                        vm.username = profile.username
                                    }
                                }

                                ReplaySceneScreen(
                                    onBack = { navController.popBackStack() },
                                    vm = vm
                                )
                            }

                            // 🎚 SOLO DIFFICULTY
                            composable("difficulty") {
                                showBottomBar = false
                                showTopBar = false
                                showAnimatedBack = false

                                SoloDifficultyScreen(
                                    onDifficultySelected = { diff, cat, amount ->
                                        navController.navigate("soloQuiz/$diff/$cat/$amount")
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            // 🎯 SOLO QUIZ
                            composable(
                                route = "soloQuiz/{difficulty}/{category}/{amount}",
                                arguments = listOf(
                                    navArgument("difficulty") { type = NavType.StringType },
                                    navArgument("category") { type = NavType.StringType },
                                    navArgument("amount") { type = NavType.IntType }
                                )
                            ) { entry ->
                                showBottomBar = false
                                showTopBar = false
                                showAnimatedBack = false

                                val difficulty = entry.arguments?.getString("difficulty") ?: "easy"
                                val category = entry.arguments?.getString("category") ?: "All Genres"
                                val amount = entry.arguments?.getInt("amount") ?: 10

                                SoloQuizScreen(
                                    difficulty = difficulty,
                                    category = category,
                                    amount = amount,
                                    onQuit = { 
                                        navController.navigate("difficulty") {
                                            popUpTo("difficulty") { inclusive = true }
                                        }
                                    },
                                    onFinished = { score, correct, total, time ->
                                        // Pass all context to summary
                                        navController.navigate("summary/$score/$correct/$total/$time/$difficulty/$category/$amount")
                                    }
                                )
                            }

                            // 🧾 SOLO SUMMARY
                            composable(
                                route = "summary/{score}/{correct}/{total}/{time}/{difficulty}/{category}/{amount}",
                                arguments = listOf(
                                    navArgument("score") { type = NavType.IntType },
                                    navArgument("correct") { type = NavType.IntType },
                                    navArgument("total") { type = NavType.IntType },
                                    navArgument("time") { type = NavType.IntType },
                                    navArgument("difficulty") { type = NavType.StringType },
                                    navArgument("category") { type = NavType.StringType },
                                    navArgument("amount") { type = NavType.IntType }
                                )
                            ) { entry ->
                                showBottomBar = false
                                showTopBar = false
                                showAnimatedBack = false

                                val score = entry.arguments?.getInt("score") ?: 0
                                val correct = entry.arguments?.getInt("correct") ?: 0
                                val total = entry.arguments?.getInt("total") ?: 10
                                val time = entry.arguments?.getInt("time") ?: 0
                                val difficulty = entry.arguments?.getString("difficulty") ?: "easy"
                                val category = entry.arguments?.getString("category") ?: "All Genres"
                                val amount = entry.arguments?.getInt("amount") ?: 10

                                SoloQuizSummaryScreen(
                                    score = score,
                                    correctCount = correct,
                                    totalQuestions = total,
                                    timeSpentSeconds = time,
                                    difficulty = difficulty,
                                    category = category,
                                    amount = amount,
                                    userId = appViewModel.userProfile?.id ?: "guest",
                                    onRetry = {
                                        // Pass back ALL parameters to restart the same quiz
                                        navController.navigate("soloQuiz/$difficulty/$category/$amount") {
                                            popUpTo("soloQuiz/{difficulty}/{category}/{amount}") { inclusive = true }
                                        }
                                    },
                                    onBackToGames = {
                                        navController.popBackStack("mini_games", false)
                                    }
                                )
                            }
                            // 🎮 GAMIFICATION
                            composable("achievements") {
                                showBottomBar = false
                                showTopBar = false
                                showAnimatedBack = true
                                tn.esprit.MOVIQ.Views.gamification.AchievementsScreen(
                                    onBack = { navController.popBackStack() },
                                    viewModel = viewModel() // Ensure ViewModel is available or created
                                )
                            }
                            composable("collection") {
                                showBottomBar = false
                                showTopBar = false
                                showAnimatedBack = true
                                tn.esprit.MOVIQ.Views.gamification.CollectionScreen(
                                    onBack = { navController.popBackStack() },
                                    viewModel = viewModel()
                                )
                            }
                            composable("badges") {
                                showBottomBar = false
                                showTopBar = false
                                showAnimatedBack = true
                                tn.esprit.MOVIQ.Views.gamification.BadgeSelectionScreen(
                                    onBack = { navController.popBackStack() },
                                    viewModel = viewModel()
                                )
                            }
                        }
                    }
                }



                // Server Error Overlay (Global)
                val hasServerError by tn.esprit.MOVIQ.utils.GlobalUiState.hasServerError.collectAsState()
                if (hasServerError) {
                    tn.esprit.MOVIQ.Views.ServerErrorScreen(
                        onRetry = {
                            tn.esprit.MOVIQ.utils.GlobalUiState.setServerError(false)
                            appViewModel.checkAuthentication() // Try to reconnect
                        },
                        onBack = {
                            tn.esprit.MOVIQ.utils.GlobalUiState.setServerError(false)
                        }
                    )
                }


                // Offline overlay on TOP of everything (last in Box)
                if (status == ConnectivityObserver.Status.Lost || status == ConnectivityObserver.Status.Unavailable) {
                    OfflineScreen()
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)

        // Handle deep link return from browser
        pendingNavController?.let { navController ->
            pendingScope?.let { scope ->
                pendingSnackbarHostState?.let { snackbarHostState ->
                    pendingAppViewModel?.let { appViewModel ->
                        handleIntent(intent, navController, scope, snackbarHostState, appViewModel)
                    }
                }
            }
        }
    }

    private fun handleIntent(
        intent: Intent?,
        navController: NavHostController,
        scope: CoroutineScope,
        snackbarHostState: SnackbarHostState,
        appViewModel: AppViewModel
    ) {
        intent?.data?.let { uri ->
            Log.d("GoogleAuth", "Received deep link: $uri")

            if (uri.scheme == "moviq" && uri.host == "auth") {
                val pathSegments = uri.pathSegments
                if (pathSegments.isNotEmpty() &&
                    pathSegments[0] == "google" &&
                    pathSegments.getOrNull(1) == "callback"
                ) {
                    val authCode = GoogleAuthHelper.extractAuthCode(uri)
                    Log.d("GoogleAuth", "Extracted auth code: $authCode")

                    if (authCode != null) {
                        val authService = AuthService()
                        val userService = UserService()

                        scope.launch {
                            try {
                                Log.d(
                                    "GoogleAuth",
                                    "Calling handleGoogleCallback with code: $authCode"
                                )
                                handleGoogleAuthCallback(
                                    authCode = authCode,
                                    navController = navController,
                                    scope = scope,
                                    authService = authService,
                                    snackbarHostState = snackbarHostState,
                                    appViewModel = appViewModel,
                                    userService = userService
                                )
                            } catch (e: Exception) {
                                Log.e(
                                    "GoogleAuth",
                                    "Error in handleGoogleAuthCallback",
                                    e
                                )
                                snackbarHostState.showSnackbar(
                                    "Authentication failed: ${e.message}"
                                )
                            }
                        }
                    } else {
                        Log.e("GoogleAuth", "No auth code found in URI")
                    }
                }
            }
        }
    }
}
