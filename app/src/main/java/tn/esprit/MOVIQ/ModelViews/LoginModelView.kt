package tn.esprit.MOVIQ.ModelViews

import android.content.Context
import android.util.Log
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.MutableState
import androidx.navigation.NavController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import tn.esprit.MOVIQ.Models.UserLogin
import tn.esprit.MOVIQ.services.AuthService
import tn.esprit.MOVIQ.utils.GoogleAuthHelper
import tn.esprit.MOVIQ.utils.KtorConfig
import tn.esprit.MOVIQ.utils.KtorConfig.tokenManager

fun isValidEmail(email: String): Boolean {
    val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\$".toRegex()
    return emailRegex.matches(email)
}

fun onLoginButtonClick(
    navController: NavController,
    isLoading: MutableState<Boolean>,
    rememberMe: MutableState<Boolean>,
    errorMessage: MutableState<String?>,
    scope: CoroutineScope,
    userLogin: UserLogin,
    authService: AuthService,
    snackbarHostState: SnackbarHostState,
    appViewModel: AppViewModel? = null,
    userService: tn.esprit.MOVIQ.services.UserService? = null
) {
    scope.launch {
        isLoading.value = true
        errorMessage.value = null
        try {
            // Login
            val response = authService.login(userLogin)



            // Handle Remember Me
            if (rememberMe.value) {
                // Save tokens using TokenManager
                tokenManager?.saveTokens(
                    response.accessToken,
                    response.refreshToken,
                    null
                )
            }

            // Fetch user profile
            val profile = userService?.getUserProfile(response.accessToken)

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
                    navController.navigate("improvedOnboarding") {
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
            snackbarHostState.showSnackbar(errorMsg)
        } finally {
            isLoading.value = false
        }
    }
}

fun signInWithFacebook(){

}

fun signInWithGmail(context: Context){
    GoogleAuthHelper.initiateGoogleLogin(context)
}

// Handle Google OAuth callback - Exchange authorization code for tokens
fun handleGoogleAuthCallback(
    authCode: String,
    navController: NavController,
    scope: CoroutineScope,
    authService: AuthService,
    snackbarHostState: SnackbarHostState,
    appViewModel: AppViewModel? = null,
    userService: tn.esprit.MOVIQ.services.UserService? = null
) {
    scope.launch {
        try {
            Log.d("GoogleAuth", "Exchanging auth code for tokens: $authCode")
            
            // Exchange auth code for tokens
            val response = authService.exchangeGoogleCode(authCode)
            Log.d("GoogleAuth", "Received response: ${response.message}")
            
            // Save tokens to TokenManager
            tokenManager?.saveTokens(
                response.accessToken,
                response.refreshToken,
                null
            )
            Log.d("GoogleAuth", "Tokens saved successfully")

            // Fetch user profile
            val profile = userService?.getUserProfile(response.accessToken)
            Log.d("GoogleAuth", "User profile fetched: ${profile?.username}")

            if (profile != null) {
                // Update AppViewModel with user profile
                appViewModel?.onLoginSuccess(profile)

                // Navigate based on setup status
                if (profile.hasCompletedSetup) {
                    snackbarHostState.showSnackbar("Google login successful!")
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                } else {
                    navController.navigate("improvedOnboarding") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            } else {
                snackbarHostState.showSnackbar("Google login successful!")
                navController.navigate("home") {
                    popUpTo("login") { inclusive = true }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Log.e("GoogleAuth", "Authentication error: ${e.message}", e)
            snackbarHostState.showSnackbar("Google authentication failed: ${e.message}")
        }
    }
}