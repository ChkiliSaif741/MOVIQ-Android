package tn.esprit.MOVIQ.ModelViews

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.MutableState
import androidx.navigation.NavController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.Models.UserSignUp
import tn.esprit.MOVIQ.services.AuthService

fun onCreateAccountClick(
    navController: NavController,
    isValid: MutableState<Boolean>,
    isLoading: MutableState<Boolean>,
    errorMessage: MutableState<String?>,
    scope: CoroutineScope,
    userSignUp: UserSignUp,
    authService: AuthService,
    snackbarHostState: SnackbarHostState
){
    if (isValid.value && !isLoading.value) {
        scope.launch {
            isLoading.value = true
            errorMessage.value = null
            try {
                authService.signUp(userSignUp)

                snackbarHostState.showSnackbar("Account created successfully!")
                navController.navigate("login") {
                    popUpTo("register") { inclusive = true }
                }
            } catch (e: Exception) {
                errorMessage.value = when {
                    e.message?.contains("Email already in use", ignoreCase = true) == true -> "This email is already registered. Please use a different email or try logging in."
                    e.message?.contains("409") == true -> "Email already exists."
                    e.message?.contains("400") == true -> "Email already in use. Please try a different email."
                    e.message?.contains("Network") == true -> "Network error. Please check your connection."
                    else -> "Registration failed. Please try again."
                }
            } finally {
                isLoading.value = false
            }
        }
    }
}