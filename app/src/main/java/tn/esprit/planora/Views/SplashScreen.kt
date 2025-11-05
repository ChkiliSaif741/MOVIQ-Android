package tn.esprit.planora.Views

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import tn.esprit.planora.R
import tn.esprit.planora.utils.KtorConfig

@Composable
fun SplashScreen(navController: NavHostController) {
    var isActive by remember { mutableStateOf(false) }

    // Logo animation states
    var logoAlpha by remember { mutableStateOf(0f) }
    var logoScale by remember { mutableStateOf(0.3f) }

    // Circle animation states
    var circleAlpha by remember { mutableStateOf(0f) }
    var circleScale by remember { mutableStateOf(0.3f) }

    // Text animation states
    var titleAlpha by remember { mutableStateOf(0f) }
    var titleOffsetY by remember { mutableStateOf(15f) }
    var subtitleAlpha by remember { mutableStateOf(0f) }
    var subtitleOffsetY by remember { mutableStateOf(20f) }

    // Background gradient animation
    val infiniteTransition = rememberInfiniteTransition(label = "background")
    val animateBackground by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "backgroundAnimation"
    )

    // Animated gradient colors
    val gradientColors = listOf(
        Color(0xFFA259FF).copy(alpha = 1f - animateBackground * 0.3f),
        Color(0xFFCBA0FF).copy(alpha = 0.7f + animateBackground * 0.3f)
    )

    // Launch animations on appear
    LaunchedEffect(Unit) {
        // Circle animation
        launch {
            animate(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = tween(1300, easing = FastOutSlowInEasing)
            ) { value, _ ->
                circleAlpha = value * 0.15f
                circleScale = 0.3f + value * 0.9f
            }
        }

        // Logo animation (delayed)
        launch {
            delay(300)
            animate(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = tween(1000, easing = FastOutSlowInEasing)
            ) { value, _ ->
                logoAlpha = value
                logoScale = 0.3f + value * 0.7f
            }
        }

        // Title animation (delayed)
        launch {
            delay(800)
            animate(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = tween(1000, easing = FastOutSlowInEasing)
            ) { value, _ ->
                titleAlpha = value
                titleOffsetY = 15f * (1f - value)
            }
        }

        // Subtitle animation (delayed)
        launch {
            delay(1100)
            animate(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = tween(1200, easing = FastOutSlowInEasing)
            ) { value, _ ->
                subtitleAlpha = value
                subtitleOffsetY = 20f * (1f - value)
            }
        }

        // Check if user is logged in and navigate after 3 seconds
        delay(3000)
        val hasTokens = withContext(Dispatchers.IO) {
            val accessToken = KtorConfig.tokenManager?.getAccessToken()
            val refreshToken = KtorConfig.tokenManager?.getRefreshToken()
            !accessToken.isNullOrEmpty() && !refreshToken.isNullOrEmpty()
        }
        isActive = true
        val destination = if (hasTokens) "home" else "login"
        navController.navigate(destination) {
            popUpTo("splash") { inclusive = true }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = gradientColors,
                    start = Offset(0f, 0f),
                    end = Offset(1000f, 1000f)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(20.dp)
        ) {
            // Logo container with animated circle background
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(180.dp)
            ) {
                // Animated circle background
                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .scale(circleScale * 1.2f)
                        .alpha(circleAlpha)
                        .background(
                            color = Color.White.copy(alpha = 0.15f),
                            shape = CircleShape
                        )
                )

                // Logo
                Image(
                    painter = painterResource(id = R.drawable.planora_logo),
                    contentDescription = "Planora Logo",
                    modifier = Modifier
                        .size(110.dp)
                        .scale(logoScale)
                        .alpha(logoAlpha)
                        .shadow(
                            elevation = 10.dp,
                            shape = CircleShape,
                            ambientColor = Color.White.copy(alpha = 0.3f),
                            spotColor = Color.White.copy(alpha = 0.3f)
                        )
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // App name
            Text(
                text = "Planora",
                fontSize = 38.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                modifier = Modifier
                    .alpha(titleAlpha)
                    .offset(y = titleOffsetY.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Tagline
            Text(
                text = "Smart Planning, Simplified.",
                fontSize = 16.sp,
                fontWeight = FontWeight.Normal,
                color = Color.White.copy(alpha = 0.8f),
                modifier = Modifier
                    .alpha(subtitleAlpha)
                    .offset(y = subtitleOffsetY.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SplashScreenPreview() {
    SplashScreen(rememberNavController())
}