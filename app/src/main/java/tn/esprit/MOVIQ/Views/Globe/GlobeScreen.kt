package tn.esprit.MOVIQ.Views.Globe

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.Models.Movie
import tn.esprit.MOVIQ.services.RecommendationService
import tn.esprit.MOVIQ.Views.Components.AuroraBackground

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlobeScreen(
    onMovieSelected: (String) -> Unit,
    onBack: () -> Unit
) {
    var selectedCountry by remember { mutableStateOf<String?>(null) }
    var showCountryOverlay by remember { mutableStateOf(false) }
    var isWorldTourActive by remember { mutableStateOf(false) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    
    // Haptics
    val performHaptic = remember(context) {
        {
            try {
                val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator?.vibrate(
                        VibrationEffect.createOneShot(
                            50,
                            VibrationEffect.DEFAULT_AMPLITUDE
                        )
                    )
                } else {
                    @Suppress("DEPRECATION")
                    vibrator?.vibrate(50)
                }
            } catch (e: Exception) {
                android.util.Log.e("GlobeScreen", "Haptic error: ${e.message}")
            }
        }
    }
    
    // Shake animation state
    var shakeTrigger by remember { mutableStateOf(0) }
    val shakeOffset by animateFloatAsState(
        targetValue = if (shakeTrigger > 0) {
            (kotlin.random.Random.nextFloat() - 0.5f) * 10f
        } else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioHighBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "shake"
    )
    
    // Trigger shake when country is selected
    LaunchedEffect(selectedCountry) {
        if (selectedCountry != null) {
            shakeTrigger++
            delay(200)
            shakeTrigger = 0
        }
    }
    
    Box(modifier = Modifier.fillMaxSize()) {
        // Aurora Background
        AuroraBackground()
        
        // 3D Globe WebView
        GlobeWebView(
            onCountrySelected = { country ->
                selectedCountry = country
                showCountryOverlay = true
                performHaptic()
            },
            onWebViewReady = { webView ->
                webViewRef = webView
            },
            isWorldTourActive = isWorldTourActive
        )
        
        // Ultra Attractive Controls Column
        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Back to Home Button (Ultra Attractive)
            var backButtonScale by remember { mutableStateOf(1f) }
            val backButtonScaleAnimated by animateFloatAsState(
                targetValue = backButtonScale,
                animationSpec = spring(dampingRatio = 0.6f, stiffness = 300f),
                label = "backButtonScale"
            )
            
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .scale(backButtonScaleAnimated)
                    .graphicsLayer {
                        shadowElevation = 8f
                    }
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFFF6B6B),
                                Color(0xFFFF4757)
                            )
                        ),
                        shape = CircleShape
                    )
                    .clickable {
                        backButtonScale = 0.85f
                        performHaptic()
                        coroutineScope.launch {
                            delay(100)
                            backButtonScale = 1f
                            delay(50)
                            onBack()
                        }
                    }
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = "Back to Home",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
            
            // World Tour Button (Ultra Attractive with Pulse)
            var tourButtonScale by remember { mutableStateOf(1f) }
            val tourButtonScaleAnimated by animateFloatAsState(
                targetValue = tourButtonScale,
                animationSpec = spring(dampingRatio = 0.6f, stiffness = 300f),
                label = "tourButtonScale"
            )
            
            // Pulse animation for active tour
            val infiniteTransition = rememberInfiniteTransition(label = "pulse")
            val pulseAlpha by infiniteTransition.animateFloat(
                initialValue = 0.3f,
                targetValue = 0.7f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1500, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "pulse"
            )
            
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .scale(tourButtonScaleAnimated)
                    .graphicsLayer {
                        shadowElevation = if (isWorldTourActive) 12f else 8f
                    }
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                if (isWorldTourActive) Color(0xFFFFD700) else Color(0xFF6C5CE7),
                                if (isWorldTourActive) Color(0xFFFFA500) else Color(0xFF5F3DC4)
                            )
                        ),
                        shape = CircleShape
                    )
                    .clickable {
                        tourButtonScale = 0.85f
                        isWorldTourActive = !isWorldTourActive
                        performHaptic()
                        webViewRef?.evaluateJavascript(
                            if (isWorldTourActive) {
                                "if (window.startWorldTour) { window.startWorldTour(); }"
                            } else {
                                "if (window.stopWorldTour) { window.stopWorldTour(); }"
                            },
                            null
                        )
                        coroutineScope.launch {
                            delay(100)
                            tourButtonScale = 1f
                        }
                    }
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                // Pulse ring when active
                if (isWorldTourActive) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .background(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        Color(0xFFFFD700).copy(alpha = pulseAlpha),
                                        Color.Transparent
                                    )
                                ),
                                shape = CircleShape
                            )
                    )
                }
                Icon(
                    imageVector = if (isWorldTourActive) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (isWorldTourActive) "Stop Tour" else "Start World Tour",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
            
            // Zoom In Button (Ultra Attractive)
            var zoomInScale by remember { mutableStateOf(1f) }
            val zoomInScaleAnimated by animateFloatAsState(
                targetValue = zoomInScale,
                animationSpec = spring(dampingRatio = 0.6f, stiffness = 300f),
                label = "zoomInScale"
            )
            
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .scale(zoomInScaleAnimated)
                    .graphicsLayer {
                        shadowElevation = 8f
                    }
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF00D2FF),
                                Color(0xFF3A7BD5)
                            )
                        ),
                        shape = CircleShape
                    )
                    .clickable {
                        zoomInScale = 0.85f
                        performHaptic()
                        webViewRef?.evaluateJavascript(
                            """
                            console.log('Zoom In button clicked');
                            if (window.zoomIn) {
                                window.zoomIn();
                            } else {
                                console.error('zoomIn function not found');
                            }
                            """.trimIndent(),
                            null
                        )
                        coroutineScope.launch {
                            delay(100)
                            zoomInScale = 1f
                        }
                    }
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Zoom In",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
            
            // Zoom Out Button (Ultra Attractive)
            var zoomOutScale by remember { mutableStateOf(1f) }
            val zoomOutScaleAnimated by animateFloatAsState(
                targetValue = zoomOutScale,
                animationSpec = spring(dampingRatio = 0.6f, stiffness = 300f),
                label = "zoomOutScale"
            )
            
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .scale(zoomOutScaleAnimated)
                    .graphicsLayer {
                        shadowElevation = 8f
                    }
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFFF6B9D),
                                Color(0xFFC44569)
                            )
                        ),
                        shape = CircleShape
                    )
                    .clickable {
                        zoomOutScale = 0.85f
                        performHaptic()
                        webViewRef?.evaluateJavascript(
                            """
                            console.log('Zoom Out button clicked');
                            if (window.zoomOut) {
                                window.zoomOut();
                            } else {
                                console.error('zoomOut function not found');
                            }
                            """.trimIndent(),
                            null
                        )
                        coroutineScope.launch {
                            delay(100)
                            zoomOutScale = 1f
                        }
                    }
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Remove,
                    contentDescription = "Zoom Out",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        
        // Country Info Card (appears when pin is clicked)
        selectedCountry?.let { country ->
            CountryInfoCard(
                country = country,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 80.dp)
                    .padding(horizontal = 16.dp)
                    .offset(x = shakeOffset.dp)
            )
        }
        
        // Country Overlay
        AnimatedVisibility(
            visible = showCountryOverlay,
            enter = slideInVertically(
                initialOffsetY = { it },
                animationSpec = spring(dampingRatio = 0.8f)
            ),
            exit = slideOutVertically(
                targetOffsetY = { it },
                animationSpec = spring(dampingRatio = 0.8f)
            )
        ) {
            selectedCountry?.let { country ->
                CountryOverlay(
                    country = country,
                    onDismiss = {
                        showCountryOverlay = false
                        selectedCountry = null
                        // Just remove the halo, no camera movement
                        webViewRef?.evaluateJavascript(
                            """
                            if (window.globeInstance && window.globeInstance.scene && window.selectedCountryHalo) {
                                window.globeInstance.scene().remove(window.selectedCountryHalo);
                                window.selectedCountryHalo = null;
                            }
                            """,
                            null
                        )
                    },
                    onMovieSelected = { movieId ->
                        android.util.Log.d("GlobeScreen", "CountryOverlay: Movie selected callback called with: $movieId")
                        try {
                            android.util.Log.d("GlobeScreen", "GlobeScreen: Calling onMovieSelected with: $movieId")
                            // Navigate first
                            onMovieSelected(movieId)
                            android.util.Log.d("GlobeScreen", "GlobeScreen: Navigation called, closing overlay")
                            // Close overlay after a brief moment
                            coroutineScope.launch {
                                delay(100)
                                showCountryOverlay = false
                                selectedCountry = null
                            }
                        } catch (e: Exception) {
                            android.util.Log.e("GlobeScreen", "Error in onMovieSelected: ${e.message}", e)
                            e.printStackTrace()
                            // Still close overlay even if navigation fails
                            showCountryOverlay = false
                            selectedCountry = null
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun CountryInfoCard(
    country: String,
    modifier: Modifier = Modifier
) {
    val flagEmoji = getCountryFlag(country)
    
    // Animation d'apparition
    var visible by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.8f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "scale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(300),
        label = "alpha"
    )
    
    LaunchedEffect(country) {
        visible = false
        delay(50)
        visible = true
    }
    
    Card(
        modifier = modifier
            .scale(scale)
            .graphicsLayer(alpha = alpha),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF1A1A2E).copy(alpha = 0.95f)
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = flagEmoji,
                fontSize = 32.sp
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = country,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Tap to explore movies",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.7f)
                )
            }
        }
    }
}

