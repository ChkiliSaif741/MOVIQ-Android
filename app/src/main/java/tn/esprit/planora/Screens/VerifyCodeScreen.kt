package tn.esprit.planora.Screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import tn.esprit.planora.ui.theme.LightPurple
import tn.esprit.planora.ui.theme.Purple

@Composable
fun VerifyCodeScreen(navController: NavHostController, email: String = "test@example.com") {
    var code by remember { mutableStateOf(List(6) { "" }) }

    // Check if all boxes are filled
    val isCodeComplete = code.all { it.isNotEmpty() }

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
            text = "Verify your code",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = Purple
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Subtitle with email
        Text(
            text = "Enter the 6-digit code sent to your email:\n$email",
            fontSize = 16.sp,
            color = Color.Gray,
            lineHeight = 24.sp
        )

        Spacer(modifier = Modifier.height(40.dp))

        // 6-digit code input boxes
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            code.forEachIndexed { index, digit ->
                CodeInputBox(
                    value = digit,
                    onValueChange = { newValue ->
                        if (newValue.length <= 1 && newValue.all { it.isDigit() }) {
                            val newCode = code.toMutableList()
                            newCode[index] = newValue
                            code = newCode
                        }
                    },
                    isFilled = digit.isNotEmpty()
                )
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        // Verify button
        Button(
            onClick = {
                if (isCodeComplete) {
                    verifyCode(navController, code.joinToString(""))
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            enabled = isCodeComplete,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isCodeComplete) Purple else Color(0xFFC8A2FF),
                disabledContainerColor = Color(0xFFC8A2FF)
            ),
            shape = RoundedCornerShape(25.dp)
        ) {
            Text(
                text = "Verify code",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Resend code link
        Text(
            text = "Didn't receive the code? Resend",
            color = Purple,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { resendCode(email) }
        )
    }
}

@Composable
fun CodeInputBox(
    value: String,
    onValueChange: (String) -> Unit,
    isFilled: Boolean
) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .size(50.dp)
            .background(Color.White, RoundedCornerShape(12.dp))
            .border(
                width = 2.dp,
                color = if (isFilled) Purple else Color(0xFFE0E0E0),
                shape = RoundedCornerShape(12.dp)
            ),
        textStyle = TextStyle(
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            textAlign = TextAlign.Center
        ),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        decorationBox = { innerTextField ->
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                innerTextField()
            }
        }
    )
}

fun verifyCode(navCon: NavHostController, code: String) {
    // Add your verification logic here
    println("✅ Verifying code: $code")
    // Navigate to success screen or home
    navCon.navigate("reset-password")
}

fun resendCode(email: String) {
    // Add your resend code logic here
    println("✅ Resending code to: $email")
}

@Preview(showBackground = true)
@Composable
fun VerifyCodeScreenPreview() {
    VerifyCodeScreen(rememberNavController(), "test@example.com")
}