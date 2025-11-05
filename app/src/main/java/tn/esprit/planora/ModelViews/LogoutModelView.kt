package tn.esprit.planora.ModelViews

import androidx.navigation.NavController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import tn.esprit.planora.services.AuthService
import tn.esprit.planora.utils.KtorConfig

fun onLogoutClick(
    navController: NavController,
    scope: CoroutineScope,
    authService: AuthService
) {
    scope.launch {
        try {
            // Call logout API
            withContext(Dispatchers.IO) {
                authService.logout()
            }
            
            // Clear tokens from local storage
            KtorConfig.tokenManager?.clearTokens()
            
            // Navigate to login screen
            navController.navigate("login") {
                popUpTo("home") { inclusive = true }
            }
        } catch (e: Exception) {
            // Even if logout API fails, clear tokens and navigate to login
            println("Logout error: ${e.message}")
            KtorConfig.tokenManager?.clearTokens()
            navController.navigate("login") {
                popUpTo("home") { inclusive = true }
            }
        }
    }
}