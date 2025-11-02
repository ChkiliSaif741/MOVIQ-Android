package tn.esprit.planora.Screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch
import tn.esprit.planora.entities.UserSignUp
import tn.esprit.planora.repositories.UserRepository
import tn.esprit.planora.ui.theme.LightPurple
import tn.esprit.planora.ui.theme.Purple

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
    val userRepository = remember { UserRepository() }

    // Validation function
    fun validate() {
        fullNameError = null
        emailError = null
        passwordError = null
        confirmPasswordError = null

        // Validate full name
        if (hasEditedName) {
            when {
                fullName.isEmpty() -> fullNameError = "Full name is required."
                fullName.length < 3 -> fullNameError = "Name too short."
                else -> fullNameError = null
            }
        }

        // Validate email
        if (hasEditedEmail) {
            when {
                email.isEmpty() -> emailError = "Email is required."
                !isValidEmail(email) -> emailError = "Invalid email format."
                else -> emailError = null
            }
        }

        // Validate password
        if (hasEditedPassword) {
            when {
                password.isEmpty() -> passwordError = "Password is required."
                password.length < 6 -> passwordError = "At least 6 characters."
                else -> passwordError = null
            }
        }

        // Validate confirm password
        if (hasEditedConfirm) {
            when {
                confirmPassword.isEmpty() -> confirmPasswordError = "Please confirm your password."
                confirmPassword != password -> confirmPasswordError = "Passwords do not match."
                else -> confirmPasswordError = null
            }
        }
    }

    // Check if form is valid
    val isValid = fullNameError == null && emailError == null &&
            passwordError == null && confirmPasswordError == null &&
            fullName.isNotEmpty() && email.isNotEmpty() &&
            password.isNotEmpty() && confirmPassword.isNotEmpty() &&
            hasEditedName && hasEditedEmail && hasEditedPassword && hasEditedConfirm

    // Email validation regex
    fun isValidEmail(email: String): Boolean {
        val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\$".toRegex()
        return emailRegex.matches(email)
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(LightPurple)
                .padding(paddingValues)
                .padding(24.dp)
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            // Back button
            IconButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = Purple
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Title
            Text(
                text = "Create your\nPlanora account",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Purple,
                lineHeight = 40.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Subtitle
            Text(
                text = "Join us and start planning smarter",
                fontSize = 16.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Error message display
            if (errorMessage != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFEBEE)
                    )
                ) {
                    Text(
                        text = errorMessage!!,
                        color = Color.Red,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // Full Name field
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
                    unfocusedBorderColor = if (fullNameError != null) Color.Red else Color(0xFFE0E0E0),
                    focusedBorderColor = if (fullNameError != null) Color.Red else Purple,
                    unfocusedContainerColor = Color.White,
                    focusedContainerColor = Color.White,
                    errorBorderColor = Color.Red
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

            Spacer(modifier = Modifier.height(16.dp))

            // Email field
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
                    unfocusedBorderColor = if (emailError != null) Color.Red else Color(0xFFE0E0E0),
                    focusedBorderColor = if (emailError != null) Color.Red else Purple,
                    unfocusedContainerColor = Color.White,
                    focusedContainerColor = Color.White,
                    errorBorderColor = Color.Red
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

            Spacer(modifier = Modifier.height(16.dp))

            // Password field
            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    hasEditedPassword = true
                    errorMessage = null
                    validate()
                    // Re-validate confirm password if it has been edited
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
                    unfocusedBorderColor = if (passwordError != null) Color.Red else Color(0xFFE0E0E0),
                    focusedBorderColor = if (passwordError != null) Color.Red else Purple,
                    unfocusedContainerColor = Color.White,
                    focusedContainerColor = Color.White,
                    errorBorderColor = Color.Red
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

            Spacer(modifier = Modifier.height(16.dp))

            // Confirm Password field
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
                    unfocusedBorderColor = if (confirmPasswordError != null) Color.Red else Color(0xFFE0E0E0),
                    focusedBorderColor = if (confirmPasswordError != null) Color.Red else Purple,
                    unfocusedContainerColor = Color.White,
                    focusedContainerColor = Color.White,
                    errorBorderColor = Color.Red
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

            Spacer(modifier = Modifier.height(32.dp))

            // Create Account button
            Button(
                onClick = {
                    if (isValid && !isLoading) {
                        scope.launch {
                            isLoading = true
                            errorMessage = null
                            try {
                                val userSignUp = UserSignUp(
                                    username = fullName,
                                    email = email,
                                    password = password
                                )
                                userRepository.signUp(userSignUp)

                                snackbarHostState.showSnackbar("Account created successfully!")
                                navController.navigate("login") {
                                    popUpTo("register") { inclusive = true }
                                }
                            } catch (e: Exception) {
                                errorMessage = when {
                                    e.message?.contains("409") == true -> "Email already exists."
                                    e.message?.contains("Network") == true -> "Network error. Please check your connection."
                                    else -> "Registration failed. Please try again."
                                }
                            } finally {
                                isLoading = false
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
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

            // Login link
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Already have an account? ",
                    color = Color.Black,
                    fontSize = 16.sp
                )
                Text(
                    text = "Log in",
                    color = Purple,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    style = TextStyle(textDecoration = TextDecoration.Underline),
                    modifier = Modifier.clickable { navController.navigate("login") }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SignUpScreenPreview() {
    SignUpScreen(rememberNavController())
}