package tn.esprit.MOVIQ

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import tn.esprit.gamerapp.utils.CustomBottomNavigationBar
import tn.esprit.gamerapp.utils.CustomTopAppBar
import tn.esprit.MOVIQ.Views.ForgotPasswordScreen
import tn.esprit.MOVIQ.Views.HomeScreen
import tn.esprit.MOVIQ.Views.LoginScreen
import tn.esprit.MOVIQ.Views.ResetPasswordScreen
import tn.esprit.MOVIQ.Views.SignUpScreen
import tn.esprit.MOVIQ.Views.SplashScreen
import tn.esprit.MOVIQ.Views.VerifyCodeScreen
import tn.esprit.MOVIQ.Views.VideoBackground
import tn.esprit.MOVIQ.ui.theme.PlanoraTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PlanoraTheme {
                val snackbarHostState = remember { SnackbarHostState() }
                val navController = rememberNavController()
                var showBottomBar by remember { mutableStateOf(false) }
                var showTopBar by remember { mutableStateOf(false) }
                var title by remember { mutableStateOf("News") }
                val scope = rememberCoroutineScope()
                val videoUri = Uri.parse("android.resource://tn.esprit.MOVIQ/raw/background_video")
                
                Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        bottomBar = {
                            if (showBottomBar)
                                CustomBottomNavigationBar(navController = navController) { text ->
                                    title = text
                                }
                        },
                        topBar = {
                            if (showTopBar)
                                CustomTopAppBar(navController)
                        },
                        snackbarHost = {
                            SnackbarHost(snackbarHostState)
                        }) { innerPadding ->
                        VideoBackground(videoUri)
                        NavHost(
                            navController = navController,
                            startDestination = "splash",
                            modifier = Modifier.padding(innerPadding)
                        ) {
                            composable("splash") {
                                showBottomBar = false
                                showTopBar = false
                                SplashScreen(navController)
                            }
                            composable("register") {
                                showBottomBar = false
                                showTopBar = false
                                SignUpScreen(navController)
                            }
                            composable("forgot-password") {
                                showBottomBar = false
                                showTopBar = false
                                ForgotPasswordScreen(navController)
                            }
                            composable(
                                route = "verify-code/{contact}/{isEmail}",
                                arguments = listOf(
                                    navArgument("contact") { type = NavType.StringType },
                                    navArgument("isEmail") { type = NavType.BoolType }
                                )
                            ) { entry ->
                                val contact = entry.arguments?.getString("contact") ?: ""
                                val isEmail = entry.arguments?.getBoolean("isEmail") ?: true
                                VerifyCodeScreen(navController, contact, isEmail)
                            }
                            composable("reset-password") {
                                showBottomBar = false
                                showTopBar = false

                                ResetPasswordScreen(navController)
                            }
                            composable("login") {
                                showBottomBar = false

                                showTopBar = false
                                LoginScreen(navController)
                            }
                            composable("home") {
                                showBottomBar = true
                                showTopBar = true
                                HomeScreen(navController)
                            }
                        }
                    }
            }
        }
    }
}
