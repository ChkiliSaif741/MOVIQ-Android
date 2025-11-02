package tn.esprit.planora.ModelViews

import androidx.navigation.NavHostController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import tn.esprit.planora.Models.ResetPassword
import tn.esprit.planora.services.AuthService

fun resetPassword(navCon: NavHostController,scope: CoroutineScope ,resetToken: String?,password: String) {
    // Add your password reset logic here
    println("✅ Password reset successfully!")
    // Navigate to login or success screen
    scope.launch {
        resetToken?.let {
            AuthService().resetPassword(ResetPassword(resetToken,password))
        }
    }
    navCon.navigate("login") {
        popUpTo("login") { inclusive = true }
    }
}