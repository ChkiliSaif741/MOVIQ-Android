package tn.esprit.planora.Screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import tn.esprit.planora.ui.theme.LightPurple
import tn.esprit.planora.ui.theme.Purple

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForgotPasswordScreen(navController: NavHostController) {
    var selectedMethod by remember { mutableStateOf("Email") } // "Email" or "SMS"
    var inputValue by remember { mutableStateOf("") }
    var hasEdited by remember { mutableStateOf(false) }
    var inputError by remember { mutableStateOf<String?>(null) }

    // Validation functions
    fun validateEmail(): String? {
        return when {
            inputValue.isEmpty() -> "Email is required."
            !isValidEmail(inputValue) -> "Invalid email format."
            else -> null
        }
    }

    fun validatePhone(): String? {
        return when {
            inputValue.isEmpty() -> "Phone number is required."
            !isValidPhone(inputValue) -> "Invalid phone number."
            else -> null
        }
    }

    // Real-time validation depending on selected method
    fun validate() {
        inputError = if (hasEdited) {
            if (selectedMethod == "Email") validateEmail() else validatePhone()
        } else null
    }

    // Check if form is valid
    val isValid = inputError == null && inputValue.isNotEmpty() && hasEdited

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightPurple)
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
            text = "Forgot Password?",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = Purple
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Subtitle
        Text(
            text = "Choose how you'd like to receive your reset code.",
            fontSize = 16.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Toggle buttons for Email/SMS
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = {
                    selectedMethod = "Email"
                    inputValue = ""
                    inputError = null
                    hasEdited = false
                },
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedMethod == "Email") Purple else Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                border = if (selectedMethod != "Email")
                    androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE0E0E0))
                else null
            ) {
                Text(
                    text = "Email",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (selectedMethod == "Email") Color.White else Purple
                )
            }

            Button(
                onClick = {
                    selectedMethod = "SMS"
                    inputValue = ""
                    inputError = null
                    hasEdited = false
                },
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedMethod == "SMS") Purple else Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                border = if (selectedMethod != "SMS")
                    androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE0E0E0))
                else null
            ) {
                Text(
                    text = "SMS",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (selectedMethod == "SMS") Color.White else Purple
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Email or Phone input field
        OutlinedTextField(
            value = inputValue,
            onValueChange = {
                inputValue = it
                hasEdited = true
                validate()
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = if (selectedMethod == "Email") KeyboardType.Email else KeyboardType.Phone
            ),
            label = {
                Text(
                    if (selectedMethod == "Email") "Email" else "Phone number",
                    color = Color.Gray
                )
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            isError = inputError != null,
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = if (inputError != null) Color.Red else Color(0xFFE0E0E0),
                focusedBorderColor = if (inputError != null) Color.Red else Purple,
                unfocusedContainerColor = Color.White,
                focusedContainerColor = Color.White,
                errorBorderColor = Color.Red
            ),
            trailingIcon = {
                if (hasEdited && inputError == null && inputValue.isNotEmpty()) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = "Valid",
                        tint = Color(0xFF4CAF50)
                    )
                }
            },
            supportingText = {
                if (inputError != null) {
                    Text(
                        text = inputError!!,
                        color = Color.Red,
                        fontSize = 12.sp
                    )
                }
            }
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Dynamic button text
        val buttonText =
            if (selectedMethod == "Email") "Send reset link" else "Send SMS"

        Button(
            onClick = {
                if (isValid) {
                    if (selectedMethod == "Email") {
                        sendResetEmail(navController, inputValue)
                    } else {
                        sendResetSMS(navController, inputValue)
                    }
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
                text = buttonText,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        // Remember password link
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Remember your password? ",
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

// === Helper Functions ===

// Empty placeholder functions
fun sendResetEmail(navCon: NavHostController, email: String) {
    println("📧 Sending reset email to $email")
    navCon.navigate("verify-code")
}

fun sendResetSMS(navCon: NavHostController, phone: String) {
    println("📱 Sending reset SMS to $phone")
    navCon.navigate("verify-code")
}

fun isValidPhone(phone: String): Boolean {
    val phoneRegex = "^[0-9]{8,15}\$".toRegex() // accepts 8–15 digits
    return phoneRegex.matches(phone)
}

@Preview(showBackground = true)
@Composable
fun ForgotPasswordScreenPreview() {
    ForgotPasswordScreen(rememberNavController())
}
