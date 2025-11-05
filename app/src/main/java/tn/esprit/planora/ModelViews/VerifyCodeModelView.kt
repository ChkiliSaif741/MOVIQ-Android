package tn.esprit.planora.ModelViews

import androidx.compose.runtime.MutableState
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import tn.esprit.planora.Models.OtpSend
import tn.esprit.planora.Models.OtpVerify
import tn.esprit.planora.Models.Reset
import tn.esprit.planora.services.AuthService

fun resendCode(email: String,isEmail: Boolean) {
    // Add your resend code logic here

    if (isEmail){
        //Service Send Mail
    }
    else{
        // Service Send to Phone Number
    }
    println("✅ Resending code to: $email")
}

fun onVerifyCodeClick(
    navController: NavHostController,
    scope: CoroutineScope,
    email: String,
    isCodeComplete: Boolean,
    code: List<String>,
    resetToken: MutableState<String?>
) {
    if (isCodeComplete) {
        val codeString = code.joinToString("")
        scope.launch {
            try {
                // Call your authService to verify OTP
                val response : Reset? = withContext(Dispatchers.IO) {
                    try {
                        val apiService = AuthService()
                        AuthService().verifyOtp(OtpVerify(email, codeString))
                    } catch (e: Exception) {
                        null
                    }
                }

                // Store resetToken temporarily
                resetToken.value = response?.resetToken

                navController.currentBackStackEntry?.savedStateHandle?.set("resetToken", resetToken.value)
                // Navigate to Reset Password screen and pass token if needed
                navController.navigate("reset-password")
            } catch (e: Exception) {
                println("OTP verification failed: ${e.message}")
            }
        }
    }
}

