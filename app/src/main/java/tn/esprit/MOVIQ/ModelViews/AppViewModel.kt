package tn.esprit.MOVIQ.ModelViews

import android.content.Context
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

    var hasSeenIntroOnboarding by mutableStateOf(false)
        private set

    var userProfile by mutableStateOf<UserProfile?>(null)
        private set

    var hasServerError by mutableStateOf(false)

    private var context: Context? = null

    fun initialize(context: Context) {
        this.context = context
        checkIntroOnboardingStatus()
        checkRememberMeStatus()
    }

    private fun checkIntroOnboardingStatus() {
        context?.let { ctx ->
            val sharedPrefs = ctx.getSharedPreferences("MoviqPrefs", Context.MODE_PRIVATE)
            hasSeenIntroOnboarding = sharedPrefs.getBoolean("hasSeenIntroOnboarding", false)
        }
    }
    
    private fun checkRememberMeStatus() {
        context?.let { ctx ->
            val sharedPrefs = ctx.getSharedPreferences("MoviqPrefs", Context.MODE_PRIVATE)
            val rememberMe = sharedPrefs.getBoolean("rememberMe", false)
            if (!rememberMe) {
                // Clear tokens if Remember Me was not checked in last login
                viewModelScope.launch {
                    tokenManager.clearTokens()
                    println("🗑️ Tokens cleared (Remember Me was disabled)")
                }
            }
        }
    }

    fun markIntroOnboardingAsSeen() {
        context?.let { ctx ->
            val sharedPrefs = ctx.getSharedPreferences("MoviqPrefs", Context.MODE_PRIVATE)
            sharedPrefs.edit().putBoolean("hasSeenIntroOnboarding", true).apply()
            hasSeenIntroOnboarding = true
        }
    }
    
    fun saveRememberMePreference(rememberMe: Boolean) {
        context?.let { ctx ->
            val sharedPrefs = ctx.getSharedPreferences("MoviqPrefs", Context.MODE_PRIVATE)
            sharedPrefs.edit().putBoolean("rememberMe", rememberMe).apply()
            println("💾 Remember Me preference saved: $rememberMe")
        }
    }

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
                    val profile = userService.getUserProfile(accessToken)

                    if (profile != null){
                        userProfile = profile
                        // Save userId for later use
                        tokenManager.saveUserId(profile.id)
                        println("✅ UserId saved: ${profile.id}")
                        
                        if (profile.hasCompletedSetup) {
                            println("✅ User authenticated and setup complete - navigating to Home")
                            isAuthenticated = true
                            shouldShowOnboarding = false
                        } else {
                            println("⚠️ User authenticated but setup incomplete - navigating to Onboarding")
                            isAuthenticated = true
                            shouldShowOnboarding = true
                        }
                    } else {
                            isAuthenticated = false
                            shouldShowOnboarding = false
                        }
                }
            } catch (e: Exception) {
                println("❌ Error checking authentication: ${e.message}")
                // Check for server connection issues (simple heuristic)
                val msg = e.message ?: ""
                if (msg.contains("ConnectException") || msg.contains("SocketTimeout") || msg.contains("50")) {
                     hasServerError = true
                }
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
        
        // Save userId
        viewModelScope.launch {
            tokenManager.saveUserId(profile.id)
            println("✅ UserId saved on login success: ${profile.id}")
        }
    }

    fun onSetupComplete() {
        println("📝 onSetupComplete() called")
        shouldShowOnboarding = false
        
        // Refresh user profile
        viewModelScope.launch {
            try {
                val accessToken = tokenManager.getAccessToken()
                println("🔑 Access token for profile refresh: ${if (accessToken.isNullOrEmpty()) "EMPTY" else "EXISTS"}")
                
                if (!accessToken.isNullOrEmpty()) {
                    println("📤 Fetching updated user profile...")
                    val updatedProfile = userService.getUserProfile(accessToken)
                    userProfile = updatedProfile
                    println("✅ User profile refreshed: hasCompletedSetup = ${updatedProfile?.hasCompletedSetup}")
                } else {
                    println("⚠️ No access token available for profile refresh")
                }
            } catch (e: Exception) {
                println("❌ Error refreshing profile: ${e.message}")
                e.printStackTrace()
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            try {
                println("🚪 Starting logout process...")
                
                // Clear tokens first to prevent using old tokens
                tokenManager.clearTokens()
                
                // Verify tokens are cleared
                val hasTokens = tokenManager.hasTokens()
                if (hasTokens) {
                    println("❌ ERROR: Tokens still exist after clearTokens()!")
                } else {
                    println("✅ Tokens cleared successfully")
                }
                
                // Clear Remember Me preference on logout
                context?.let { ctx ->
                    val sharedPrefs = ctx.getSharedPreferences("MoviqPrefs", Context.MODE_PRIVATE)
                    sharedPrefs.edit().putBoolean("rememberMe", false).apply()
                    println("✅ Remember Me preference cleared")
                }
                
                // Try to call backend logout (may fail if token already invalid)
                try {
                    authService.logout()
                    println("✅ Backend logout successful")
                } catch (e: Exception) {
                    println("⚠️ Backend logout error: ${e.message} (continuing with local cleanup)")
                }
            } catch (e: Exception) {
                println("⚠️ Logout error: ${e.message}")
            } finally {
                // Always reset local state regardless of backend call success
                isAuthenticated = false
                shouldShowOnboarding = false
                userProfile = null
                println("✅ Local state reset complete")
            }
        }
    }
}
