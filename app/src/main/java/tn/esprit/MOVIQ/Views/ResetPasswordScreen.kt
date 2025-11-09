package tn.esprit.MOVIQ.Views

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import tn.esprit.MOVIQ.ModelViews.resetPassword
import tn.esprit.MOVIQ.ui.theme.LightPurple
import tn.esprit.MOVIQ.ui.theme.Purple
import tn.esprit.MOVIQ.ui.theme.previewColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResetPasswordScreen(navController: NavHostController) {
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    var hasEditedNewPassword by remember { mutableStateOf(false) }
    var hasEditedConfirmPassword by remember { mutableStateOf(false) }

    var passwordError by remember { mutableStateOf<String?>(null) }
    var confirmPasswordError by remember { mutableStateOf<String?>(null) }

    val resetToken = navController.previousBackStackEntry
        ?.savedStateHandle
        ?.get<String>("resetToken")

    val scope = rememberCoroutineScope()

    // Validation function
    fun validate() {
        passwordError = null
        confirmPasswordError = null

        // Validate new password
        if (hasEditedNewPassword) {
            when {
                password.isEmpty() -> passwordError = "Password is required."
                password.length < 6 -> passwordError = "At least 6 characters."
                else -> passwordError = null
            }
        }

        // Validate confirm password
        if (hasEditedConfirmPassword) {
            when {
                confirmPassword.isEmpty() -> confirmPasswordError = "Please confirm your password."
                confirmPassword != password -> confirmPasswordError = "Passwords do not match."
                else -> confirmPasswordError = null
            }
        }
    }

    // Check if form is valid
    val isValid = passwordError == null && confirmPasswordError == null &&
            password.isNotEmpty() && confirmPassword.isNotEmpty() &&
            hasEditedNewPassword && hasEditedConfirmPassword

    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        // Content layer on top
        Column(
            modifier = Modifier
                .fillMaxSize()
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
                tint = LightPurple
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Title
        Text(
            text = "Reset Password",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Subtitle
        Text(
            text = "Enter your new password below.",
            fontSize = 16.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(32.dp))

        // New Password field
        // Password field
        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                hasEditedNewPassword= true
                validate()
                // Re-validate confirm password if it has been edited
                if (hasEditedConfirmPassword) {
                    validate()
                }
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Password", color = Color.Gray) },
            shape = RoundedCornerShape(12.dp),
            isError = passwordError != null,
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
                hasEditedConfirmPassword = true
                validate()
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Confirm password", color = Color.Gray) },
            shape = RoundedCornerShape(12.dp),
            isError = confirmPasswordError != null,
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

        // Reset Password button
        Button(
            onClick = {
                if (isValid) {
                    resetPassword(navController,scope,resetToken ,password)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            enabled = isValid,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isValid) Purple else Color(0xFFC8A2FF),
                disabledContainerColor = Color(0xFFC8A2FF)
            ),
            shape = RoundedCornerShape(25.dp)
        ) {
            Text(
                text = "Reset Password",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
        }
    }
    }
}

@Preview(showBackground = true, backgroundColor = previewColor)
@Composable
fun ResetPasswordScreenPreview() {
    ResetPasswordScreen(rememberNavController())
}