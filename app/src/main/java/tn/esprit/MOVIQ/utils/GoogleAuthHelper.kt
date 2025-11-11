package tn.esprit.MOVIQ.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent
import androidx.navigation.NavController
import tn.esprit.MOVIQ.services.AuthService

object GoogleAuthHelper {
    private const val REDIRECT_URI = "moviq://auth/google/callback"
    
    fun initiateGoogleLogin(context: Context) {
        val authService = AuthService()
        // Add redirect_uri as query parameter - backend MUST redirect to this URI
        val authUrl = "${authService.getGoogleAuthUrl()}?redirect_uri=$REDIRECT_URI"
        
        // Build the Chrome Custom Tab
        val customTabsIntent = CustomTabsIntent.Builder()
            .setShowTitle(true)
            .setUrlBarHidingEnabled(true)
            .build()
        
        // Add the app package to enable Custom Tab to return to app
        customTabsIntent.intent.setPackage("com.android.chrome")
        
        try {
            customTabsIntent.launchUrl(context, Uri.parse(authUrl))
        } catch (e: Exception) {
            // If Chrome is not available, try other browsers
            try {
                customTabsIntent.intent.setPackage(null)
                customTabsIntent.launchUrl(context, Uri.parse(authUrl))
            } catch (e2: Exception) {
                // Last resort - use default browser
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(authUrl))
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                context.startActivity(intent)
            }
        }
    }
    
    fun getGoogleAuthUrl(): String {
        val authService = AuthService()
        return "${authService.getGoogleAuthUrl()}?redirect_uri=$REDIRECT_URI"
    }
    
    fun extractAuthCode(uri: Uri?): String? {
        return uri?.getQueryParameter("code")
    }
}
