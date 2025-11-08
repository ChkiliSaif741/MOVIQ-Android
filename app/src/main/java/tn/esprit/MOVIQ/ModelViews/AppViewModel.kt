package tn.esprit.MOVIQ.ModelViews

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.Models.UserProfile
import tn.esprit.MOVIQ.services.AuthService
import tn.esprit.MOVIQ.services.UserService
import tn.esprit.MOVIQ.utils.TokenManager

class AppViewModel(
    private val tokenManager: TokenManager,
    private val userService: UserService = UserService(),
    private val authService: AuthService = AuthService()
) : ViewModel() {

    var isCheckingAuth by mutableStateOf(true)
        private set

    var isAuthenticated by mutableStateOf(false)
        private set

    var shouldShowOnboarding by mutableStateOf(false)
        private set

    var userProfile by mutableStateOf<UserProfile?>(null)
        private set

    init {
        checkAuthentication()
    }

    fun checkAuthentication() {
        viewModelScope.launch {
            isCheckingAuth = true

            try {
                val accessToken = tokenManager.getAccessToken()

                if (accessToken.isNullOrEmpty()) {
                    // No token, user needs to login
                    println("⚠️ No token found - user needs to login")
                    isAuthenticated = false
                    shouldShowOnboarding = false
                } else {
                    // Validate token with backend
                    println("✅ Token found - validating with backend...")
                    try {
                        val profile = userService.getUserProfile(accessToken)
                        userProfile = profile

                        if (profile.hasCompletedSetup) {
                            println("✅ User authenticated and setup complete - navigating to Home")
                            isAuthenticated = true
                            shouldShowOnboarding = false
                        } else {
                            println("⚠️ User authenticated but setup incomplete - navigating to Onboarding")
                            isAuthenticated = true
                            shouldShowOnboarding = true
                        }
                    } catch (e: Exception) {
                        if (e.message?.contains("401") == true) {
                            // Token is invalid, clear it
                            println("❌ Token is invalid or expired - user needs to login")
                            tokenManager.clearTokens()
                            isAuthenticated = false
                            shouldShowOnboarding = false
                        } else {
                            // Network error, allow offline access
                            println("⚠️ Network error, allowing offline access")
                            isAuthenticated = true
                            shouldShowOnboarding = false
                        }
                    }
                }
            } catch (e: Exception) {
                println("❌ Error checking authentication: ${e.message}")
                isAuthenticated = false
                shouldShowOnboarding = false
            } finally {
                isCheckingAuth = false
            }
        }
    }

    fun onLoginSuccess(profile: UserProfile) {
        userProfile = profile
        isAuthenticated = true
        shouldShowOnboarding = !profile.hasCompletedSetup
    }

    fun onSetupComplete() {
        shouldShowOnboarding = false
        // Refresh user profile
        viewModelScope.launch {
            try {
                val accessToken = tokenManager.getAccessToken()
                if (!accessToken.isNullOrEmpty()) {
                    userProfile = userService.getUserProfile(accessToken)
                }
            } catch (e: Exception) {
                println("❌ Error refreshing profile: ${e.message}")
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            try {
                authService.logout()
                println("✅ Logout successful")
            } catch (e: Exception) {
                println("⚠️ Logout error: ${e.message}")
            } finally {
                // Clear local data
                tokenManager.clearTokens()
                isAuthenticated = false
                shouldShowOnboarding = false
                userProfile = null
            }
        }
    }
}
