package tn.esprit.MOVIQ.Views.games

import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import tn.esprit.MOVIQ.viewmodels.games.LocalMultiplayerViewModel

enum class MultiplayerStep {
    GAME_MODE,
    TEAMS,
    SETTINGS,
    GAME
}

@Composable
fun LocalMultiplayerFlowScreen(
    vm: LocalMultiplayerViewModel = viewModel(),
    onBack: () -> Unit
) {
    var currentStep by remember { mutableStateOf(MultiplayerStep.GAME_MODE) }

    when (currentStep) {
        MultiplayerStep.GAME_MODE -> {
            LocalGameModeSelectionScreen(
                vm = vm,
                onBack = {
                    vm.resetGameState()
                    onBack()
                },
                onModeSelected = {
                    currentStep = MultiplayerStep.TEAMS
                }
            )
        }
        MultiplayerStep.TEAMS -> {
            LocalMultiplayerTeamSetupScreen(
                vm = vm,
                onBack = {
                    currentStep = MultiplayerStep.GAME_MODE
                },
                onNext = {
                    currentStep = MultiplayerStep.SETTINGS
                }
            )
        }
        MultiplayerStep.SETTINGS -> {
            LocalMultiplayerSettingsScreen(
                vm = vm,
                onBack = {
                    currentStep = MultiplayerStep.TEAMS
                },
                onStartGame = {
                    currentStep = MultiplayerStep.GAME
                }
            )
        }
        MultiplayerStep.GAME -> {
            LocalMultiplayerGameScreen(
                vm = vm,
                onExit = {
                    // When exiting game, go back to settings (or mode selection - iOS goes to settings usually)
                    // The iOS code: onBack: { currentStep = .settings }
                    vm.resetGameState()
                    currentStep = MultiplayerStep.SETTINGS
                }
            )
        }
    }
}
