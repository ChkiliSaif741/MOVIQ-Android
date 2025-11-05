package tn.esprit.planora.ModelViews

import androidx.navigation.NavController
import androidx.navigation.NavHostController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import tn.esprit.planora.Models.OtpSend
import tn.esprit.planora.services.AuthService

fun sendResetEmail(scope: CoroutineScope,navCon: NavHostController, email: String) {
    println("📧 Sending reset email to $email")
    val authService = AuthService()
    scope.launch {
        authService.sendOtp(OtpSend(email))
    }
    navCon.navigate("verify-code/$email/${true}")
}

fun sendResetSMS(scope: CoroutineScope,navCon: NavHostController, phone: String) {
    println("📱 Sending reset SMS to $phone")
    navCon.navigate("verify-code/$phone/${false}")
}

fun isValidPhone(phone: String): Boolean {
    val phoneRegex = "^[0-9]{8,15}\$".toRegex() // accepts 8–15 digits
    return phoneRegex.matches(phone)
}

fun onButtonSendClick(
    scope: CoroutineScope,
    navController: NavHostController,
    isValid: Boolean,
    selectedMethod: String,
    inputValue: String
) {
    if (isValid) {
        if (selectedMethod == "Email") {
            sendResetEmail(scope,navController, inputValue)
        } else {
            sendResetSMS(scope,navController, inputValue)
        }
    }
}