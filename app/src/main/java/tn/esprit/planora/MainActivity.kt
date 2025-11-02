package tn.esprit.planora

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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import tn.esprit.gamerapp.utils.CustomBottomNavigationBar
import tn.esprit.gamerapp.utils.CustomTopAppBar
import tn.esprit.planora.Views.ForgotPasswordScreen
import tn.esprit.planora.Views.HomeScreen
import tn.esprit.planora.Views.LoginScreen
import tn.esprit.planora.Views.ResetPasswordScreen
import tn.esprit.planora.Views.SignUpScreen
import tn.esprit.planora.Views.SplashScreen
import tn.esprit.planora.Views.VerifyCodeScreen
import tn.esprit.planora.ui.theme.PlanoraTheme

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
                val startingRoute = "login"  //later login logic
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
                            CustomTopAppBar(title)
                    },
                    snackbarHost = {
                        SnackbarHost(snackbarHostState)
                    }) { innerPadding ->
                    NavHost(navController = navController, startDestination = "splash", modifier = Modifier.padding(innerPadding)) {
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
                        composable("verify-code/{email}", arguments = listOf(navArgument("email") {
                            type = NavType.StringType
                        })) { entry ->
                            val email = entry.arguments!!.getString("email", "")
                            showBottomBar = false
                            showTopBar = false

                            VerifyCodeScreen(navController,email)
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
                        composable("home"){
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
