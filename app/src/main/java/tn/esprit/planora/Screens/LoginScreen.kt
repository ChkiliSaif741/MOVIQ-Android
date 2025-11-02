package tn.esprit.planora.Screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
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
import tn.esprit.planora.R
import tn.esprit.planora.entities.UserLogin
import tn.esprit.planora.repositories.UserRepository
import tn.esprit.planora.ui.theme.LightPurple
import tn.esprit.planora.ui.theme.Purple

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(navController: NavHostController) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    var hasEditedEmail by remember { mutableStateOf(false) }
    var hasEditedPassword by remember { mutableStateOf(false) }

    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val userRepository = remember { UserRepository() }

    // Validation function
    fun validate() {
        emailError = null
        passwordError = null

        // Validate email in real-time if user has started typing
        if (hasEditedEmail) {
            when {
                email.isEmpty() -> emailError = "Email is required."
                !isValidEmail(email) -> emailError = "Invalid email format."
                else -> emailError = null
            }
        }

        // Validate password in real-time if user has started typing
        if (hasEditedPassword) {
            when {
                password.isEmpty() -> passwordError = "Password is required."
                password.length < 6 -> passwordError = "At least 6 characters."
                else -> passwordError = null
            }
        }
    }

    // Check if form is valid
    val isValid = emailError == null && passwordError == null &&
            email.isNotEmpty() && password.isNotEmpty() &&
            hasEditedEmail && hasEditedPassword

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
            Spacer(modifier = Modifier.height(60.dp))

            // Title
            Text(
                text = "Log in to Planora",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Purple
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Subtitle
            Text(
                text = "Enter your existing account details below",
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

            Spacer(modifier = Modifier.height(20.dp))

            // Password field
            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    hasEditedPassword = true
                    errorMessage = null
                    validate()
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
                    Row {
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

            Spacer(modifier = Modifier.height(25.dp))

            // Forgot password
            Text(
                text = "Forgot password?",
                color = Purple,
                fontSize = 16.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { navController.navigate("forgot-password") },
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.SemiBold,
                style = TextStyle(textDecoration = TextDecoration.Underline)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Login button
            Button(
                onClick = {
                    if (isValid && !isLoading) {
                        scope.launch {
                            isLoading = true
                            errorMessage = null
                            try {
                                val userLogin = UserLogin(email = email, password = password)
                                val response = userRepository.login(userLogin)

                                // Save token or user data if needed
                                // For example: SharedPreferences or DataStore

                                snackbarHostState.showSnackbar("Login successful!")
                                navController.navigate("home") {
                                    popUpTo("login") { inclusive = true }
                                }
                            } catch (e: Exception) {
                                print(e)
                                errorMessage = when {
                                    e.message?.contains("401") == true -> "Incorrect email or password."
                                    e.message?.contains("Network") == true -> "Network error. Please check your connection."
                                    else -> "Login failed. Please try again."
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
                        text = "Log in",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // OR divider
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Divider(
                    modifier = Modifier.weight(1f),
                    color = Color.Gray.copy(alpha = 0.3f),
                    thickness = 1.dp
                )
                Text(
                    text = "or",
                    modifier = Modifier.padding(horizontal = 16.dp),
                    style = TextStyle(
                        color = Color.Gray,
                        fontSize = 16.sp
                    )
                )
                Divider(
                    modifier = Modifier.weight(1f),
                    color = Color.Gray.copy(alpha = 0.3f),
                    thickness = 1.dp
                )
            }

            Spacer(modifier = Modifier.height(30.dp))

            // Sign in with Facebook
            OutlinedButton(
                onClick = { /* Handle Facebook sign in */ },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White
                ),
                shape = RoundedCornerShape(25.dp),
                border = BorderStroke(1.dp, Color.Gray)
            ) {
                Image(
                    painter = painterResource(R.drawable.facebook),
                    modifier = Modifier.size(24.dp),
                    contentDescription = "facebook"
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Sign in with Facebook",
                    color = Color.Black,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Sign in with Google
            OutlinedButton(
                onClick = { /* Handle Google sign in */ },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White
                ),
                shape = RoundedCornerShape(25.dp),
                border = BorderStroke(1.dp, Color.Gray)
            ) {
                Image(
                    painter = painterResource(R.drawable.google),
                    modifier = Modifier.size(24.dp),
                    contentDescription = "Google"
                )
                Spacer(modifier = Modifier.width(17.dp))
                Text(
                    text = "Sign in with Google",
                    color = Color.Black,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(70.dp))

            // Sign up link
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Want to join Planora? ",
                    color = Color.Black,
                    fontSize = 16.sp
                )
                Text(
                    text = "Sign up",
                    color = Purple,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    style = TextStyle(textDecoration = TextDecoration.Underline),
                    modifier = Modifier.clickable { navController.navigate("register") }
                )
            }
        }
    }
}

fun isValidEmail(email: String): Boolean {
    val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\$".toRegex()
    return emailRegex.matches(email)
}

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    LoginScreen(rememberNavController())
}