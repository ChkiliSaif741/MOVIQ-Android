package tn.esprit.MOVIQ.Views

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.Models.UserSignUp
import tn.esprit.MOVIQ.services.AuthService
import tn.esprit.MOVIQ.ui.theme.LightPurple
import tn.esprit.MOVIQ.ui.theme.Purple
import tn.esprit.MOVIQ.ModelViews.isValidEmail
import tn.esprit.MOVIQ.ModelViews.onCreateAccountClick
import tn.esprit.MOVIQ.ui.theme.LocalAppDimens
import tn.esprit.MOVIQ.ui.theme.previewColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignUpScreen(navController: NavHostController) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    var hasEditedName by remember { mutableStateOf(false) }
    var hasEditedEmail by remember { mutableStateOf(false) }
    var hasEditedPassword by remember { mutableStateOf(false) }
    var hasEditedConfirm by remember { mutableStateOf(false) }

    var fullNameError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var confirmPasswordError by remember { mutableStateOf<String?>(null) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val authService = remember { AuthService() }
    val dimens = LocalAppDimens.current

    val configuration = LocalConfiguration.current
    val screenHeightDp = configuration.screenHeightDp.dp
    val isSmallScreen = screenHeightDp < 700.dp

    val titleFontSize = if (isSmallScreen) 24.sp else 32.sp
    val subtitleFontSize = if (isSmallScreen) 14.sp else 16.sp

    fun validate() {
        fullNameError = null
        emailError = null
        passwordError = null
        confirmPasswordError = null

        if (hasEditedName) {
            when {
                fullName.isEmpty() -> fullNameError = "Full name is required."
                fullName.length < 3 -> fullNameError = "Name too short."
                else -> fullNameError = null
            }
        }

        if (hasEditedEmail) {
            when {
                email.isEmpty() -> emailError = "Email is required."
                !isValidEmail(email) -> emailError = "Invalid email format."
                else -> emailError = null
            }
        }

        if (hasEditedPassword) {
            when {
                password.isEmpty() -> passwordError = "Password is required."
                password.length < 6 -> passwordError = "At least 6 characters."
                else -> passwordError = null
            }
        }

        if (hasEditedConfirm) {
            when {
                confirmPassword.isEmpty() -> confirmPasswordError = "Please confirm your password."
                confirmPassword != password -> confirmPasswordError = "Passwords do not match."
                else -> confirmPasswordError = null
            }
        }
    }

    val isValid = fullNameError == null && emailError == null &&
            passwordError == null && confirmPasswordError == null &&
            fullName.isNotEmpty() && email.isNotEmpty() &&
            password.isNotEmpty() && confirmPassword.isNotEmpty() &&
            hasEditedName && hasEditedEmail && hasEditedPassword && hasEditedConfirm
    
    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        // SnackbarHost for displaying messages
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        )

        // Content layer on top
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = dimens.medium2)
                .padding(vertical = dimens.medium2)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(dimens.small3))

            IconButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = LightPurple
                )
            }

            Spacer(modifier = Modifier.height(dimens.small3))

            Text(
                text = "Create your\nMOVIQ account",
                fontSize = titleFontSize,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                lineHeight = if (isSmallScreen) 30.sp else 40.sp
            )

            Spacer(modifier = Modifier.height(dimens.small1))

            Text(
                text = "Join us and start planning smarter",
                fontSize = subtitleFontSize,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(dimens.small3))

            if (errorMessage != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = dimens.small2),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFEBEE)
                    )
                ) {
                    Text(
                        text = errorMessage!!,
                        color = Color.Red,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            OutlinedTextField(
                value = fullName,
                onValueChange = {
                    fullName = it
                    hasEditedName = true
                    errorMessage = null
                    validate()
                },
                label = { Text("Full name", color = Color.Gray) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                isError = fullNameError != null,
                enabled = !isLoading,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = if (fullNameError != null) Color.Red else Purple,
                    unfocusedBorderColor = if (fullNameError != null) Color.Red else Color(0xFFE0E0E0),
                    errorBorderColor = Color.Red,
                    disabledBorderColor = Color(0xFFE0E0E0),

                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    errorContainerColor = Color.White,
                    disabledContainerColor = Color.White,
                    cursorColor = Purple
                ),
                trailingIcon = {
                    if (hasEditedName && fullNameError == null && fullName.isNotEmpty()) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = "Valid",
                            tint = Color(0xFF4CAF50)
                        )
                    }
                },
                supportingText = {
                    if (fullNameError != null) {
                        Text(
                            text = fullNameError!!,
                            color = Color.Red,
                            fontSize = 12.sp
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(dimens.small2))

            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    hasEditedEmail = true
                    errorMessage = null
                    validate()
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                label = { Text("Email", color = Color.Gray) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                isError = emailError != null,
                enabled = !isLoading,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = if (emailError != null) Color.Red else Purple,
                    unfocusedBorderColor = if (emailError != null) Color.Red else Color(0xFFE0E0E0),
                    errorBorderColor = Color.Red,
                    disabledBorderColor = Color(0xFFE0E0E0),

                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    errorContainerColor = Color.White,
                    disabledContainerColor = Color.White,
                    cursorColor = Purple
                ),
                trailingIcon = {
                    if (hasEditedEmail && emailError == null && email.isNotEmpty()) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = "Valid",
                            tint = Color(0xFF4CAF50)
                        )
                    }
                },
                supportingText = {
                    if (emailError != null) {
                        Text(
                            text = emailError!!,
                            color = Color.Red,
                            fontSize = 12.sp
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(dimens.small2))

            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    hasEditedPassword = true
                    errorMessage = null
                    validate()
                    if (hasEditedConfirm) {
                        validate()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Password", color = Color.Gray) },
                shape = RoundedCornerShape(12.dp),
                isError = passwordError != null,
                enabled = !isLoading,
                visualTransformation = if (passwordVisible) androidx.compose.ui.text.input.VisualTransformation.None
                else androidx.compose.ui.text.input.PasswordVisualTransformation(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = if (passwordError != null) Color.Red else Purple,
                    unfocusedBorderColor = if (passwordError != null) Color.Red else Color(0xFFE0E0E0),
                    errorBorderColor = Color.Red,
                    disabledBorderColor = Color(0xFFE0E0E0),

                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    errorContainerColor = Color.White,
                    disabledContainerColor = Color.White,
                    cursorColor = Purple
                ),
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = "Toggle password visibility",
                                tint = Purple
                            )
                        }
                    }
                },
                supportingText = {
                    if (passwordError != null) {
                        Text(
                            text = passwordError!!,
                            color = Color.Red,
                            fontSize = 12.sp
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(dimens.small2))

            OutlinedTextField(
                value = confirmPassword,
                onValueChange = {
                    confirmPassword = it
                    hasEditedConfirm = true
                    errorMessage = null
                    validate()
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Confirm password", color = Color.Gray) },
                shape = RoundedCornerShape(12.dp),
                isError = confirmPasswordError != null,
                enabled = !isLoading,
                visualTransformation = if (confirmPasswordVisible) androidx.compose.ui.text.input.VisualTransformation.None
                else androidx.compose.ui.text.input.PasswordVisualTransformation(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = if (confirmPasswordError != null) Color.Red else Purple,
                    unfocusedBorderColor = if (confirmPasswordError != null) Color.Red else Color(0xFFE0E0E0),
                    errorBorderColor = Color.Red,
                    disabledBorderColor = Color(0xFFE0E0E0),

                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    errorContainerColor = Color.White,
                    disabledContainerColor = Color.White,
                    cursorColor = Purple
                ),
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                            Icon(
                                if (confirmPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = "Toggle password visibility",
                                tint = Purple
                            )
                        }
                    }
                },
                supportingText = {
                    if (confirmPasswordError != null) {
                        Text(
                            text = confirmPasswordError!!,
                            color = Color.Red,
                            fontSize = 12.sp
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(dimens.medium1))

            Button(
                onClick = {
                    scope.launch {
                        isLoading = true
                        errorMessage = null
                        try {

                            authService.signUp(UserSignUp(fullName, email, password))

                            snackbarHostState.showSnackbar("Account created successfully!")
                            navController.navigate("login") {
                                popUpTo("register") { inclusive = true }
                            }
                        } catch (e: Exception) {
                            errorMessage = when {
                                e.message?.contains("Email already in use", ignoreCase = true) == true -> "This email is already registered. Please use a different email or try logging in."
                                e.message?.contains("409") == true -> "Email already exists."
                                e.message?.contains("400") == true -> "Email already in use. Please try a different email."
                                e.message?.contains("Network") == true -> "Network error. Please check your connection."
                                else -> "Registration failed. Please try again."
                            }
                        } finally {
                            isLoading = false
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimens.buttonHeight),
                enabled = isValid && !isLoading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isValid && !isLoading) Purple else Color(0xFFC8A2FF),
                    disabledContainerColor = Color(0xFFC8A2FF)
                ),
                shape = RoundedCornerShape(25.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = "Create account",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Already have an account? ",
                    color = LightPurple,
                    fontSize = subtitleFontSize
                )
                Text(
                    text = "Log in",
                    color = Color.White,
                    fontSize = subtitleFontSize,
                    fontWeight = FontWeight.SemiBold,
                    style = TextStyle(textDecoration = TextDecoration.Underline),
                    modifier = Modifier.clickable { navController.navigate("login") }
                )
            }

            Spacer(modifier = Modifier.height(dimens.small3))
        }
    }
}
@Preview(showBackground = true, backgroundColor = previewColor)
@Composable
fun SignUpScreenPreview() {
    SignUpScreen(rememberNavController())
}

