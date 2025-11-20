package tn.esprit.MOVIQ.Views.Community

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import tn.esprit.MOVIQ.ModelViews.Community.QuoteDetectorViewModel
import tn.esprit.MOVIQ.services.SceneQuoteResult
import tn.esprit.MOVIQ.ui.theme.MoviqColors
import tn.esprit.MOVIQ.Views.Community.Components.VideoPlayer
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.util.Log
import android.webkit.ConsoleMessage
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuoteDetectorScreen(
    navController: NavController,
    viewModel: QuoteDetectorViewModel = viewModel()
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Quote Finder", color = Color.White)
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        },
        containerColor = Color.Transparent
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MoviqColors.backgroundGradient)
                .padding(paddingValues)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                SearchField(
                    query = viewModel.query,
                    onQueryChange = { viewModel.updateQuery(it) },
                    onSearch = { viewModel.search() }
                )

                Spacer(modifier = Modifier.height(16.dp))

                when {
                    viewModel.isLoading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = MoviqColors.PurpleGradientStart)
                        }
                    }

                    viewModel.errorMessage != null -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = viewModel.errorMessage ?: "Error",
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(onClick = { viewModel.search() }) {
                                    Text("Retry")
                                }
                            }
                        }
                    }

                    viewModel.results.isEmpty() -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Search for a quote from a scene.",
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 16.sp
                            )
                        }
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            contentPadding = PaddingValues(bottom = 80.dp)
                        ) {
                            items(viewModel.results) { quote ->
                                QuoteCard(quote = quote)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit
) {
    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp),
        placeholder = {
            Text(
                text = "Search for a movie quote...",
                color = Color.White.copy(alpha = 0.4f)
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search",
                tint = Color.White.copy(alpha = 0.6f)
            )
        },
        singleLine = true,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MoviqColors.CardBackground.copy(alpha = 0.3f),
            unfocusedContainerColor = MoviqColors.CardBackground.copy(alpha = 0.3f),
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            cursorColor = MoviqColors.PurpleGradientStart
        ),
        trailingIcon = {
            IconButton(onClick = onSearch) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search action",
                    tint = Color.White
                )
            }
        }
    )
}

/**
 * Checks if a URL is a direct video file URL that ExoPlayer can handle
 * Returns false if it's an embed URL (YouTube, HTML page, etc.) that needs WebView
 */
private fun isDirectVideoUrl(url: String): Boolean {
    if (url.isBlank()) return false
    
    val lowerUrl = url.lowercase().trim()
    
    // Exclude YouTube URLs first
    if (lowerUrl.contains("youtube.com", ignoreCase = true) ||
        lowerUrl.contains("youtu.be", ignoreCase = true)) {
        return false
    }
    
    // Check if URL contains a direct video file extension
    // Common video extensions
    val videoExtensions = listOf(
        ".mp4", ".webm", ".m3u8", ".mkv", ".avi", ".mov", 
        ".flv", ".3gp", ".m4v", ".ts", ".f4v"
    )
    
    // Remove query parameters and fragments for checking
    val urlPath = lowerUrl.split("?")[0].split("#")[0]
    
    // Check if the URL path contains a video extension
    return videoExtensions.any { extension ->
        urlPath.contains(extension, ignoreCase = true)
    }
}

/**
 * Extracts direct video URL from Yarn.co embed URLs
 * Yarn embed: https://yarn.co/yarn-clip/[clip-id]/embed
 * Direct video: https://y.yarn.co/[clip-id].mp4
 */
private fun extractYarnDirectVideoUrl(url: String): String? {
    return try {
        if (url.contains("yarn.co/yarn-clip/")) {
            // Extract clip ID from embed URL
            val clipId = url.substringAfter("yarn-clip/")
                .substringBefore("/embed")
                .substringBefore("?")
                .trim()
            
            if (clipId.isNotEmpty()) {
                val directUrl = "https://y.yarn.co/$clipId.mp4"
                Log.d("QuoteDetector", "Extracted Yarn direct video URL: $directUrl from embed: $url")
                return directUrl
            }
        }
        null
    } catch (e: Exception) {
        Log.e("QuoteDetector", "Error extracting Yarn video URL: ${e.message}")
        null
    }
}