fun getCountryFlag(country: String): String {
    val flagMap = mapOf(
        "United States" to "🇺🇸",
        "USA" to "🇺🇸",
        "France" to "🇫🇷",
        "United Kingdom" to "🇬🇧",
        "UK" to "🇬🇧",
        "Germany" to "🇩🇪",
        "Italy" to "🇮🇹",
        "Spain" to "🇪🇸",
        "Japan" to "🇯🇵",
        "South Korea" to "🇰🇷",
        "China" to "🇨🇳",
        "India" to "🇮🇳",
        "Canada" to "🇨🇦",
        "Australia" to "🇦🇺",
        "Brazil" to "🇧🇷",
        "Mexico" to "🇲🇽",
        "Russia" to "🇷🇺",
        "South Africa" to "🇿🇦",
        "Nigeria" to "🇳🇬",
        "Egypt" to "🇪🇬",
        "Turkey" to "🇹🇷",
        "Poland" to "🇵🇱",
        "Netherlands" to "🇳🇱",
        "Belgium" to "🇧🇪",
        "Sweden" to "🇸🇪",
        "Norway" to "🇳🇴",
        "Denmark" to "🇩🇰",
        "Finland" to "🇫🇮",
        "Greece" to "🇬🇷",
        "Portugal" to "🇵🇹",
        "Argentina" to "🇦🇷",
        "Chile" to "🇨🇱",
        "Colombia" to "🇨🇴",
        "Peru" to "🇵🇪",
        "Venezuela" to "🇻🇪",
        "Thailand" to "🇹🇭",
        "Indonesia" to "🇮🇩",
        "Malaysia" to "🇲🇾",
        "Philippines" to "🇵🇭",
        "Vietnam" to "🇻🇳",
        "Singapore" to "🇸🇬",
        "New Zealand" to "🇳🇿",
        "Ireland" to "🇮🇪",
        "Switzerland" to "🇨🇭",
        "Austria" to "🇦🇹",
        "Czech Republic" to "🇨🇿",
        "Hungary" to "🇭🇺",
        "Romania" to "🇷🇴",
        "Bulgaria" to "🇧🇬",
        "Croatia" to "🇭🇷",
        "Serbia" to "🇷🇸",
        "Ukraine" to "🇺🇦",
        "Israel" to "🇮🇱",
        "Saudi Arabia" to "🇸🇦",
        "United Arab Emirates" to "🇦🇪",
        "Qatar" to "🇶🇦",
        "Kuwait" to "🇰🇼",
        "Lebanon" to "🇱🇧",
        "Jordan" to "🇯🇴",
        "Morocco" to "🇲🇦",
        "Algeria" to "🇩🇿",
        "Tunisia" to "🇹🇳",
        "Kenya" to "🇰🇪",
        "Ghana" to "🇬🇭",
        "Senegal" to "🇸🇳",
        "Ivory Coast" to "🇨🇮",
        "Cameroon" to "🇨🇲",
        "Ethiopia" to "🇪🇹",
        "Tanzania" to "🇹🇿"
    )
    return flagMap[country] ?: "🌍"
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun GlobeWebView(
    onCountrySelected: (String) -> Unit,
    onWebViewReady: (WebView) -> Unit = {},
    isWorldTourActive: Boolean = false
) {
    val context = LocalContext.current
    var webView by remember { mutableStateOf<WebView?>(null) }
    
    AndroidView(
        factory = { ctx ->
            try {
                WebView(ctx).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.allowFileAccess = true
                    settings.allowContentAccess = true
                    settings.loadWithOverviewMode = true
                    settings.useWideViewPort = true
                    settings.builtInZoomControls = false
                    settings.displayZoomControls = false
                    
                    // Enable hardware acceleration
                    setLayerType(WebView.LAYER_TYPE_HARDWARE, null)
                    
                    webViewClient = object : WebViewClient() {
                        override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                            super.onPageStarted(view, url, favicon)
                            android.util.Log.d("GlobeWebView", "Page started: $url")
                        }
                        
                        override fun onPageFinished(view: WebView?, url: String?) {
                            super.onPageFinished(view, url)
                            android.util.Log.d("GlobeWebView", "Page finished: $url")
                            // Inject JavaScript interface after page loads
                            view?.postDelayed({
                                try {
                                    view.evaluateJavascript(
                                        """
                                        if (typeof Android !== 'undefined') {
                                            window.onCountrySelected = function(country) {
                                                Android.onCountrySelected(country);
                                            };
                                        }
                                        """.trimIndent(),
                                        null
                                    )
                                } catch (e: Exception) {
                                    android.util.Log.e("GlobeWebView", "Error injecting JS: ${e.message}")
                                }
                            }, 500)
                        }
                        
                        override fun onReceivedError(
                            view: WebView?,
                            request: android.webkit.WebResourceRequest?,
                            error: android.webkit.WebResourceError?
                        ) {
                            super.onReceivedError(view, request, error)
                            android.util.Log.e("GlobeWebView", "WebView error: ${error?.description}")
                        }
                    }
                    
                    webChromeClient = object : android.webkit.WebChromeClient() {
                        override fun onConsoleMessage(consoleMessage: android.webkit.ConsoleMessage?): Boolean {
                            android.util.Log.d("GlobeWebView", "JS Console: ${consoleMessage?.message()}")
                            return true
                        }
                        
                        override fun onJsAlert(
                            view: WebView?,
                            url: String?,
                            message: String?,
                            result: android.webkit.JsResult?
                        ): Boolean {
                            android.util.Log.d("GlobeWebView", "JS Alert: $message")
                            result?.confirm()
                            return true
                        }
                    }
                    
                    // Add JavaScript interface with proper error handling
                    try {
                        val jsInterface = object {
                            @android.webkit.JavascriptInterface
                            fun onCountrySelected(country: String) {
                                try {
                                    android.os.Handler(android.os.Looper.getMainLooper()).post {
                                        onCountrySelected(country)
                                    }
                                } catch (e: Exception) {
                                    android.util.Log.e("GlobeWebView", "Error in JS interface: ${e.message}")
                                }
                            }
                        }
                        addJavascriptInterface(jsInterface, "Android")
                    } catch (e: Exception) {
                        android.util.Log.e("GlobeWebView", "Error adding JS interface: ${e.message}")
                    }
                    
                    // Load HTML with Three.js globe
                    try {
                        loadDataWithBaseURL(
                            "https://unpkg.com",
                            getGlobeHTML(),
                            "text/html",
                            "UTF-8",
                            null
                        )
                    } catch (e: Exception) {
                        android.util.Log.e("GlobeWebView", "Error loading HTML: ${e.message}")
                        e.printStackTrace()
                    }
                    
                    webView = this
                    onWebViewReady(this)
                }
            } catch (e: Exception) {
                android.util.Log.e("GlobeWebView", "Error creating WebView: ${e.message}")
                e.printStackTrace()
                // Return a placeholder view if WebView creation fails
                android.widget.TextView(ctx).apply {
                    text = "Error loading globe. Please check your internet connection."
                    setTextColor(android.graphics.Color.WHITE)
                    setPadding(20, 20, 20, 20)
                }
            }
        },
        modifier = Modifier.fillMaxSize()
    )
    
    // Handle world tour state changes
    LaunchedEffect(isWorldTourActive) {
        webView?.evaluateJavascript(
            if (isWorldTourActive) {
                "if (window.startWorldTour) { window.startWorldTour(); }"
            } else {
                "if (window.stopWorldTour) { window.stopWorldTour(); }"
            },
            null
        )
    }
}

