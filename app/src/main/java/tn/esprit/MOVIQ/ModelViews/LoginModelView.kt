package tn.esprit.MOVIQ.ModelViews

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.MutableState
import androidx.navigation.NavController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import tn.esprit.MOVIQ.Models.UserLogin
import tn.esprit.MOVIQ.services.AuthService
import tn.esprit.MOVIQ.utils.KtorConfig

fun isValidEmail(email: String): Boolean {
    val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\$".toRegex()
    return emailRegex.matches(email)
}

fun onLoginButtonClick(
    navController: NavController,
    isValid: MutableState<Boolean>,
    isLoading: MutableState<Boolean>,
    errorMessage: MutableState<String?>,
    scope: CoroutineScope,
    userLogin: UserLogin,
    authService: AuthService,
    snackbarHostState: SnackbarHostState,
    appViewModel: AppViewModel? = null,
    userService: tn.esprit.MOVIQ.services.UserService? = null
) {
    if (isValid.value && !isLoading.value) {
        scope.launch {
            isLoading.value = true
            errorMessage.value = null
            try {
                // Use the userLogin parameter directly, don't create a new one
                val response = withContext(Dispatchers.IO) {
                    authService.login(userLogin)
                }

                // Save tokens using TokenManager (suspend function)
                // Response directly contains accessToken and refreshToken
                KtorConfig.tokenManager?.saveTokens(
                    response.accessToken,
                    response.refreshToken,
                    null  // expiresIn is not provided by backend
                )

                // Fetch user profile
                val profile = withContext(Dispatchers.IO) {
                    userService?.getUserProfile(response.accessToken)
                }

                if (profile != null) {
                    // Notify AppViewModel
                    appViewModel?.onLoginSuccess(profile)

                    // Navigate based on setup status
                    if (profile.hasCompletedSetup) {
                        snackbarHostState.showSnackbar("Login successful!")
                        navController.navigate("home") {
                            popUpTo("login") { inclusive = true }
                        }
                    } else {
                        navController.navigate("onboarding/${profile.username}") {
                            popUpTo("login") { inclusive = true }
                        }
                    }
                } else {
                    snackbarHostState.showSnackbar("Login successful!")
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                println("Login error: ${e.message}")
                val errorMsg = when {
                    e.message?.contains("401") == true -> "Incorrect email or password."
                    e.message?.contains("Unauthorized") == true -> "Incorrect email or password."
                    e.message?.contains("status: 401") == true -> "Incorrect email or password."
                    e.message?.contains("Network") == true -> "Network error. Please check your connection."
                    e.message?.contains("Connection refused") == true -> "Cannot connect to server. Please check your internet connection."
                    e.message?.contains("404") == true -> "User not found."
                    else -> e.message?.replace("Login failed: ", "") ?: "Login failed. Please try again."
                }
                errorMessage.value = errorMsg
                // Show snackbar with error message
                snackbarHostState.showSnackbar(errorMsg)
            } finally {
                isLoading.value = false
            }
        }
    }
}

fun signInWithFacebook(){

}

fun signInWithGmail(){

}