package tn.esprit.MOVIQ.Views.Community

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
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
import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaRecorder
import android.util.Log
import android.webkit.ConsoleMessage
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.with
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuoteDetectorScreen(
    navController: NavController,
    viewModel: QuoteDetectorViewModel = viewModel()
) {
    val context = LocalContext.current
    var isRecording by remember { mutableStateOf(false) }
    var recorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var audioFile by remember { mutableStateOf<File?>(null) }

    fun toggleRecording() {
        if (!isRecording) {
            try {
                val outputFile = File(context.cacheDir, "quote_input_${'$'}{System.currentTimeMillis()}.m4a")
                val newRecorder = MediaRecorder().apply {
                    setAudioSource(MediaRecorder.AudioSource.MIC)
                    setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                    setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                    setAudioSamplingRate(44100)
                    setAudioEncodingBitRate(128000)
                    setOutputFile(outputFile.absolutePath)
                    prepare()
                    start()
                }
                recorder = newRecorder
                audioFile = outputFile
                isRecording = true
            } catch (e: Exception) {
                Log.e("QuoteDetector", "Error starting recording: ${'$'}{e.message}")
                Toast.makeText(context, "Unable to start recording", Toast.LENGTH_SHORT).show()
                try {
                    recorder?.release()
                } catch (_: Exception) { }
                recorder = null
                isRecording = false
            }
        } else {
            try {
                recorder?.apply {
                    stop()
                    release()
                }
            } catch (e: Exception) {
                Log.e("QuoteDetector", "Error stopping recording: ${'$'}{e.message}")
            } finally {
                recorder = null
                isRecording = false
            }

            val file = audioFile
            if (file != null && file.exists()) {
                viewModel.searchWithAudio(file)
            } else {
                Toast.makeText(context, "No audio captured", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            toggleRecording()
        } else {
            Toast.makeText(context, "Microphone permission is required to record audio", Toast.LENGTH_SHORT).show()
        }
    }

    fun handleMicClick() {
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        if (hasPermission) {
            toggleRecording()
        } else {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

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
                    onSearch = { viewModel.search() },
                    onMicClick = { handleMicClick() },
                    isRecording = isRecording
                )
                if (isRecording) {
                    Spacer(modifier = Modifier.height(8.dp))
                    RecordingIndicator()
                }

                Spacer(modifier = Modifier.height(16.dp))

                when {
                    viewModel.isLoading -> {
                        QuoteLoadingView()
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
                        val primary = viewModel.results.firstOrNull()
                        val others = if (viewModel.results.size > 1) viewModel.results.drop(1) else emptyList()

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            contentPadding = PaddingValues(bottom = 80.dp)
                        ) {
                            primary?.let { winner ->
                                item {
                                    QuoteCard(quote = winner, autoPlay = true)
                                }

                                if (others.isNotEmpty()) {
                                    item {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = "This quote was also found in…",
                                            color = Color.White.copy(alpha = 0.8f),
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier.padding(horizontal = 4.dp)
                                        )
                                    }

                                    items(others) { quote ->
                                        QuoteCard(quote = quote, autoPlay = false)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecordingIndicator() {
    val transition = rememberInfiniteTransition(label = "recording")
    val bar1 by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = androidx.compose.animation.core.tween(durationMillis = 500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bar1"
    )
    val bar2 by transition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = androidx.compose.animation.core.tween(durationMillis = 650, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bar2"
    )
    val bar3 by transition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = androidx.compose.animation.core.tween(durationMillis = 800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bar3"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = MoviqColors.CardBackground.copy(alpha = 0.8f),
                shape = RoundedCornerShape(20.dp)
            )
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFEF4444))
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Recording…",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            listOf(bar1, bar2, bar3).forEach { value ->
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height((10 + 14 * value).dp)
                        .clip(RoundedCornerShape(50))
                        .background(MoviqColors.PurpleGradientStart)
                )
            }
        }
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
private fun QuoteLoadingView() {
    val transition = rememberInfiniteTransition(label = "loading")
    
    // Rotating circle animation
    val rotationAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = androidx.compose.animation.core.tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )
    
    // Text and progress state
    var currentTextIndex by remember { mutableStateOf(0) }
    var progress by remember { mutableStateOf(0f) }
    
    val loadingTexts = listOf(
        "Analyzing cinematic dialogues...",
        "Scanning movie databases...",
        "Matching iconic quotes...",
        "Exploring scene contexts...",
        "Processing audio patterns...",
        "Searching through classics...",
        "Finding the perfect match..."
    )
    
    // Timer effect for text changes
    androidx.compose.runtime.LaunchedEffect(Unit) {
        // Initial progress
        kotlinx.coroutines.delay(100)
        progress = 0.15f
        
        while (true) {
            kotlinx.coroutines.delay(3000) // 3 seconds between changes
            currentTextIndex = (currentTextIndex + 1) % loadingTexts.size
            val progressIncrement = 1.0f / loadingTexts.size
            progress = (progress + progressIncrement).coerceAtMost(0.95f)
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(32.dp),
            modifier = Modifier.padding(horizontal = 40.dp)
        ) {
            // Circular Loading Animation with Icon Inside
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(100.dp)
            ) {
                // Background circle
                androidx.compose.foundation.Canvas(
                    modifier = Modifier.size(100.dp)
                ) {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.2f),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4.dp.toPx())
                    )
                }
                
                // Animated arc
                androidx.compose.foundation.Canvas(
                    modifier = Modifier
                        .size(100.dp)
                        .graphicsLayer { rotationZ = rotationAngle }
                ) {
                    drawArc(
                        brush = androidx.compose.ui.graphics.Brush.linearGradient(
                            colors = listOf(
                                MoviqColors.PurpleGradientStart,
                                MoviqColors.PurpleGradientEnd
                            )
                        ),
                        startAngle = 0f,
                        sweepAngle = 252f, // 70% of circle
                        useCenter = false,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(
                            width = 4.dp.toPx(),
                            cap = androidx.compose.ui.graphics.StrokeCap.Round
                        )
                    )
                }
                
                // Cinema/Movie icon in the center
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Filled.Movie,
                    contentDescription = "Loading",
                    tint = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier.size(40.dp)
                )
            }
            
            // Dynamic text
            androidx.compose.animation.AnimatedContent(
                targetState = loadingTexts[currentTextIndex],
                transitionSpec = {
                    androidx.compose.animation.fadeIn(
                        animationSpec = androidx.compose.animation.core.tween(500)
                    ) with androidx.compose.animation.fadeOut(
                        animationSpec = androidx.compose.animation.core.tween(500)
                    )
                },
                label = "textAnimation"
            ) { text ->
                Text(
                    text = text,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.height(40.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
            
            // Progress bar
            Box(
                modifier = Modifier
                    .width(280.dp)
                    .height(8.dp)
            ) {
                // Background
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White.copy(alpha = 0.2f))
                )
                
                // Progress fill with animation
                androidx.compose.animation.AnimatedContent(
                    targetState = progress,
                    transitionSpec = {
                        androidx.compose.animation.fadeIn() with androidx.compose.animation.fadeOut()
                    },
                    label = "progressAnimation"
                ) { targetProgress ->
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(targetProgress)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                                    colors = listOf(
                                        MoviqColors.PurpleGradientStart,
                                        MoviqColors.PurpleGradientEnd
                                    )
                                )
                            )
                    )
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
    onSearch: () -> Unit,
    onMicClick: () -> Unit,
    isRecording: Boolean
) {
    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp),
        shape = RoundedCornerShape(24.dp),
        placeholder = {
            Text(
                text = "Type a movie quote or use voice search...",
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
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onSearch) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search action",
                        tint = Color.White
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                IconButton(onClick = onMicClick) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = "Voice search",
                        tint = if (isRecording) MoviqColors.PurpleGradientStart else Color.White
                    )
                }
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
    quote: SceneQuoteResult,
    autoPlay: Boolean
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
        val videoHeight = if (quote.isWinner) 250.dp else 190.dp

        // Use ExoPlayer for direct video files, WebView for embed URLs (YouTube, etc.)
        if (isDirectVideo) {
            // Use ExoPlayer for direct video URLs (including extracted Yarn URLs)
            VideoPlayer(
                videoUrl = directVideoUrl,
                height = videoHeight,
                autoPlay = autoPlay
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

                                    if (autoPlay) {
                                        // Inject JavaScript to enable autoplay and ensure video is visible
                                        view?.evaluateJavascript("""
                                            (function() {
                                                var videos = document.getElementsByTagName('video');
                                                for (var i = 0; i < videos.length; i++) {
                                                    videos[i].play().catch(function(e) {
                                                        console.log('Autoplay prevented:', e);
                                                    });
                                                }
                                                var iframes = document.getElementsByTagName('iframe');
                                                for (var i = 0; i < iframes.length; i++) {
                                                    iframes[i].setAttribute('allow', 'autoplay; fullscreen');
                                                }
                                                var containers = document.querySelectorAll('[class*="video"], [class*="player"], [id*="video"], [id*="player"]');
                                                for (var i = 0; i < containers.length; i++) {
                                                    containers[i].style.display = 'block';
                                                    containers[i].style.visibility = 'visible';
                                                }
                                            })();
                                        """.trimIndent(), null)
                                    }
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
                                // It's a URL - toggle autoplay for Yarn embeds only when requested
                                val urlToLoad = if (embedUrl.contains("yarn.co") && autoPlay) {
                                    if (embedUrl.contains("autoplay=false")) {
                                        embedUrl.replace("autoplay=false", "autoplay=true")
                                    } else if (!embedUrl.contains("autoplay=")) {
                                        val separator = if (embedUrl.contains("?")) "&" else "?"
                                        "$embedUrl${separator}autoplay=true"
                                    } else {
                                        embedUrl
                                    }
                                } else if (embedUrl.contains("yarn.co") && !autoPlay) {
                                    if (embedUrl.contains("autoplay=true")) {
                                        embedUrl.replace("autoplay=true", "autoplay=false")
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
                            val urlToLoad = if (embedUrl.contains("yarn.co") && autoPlay) {
                                if (embedUrl.contains("autoplay=false")) {
                                    embedUrl.replace("autoplay=false", "autoplay=true")
                                } else if (!embedUrl.contains("autoplay=")) {
                                    val separator = if (embedUrl.contains("?")) "&" else "?"
                                    "$embedUrl${separator}autoplay=true"
                                } else {
                                    embedUrl
                                }
                            } else if (embedUrl.contains("yarn.co") && !autoPlay) {
                                if (embedUrl.contains("autoplay=true")) {
                                    embedUrl.replace("autoplay=true", "autoplay=false")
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

        if (quote.confidence > 0) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "AI Confidence: ${quote.confidence.toInt()}%",
                color = Color(0xFF22C55E),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }

        if (!quote.reasoning.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = quote.reasoning ?: "",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 14.sp
            )
        }
    }
}

@Composable
private fun SecondaryQuoteCard(
    quote: SceneQuoteResult
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = MoviqColors.CardBackground.copy(alpha = 0.9f),
                shape = RoundedCornerShape(20.dp)
            )
            .padding(12.dp)
    ) {
        if (!quote.thumbnailUrl.isNullOrBlank()) {
            AsyncImage(
                model = quote.thumbnailUrl,
                contentDescription = quote.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(140.dp)
                    .height(90.dp)
                    .clip(RoundedCornerShape(16.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = quote.title,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2
            )

            Spacer(modifier = Modifier.height(4.dp))

            if (quote.timestamp.isNotEmpty()) {
                Text(
                    text = quote.timestamp,
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 12.sp
                )
            }

            if (quote.confidence > 0) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "AI Confidence: ${quote.confidence.toInt()}%",
                    color = Color(0xFFFACC15),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