fun getGlobeHTML(): String {
    return """
    <!DOCTYPE html>
    <html>
    <head>
        <meta name="viewport" content="width=device-width, initial-scale=1.0, user-scalable=no">
        <style>
            * {
                margin: 0;
                padding: 0;
                box-sizing: border-box;
            }
            body {
                margin: 0;
                padding: 0;
                overflow: hidden;
                background: #000;
                font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
            }
            #globe-container {
                width: 100%;
                height: 100vh;
                position: relative;
            }
            .search-bar {
                position: absolute;
                bottom: 20px;
                left: 20px;
                right: 20px;
                background: rgba(255, 255, 255, 0.95);
                border-radius: 25px;
                padding: 12px 20px;
                display: flex;
                align-items: center;
                box-shadow: 0 4px 20px rgba(0, 0, 0, 0.3);
                z-index: 1000;
            }
            .search-bar input {
                flex: 1;
                border: none;
                outline: none;
                background: transparent;
                font-size: 16px;
                margin-left: 12px;
            }
            .search-icon, .mic-icon {
                color: #666;
                font-size: 20px;
            }
            .controls {
                position: absolute;
                top: 20px;
                right: 20px;
                display: flex;
                flex-direction: column;
                gap: 10px;
                z-index: 1000;
            }
            .control-btn {
                width: 44px;
                height: 44px;
                background: rgba(255, 255, 255, 0.95);
                border-radius: 8px;
                display: flex;
                align-items: center;
                justify-content: center;
                box-shadow: 0 2px 10px rgba(0, 0, 0, 0.2);
                cursor: pointer;
            }
            .country-label {
                position: absolute;
                color: white;
                font-size: 12px;
                font-weight: 500;
                text-shadow: 0 1px 3px rgba(0, 0, 0, 0.8);
                pointer-events: none;
                z-index: 100;
            }
        </style>
    </head>
    <body>
        <div id="globe-container">
            <div class="controls">
                <div class="control-btn">🗺️</div>
                <div class="control-btn">✈️</div>
            </div>
            <div class="search-bar">
                <span class="search-icon">🔍</span>
                <input type="text" placeholder="Search Maps" />
                <span class="mic-icon">🎤</span>
            </div>
        </div>
        <script>
            // Load scripts dynamically and wait for them to load
            function loadScript(src, callback, onError) {
                const script = document.createElement('script');
                script.src = src;
                script.async = false;
                script.defer = false;
                script.onload = function() {
                    console.log('Script loaded successfully:', src);
                    if (callback) callback();
                };
                script.onerror = function() {
                    console.error('Failed to load script:', src);
                    if (onError) {
                        onError();
                    } else if (callback) {
                        callback(); // Still call callback to continue
                    }
                };
                document.head.appendChild(script);
            }
            
            // Show loading message
            const container = document.getElementById('globe-container');
            if (container) {
                container.innerHTML = '<div style="color: white; padding: 20px; text-align: center; font-family: sans-serif;">Loading globe...</div>';
            }
            
            // Load Three.js first
            loadScript('https://cdnjs.cloudflare.com/ajax/libs/three.js/r128/three.min.js', function() {
                console.log('Three.js loaded');
                if (typeof THREE === 'undefined') {
                    console.error('Three.js failed to load');
                    if (container) {
                        container.innerHTML = '<div style="color: white; padding: 20px; text-align: center; font-family: sans-serif;">Error: Failed to load Three.js library.</div>';
                    }
                    return;
                }
                // Wait a bit to ensure Three.js is fully initialized
                setTimeout(function() {
                    // Then load globe.gl - try multiple CDNs and versions
                    // Note: globe.gl exposes itself as a function that returns a Globe constructor
                    const globeGlUrls = [
                        'https://unpkg.com/globe.gl@2.29.0/dist/globe.gl.min.js',
                        'https://cdn.jsdelivr.net/npm/globe.gl@2.29.0/dist/globe.gl.min.js',
                        'https://unpkg.com/globe.gl@latest/dist/globe.gl.min.js',
                        'https://cdn.jsdelivr.net/npm/globe.gl@latest/dist/globe.gl.min.js'
                    ];
                    
                    let urlIndex = 0;
                    function tryLoadGlobeGl() {
                        if (urlIndex >= globeGlUrls.length) {
                            console.error('All CDN attempts failed for globe.gl, using fallback');
                            if (container) {
                                setTimeout(function() {
                                    createSimpleGlobe(container);
                                }, 100);
                            }
                            return;
                        }
                        
                        const currentUrl = globeGlUrls[urlIndex];
                        console.log('Attempting to load globe.gl from:', currentUrl);
                        
                        loadScript(currentUrl, function() {
                            console.log('globe.gl script loaded from:', currentUrl);
                            // Wait a bit for the script to fully execute
                            setTimeout(function() {
                                // Check multiple times if globeGl is available (check multiple possible names)
                                let attempts = 0;
                                const checkGlobeGl = setInterval(function() {
                                    attempts++;
                                    // Check for globeGl in different possible locations
                                    let globeGlFunction = null;
                                    try {
                                        // globe.gl typically exposes itself as a function
                                        if (typeof globeGl !== 'undefined' && typeof globeGl === 'function') {
                                            globeGlFunction = globeGl;
                                            console.log('Found globeGl as global function');
                                        } else if (typeof window !== 'undefined') {
                                            // Check window object
                                            if (window.globeGl && typeof window.globeGl === 'function') {
                                                globeGlFunction = window.globeGl;
                                                console.log('Found globeGl in window');
                                            } else if (window.Globe && typeof window.Globe === 'function') {
                                                globeGlFunction = window.Globe;
                                                console.log('Found Globe in window');
                                            } else {
                                                // Search for any function containing 'globe' in name
                                                for (let key in window) {
                                                    if (key.toLowerCase().includes('globe') && typeof window[key] === 'function') {
                                                        console.log('Found potential globe function:', key);
                                                        globeGlFunction = window[key];
                                                        break;
                                                    }
                                                }
                                            }
                                        }
                                    } catch (e) {
                                        console.error('Error checking for globeGl:', e);
                                    }
                                    
                                    if (globeGlFunction) {
                                        clearInterval(checkGlobeGl);
                                        console.log('globe.gl is now available');
                                        // Store it globally for initializeGlobe
                                        if (typeof window !== 'undefined') {
                                            window.globeGl = globeGlFunction;
                                        }
                                        setTimeout(function() {
                                            initializeGlobe();
                                        }, 200);
                                    } else if (attempts > 40) {
                                        clearInterval(checkGlobeGl);
                                        console.error('globe.gl not available after 4 seconds, trying next CDN...');
                                        console.log('Checking window keys:', Object.keys(window).filter(k => k.toLowerCase().includes('globe') || k.toLowerCase().includes('three')));
                                        urlIndex++;
                                        if (urlIndex < globeGlUrls.length) {
                                            tryLoadGlobeGl();
                                        } else {
                                            // All CDNs failed, try fallback
                                            if (container) {
                                                console.log('All CDNs failed, using Three.js fallback');
                                                setTimeout(function() {
                                                    createSimpleGlobe(container);
                                                }, 100);
                                            }
                                        }
                                    }
                                }, 100);
                            }, 500); // Wait 500ms after script load before checking
                        }, function() {
                            // On error, try next CDN
                            console.error('Failed to load from:', currentUrl);
                            urlIndex++;
                            if (urlIndex < globeGlUrls.length) {
                                tryLoadGlobeGl();
                            } else {
                                if (container) {
                                    container.innerHTML = '<div style="color: white; padding: 20px; text-align: center; font-family: sans-serif;">Error: Failed to load Globe library from all CDNs.</div>';
                                }
                            }
                        });
                    }
                    tryLoadGlobeGl();
                }, 200);
            });
            
            function initializeGlobe() {
                try {
                    if (typeof THREE === 'undefined') {
                        throw new Error('Three.js not loaded');
                    }
                    
                    const container = document.getElementById('globe-container');
                    
                    // Try to get globeGl from different possible locations
                    let GlobeFactory = null;
                    
                    // Method 1: Direct call (globe.gl might expose itself as a function directly)
                    try {
                        if (typeof globeGl === 'function') {
                            GlobeFactory = globeGl;
                            console.log('Using globeGl as direct function');
                        } else if (typeof window !== 'undefined' && typeof window.globeGl === 'function') {
                            GlobeFactory = window.globeGl;
                            console.log('Using window.globeGl');
                        } else if (typeof window !== 'undefined' && typeof window.Globe === 'function') {
                            GlobeFactory = window.Globe;
                            console.log('Using window.Globe');
                        } else {
                            // Try calling it as a function that returns a constructor
                            if (typeof globeGl === 'function') {
                                GlobeFactory = globeGl();
                            } else if (typeof window !== 'undefined' && window.globeGl) {
                                GlobeFactory = typeof window.globeGl === 'function' ? window.globeGl() : window.globeGl;
                            }
                        }
                    } catch (e) {
                        console.error('Error getting GlobeFactory:', e);
                    }
                    
                    if (!container) {
                        throw new Error('Container not found');
                    }
                    
                    // If still not found, try to create a simple globe with Three.js directly
                    if (!GlobeFactory) {
                        console.log('globe.gl not found, creating simple globe with Three.js');
                        createSimpleGlobe(container);
                        return;
                    }
                    
                    // Countries with coordinates and labels - Major countries for world tour
                    const countries = [
                        { name: "United States", lat: 39.8283, lng: -98.5795, label: "United States" },
                        { name: "France", lat: 46.2276, lng: 2.2137, label: "France" },
                        { name: "United Kingdom", lat: 55.3781, lng: -3.4360, label: "United Kingdom" },
                        { name: "Germany", lat: 51.1657, lng: 10.4515, label: "Germany" },
                        { name: "Italy", lat: 41.8719, lng: 12.5674, label: "Italy" },
                        { name: "Spain", lat: 40.4637, lng: -3.7492, label: "Spain" },
                        { name: "Japan", lat: 36.2048, lng: 138.2529, label: "Japan" },
                        { name: "South Korea", lat: 35.9078, lng: 127.7669, label: "South Korea" },
                        { name: "China", lat: 35.8617, lng: 104.1954, label: "China" },
                        { name: "India", lat: 20.5937, lng: 78.9629, label: "India" },
                        { name: "Canada", lat: 56.1304, lng: -106.3468, label: "Canada" },
                        { name: "Australia", lat: -25.2744, lng: 133.7751, label: "Australia" },
                        { name: "Brazil", lat: -14.2350, lng: -51.9253, label: "Brazil" },
                        { name: "Mexico", lat: 23.6345, lng: -102.5528, label: "Mexico" },
                        { name: "Russia", lat: 61.5240, lng: 105.3188, label: "Russia" },
                        { name: "South Africa", lat: -30.5595, lng: 22.9375, label: "South Africa" },
                        { name: "Nigeria", lat: 9.0820, lng: 8.6753, label: "Nigeria" },
                        { name: "Egypt", lat: 26.0975, lng: 30.0444, label: "Egypt" },
                        { name: "Turkey", lat: 38.9637, lng: 35.2433, label: "Turkey" },
                        { name: "Poland", lat: 51.9194, lng: 19.1451, label: "Poland" },
                    ];
                    
                    // Store for world tour
                    window.worldTourCountries = countries;
                    window.currentTourIndex = 0;
                    window.worldTourInterval = null;
                    window.selectedCountryHalo = null;
                    
                    // Create globe with enhanced visual settings
                    const globe = GlobeFactory()
                        .globeImageUrl('https://unpkg.com/three-globe/example/img/earth-blue-marble.jpg')
                        .bumpImageUrl('https://unpkg.com/three-globe/example/img/earth-topology.png')
                        .backgroundImageUrl('https://unpkg.com/three-globe/example/img/night-sky.png')
                        .showAtmosphere(true)
                        .atmosphereColor('#FFD700')
                        .atmosphereAltitude(0.2)
                        .pointsData(countries)
                        .pointColor(() => '#FFD700')
                        .pointRadius(1.2)
                        .pointAltitude(0.03)
                        .pointResolution(4)
                        .pointLabel(d => d.name)
                        .labelsData(countries)
                        .labelText(d => d.label)
                        .labelSize(1.0)
                        .labelDotRadius(0.5)
                        .labelColor(() => 'rgba(255, 255, 255, 1.0)')
                        .labelResolution(3)
                        .onPointClick((point) => {
                            if (point && point.name) {
                                // Zoom to country with cinematic effect
                                if (window.zoomToCountry) {
                                    window.zoomToCountry(point.lat, point.lng, point.name);
                                }
                                if (window.onCountrySelected) {
                                window.onCountrySelected(point.name);
                                }
                            }
                        })
                        .enablePointerInteraction(true);
                    
                    let globeInstance = null;
                    try {
                        globeInstance = globe(container);
                        
                        // Store globe instance globally for access
                        window.globeInstance = globeInstance;
                        
                        // Store initial camera position for zoom functions
                        window.currentZoom = 15.0; // Distance finale après animation (loin)
                        window.minZoom = 4.0; // Proche
                        window.maxZoom = 500.0; // Très loin (augmenté pour permettre zoom out)
                        window.isAnimating = false;
                        
                        // Function to start cinematic entrance using camera directly
                        function startCinematicEntrance() {
                            if (!globeInstance) {
                                setTimeout(startCinematicEntrance, 100);
                                return;
                            }
                            
                            // Get current camera position
                            const camera = globeInstance.camera();
                            if (!camera) {
                                setTimeout(startCinematicEntrance, 100);
                                return;
                            }
                            
                            window.isAnimating = true;
                            
                            // Start camera VERY far away (space view) for dramatic effect
                            // Using camera position directly (more reliable)
                            const startDistance = 25.0; // TRÈS loin (vue espace)
                            const targetDistance = 15.0; // Distance finale (loin mais visible)
                            
                            // Set initial position VERY far away using camera
                            const direction = new THREE.Vector3(0, 0, 1).normalize();
                            camera.position.copy(direction.multiplyScalar(startDistance));
                            camera.lookAt(0, 0, 0);
                            
                            // Wait a moment to ensure everything is ready
                            setTimeout(function() {
                                console.log('Starting cinematic entrance animation from distance=' + startDistance + ' to distance=' + targetDistance);
                                
                                const startPos = camera.position.clone();
                                const targetPos = direction.multiplyScalar(targetDistance);
                                
                                // Animate camera zoom in with dramatic effect
                                let startTime = Date.now();
                                const duration = 3500; // 3.5 seconds
                                
                                function animateCameraIn() {
                                    const elapsed = Date.now() - startTime;
                                    const progress = Math.min(elapsed / duration, 1);
                                    // Ease out cubic for smooth deceleration
                                    const easeProgress = 1 - Math.pow(1 - progress, 3);
                                    
                                    // Interpolate camera position
                                    camera.position.lerpVectors(startPos, targetPos, easeProgress);
                                    camera.lookAt(0, 0, 0);
                                    
                                    const currentDistance = camera.position.length();
                                    window.currentZoom = currentDistance;
                                    
                                    if (progress < 1) {
                                        requestAnimationFrame(animateCameraIn);
                                    } else {
                                        console.log('Cinematic entrance completed at distance:', currentDistance);
                                        window.isAnimating = false;
                                        // Update current zoom to final distance
                                        window.currentZoom = targetDistance;
                                    }
                                }
                                animateCameraIn();
                            }, 800); // Wait 800ms for globe to fully render
                        }
                        
                        // Start cinematic entrance after globe is initialized
                        startCinematicEntrance();
                        
                        // Zoom functions for buttons - using camera directly
                        window.zoomIn = function() {
                            console.log('Zoom In called');
                            if (!globeInstance) {
                                console.log('Globe instance not available');
                                return;
                            }
                            
                            const camera = globeInstance.camera();
                            if (!camera) {
                                console.log('Camera not available');
                                return;
                            }
                            
                            // Get current distance from camera
                            const currentDistance = camera.position.length();
                            const newDistance = Math.max(window.minZoom, currentDistance * 0.75);
                            
                            console.log('Zooming from', currentDistance, 'to', newDistance);
                            
                            const startPos = camera.position.clone();
                            const direction = camera.position.clone().normalize();
                            const targetPos = direction.multiplyScalar(newDistance);
                            
                            let startTime = Date.now();
                            const duration = 400;
                            
                            function animateZoom() {
                                const elapsed = Date.now() - startTime;
                                const progress = Math.min(elapsed / duration, 1);
                                const easeProgress = 1 - Math.pow(1 - progress, 2);
                                
                                camera.position.lerpVectors(startPos, targetPos, easeProgress);
                                camera.lookAt(0, 0, 0);
                                
                                if (progress < 1) {
                                    requestAnimationFrame(animateZoom);
                                } else {
                                    window.currentZoom = newDistance;
                                    console.log('Zoom In completed at', newDistance);
                                }
                            }
                            animateZoom();
                        };
                        
                        window.zoomOut = function() {
                            console.log('Zoom Out called - moving camera AWAY from globe');
                            if (!globeInstance) {
                                console.log('Globe instance not available');
                                return;
                            }
                            
                            const camera = globeInstance.camera();
                            if (!camera) {
                                console.log('Camera not available');
                                return;
                            }
                            
                            // Get current distance from origin (0,0,0)
                            const currentDistance = camera.position.length();
                            
                            // Zoom OUT = INCREASE distance (move camera FURTHER from origin)
                            // Allow zoom out even if we're above the "normal" maxZoom
                            // Just limit to a reasonable maximum
                            const absoluteMaxZoom = 500.0; // Absolute maximum distance
                            
                            if (currentDistance >= absoluteMaxZoom - 0.1) {
                                console.log('Already at absolute max zoom:', currentDistance);
                                return;
                            }
                            
                            // Multiply by factor > 1 to increase distance, but respect absoluteMaxZoom
                            const newDistance = Math.min(absoluteMaxZoom, currentDistance * 1.2);
                            
                            console.log('Zooming OUT: from distance', currentDistance.toFixed(2), 'to', newDistance.toFixed(2));
                            
                            // Get direction vector from origin to current camera position
                            // This points AWAY from the globe
                            const startPos = camera.position.clone();
                            let direction;
                            
                            if (currentDistance < 0.01) {
                                // If too close to origin, use default outward direction
                                direction = new THREE.Vector3(0, 0, 1);
                            } else {
                                // Normalize current position to get direction away from origin
                                direction = camera.position.clone().normalize();
                            }
                            
                            // Calculate new position: move camera further away along the same direction
                            const targetPos = direction.multiplyScalar(newDistance);
                            
                            let startTime = Date.now();
                            const duration = 400;
                            
                            function animateZoom() {
                                const elapsed = Date.now() - startTime;
                                const progress = Math.min(elapsed / duration, 1);
                                const easeProgress = 1 - Math.pow(1 - progress, 2);
                                
                                // Interpolate between start and target (both should be further from origin)
                                camera.position.lerpVectors(startPos, targetPos, easeProgress);
                                camera.lookAt(0, 0, 0);
                                
                                if (progress < 1) {
                                    requestAnimationFrame(animateZoom);
                                } else {
                                    // Ensure final position is exact
                                    camera.position.copy(targetPos);
                                    camera.lookAt(0, 0, 0);
                                    window.currentZoom = newDistance;
                                    console.log('Zoom Out completed - camera now at distance:', camera.position.length().toFixed(2));
                                }
                            }
                            animateZoom();
                        };
                        
                        // Function to zoom to a country with halo effect
                        window.zoomToCountry = function(lat, lng, countryName) {
                            if (!globeInstance) {
                                console.log('Globe instance not available for zoomToCountry');
                                return;
                            }
                            
                            const camera = globeInstance.camera();
                            if (!camera) {
                                console.log('Camera not available');
                                return;
                            }
                            
                            console.log('Zooming to country:', countryName, 'at', lat, lng);
                            
                            // Convert lat/lng to 3D position on sphere
                            const phi = (90 - lat) * (Math.PI / 180);
                            const theta = (lng + 180) * (Math.PI / 180);
                            const radius = 1.0; // Sphere radius
                            const x = -radius * Math.sin(phi) * Math.cos(theta);
                            const y = radius * Math.cos(phi);
                            const z = radius * Math.sin(phi) * Math.sin(theta);
                            
                            // Just a small shift towards the country, keep almost the same distance
                            const currentDistance = camera.position.length();
                            // Very minimal zoom - just 3% closer for a subtle effect
                            const targetDistance = currentDistance * 0.97; // Just 3% closer, very subtle
                            const direction = new THREE.Vector3(x, y, z).normalize();
                            const targetPos = direction.multiplyScalar(targetDistance);
                            
                            const startPos = camera.position.clone();
                            
                            let startTime = Date.now();
                            const duration = 1500;
                            
                            function animateZoom() {
                                const elapsed = Date.now() - startTime;
                                const progress = Math.min(elapsed / duration, 1);
                                const easeProgress = 1 - Math.pow(1 - progress, 3);
                                
                                camera.position.lerpVectors(startPos, targetPos, easeProgress);
                                camera.lookAt(x, y, z);
                                
                                if (progress < 1) {
                                    requestAnimationFrame(animateZoom);
                                } else {
                                    // Add golden halo effect
                                    addGoldenHalo(globeInstance, lat, lng);
                                    console.log('Zoom to country completed');
                                }
                            }
                            animateZoom();
                        };
                        
                        // Function to add golden halo around country
                        function addGoldenHalo(globeInstance, lat, lng) {
                            if (!globeInstance || !globeInstance.scene) return;
                            
                            const scene = globeInstance.scene();
                            
                            // Remove existing halo
                            if (window.selectedCountryHalo) {
                                scene.remove(window.selectedCountryHalo);
                            }
                            
                            // Create golden halo rings
                            const haloGroup = new THREE.Group();
                            const ringCount = 5;
                            
                            for (let i = 0; i < ringCount; i++) {
                                const ringGeometry = new THREE.RingGeometry(
                                    2.05 + i * 0.1,
                                    2.15 + i * 0.1,
                                    64
                                );
                                const ringMaterial = new THREE.MeshBasicMaterial({
                                    color: 0xFFD700,
                                    transparent: true,
                                    opacity: 0.3 - i * 0.05,
                                    side: THREE.DoubleSide
                                });
                                const ring = new THREE.Mesh(ringGeometry, ringMaterial);
                                
                                // Position ring on sphere surface
                                const phi = (90 - lat) * (Math.PI / 180);
                                const theta = (lng + 180) * (Math.PI / 180);
                                ring.rotation.x = -phi + Math.PI / 2;
                                ring.rotation.z = theta;
                                
                                haloGroup.add(ring);
                            }
                            
                            scene.add(haloGroup);
                            window.selectedCountryHalo = haloGroup;
                            
                            // Animate halo pulse
                            let time = 0;
                            function animateHalo() {
                                if (!window.selectedCountryHalo) return;
                                time += 0.02;
                                const pulse = Math.sin(time * 2) * 0.3 + 0.7;
                                
                                haloGroup.children.forEach((ring, i) => {
                                    ring.material.opacity = (0.3 - i * 0.05) * pulse;
                                    ring.scale.setScalar(1 + Math.sin(time * 3 + i) * 0.1);
                                });
                                
                                requestAnimationFrame(animateHalo);
                            }
                            animateHalo();
                        }
                        
                        // World Tour function - rotates around globe without zooming
                        window.startWorldTour = function() {
                            if (window.worldTourInterval) return;
                            
                            window.currentTourIndex = 0;
                            const tourCountries = countries.slice(0, 8); // Tour 8 major countries
                            
                            function visitNextCountry() {
                                if (window.currentTourIndex >= tourCountries.length) {
                                    window.currentTourIndex = 0; // Loop
                                }
                                
                                const country = tourCountries[window.currentTourIndex];
                                const camera = globeInstance.camera();
                                
                                if (!camera) {
                                    window.currentTourIndex++;
                                    return;
                                }
                                
                                // Rotate camera to face the country WITHOUT zooming
                                // Convert lat/lng to rotation angles
                                const latRad = country.lat * (Math.PI / 180);
                                const lngRad = country.lng * (Math.PI / 180);
                                
                                // Calculate camera position to look at country (keep same distance)
                                const currentDistance = camera.position.length();
                                const phi = (90 - country.lat) * (Math.PI / 180);
                                const theta = (country.lng + 180) * (Math.PI / 180);
                                
                                // Calculate direction to country
                                const x = -Math.sin(phi) * Math.cos(theta);
                                const y = Math.cos(phi);
                                const z = Math.sin(phi) * Math.sin(theta);
                                
                                const direction = new THREE.Vector3(x, y, z).normalize();
                                const targetPos = direction.multiplyScalar(currentDistance);
                                const startPos = camera.position.clone();
                                
                                // Animate camera rotation to country
                                let startTime = Date.now();
                                const duration = 2000; // 2 seconds to rotate
                                
                                function animateRotation() {
                                    const elapsed = Date.now() - startTime;
                                    const progress = Math.min(elapsed / duration, 1);
                                    const easeProgress = 1 - Math.pow(1 - progress, 2);
                                    
                                    camera.position.lerpVectors(startPos, targetPos, easeProgress);
                                    
                                    // Look at the country position on sphere
                                    const countryX = -Math.sin(phi) * Math.cos(theta) * 1.0;
                                    const countryY = Math.cos(phi) * 1.0;
                                    const countryZ = Math.sin(phi) * Math.sin(theta) * 1.0;
                                    camera.lookAt(countryX, countryY, countryZ);
                                    
                                    if (progress < 1) {
                                        requestAnimationFrame(animateRotation);
                                    } else {
                                        // Animation complete - show country info and top movie
                                        console.log('Tour stopped at:', country.name);
                                        
                                        // Add golden halo
                                        addGoldenHalo(globeInstance, country.lat, country.lng);
                                        
                                        // Trigger country selection to show top movie overlay
                                        // This will automatically update the overlay with new country
                                        if (window.onCountrySelected) {
                                            window.onCountrySelected(country.name);
                                        }
                                    }
                                }
                                animateRotation();
                                
                                window.currentTourIndex++;
                            }
                            
                            // Visit first country immediately
                            visitNextCountry();
                            
                            // Then visit others every 6 seconds (more time to see the top movie)
                            window.worldTourInterval = setInterval(visitNextCountry, 6000);
                        };
                        
                        window.stopWorldTour = function() {
                            if (window.worldTourInterval) {
                                clearInterval(window.worldTourInterval);
                                window.worldTourInterval = null;
                            }
                        };
                        
                        window.resetCamera = function() {
                            if (!globeInstance || !globeInstance.camera) {
                                console.log('Cannot reset camera: globe instance or camera not available');
                                return;
                            }
                            
                            console.log('Resetting camera to initial position - no zoom, just return to initial state');
                            
                            const camera = globeInstance.camera();
                            const currentDistance = camera.position.length();
                            const targetDistance = 15.0; // Return to initial distance (same as after cinematic entrance)
                            
                            // Remove halo immediately
                            if (window.selectedCountryHalo && globeInstance.scene) {
                                globeInstance.scene().remove(window.selectedCountryHalo);
                                window.selectedCountryHalo = null;
                            }
                            
                            // If distance is already close to target, just rotate without changing distance
                            if (Math.abs(currentDistance - targetDistance) < 0.5) {
                                // Just rotate to center, no distance change
                                const direction = new THREE.Vector3(0, 0, 1).normalize();
                                const targetPos = direction.multiplyScalar(currentDistance); // Keep current distance
                                const startPos = camera.position.clone();
                                
                                let startTime = Date.now();
                                const duration = 800; // Quick rotation only
                                
                                function animateRotation() {
                                    const elapsed = Date.now() - startTime;
                                    const progress = Math.min(elapsed / duration, 1);
                                    const easeProgress = progress; // Linear
                                    
                                    camera.position.lerpVectors(startPos, targetPos, easeProgress);
                                    camera.lookAt(0, 0, 0);
                                    
                                    if (progress < 1) {
                                        requestAnimationFrame(animateRotation);
                                    } else {
                                        camera.position.copy(targetPos);
                                        camera.lookAt(0, 0, 0);
                                        console.log('Camera reset completed - rotated to center, distance unchanged:', currentDistance);
                                    }
                                }
                                animateRotation();
                            } else {
                                // Need to change distance, but do it very smoothly
                                const direction = new THREE.Vector3(0, 0, 1).normalize();
                                const targetPos = direction.multiplyScalar(targetDistance);
                                const startPos = camera.position.clone();
                                
                                let startTime = Date.now();
                                const duration = 1000;
                                
                                function animateReset() {
                                    const elapsed = Date.now() - startTime;
                                    const progress = Math.min(elapsed / duration, 1);
                                    const easeProgress = progress; // Linear - no zoom feeling
                                    
                                    camera.position.lerpVectors(startPos, targetPos, easeProgress);
                                    camera.lookAt(0, 0, 0);
                                    
                                    if (progress < 1) {
                                        requestAnimationFrame(animateReset);
                                    } else {
                                        camera.position.copy(targetPos);
                                        camera.lookAt(0, 0, 0);
                                        window.currentZoom = targetDistance;
                                        console.log('Camera reset completed - returned to initial state at distance:', targetDistance);
                                    }
                                }
                                animateReset();
                            }
                        };
                        
                        // Function to darken the globe - will be called multiple times to ensure it works
                        function darkenGlobeScene() {
                            try {
                                if (globeInstance && globeInstance.scene) {
                                    const scene = globeInstance.scene();
                                    
                                    // Add stars (only once)
                                    if (!scene.userData.starsAdded) {
                                        const starsGeometry = new THREE.BufferGeometry();
                                        const starsMaterial = new THREE.PointsMaterial({ color: 0xffffff, size: 0.8 });
                                        const starsVertices = [];
                                        
                                        for (let i = 0; i < 2000; i++) {
                                            const x = (Math.random() - 0.5) * 2000;
                                            const y = (Math.random() - 0.5) * 2000;
                                            const z = (Math.random() - 0.5) * 2000;
                                            starsVertices.push(x, y, z);
                                        }
                                        
                                        starsGeometry.setAttribute('position', new THREE.Float32BufferAttribute(starsVertices, 3));
                                        const stars = new THREE.Points(starsGeometry, starsMaterial);
                                        scene.add(stars);
                                        scene.userData.starsAdded = true;
                                    }
                                    
                                    // Reduce lighting intensity for darker earth (further increased visibility)
                                    scene.children.forEach(function(child) {
                                        if (child.type === 'AmbientLight') {
                                            child.intensity = 0.7;
                                        } else if (child.type === 'DirectionalLight') {
                                            child.intensity = 0.8;
                                        } else if (child.type === 'PointLight') {
                                            child.intensity = 0.7;
                                        } else if (child.type === 'SpotLight') {
                                            child.intensity = 0.7;
                                        } else if (child.type === 'HemisphereLight') {
                                            child.intensity = 0.7;
                                        }
                                        
                                        // Also reduce material brightness if it's a mesh
                                        if (child.type === 'Mesh' && child.material) {
                                            if (child.material.shininess !== undefined) {
                                                child.material.shininess = 40;
                                            }
                                            if (child.material.specular) {
                                                child.material.specular.setHex(0x404040);
                                            }
                                            if (child.material.emissive) {
                                                child.material.emissive.setHex(0x000000);
                                            }
                                        }
                                        
                                        // Recursively check children
                                        if (child.children && child.children.length > 0) {
                                            child.children.forEach(function(subChild) {
                                                if (subChild.type === 'Mesh' && subChild.material) {
                                                    if (subChild.material.shininess !== undefined) {
                                                        subChild.material.shininess = 40;
                                                    }
                                                    if (subChild.material.specular) {
                                                        subChild.material.specular.setHex(0x404040);
                                                    }
                                                    if (subChild.material.emissive) {
                                                        subChild.material.emissive.setHex(0x000000);
                                                    }
                                                }
                                            });
                                        }
                                    });
                                    
                                    // Also reduce all existing lights in scene (further increased visibility)
                                    scene.traverse(function(object) {
                                        if (object.type === 'AmbientLight') {
                                            object.intensity = 0.7;
                                        } else if (object.type === 'DirectionalLight') {
                                            object.intensity = 0.8;
                                        } else if (object.type === 'PointLight') {
                                            object.intensity = 0.7;
                                        } else if (object.type === 'SpotLight') {
                                            object.intensity = 0.7;
                                        } else if (object.type === 'HemisphereLight') {
                                            object.intensity = 0.7;
                                        } else if (object.type === 'Mesh' && object.material) {
                                            if (object.material.shininess !== undefined) {
                                                object.material.shininess = 40;
                                            }
                                            if (object.material.specular) {
                                                object.material.specular.setHex(0x404040);
                                            }
                                            if (object.material.emissive) {
                                                object.material.emissive.setHex(0x000000);
                                            }
                                            
                                            // Darken the texture if it exists (minimal darkening for better visibility)
                                            if (object.material.map) {
                                                object.material.map.offset.set(0, 0);
                                                object.material.map.repeat.set(1, 1);
                                                // Apply a darker tint to the material
                                                if (!object.material.color) {
                                                    object.material.color = new THREE.Color();
                                                }
                                                object.material.color.multiplyScalar(0.9); // Darken by only 10% for better visibility
                                            }
                                        }
                                    });
                                    
                                    // Additional pass: find and darken the globe mesh specifically
                                    scene.traverse(function(object) {
                                        if (object.type === 'Mesh' && object.material) {
                                            // Check if this is likely the globe (large sphere)
                                            if (object.geometry && object.geometry.type === 'SphereGeometry') {
                                                // Darken the material significantly
                                                if (object.material.map) {
                                                    // Create a darker version of the texture using canvas
                                                    try {
                                                        const texture = object.material.map;
                                                        const image = texture.image;
                                                        
                                                        if (image && image.complete) {
                                                            const canvas = document.createElement('canvas');
                                                            canvas.width = image.width || 1024;
                                                            canvas.height = image.height || 512;
                                                            const ctx = canvas.getContext('2d');
                                                            
                                                            ctx.drawImage(image, 0, 0);
                                                            
                                                            // Apply darkening filter
                                                            const imageData = ctx.getImageData(0, 0, canvas.width, canvas.height);
                                                            const data = imageData.data;
                                                            
                                                            for (let i = 0; i < data.length; i += 4) {
                                                                // Darken by only 8% for much better visibility
                                                                data[i] = data[i] * 0.92;     // R
                                                                data[i + 1] = data[i + 1] * 0.92; // G
                                                                data[i + 2] = data[i + 2] * 0.92; // B
                                                                // Alpha stays the same
                                                            }
                                                            
                                                            ctx.putImageData(imageData, 0, 0);
                                                            
                                                            // Create new texture from darkened canvas
                                                            const darkerTexture = new THREE.CanvasTexture(canvas);
                                                            darkerTexture.needsUpdate = true;
                                                            object.material.map = darkerTexture;
                                                        }
                                                    } catch (e) {
                                                        console.log('Could not darken texture via canvas, using color multiplier');
                                                        // Fallback: use color multiplier
                                                        if (!object.material.color) {
                                                            object.material.color = new THREE.Color(0xffffff);
                                                        }
                                                        object.material.color.multiplyScalar(0.9); // Darken by only 10% for better visibility
                                                    }
                                                } else {
                                                    // No texture, just darken the color
                                                    if (!object.material.color) {
                                                        object.material.color = new THREE.Color(0xffffff);
                                                    }
                                                    object.material.color.multiplyScalar(0.9);
                                                }
                                                
                                                if (object.material.shininess !== undefined) {
                                                    object.material.shininess = 40;
                                                }
                                                if (object.material.specular) {
                                                    object.material.specular.setHex(0x404040);
                                                }
                                            }
                                        }
                                    });
                                }
                            } catch (error) {
                                console.error('Error darkening globe:', error);
                            }
                        }
                        
                        // Call darkenGlobeScene multiple times with different delays to ensure it works
                        setTimeout(darkenGlobeScene, 500);
                        setTimeout(darkenGlobeScene, 1000);
                        setTimeout(darkenGlobeScene, 2000);
                        setTimeout(darkenGlobeScene, 3000);
                        
                        // Touch controls for rotation
                        let isDragging = false;
                        let previousTouch = { x: 0, y: 0 };
                        let rotationX = 0;
                        let rotationY = 0;
                        
                        container.addEventListener('touchstart', (e) => {
                            if (e.touches.length === 1) {
                                isDragging = true;
                                previousTouch = { x: e.touches[0].clientX, y: e.touches[0].clientY };
                            }
                        });
                        
                        container.addEventListener('touchmove', (e) => {
                            if (isDragging && e.touches.length === 1 && globeInstance && globeInstance.camera) {
                                e.preventDefault();
                                const deltaX = e.touches[0].clientX - previousTouch.x;
                                const deltaY = e.touches[0].clientY - previousTouch.y;
                                
                                rotationY += deltaX * 0.005;
                                rotationX += deltaY * 0.005;
                                rotationX = Math.max(-Math.PI / 2, Math.min(Math.PI / 2, rotationX));
                                
                                const camera = globeInstance.camera();
                                const distance = camera.position.length();
                                camera.position.x = Math.sin(rotationY) * Math.cos(rotationX) * distance;
                                camera.position.y = Math.sin(rotationX) * distance;
                                camera.position.z = Math.cos(rotationY) * Math.cos(rotationX) * distance;
                                camera.lookAt(0, 0, 0);
                                
                                previousTouch = { x: e.touches[0].clientX, y: e.touches[0].clientY };
                            }
                        });
                        
                        container.addEventListener('touchend', () => {
                            isDragging = false;
                        });
                        
                        // Pinch to zoom
                        let initialDistance = 0;
                        let initialZoom = 3.5;
                        
                        container.addEventListener('touchstart', (e) => {
                            if (e.touches.length === 2 && globeInstance && globeInstance.camera) {
                                const dx = e.touches[0].clientX - e.touches[1].clientX;
                                const dy = e.touches[0].clientY - e.touches[1].clientY;
                                initialDistance = Math.sqrt(dx * dx + dy * dy);
                                const camera = globeInstance.camera();
                                initialZoom = camera.position.length();
                            }
                        });
                        
                        container.addEventListener('touchmove', (e) => {
                            if (e.touches.length === 2 && globeInstance && globeInstance.camera) {
                                e.preventDefault();
                                const dx = e.touches[0].clientX - e.touches[1].clientX;
                                const dy = e.touches[0].clientY - e.touches[1].clientY;
                                const distance = Math.sqrt(dx * dx + dy * dy);
                                
                                const scale = distance / initialDistance;
                                const newZoom = initialZoom * scale;
                                const clampedZoom = Math.max(2.5, Math.min(8, newZoom));
                                
                                const camera = globeInstance.camera();
                                const direction = camera.position.clone().normalize();
                                camera.position.copy(direction.multiplyScalar(clampedZoom));
                            }
                        });
                    } catch (error) {
                        console.error('Error initializing globe:', error);
                        container.innerHTML = '<div style="color: white; padding: 20px; text-align: center; font-family: sans-serif;">Error loading globe. Please check your internet connection.</div>';
                    }
                } catch (error) {
                    console.error('Error in globe script:', error);
                    const container = document.getElementById('globe-container');
                    if (container) {
                        // Try to create a simple globe as fallback
                        try {
                            createSimpleGlobe(container);
                        } catch (fallbackError) {
                            console.error('Fallback globe creation failed:', fallbackError);
                            container.innerHTML = '<div style="color: white; padding: 20px; text-align: center; font-family: sans-serif;">Error loading globe. Please check your internet connection.</div>';
                        }
                    }
                }
            }
            
            // Fallback function to create a simple globe with Three.js
            function createSimpleGlobe(container) {
                try {
                    console.log('Creating simple globe with Three.js');
                    
                    // Clear container
                    container.innerHTML = '';
                    
                    // Create scene
                    const scene = new THREE.Scene();
                    const camera = new THREE.PerspectiveCamera(75, container.clientWidth / container.clientHeight, 0.1, 1000);
                    const renderer = new THREE.WebGLRenderer({ alpha: true, antialias: true });
                    renderer.setSize(container.clientWidth, container.clientHeight);
                    renderer.setClearColor(0x000000, 0);
                    container.appendChild(renderer.domElement);
                    
                    // Create Earth sphere
                    const geometry = new THREE.SphereGeometry(2, 64, 64);
                    const loader = new THREE.TextureLoader();
                    
                    // Try to load Earth texture
                    loader.load(
                        'https://unpkg.com/three-globe/example/img/earth-blue-marble.jpg',
                        function(texture) {
                            const material = new THREE.MeshPhongMaterial({ 
                                map: texture,
                                shininess: 40,
                                specular: 0x404040
                            });
                            const earth = new THREE.Mesh(geometry, material);
                            scene.add(earth);
                        },
                        undefined,
                        function(error) {
                            console.error('Error loading texture:', error);
                            // Use simple color if texture fails - darker for better contrast
                            const material = new THREE.MeshPhongMaterial({ 
                                color: 0x2233ff,
                                shininess: 40,
                                specular: 0x404040
                            });
                            const earth = new THREE.Mesh(geometry, material);
                            scene.add(earth);
                        }
                    );
                    
                    // Add stars
                    const starsGeometry = new THREE.BufferGeometry();
                    const starsMaterial = new THREE.PointsMaterial({ color: 0xffffff, size: 0.8 });
                    const starsVertices = [];
                    for (let i = 0; i < 2000; i++) {
                        const x = (Math.random() - 0.5) * 2000;
                        const y = (Math.random() - 0.5) * 2000;
                        const z = (Math.random() - 0.5) * 2000;
                        starsVertices.push(x, y, z);
                    }
                    starsGeometry.setAttribute('position', new THREE.Float32BufferAttribute(starsVertices, 3));
                    const stars = new THREE.Points(starsGeometry, starsMaterial);
                    scene.add(stars);
                    
                    // Add lighting - balanced intensity for darker earth appearance (further increased visibility)
                    const ambientLight = new THREE.AmbientLight(0x101010, 0.7);
                    scene.add(ambientLight);
                    const directionalLight = new THREE.DirectionalLight(0xffffff, 0.8);
                    directionalLight.position.set(5, 3, 5);
                    scene.add(directionalLight);
                    
                    // Add subtle rim light for depth
                    const rimLight = new THREE.DirectionalLight(0xffffff, 0.4);
                    rimLight.position.set(-5, -3, -5);
                    scene.add(rimLight);
                    
                    // Position camera
                    camera.position.z = 5;
                    
                    // Countries data
                    const countries = [
                        { name: "United States", lat: 39.8283, lng: -98.5795 },
                        { name: "France", lat: 46.2276, lng: 2.2137 },
                        { name: "United Kingdom", lat: 55.3781, lng: -3.4360 },
                        { name: "Germany", lat: 51.1657, lng: 10.4515 },
                        { name: "Italy", lat: 41.8719, lng: 12.5674 },
                        { name: "Spain", lat: 40.4637, lng: -3.7492 },
                        { name: "Japan", lat: 36.2048, lng: 138.2529 },
                        { name: "South Korea", lat: 35.9078, lng: 127.7669 },
                        { name: "China", lat: 35.8617, lng: 104.1954 },
                        { name: "India", lat: 20.5937, lng: 78.9629 },
                    ];
                    
                    // Store markers for animation
                    const markerGroups = [];
                    
                    // Add country markers - ultra attractive with animations
                    countries.forEach(function(country, index) {
                        const phi = (90 - country.lat) * (Math.PI / 180);
                        const theta = (country.lng + 180) * (Math.PI / 180);
                        const x = -(2.1 * Math.sin(phi) * Math.cos(theta));
                        const y = 2.1 * Math.cos(phi);
                        const z = 2.1 * Math.sin(phi) * Math.sin(theta);
                        
                        // Create an ultra-attractive animated marker
                        const markerGroup = new THREE.Group();
                        
                        // Outer pulsing glow rings (animated)
                        for (let i = 0; i < 3; i++) {
                            const ringGeometry = new THREE.RingGeometry(0.15 + i * 0.05, 0.18 + i * 0.05, 32);
                            const ringMaterial = new THREE.MeshBasicMaterial({ 
                                color: 0x00BFFF, 
                                transparent: true, 
                                opacity: 0.2 - i * 0.05,
                                side: THREE.DoubleSide
                            });
                            const ring = new THREE.Mesh(ringGeometry, ringMaterial);
                            ring.rotation.x = Math.PI / 2;
                            ring.userData = { pulseIndex: i, baseOpacity: 0.2 - i * 0.05 };
                            markerGroup.add(ring);
                        }
                        
                        // Middle animated glow sphere
                        const glowGeometry = new THREE.SphereGeometry(0.15, 16, 16);
                        const glowMaterial = new THREE.MeshBasicMaterial({ 
                            color: 0x00BFFF, 
                            transparent: true, 
                            opacity: 0.4
                        });
                        const glow = new THREE.Mesh(glowGeometry, glowMaterial);
                        glow.userData = { baseOpacity: 0.4 };
                        markerGroup.add(glow);
                        
                        // Inner bright core with emission
                        const markerGeometry = new THREE.SphereGeometry(0.1, 16, 16);
                        const markerMaterial = new THREE.MeshBasicMaterial({ 
                            color: 0x00BFFF,
                            emissive: 0x0088FF,
                            emissiveIntensity: 1.5
                        });
                        const marker = new THREE.Mesh(markerGeometry, markerMaterial);
                        markerGroup.add(marker);
                        
                        // Add a small light at marker position for extra glow
                        const pointLight = new THREE.PointLight(0x00BFFF, 0.5, 1);
                        pointLight.position.set(0, 0, 0);
                        markerGroup.add(pointLight);
                        
                        // Add particle trail effect (small particles around marker)
                        const particleCount = 8;
                        for (let i = 0; i < particleCount; i++) {
                            const angle = (i / particleCount) * Math.PI * 2;
                            const particleGeometry = new THREE.SphereGeometry(0.02, 8, 8);
                            const particleMaterial = new THREE.MeshBasicMaterial({ 
                                color: 0x00BFFF,
                                transparent: true,
                                opacity: 0.6
                            });
                            const particle = new THREE.Mesh(particleGeometry, particleMaterial);
                            particle.position.set(
                                Math.cos(angle) * 0.2,
                                Math.sin(angle) * 0.2,
                                0
                            );
                            particle.userData = { angle: angle, radius: 0.2 };
                            markerGroup.add(particle);
                        }
                        
                        markerGroup.position.set(x, y, z);
                        markerGroup.userData = { 
                            country: country.name,
                            basePosition: { x: x, y: y, z: z },
                            animationOffset: index * 0.1
                        };
                        scene.add(markerGroup);
                        markerGroups.push(markerGroup);
                    });
                    
                    // Touch controls
                    let isDragging = false;
                    let previousTouch = { x: 0, y: 0 };
                    let rotationX = 0;
                    let rotationY = 0;
                    
                    container.addEventListener('touchstart', function(e) {
                        if (e.touches.length === 1) {
                            isDragging = true;
                            previousTouch = { x: e.touches[0].clientX, y: e.touches[0].clientY };
                        }
                    });
                    
                    container.addEventListener('touchmove', function(e) {
                        if (isDragging && e.touches.length === 1) {
                            e.preventDefault();
                            const deltaX = e.touches[0].clientX - previousTouch.x;
                            const deltaY = e.touches[0].clientY - previousTouch.y;
                            
                            rotationY += deltaX * 0.005;
                            rotationX += deltaY * 0.005;
                            rotationX = Math.max(-Math.PI / 2, Math.min(Math.PI / 2, rotationX));
                            
                            // Rotate all scene objects together
                            scene.children.forEach(function(child) {
                                if (child.type === 'Group' || (child.type === 'Mesh' && child.material)) {
                                    child.rotation.y = rotationY;
                                    child.rotation.x = rotationX;
                                }
                            });
                            
                            previousTouch = { x: e.touches[0].clientX, y: e.touches[0].clientY };
                        }
                    });
                    
                    container.addEventListener('touchend', function() {
                        isDragging = false;
                    });
                    
                    // Raycasting for country selection
                    const raycaster = new THREE.Raycaster();
                    const mouse = new THREE.Vector2();
                    
                    function handleClick(event) {
                        const rect = container.getBoundingClientRect();
                        mouse.x = ((event.clientX - rect.left) / rect.width) * 2 - 1;
                        mouse.y = -((event.clientY - rect.top) / rect.height) * 2 + 1;
                        
                        raycaster.setFromCamera(mouse, camera);
                        const intersects = raycaster.intersectObjects(scene.children, true);
                        
                        if (intersects.length > 0) {
                            // Find the marker group in the intersection
                            let selectedObject = intersects[0].object;
                            while (selectedObject && !selectedObject.userData.country) {
                                selectedObject = selectedObject.parent;
                            }
                            
                            if (selectedObject && selectedObject.userData && selectedObject.userData.country) {
                                if (window.onCountrySelected) {
                                    window.onCountrySelected(selectedObject.userData.country);
                                }
                            }
                        }
                    }
                    
                    container.addEventListener('click', handleClick);
                    container.addEventListener('touchend', function(e) {
                        if (e.changedTouches.length === 1 && !isDragging) {
                            handleClick(e.changedTouches[0]);
                        }
                    });
                    
                    // Animation loop with marker animations
                    let time = 0;
                    function animate() {
                        requestAnimationFrame(animate);
                        time += 0.016; // ~60fps
                        
                        // Animate markers
                        markerGroups.forEach(function(markerGroup) {
                            const offset = markerGroup.userData.animationOffset || 0;
                            const pulse = Math.sin(time * 2 + offset) * 0.5 + 0.5;
                            
                            // Pulse the glow
                            markerGroup.children.forEach(function(child) {
                                if (child.material && child.material.transparent) {
                                    if (child.userData.baseOpacity !== undefined) {
                                        child.material.opacity = child.userData.baseOpacity + pulse * 0.3;
                                    }
                                }
                                
                                // Animate particles in orbit
                                if (child.userData.angle !== undefined) {
                                    const angle = child.userData.angle + time * 0.5;
                                    const radius = child.userData.radius || 0.2;
                                    child.position.x = Math.cos(angle) * radius;
                                    child.position.y = Math.sin(angle) * radius;
                                }
                                
                                // Pulse rings
                                if (child.userData.pulseIndex !== undefined) {
                                    const scale = 1 + pulse * 0.3;
                                    child.scale.set(scale, scale, 1);
                                }
                            });
                            
                            // Subtle floating animation
                            if (markerGroup.userData.basePosition) {
                                const float = Math.sin(time * 1.5 + offset) * 0.05;
                                markerGroup.position.y = markerGroup.userData.basePosition.y + float;
                            }
                        });
                        
                        renderer.render(scene, camera);
                    }
                    animate();
                    
                    console.log('Simple globe created successfully');
                } catch (error) {
                    console.error('Error creating simple globe:', error);
                    throw error;
                }
            }
        </script>
    </body>
    </html>
    """.trimIndent()
}

