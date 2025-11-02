package tn.esprit.planora.ModelViews

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.MutableState
import androidx.navigation.NavController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import tn.esprit.planora.Models.UserLogin
import tn.esprit.planora.services.AuthService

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
    snackbarHostState: SnackbarHostState
) {
    if (isValid.value && !isLoading.value) {
        scope.launch {
            isLoading.value = true
            errorMessage.value = null
            try {
                val userLogin = UserLogin(email = userLogin.email, password = userLogin.password)
                val response = authService.login(userLogin)

                // Save token or user data if needed
                // For example: SharedPreferences or DataStore

                snackbarHostState.showSnackbar("Login successful!")
                navController.navigate("home") {
                    popUpTo("login") { inclusive = true }
                }
            } catch (e: Exception) {
                print(e)
                errorMessage.value = when {
                    e.message?.contains("401") == true -> "Incorrect email or password."
                    e.message?.contains("Network") == true -> "Network error. Please check your connection."
                    else -> "Login failed. Please try again."
                }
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