/**
 * Converts YouTube URLs to embed format for WebView
 */
private fun convertToEmbedUrl(url: String): String {
    return when {
        url.contains("youtube.com/watch?v=") -> {
            val videoId = url.substringAfter("v=").substringBefore("&")
            "https://www.youtube.com/embed/$videoId"
        }
        url.contains("youtu.be/") -> {
            val videoId = url.substringAfter("youtu.be/").substringBefore("?")
            "https://www.youtube.com/embed/$videoId"
        }
        url.contains("youtube.com/embed/") -> url
        else -> url
    }
}

@Composable
private fun QuoteCard(
    quote: SceneQuoteResult
) {
    val context = LocalContext.current
    
    // Try to extract direct video URL from Yarn embeds
    val directVideoUrl = remember(quote.videoUrl) {
        extractYarnDirectVideoUrl(quote.videoUrl) ?: quote.videoUrl
    }
    
    // Force recomputation by using the videoUrl as key
    val isDirectVideo = remember(quote.videoUrl) { 
        // Check if original URL is direct, or if we extracted a direct URL from Yarn
        val result = isDirectVideoUrl(quote.videoUrl) || 
                     (quote.videoUrl.contains("yarn.co") && directVideoUrl != quote.videoUrl)
        Log.d("QuoteDetector", "=== URL Detection ===")
        Log.d("QuoteDetector", "Original URL: ${quote.videoUrl}")
        Log.d("QuoteDetector", "Direct Video URL: $directVideoUrl")
        Log.d("QuoteDetector", "Is Direct Video: $result")
        Log.d("QuoteDetector", "===================")
        result
    }
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = MoviqColors.CardBackground.copy(alpha = 0.9f),
                shape = RoundedCornerShape(24.dp)
            )
            .padding(16.dp)
    ) {
        // Use ExoPlayer for direct video files, WebView for embed URLs (YouTube, etc.)
        if (isDirectVideo) {
            // Use ExoPlayer for direct video URLs (including extracted Yarn URLs)
            VideoPlayer(
                videoUrl = directVideoUrl,
                height = 250.dp,
                autoPlay = false
            )
        } else {
            // Use WebView for embed URLs
            val embedUrl = remember(quote.videoUrl) { 
                convertToEmbedUrl(quote.videoUrl)
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .background(
                        Color.Black.copy(alpha = 0.3f),
                        shape = RoundedCornerShape(12.dp)
                    )
            ) {
                AndroidView(
                    factory = { ctx ->
                        WebView(ctx).apply {
                            // Enable hardware acceleration
                            setLayerType(WebView.LAYER_TYPE_HARDWARE, null)
                            
                            settings.apply {
                                javaScriptEnabled = true
                                domStorageEnabled = true
                                mediaPlaybackRequiresUserGesture = false
                                loadsImagesAutomatically = true
                                mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                                useWideViewPort = true
                                loadWithOverviewMode = false // Don't zoom out, keep normal scale
                                builtInZoomControls = false
                                displayZoomControls = false
                                setSupportZoom(false)
                                cacheMode = WebSettings.LOAD_DEFAULT
                                
                                // Set user agent to ensure proper rendering
                                userAgentString = settings.userAgentString
                                
                                // Allow file access for embeds
                                allowFileAccess = true
                                allowContentAccess = true
                            }
                            
                            webViewClient = object : WebViewClient() {
                                override fun shouldOverrideUrlLoading(
                                    view: WebView?,
                                    request: WebResourceRequest?
                                ): Boolean {
                                    return false // Let WebView handle the URL
                                }
                                
                                override fun onPageFinished(view: WebView?, url: String?) {
                                    super.onPageFinished(view, url)
                                    Log.d("QuoteDetector", "WebView page finished: $url")
                                    
                                    // Inject JavaScript to enable autoplay and ensure video is visible
                                    view?.evaluateJavascript("""
                                        (function() {
                                            // Try to find and play video elements
                                            var videos = document.getElementsByTagName('video');
                                            for (var i = 0; i < videos.length; i++) {
                                                videos[i].play().catch(function(e) {
                                                    console.log('Autoplay prevented:', e);
                                                });
                                            }
                                            
                                            // Try to find iframes and enable autoplay
                                            var iframes = document.getElementsByTagName('iframe');
                                            for (var i = 0; i < iframes.length; i++) {
                                                iframes[i].setAttribute('allow', 'autoplay; fullscreen');
                                            }
                                            
                                            // Force video containers to be visible
                                            var containers = document.querySelectorAll('[class*="video"], [class*="player"], [id*="video"], [id*="player"]');
                                            for (var i = 0; i < containers.length; i++) {
                                                containers[i].style.display = 'block';
                                                containers[i].style.visibility = 'visible';
                                            }
                                        })();
                                    """.trimIndent(), null)
                                }
                                
                                override fun onReceivedError(
                                    view: WebView?,
                                    request: WebResourceRequest?,
                                    error: WebResourceError?
                                ) {
                                    super.onReceivedError(view, request, error)
                                    // Only log non-critical errors (like failed resource loads)
                                    if (error?.errorCode != -1) {
                                        Log.e("QuoteDetector", "WebView error: ${error?.description} for ${request?.url}")
                                    }
                                }
                            }
                            
                            webChromeClient = object : WebChromeClient() {
                                override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean {
                                    Log.d("QuoteDetector", "WebView console: ${consoleMessage?.message()}")
                                    return true
                                }
                                
                                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                    super.onProgressChanged(view, newProgress)
                                    if (newProgress == 100) {
                                        Log.d("QuoteDetector", "WebView loaded 100%")
                                    }
                                }
                            }
                            
                            setBackgroundColor(0x00000000)
                            
                            // Check if URL is HTML content or a URL
                            if (embedUrl.trimStart().startsWith("<", ignoreCase = true)) {
                                // It's HTML content
                                loadDataWithBaseURL(null, embedUrl, "text/html", "UTF-8", null)
                                Log.d("QuoteDetector", "Loading HTML content in WebView")
                            } else {
                                // It's a URL - enable autoplay for Yarn embeds
                                val urlToLoad = if (embedUrl.contains("yarn.co")) {
                                    // Replace autoplay=false with autoplay=true, or add it if not present
                                    if (embedUrl.contains("autoplay=false")) {
                                        embedUrl.replace("autoplay=false", "autoplay=true")
                                    } else if (!embedUrl.contains("autoplay=")) {
                                        val separator = if (embedUrl.contains("?")) "&" else "?"
                                        "$embedUrl${separator}autoplay=true"
                                    } else {
                                        embedUrl
                                    }
                                } else {
                                    embedUrl
                                }
                                loadUrl(urlToLoad)
                                Log.d("QuoteDetector", "Loading URL in WebView: $urlToLoad")
                            }
                        }
                    },
                    update = { view ->
                        val currentUrl = view.url ?: ""
                        if (!embedUrl.trimStart().startsWith("<", ignoreCase = true)) {
                            val urlToLoad = if (embedUrl.contains("yarn.co")) {
                                // Replace autoplay=false with autoplay=true, or add it if not present
                                if (embedUrl.contains("autoplay=false")) {
                                    embedUrl.replace("autoplay=false", "autoplay=true")
                                } else if (!embedUrl.contains("autoplay=")) {
                                    val separator = if (embedUrl.contains("?")) "&" else "?"
                                    "$embedUrl${separator}autoplay=true"
                                } else {
                                    embedUrl
                                }
                            } else {
                                embedUrl
                            }
                            
                            if (currentUrl != urlToLoad) {
                                Log.d("QuoteDetector", "Updating WebView URL: $urlToLoad (current: $currentUrl)")
                                view.loadUrl(urlToLoad)
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = quote.title,
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold
        )

        if (quote.timestamp.isNotEmpty()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = quote.timestamp,
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 12.sp
            )
        }
    }
}
