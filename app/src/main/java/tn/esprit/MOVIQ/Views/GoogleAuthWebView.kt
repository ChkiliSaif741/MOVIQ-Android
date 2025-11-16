package tn.esprit.MOVIQ.Views

import android.graphics.Bitmap
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import org.json.JSONObject
import tn.esprit.MOVIQ.ModelViews.AppViewModel
import tn.esprit.MOVIQ.services.UserService
import tn.esprit.MOVIQ.ui.theme.PrimaryPurple
import tn.esprit.MOVIQ.utils.KtorConfig

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoogleAuthWebView(
    navController: NavController,
    authUrl: String,
    appViewModel: AppViewModel? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var isLoading by remember { mutableStateOf(true) }
    var showError by remember { mutableStateOf(false) }
    
    val userService = remember { UserService() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Sign in with Google", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PrimaryPurple
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            AndroidView(
                factory = { context ->
                    WebView(context).apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        
                        webViewClient = object : WebViewClient() {
                            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                super.onPageStarted(view, url, favicon)
                                isLoading = true
                                
                                // Check if it's the callback URL
                                if (url?.startsWith("moviq://auth/google/callback") == true) {
                                    val uri = android.net.Uri.parse(url)
                                    val code = uri.getQueryParameter("code")
                                    
                                    if (code != null) {
                                        scope.launch {
                                            try {
                                                val authService = tn.esprit.MOVIQ.services.AuthService()
                                                val response = authService.exchangeGoogleCode(code)
                                                
                                                // Save tokens
                                                KtorConfig.tokenManager?.saveTokens(
                                                    response.accessToken,
                                                    response.refreshToken,
                                                    null
                                                )
                                                
                                                // Save userId if available
                                                response.userId?.let { userId ->
                                                    KtorConfig.tokenManager?.saveUserId(userId)
                                                }
                                                
                                                // Fetch user profile
                                                val profile = userService.getUserProfile(response.accessToken)
                                                
                                                if (profile != null) {
                                                    // Save userId from profile (more reliable)
                                                    KtorConfig.tokenManager?.saveUserId(profile.id)
                                                    
                                                    appViewModel?.onLoginSuccess(profile)
                                                    
                                                    // Navigate based on setup status
                                                    if (profile.hasCompletedSetup) {
                                                        navController.navigate("home") {
                                                            popUpTo("login") { inclusive = true }
                                                        }
                                                    } else {
                                                        navController.navigate("improvedOnboarding") {
                                                            popUpTo("login") { inclusive = true }
                                                        }
                                                    }
                                                }
                                            } catch (e: Exception) {
                                                snackbarHostState.showSnackbar("Authentication failed: ${e.message}")
                                                navController.popBackStack()
                                            }
                                        }
                                    }
                                }
                            }
                            
                            override fun onPageFinished(view: WebView?, url: String?) {
                                super.onPageFinished(view, url)
                                isLoading = false
                                
                                // Check if page contains JSON response (backend returned tokens directly)
                                view?.evaluateJavascript(
                                    "(function() { try { return document.body.innerText; } catch(e) { return ''; } })();"
                                ) { html ->
                                    try {
                                        val cleanHtml = html?.trim('"')?.replace("\\n", "")?.replace("\\\"", "\"")
                                        if (cleanHtml?.startsWith("{") == true && cleanHtml.contains("accessToken")) {
                                            val json = JSONObject(cleanHtml)
                                            val accessToken = json.getString("accessToken")
                                            val refreshToken = json.getString("refreshToken")
                                            val userId = json.optString("userId", null)
                                            
                                            scope.launch {
                                                try {
                                                    // Save tokens
                                                    KtorConfig.tokenManager?.saveTokens(
                                                        accessToken,
                                                        refreshToken,
                                                        null
                                                    )
                                                    
                                                    // Save userId if available
                                                    userId?.let { id ->
                                                        if (id.isNotEmpty()) {
                                                            KtorConfig.tokenManager?.saveUserId(id)
                                                        }
                                                    }
                                                    
                                                    // Fetch user profile
                                                    val profile = userService.getUserProfile(accessToken)
                                                    
                                                    if (profile != null) {
                                                        // Save userId from profile (more reliable)
                                                        KtorConfig.tokenManager?.saveUserId(profile.id)
                                                        
                                                        appViewModel?.onLoginSuccess(profile)
                                                        
                                                        // Navigate based on setup status
                                                        if (profile.hasCompletedSetup) {
                                                            navController.navigate("home") {
                                                                popUpTo("login") { inclusive = true }
                                                            }
                                                        } else {
                                                            navController.navigate("improvedOnboarding") {
                                                                popUpTo("login") { inclusive = true }
                                                            }
                                                        }
                                                    }
                                                } catch (e: Exception) {
                                                    snackbarHostState.showSnackbar("Authentication failed: ${e.message}")
                                                    navController.popBackStack()
                                                }
                                            }
                                        }
                                    } catch (e: Exception) {
                                        // Not JSON, continue normal flow
                                    }
                                }
                            }
                            
                            override fun onReceivedError(
                                view: WebView?,
                                request: WebResourceRequest?,
                                error: android.webkit.WebResourceError?
                            ) {
                                super.onReceivedError(view, request, error)
                                showError = true
                                isLoading = false
                            }
                        }
                        
                        loadUrl(authUrl)
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
            
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = PrimaryPurple
                )
            }
            
            if (showError) {
                Text(
                    text = "Failed to load authentication page",
                    color = Color.Red,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(16.dp)
                )
            }
        }
    }
}
