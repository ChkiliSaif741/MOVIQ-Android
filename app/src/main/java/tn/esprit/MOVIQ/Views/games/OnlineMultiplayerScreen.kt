package tn.esprit.MOVIQ.Views.games

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import tn.esprit.MOVIQ.ModelViews.games.OnlineMultiplayerViewModel
import tn.esprit.MOVIQ.utils.TokenManager

@Composable
fun OnlineMultiplayerScreen(
    tokenManager: TokenManager,
    onBack: () -> Unit
) {
    val viewModel: OnlineMultiplayerViewModel = viewModel(
        factory = OnlineMultiplayerViewModelFactory(tokenManager)
    )

    val matchStatus by viewModel.matchStatus.collectAsState()
    val joinCode by viewModel.joinCode.collectAsState()
    val showResults by viewModel.showResults.collectAsState()

    // Start polling if needed when status changes
    LaunchedEffect(matchStatus) {
        if (matchStatus == "active") {
            viewModel.checkMatchStatus()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF000000),
                        Color(0xFF240027),
                        Color(0xFF3A0067)
                    )
                )
            )
    ) {
        when {
            showResults -> {
                OnlineMultiplayerResultsScreen(
                    viewModel = viewModel,
                    onExit = {
                        viewModel.reset()
                        onBack()
                    }
                )
            }
            matchStatus == "active" || matchStatus == "finished" -> {
                OnlineMultiplayerGameScreen(
                    viewModel = viewModel,
                    onBack = {
                        viewModel.cancelMatch()
                        onBack()
                    }
                )
            }
            matchStatus == "waiting" && joinCode == null -> {
                OnlineMultiplayerWaitingScreen(
                    viewModel = viewModel,
                    onBack = {
                        viewModel.cancelMatch()
                        onBack()
                    }
                )
            }
            else -> { // idle or searching
                OnlineMultiplayerMatchmakingScreen(
                    viewModel = viewModel,
                    onBack = {
                        viewModel.reset()
                        onBack()
                    }
                )
            }
        }
    }
}

// ViewModel Factory
class OnlineMultiplayerViewModelFactory(
    private val tokenManager: TokenManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(OnlineMultiplayerViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return OnlineMultiplayerViewModel(tokenManager) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