@Composable
fun StarfieldBackground() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Simple starfield effect using Compose
        repeat(200) {
            val x = (0..100).random()
            val y = (0..100).random()
            val size = (1..3).random()
            val opacity = kotlin.random.Random.nextFloat() * 0.7f + 0.3f // Between 0.3 and 1.0
            
            Box(
                modifier = Modifier
                    .offset(x = x.dp, y = y.dp)
                    .size(size.dp)
                    .background(
                        Color.White.copy(alpha = opacity),
                        shape = androidx.compose.foundation.shape.CircleShape
                    )
            )
        }
    }
}

@Composable
fun CountryOverlay(
    country: String,
    onDismiss: () -> Unit,
    onMovieSelected: (String) -> Unit
) {
    var movies by remember { mutableStateOf<List<Movie>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    
    LaunchedEffect(country) {
        isLoading = true
        try {
            val service = RecommendationService.getInstance()
            movies = service.getMoviesByCountry(country, 10)
        } catch (e: Exception) {
            android.util.Log.e("GlobeScreen", "Error loading movies for country $country: ${e.message}")
            movies = emptyList()
        } finally {
            isLoading = false
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.3f))
            .clickable(onClick = onDismiss)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.7f)
                .align(Alignment.BottomCenter)
                .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.9f),
                            Color.Black.copy(alpha = 0.95f)
                        )
                    )
                )
                .clickable(enabled = false) {}
        ) {
            // Handle bar
            Box(
                modifier = Modifier
                    .width(40.dp)
                    .height(5.dp)
                    .padding(top = 8.dp)
                    .align(Alignment.CenterHorizontally)
                    .background(
                        Color.White.copy(alpha = 0.3f),
                        shape = RoundedCornerShape(3.dp)
                    )
            )
            
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = getCountryFlag(country),
                            fontSize = 24.sp
                        )
                    Text(
                        text = country,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isLoading) "Loading movies..." else "${movies.size} movies",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }
                
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = Color.White.copy(alpha = 0.7f)
                    )
                }
            }
            
            // Top Movie Highlight (if available)
            if (!isLoading && movies.isNotEmpty()) {
                val topMovie = movies.first()
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFD700).copy(alpha = 0.2f)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .clickable {
                                try {
                                    val movieId = topMovie.id
                                    if (movieId.isNotBlank()) {
                                        onMovieSelected(movieId)
                                    }
                                } catch (e: Exception) {
                                    android.util.Log.e("GlobeScreen", "Error selecting top movie: ${e.message}")
                                }
                            },
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = topMovie.posterUrl,
                            contentDescription = topMovie.title,
                            modifier = Modifier
                                .width(80.dp)
                                .height(120.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "⭐ TOP FILM",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFFD700)
                                )
                            }
                            Text(
                                text = topMovie.title,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 2
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "⭐ ${String.format("%.1f", topMovie.rating)}",
                                    fontSize = 14.sp,
                                    color = Color.White
                                )
                                if (topMovie.releaseDate != null) {
                                    Text(
                                        text = "• ${topMovie.releaseDate}",
                                        fontSize = 12.sp,
                                        color = Color.White.copy(alpha = 0.7f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            
            // Movies list
            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color.White)
                }
            } else if (movies.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "No movies found",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(vertical = 20.dp, horizontal = 0.dp)
                ) {
                    items(movies) { movie ->
                        MovieRow(
                            movie = movie,
                            onClick = { 
                                try {
                                    // movie.id is already a String, no need to convert
                                    val movieId = movie.id
                                    if (movieId.isNotBlank()) {
                                        android.util.Log.d("GlobeScreen", "Navigating to movie: $movieId")
                                        onMovieSelected(movieId)
                                    } else {
                                        android.util.Log.e("GlobeScreen", "Movie ID is empty or blank for movie: ${movie.title}")
                                    }
                                } catch (e: Exception) {
                                    android.util.Log.e("GlobeScreen", "Error navigating to movie: ${e.message}", e)
                                    e.printStackTrace()
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MovieRow(
    movie: Movie,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.1f)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Poster
            AsyncImage(
                model = movie.posterUrl,
                contentDescription = movie.title,
                modifier = Modifier
                    .width(60.dp)
                    .height(90.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
            
            // Info
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = movie.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 2
                )
                
                movie.releaseDate?.let {
                    Text(
                        text = it,
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (movie.genre.isNotEmpty()) {
                        Text(
                            text = movie.genre.take(2).joinToString(", "),
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.6f)
                        )
                    }
                    
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "⭐",
                            fontSize = 12.sp
                        )
                        Text(
                            text = String.format("%.1f", movie.rating),
                            fontSize = 12.sp,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

