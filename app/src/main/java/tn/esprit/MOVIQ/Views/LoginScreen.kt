package tn.esprit.MOVIQ.Views

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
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
import tn.esprit.MOVIQ.Views.Components.NebulaButton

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
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Center
        ) {
                // Logo MOVIQ avec halo
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(132.dp)
                            .background(
                                Brush.radialGradient(listOf(Color(0xFF8B5CF6).copy(alpha = 0.55f), Color.Transparent)),
                                CircleShape
                            )
                    )
                    Image(
                        painter = painterResource(R.drawable.logo_moviq_mark),
                        contentDescription = "MOVIQ",
                        modifier = Modifier.size(84.dp)
                    )
                }
                Text(
                    text = "MOVIQ",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    letterSpacing = 6.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Your AI movie companion",
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.65f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(28.dp))

                // Carte vitrée qui regroupe le formulaire
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(Color.White.copy(alpha = 0.07f))
                        .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(28.dp))
                        .padding(horizontal = 20.dp, vertical = 24.dp)
                ) {
                Text(
                    text = "Welcome back",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Log in to continue your movie journey",
                    fontSize = subtitleFontSize,
                    color = Color.White.copy(alpha = 0.7f)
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
                    label = { Text("Email", color = Color.White.copy(alpha = 0.6f)) },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = Color.White.copy(alpha = 0.7f)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    isError = emailError != null,
                    enabled = !isLoading,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = if (emailError != null) Color.Red else Color(0xFFA78BFA),
                        unfocusedBorderColor = if (emailError != null) Color.Red else Color.White.copy(alpha = 0.15f),
                        errorBorderColor = Color.Red,
                        disabledBorderColor = Color.White.copy(alpha = 0.15f),

                        focusedContainerColor = Color.White.copy(alpha = 0.08f),
                        unfocusedContainerColor = Color.White.copy(alpha = 0.05f),
                        errorContainerColor = Color.White.copy(alpha = 0.05f),
                        disabledContainerColor = Color.White.copy(alpha = 0.05f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        disabledTextColor = Color.White.copy(alpha = 0.7f),
                        cursorColor = Color(0xFFA78BFA)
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
                    label = { Text("Password", color = Color.White.copy(alpha = 0.6f)) },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = Color.White.copy(alpha = 0.7f)) },
                    shape = RoundedCornerShape(16.dp),
                    isError = passwordError != null,
                    enabled = !isLoading,
                    visualTransformation = if (passwordVisible) androidx.compose.ui.text.input.VisualTransformation.None
                    else androidx.compose.ui.text.input.PasswordVisualTransformation(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = if (passwordError != null) Color.Red else Color(0xFFA78BFA),
                        unfocusedBorderColor = if (passwordError != null) Color.Red else Color.White.copy(alpha = 0.15f),
                        errorBorderColor = Color.Red,
                        disabledBorderColor = Color.White.copy(alpha = 0.15f),

                        focusedContainerColor = Color.White.copy(alpha = 0.08f),
                        unfocusedContainerColor = Color.White.copy(alpha = 0.05f),
                        errorContainerColor = Color.White.copy(alpha = 0.05f),
                        disabledContainerColor = Color.White.copy(alpha = 0.05f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        disabledTextColor = Color.White.copy(alpha = 0.7f),
                        cursorColor = Color(0xFFA78BFA)
                    ),
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = "Toggle password visibility",
                                tint = Color.White.copy(alpha = 0.7f)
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
                                checkedColor = Color(0xFF8B5CF6),
                                uncheckedColor = Color.White.copy(alpha = 0.5f),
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
                        fontSize = subtitleFontSize,
                        modifier = Modifier.clickable { navController.navigate("forgot-password") },
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFC4B5FD)
                    )
                }

                Spacer(modifier = Modifier.height(dimens.small3))

                // Login button
                NebulaButton(
                    text = "Log in",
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
                    modifier = Modifier.fillMaxWidth(),
                    enabled = isValid && !isLoading,
                    isLoading = isLoading
                )
                } // fin de la carte vitrée

                // Flexible spacer - pushes bottom content down
                Spacer(modifier = Modifier.height(dimens.small2))

                // OR divider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        color = Color.White.copy(alpha = 0.15f),
                        thickness = 1.dp
                    )
                    Text(
                        text = "or",
                        modifier = Modifier.padding(horizontal = dimens.small2),
                        style = TextStyle(
                            color = Color.White.copy(alpha = 0.6f),
                            fontSize = subtitleFontSize
                        )
                    )
                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        color = Color.White.copy(alpha = 0.15f),
                        thickness = 1.dp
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
                        containerColor = Color.White.copy(alpha = 0.08f)
                    ),
                    shape = RoundedCornerShape(25.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                ) {
                    Image(
                        painter = painterResource(R.drawable.google),
                        modifier = Modifier.size(22.dp),
                        contentDescription = "Google"
                    )
                    Spacer(modifier = Modifier.width(dimens.small1))
                    Text(
                        text = "Continue with Google",
                        color = Color.White,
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
                        text = "New to MOVIQ? ",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = subtitleFontSize
                    )
                    Text(
                        text = "Create an account",
                        color = Color(0xFFC4B5FD),
                        fontSize = subtitleFontSize,
                        fontWeight = FontWeight.SemiBold,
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