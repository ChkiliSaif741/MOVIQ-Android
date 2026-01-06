package tn.esprit.MOVIQ.Views

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.ModelViews.AppViewModel
import tn.esprit.MOVIQ.Views.shared.AnimatedBackground
import tn.esprit.MOVIQ.Views.Components.AuroraBackground
import tn.esprit.MOVIQ.Views.Components.NebulaButton
import tn.esprit.MOVIQ.services.AuthService
import tn.esprit.MOVIQ.services.UserService
import tn.esprit.MOVIQ.ui.theme.PrimaryPurple
import tn.esprit.MOVIQ.utils.KtorConfig
import java.io.File

@Composable
fun WelcomeScreen(
    navController: NavController,
    username: String,
    gender: String,
    dateOfBirth: String,
    bio: String,
    appViewModel: AppViewModel
) {
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val userService = remember { UserService() }
    val authService = remember { AuthService() }

    // Avatar URL generator
    val avatarUrl = remember(gender, username) {
        val genderParam = if (gender == "girl") "girl" else "boy"
        "https://avatar.iran.liara.run/public/$genderParam?username=$username"
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        selectedImageUri = uri
    }

    fun completeSetup() {
        scope.launch {
            isLoading = true
            errorMessage = null
            try {
                val accessToken = KtorConfig.tokenManager?.getAccessToken()
                if (accessToken != null) {
                    // Upload avatar if selected
                    selectedImageUri?.let { uri ->
                        try {
                            // Convert URI to File (simplified, you may need proper implementation)
                            val inputStream = context.contentResolver.openInputStream(uri)
                            val file = File(context.cacheDir, "avatar.jpg")
                            inputStream?.use { input ->
                                file.outputStream().use { output ->
                                    input.copyTo(output)
                                }
                            }
                            userService.uploadAvatar(accessToken, file)
                        } catch (e: Exception) {
                            println("Failed to upload avatar: ${e.message}")
                        }
                    }

                    // Complete setup
                    authService.completeSetup()

                    // Notify AppViewModel
                    appViewModel.onSetupComplete()

                    // Navigate to home
                    navController.navigate("home") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            } catch (e: Exception) {
                errorMessage = "Failed to complete setup: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        AuroraBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Welcome Text
            Text(
                text = "Welcome to",
                fontSize = 24.sp,
                color = Color.White.copy(alpha=0.7f)
            )
            Text(
                text = "MOVIQ",
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(40.dp))

            // Avatar
            Box(
                modifier = Modifier.size(180.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = rememberAsyncImagePainter(
                        model = selectedImageUri ?: avatarUrl
                    ),
                    contentDescription = "Avatar",
                    modifier = Modifier
                        .size(170.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Username and info
            Text(
                text = username,
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )

            if (bio != "none") {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "\"$bio\"",
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha=0.7f)
                )
            }

            Spacer(modifier = Modifier.height(40.dp))

            // Upload Photo Button
            OutlinedButton(
                onClick = { imagePickerLauncher.launch("image/*") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color.White,
                    containerColor = Color.Transparent
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White)
            ) {
                Icon(Icons.Default.CameraAlt, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Upload My Photo", color = Color.White)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Error Message
            errorMessage?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            // Continue Button
            NebulaButton(
                text = "Continue to MOVIQ",
                onClick = { completeSetup() },
                enabled = !isLoading,
                isLoading = isLoading
            )
        }
    }
}
