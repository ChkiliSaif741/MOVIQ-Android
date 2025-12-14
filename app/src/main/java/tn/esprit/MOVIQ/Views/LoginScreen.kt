package tn.esprit.MOVIQ.Views

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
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
import tn.esprit.MOVIQ.ModelViews.AppViewModel
import tn.esprit.MOVIQ.Models.UserLogin
import tn.esprit.MOVIQ.services.AuthService
import tn.esprit.MOVIQ.ui.theme.Purple
import tn.esprit.MOVIQ.ModelViews.onLoginButtonClick
import tn.esprit.MOVIQ.ModelViews.signInWithFacebook
import tn.esprit.MOVIQ.ModelViews.signInWithGmail
import tn.esprit.MOVIQ.ui.theme.LocalAppDimens
import tn.esprit.MOVIQ.R
import tn.esprit.MOVIQ.ui.theme.LightPurple
import tn.esprit.MOVIQ.ui.theme.previewColor
import tn.esprit.MOVIQ.utils.KtorConfig.tokenManager
import tn.esprit.MOVIQ.Views.Components.AuroraBackground

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(navController: NavHostController, appViewModel: AppViewModel?) {


    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var rememberMe by remember { mutableStateOf(false) }

    var hasEditedEmail by remember { mutableStateOf(false) }
    var hasEditedPassword by remember { mutableStateOf(false) }

    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val authService = remember { AuthService() }
    val userService = remember { tn.esprit.MOVIQ.services.UserService() }
    val context = LocalContext.current

    // Get dimensions from LocalAppDimens
    val dimens = LocalAppDimens.current

    // Get screen height for adaptive font sizing
    val configuration = LocalConfiguration.current
    val screenHeightDp = configuration.screenHeightDp.dp
    val isSmallScreen = screenHeightDp < 700.dp

    val titleFontSize = when {
        isSmallScreen -> 24.sp
        else -> 32.sp
    }

    val subtitleFontSize = when {
        isSmallScreen -> 14.sp
        else -> 16.sp
    }

    val buttonFontSize = when {
        isSmallScreen -> 15.sp
        else -> 16.sp
    }


    // Check if form is valid
    val isValid = emailError == null && passwordError == null &&
            email.isNotEmpty() && password.isNotEmpty() &&
            hasEditedEmail && hasEditedPassword

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // Aurora Background Layer
        AuroraBackground()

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
                // Title Section
                Text(
                    text = "Log in to MOVIQ",
                    fontSize = titleFontSize,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(dimens.small1))

                Text(
                    text = "Enter your existing account details below",
                    fontSize = subtitleFontSize,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(dimens.small3))

                // Error message display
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

                // Email field
                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        hasEditedEmail = true
                        errorMessage = null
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

                // Password field
                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        hasEditedPassword = true
                        errorMessage = null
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
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = "Toggle password visibility",
                                tint = Purple
                            )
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

                // Remember Me and Forgot Password Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Remember Me checkbox
                    Row(
                        modifier = Modifier.clickable { rememberMe = !rememberMe },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = rememberMe,
                            onCheckedChange = { rememberMe = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = Purple,
                                uncheckedColor = Color.Gray,
                                checkmarkColor = Color.White
                            )
                        )
                        Text(
                            text = "Remember me",
                            color = Color.White,
                            fontSize = subtitleFontSize,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }
                    
                    // Forgot password
                    Text(
                        text = "Forgot password?",
                        color = Color.White,
                        fontSize = subtitleFontSize,
                        modifier = Modifier.clickable { navController.navigate("forgot-password") },
                        fontWeight = FontWeight.SemiBold,
                        style = TextStyle(textDecoration = TextDecoration.Underline)
                    )
                }

                Spacer(modifier = Modifier.height(dimens.small3))

                // Login button
                Button(
                    onClick = {
                        onLoginButtonClick(
                            navController = navController,
                            mutableStateOf(isLoading),
                            mutableStateOf(rememberMe),
                            mutableStateOf(errorMessage),
                            scope,
                            UserLogin(email, password),
                            authService,
                            snackbarHostState,
                            appViewModel,
                            userService
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(dimens.buttonHeight),
                    enabled = isValid && !isLoading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (!isLoading) Purple else Color(0xFFC8A2FF),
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

                // Flexible spacer - pushes bottom content down
                Spacer(modifier = Modifier.height(dimens.small2))

                // OR divider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        color = Color.Gray.copy(alpha = 0.3f),
                        thickness = 1.dp
                    )
                    Text(
                        text = "or",
                        modifier = Modifier.padding(horizontal = dimens.small2),
                        style = TextStyle(
                            color = Color.Gray,
                            fontSize = subtitleFontSize
                        )
                    )
                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        color = Color.Gray.copy(alpha = 0.3f),
                        thickness = 1.dp
                    )
                }

                Spacer(modifier = Modifier.height(dimens.small3))

                // Sign in with Facebook
                OutlinedButton(
                    onClick = { signInWithFacebook() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(dimens.buttonHeight),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.White
                    ),
                    shape = RoundedCornerShape(25.dp),
                    border = BorderStroke(1.dp, Color.Gray)
                ) {
                    Image(
                        painter = painterResource(R.drawable.facebook),
                        modifier = Modifier.size(22.dp),
                        contentDescription = "facebook"
                    )
                    Spacer(modifier = Modifier.width(dimens.small1))
                    Text(
                        text = "Sign in with Facebook",
                        color = Color.Black,
                        fontSize = buttonFontSize,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(dimens.small2))

                // Sign in with Google
                OutlinedButton(
                    onClick = { signInWithGmail(context) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(dimens.buttonHeight),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.White
                    ),
                    shape = RoundedCornerShape(25.dp),
                    border = BorderStroke(1.dp, Color.Gray)
                ) {
                    Image(
                        painter = painterResource(R.drawable.google),
                        modifier = Modifier.size(22.dp),
                        contentDescription = "Google"
                    )
                    Spacer(modifier = Modifier.width(dimens.small1))
                    Text(
                        text = "Sign in with Google",
                        color = Color.Black,
                        fontSize = buttonFontSize,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(dimens.small3))

                // Sign up link
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Want to join MOVIQ? ",
                        color = LightPurple,
                        fontSize = subtitleFontSize
                    )
                    Text(
                        text = "Sign up",
                        color = Color.White,
                        fontSize = subtitleFontSize,
                        fontWeight = FontWeight.SemiBold,
                        style = TextStyle(textDecoration = TextDecoration.Underline),
                        modifier = Modifier.clickable { navController.navigate("register") }
                    )
                }
            }
        }
    }


@Preview(showBackground = true, backgroundColor = previewColor)
@Composable
fun LoginScreenPreview() {
    LoginScreen(rememberNavController(),null)
}