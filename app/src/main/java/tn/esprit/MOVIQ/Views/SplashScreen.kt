package tn.esprit.MOVIQ.Views

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.ModelViews.AppViewModel
import tn.esprit.MOVIQ.R
import tn.esprit.MOVIQ.ui.theme.PrimaryPurple

@Composable
fun SplashScreen(navController: NavHostController, appViewModel: AppViewModel) {
    var showSplash by remember { mutableStateOf(true) }
    var fadeOutSplash by remember { mutableStateOf(false) }

    // Logo animation states
    var logoAlpha by remember { mutableStateOf(0f) }
    var logoScale by remember { mutableStateOf(0.6f) }
    var logoRotation by remember { mutableStateOf(-15f) }

    // Circle glow animation states
    var circleSize by remember { mutableStateOf(140f) }
    var circleBlur by remember { mutableStateOf(30f) }
    var circleScale by remember { mutableStateOf(0.95f) }

    // Text animation states
    var titleAlpha by remember { mutableStateOf(0f) }
    var titleScale by remember { mutableStateOf(0.8f) }
    var subtitleAlpha by remember { mutableStateOf(0f) }
    var subtitleOffsetY by remember { mutableStateOf(20f) }
    
    // Loading indicator
    var showLoadingIndicator by remember { mutableStateOf(false) }

    // Glow pulse animation (repeating)
    val infiniteTransition = rememberInfiniteTransition(label = "glow")
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowPulse"
    )

    val glowBlur by infiniteTransition.animateFloat(
        initialValue = 30f,
        targetValue = 70f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowBlur"
    )

    // Launch animations on appear
    LaunchedEffect(Unit) {
        // Logo animation with spring
        launch {
            animate(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.7f,
                    stiffness = 100f
                )
            ) { value, _ ->
                logoAlpha = value
                logoScale = 0.6f + value * 0.4f
                logoRotation = -15f + value * 15f
                circleSize = 140f + value * 160f
            }
        }

        // Title animation (delayed)
        launch {
            delay(400)
            animate(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = tween(1000, easing = FastOutSlowInEasing)
            ) { value, _ ->
                titleAlpha = value
                titleScale = 0.8f + value * 0.2f
            }
        }

        // Subtitle animation (delayed)
        launch {
            delay(700)
            animate(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = tween(1000, easing = FastOutSlowInEasing)
            ) { value, _ ->
                subtitleAlpha = value
                subtitleOffsetY = 20f * (1f - value)
            }
        }

        // Show loading indicator
        launch {
            delay(1200)
            showLoadingIndicator = true
        }

        // 🕒 Fade out splash
        launch {
            delay(3000)
            fadeOutSplash = true
        }

        // 🚀 Transition to main content
        delay(3700)
        showSplash = false
    }

    // Navigate based on auth state after splash
    LaunchedEffect(showSplash, appViewModel.isInitialized, appViewModel.isCheckingAuth, appViewModel.isAuthenticated) {
        if (!showSplash && appViewModel.isInitialized && !appViewModel.isCheckingAuth) {
            when {
                // First time launch - show intro onboarding
                !appViewModel.hasSeenIntroOnboarding -> {
                    navController.navigate("introOnboarding") {
                        popUpTo("splash") { inclusive = true }
                    }
                }
                // Authenticated user with incomplete setup - show improved onboarding
                appViewModel.isAuthenticated && appViewModel.shouldShowOnboarding -> {
                    navController.navigate("improvedOnboarding") {
                        popUpTo("splash") { inclusive = true }
                    }
                }
                // Authenticated user with complete setup - go to home
                appViewModel.isAuthenticated -> {
                    navController.navigate("home") {
                        popUpTo("splash") { inclusive = true }
                    }
                }
                // Not authenticated - go to login
                else -> {
                    navController.navigate("login") {
                        popUpTo("splash") { inclusive = true }
                    }
                }
            }
        }
    }

    if (showSplash) {
        // Show splash animation
        Box(
            modifier = Modifier
                .fillMaxSize()
                .alpha(if (fadeOutSplash) 0f else 1f),
            contentAlignment = Alignment.Center
        ) {
            // 🎥 Background video with dark blur overlay




            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(20.dp)
            ) {
                // 🌀 Animated Logo Glow
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(300.dp)
                ) {
                    // Animated radial gradient circle with glow
                    Box(
                        modifier = Modifier
                            .size(circleSize.dp)
                            .scale(glowPulse)
                            .blur(glowBlur.dp)
                            .alpha(0.9f)
                            .background(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        PrimaryPurple.copy(alpha = 0.6f),
                                        Color(0xFF0080FF).copy(alpha = 0.35f),
                                        Color.Transparent
                                    ),
                                    radius = 150f
                                ),
                                shape = CircleShape
                            )
                    )

                    // Logo with spring animation
                    Image(
                        painter = painterResource(id = R.drawable.logo_movie),
                        contentDescription = "MOVIQ Logo",
                        modifier = Modifier
                            .size(200.dp)
                            .scale(logoScale)
                            .rotate(logoRotation)
                            .alpha(logoAlpha)
                    )
                }

                Spacer(modifier = Modifier.height(36.dp))

                // ✨ MOVIQ Text with gradient
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "MOVIQ",
                        fontSize = 54.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        modifier = Modifier
                            .alpha(titleAlpha)
                            .scale(titleScale)
                    )

                    // Tagline
                    Text(
                        text = "Connecting unique talents with opportunity.",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier
                            .alpha(subtitleAlpha)
                            .offset(y = subtitleOffsetY.dp)
                    )

                    // 🌟 Loading indicator
                    if (showLoadingIndicator) {
                        Spacer(modifier = Modifier.height(20.dp))
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier
                                .size(32.dp)
                                .alpha(0.9f),
                            strokeWidth = 3.dp
                        )
                    }
                }
            }
        }
    } else if (appViewModel.isCheckingAuth) {
        // Show loading screen
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(20.dp)
            ) {
                CircularProgressIndicator(
                    color = PrimaryPurple,
                    modifier = Modifier.size(48.dp),
                    strokeWidth = 4.dp
                )
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "Loading...",
                    fontSize = 16.sp,
                    color = Color.White
                )
            }
        }
    }
}