package tn.esprit.MOVIQ.Views.CineEar

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay
import tn.esprit.MOVIQ.Models.AudioAnalysisResult
import tn.esprit.MOVIQ.ViewModel.CineEarUiState
import tn.esprit.MOVIQ.ViewModel.CineEarViewModel
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CineEarScreen(
    viewModel: CineEarViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val audioPower by viewModel.audioPower.collectAsState()
    val context = LocalContext.current
    
    // Permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            val file = File(context.cacheDir, "recording.m4a")
            viewModel.startRecording(file)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Animated Gradient Background
        AnimatedGradientBackground()
        
        Scaffold(
            topBar = {
                UltraAttractiveTopBar(
                    onNavigateBack = onNavigateBack
                )
            },
            containerColor = Color.Transparent
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                when (val state = uiState) {
                    is CineEarUiState.Success -> {
                        AnalysisResultView(
                            result = state.result,
                            onReset = { viewModel.reset() }
                        )
                    }
                    else -> {
                        ListeningView(
                            isRecording = state is CineEarUiState.Recording,
                            isAnalyzing = state is CineEarUiState.Analyzing,
                            audioPower = audioPower,
                            onToggleRecording = {
                                if (state is CineEarUiState.Recording) {
                                    viewModel.stopRecording()
                                } else {
                                    val permission = android.content.pm.PackageManager.PERMISSION_GRANTED
                                    val hasPermission = android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.M ||
                                        context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == permission
                                    
                                    if (hasPermission) {
                                        val file = File(context.cacheDir, "recording.m4a")
                                        viewModel.startRecording(file)
                                    } else {
                                        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                }
                            }
                        )
                    }
                }
                
                if (uiState is CineEarUiState.Error) {
                    val errorMsg = (uiState as CineEarUiState.Error).message
                    Snackbar(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(16.dp),
                        containerColor = Color.Red
                    ) {
                        Text(errorMsg, color = Color.White)
                    }
                }
            }
        }
    }
}

// MARK: - Animated Gradient Background
@Composable
fun AnimatedGradientBackground() {
    var gradientOffset by remember { mutableStateOf(0f) }
    
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(50)
            gradientOffset = (gradientOffset + 2f) % 360f
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF1A1A2E),
                        Color(0xFF16213E),
                        Color(0xFF0F3460),
                        Color(0xFF1A1A2E)
                    ),
                    center = androidx.compose.ui.geometry.Offset(
                        x = 0.5f + 0.3f * cos(Math.toRadians(gradientOffset.toDouble())).toFloat(),
                        y = 0.5f + 0.3f * sin(Math.toRadians(gradientOffset.toDouble())).toFloat()
                    )
                )
            )
    ) {
        // Overlay gradient
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF9C27B0).copy(alpha = 0.2f),
                            Color(0xFF2196F3).copy(alpha = 0.15f),
                            Color(0xFF9C27B0).copy(alpha = 0.2f)
                        ),
                        start = androidx.compose.ui.geometry.Offset(
                            x = 0.5f + 0.5f * cos(Math.toRadians(gradientOffset.toDouble())).toFloat(),
                            y = 0.5f + 0.5f * sin(Math.toRadians(gradientOffset.toDouble())).toFloat()
                        ),
                        end = androidx.compose.ui.geometry.Offset(
                            x = 0.5f - 0.5f * cos(Math.toRadians(gradientOffset.toDouble())).toFloat(),
                            y = 0.5f - 0.5f * sin(Math.toRadians(gradientOffset.toDouble())).toFloat()
                        )
                    )
                )
        )
    }
}

// MARK: - Ultra Attractive Top Bar
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UltraAttractiveTopBar(onNavigateBack: () -> Unit) {
    var rotation by remember { mutableStateOf(0f) }
    
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(50)
            rotation = (rotation + 2f) % 360f
        }
    }
    
    TopAppBar(
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Mic,
                    contentDescription = null,
                    tint = Color(0xFF9C27B0),
                    modifier = Modifier
                        .size(24.dp)
                        .graphicsLayer {
                            rotationZ = rotation
                        }
                )
                Text(
                    "CineEar",
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 24.sp
                )
            }
        },
        navigationIcon = {
            IconButton(onClick = onNavigateBack) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            titleContentColor = Color.White,
            navigationIconContentColor = Color.White
        )
    )
}

// MARK: - Listening View
@Composable
fun ListeningView(
    isRecording: Boolean,
    isAnalyzing: Boolean,
    audioPower: Float,
    onToggleRecording: () -> Unit
) {
    var pulseScale by remember { mutableStateOf(1f) }
    var glowIntensity by remember { mutableStateOf(0.5f) }
    
    LaunchedEffect(isRecording) {
        if (isRecording) {
            while (true) {
                kotlinx.coroutines.delay(50)
                pulseScale = 1f + (audioPower * 0.3f)
                glowIntensity = 0.5f + (audioPower * 0.5f)
            }
        }
    }
    
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Title with gradient effect
        Text(
            text = when {
                isAnalyzing -> "Analyse en cours..."
                isRecording -> "Écoute..."
                else -> "Touchez pour écouter"
            },
            fontSize = 28.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
            modifier = Modifier
                .shadow(8.dp, shape = RoundedCornerShape(4.dp), spotColor = Color(0xFF9C27B0).copy(alpha = 0.5f))
                .scale(if (isRecording) 1.05f else 1f)
        )
        
        Spacer(modifier = Modifier.height(50.dp))
        
        // Ultra Attractive Audio Visualizer
        if (isRecording) {
            AdvancedAudioVisualizer(audioPower = audioPower)
            Spacer(modifier = Modifier.height(40.dp))
        }
        
        // Recording Button with 3D Effect
        Box(contentAlignment = Alignment.Center) {
            // Multiple pulse rings
            if (isRecording) {
                repeat(3) { index ->
                    val scale = remember { Animatable(1f) }
                    LaunchedEffect(Unit) {
                        while (true) {
                            scale.animateTo(
                                targetValue = 1.3f,
                                animationSpec = tween(
                                    durationMillis = 1500,
                                    delayMillis = index * 200
                                )
                            )
                            scale.animateTo(
                                targetValue = 1f,
                                animationSpec = tween(durationMillis = 0)
                            )
                        }
                    }
                    
                    Box(
                        modifier = Modifier
                            .size((200 + index * 30).dp)
                            .scale(scale.value)
                            .zIndex((3 - index).toFloat())
                            .background(Color.Transparent, shape = CircleShape)
                            .border(
                                width = 2.dp,
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFF9C27B0).copy(alpha = 0.6f - index * 0.2f),
                                        Color(0xFF2196F3).copy(alpha = 0.6f - index * 0.2f)
                                    )
                                ),
                                shape = CircleShape
                            )
                    )
                }
            }
            
            // Glow effect
            if (isRecording) {
                Box(
                    modifier = Modifier
                        .size(300.dp)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFF9C27B0).copy(alpha = glowIntensity * 0.6f),
                                    Color(0xFF2196F3).copy(alpha = glowIntensity * 0.4f),
                                    Color.Transparent
                                )
                            ),
                            shape = CircleShape
                        )
                        .zIndex(0f)
                )
            }
            
            // Main Button
            Button(
                onClick = onToggleRecording,
                enabled = !isAnalyzing,
                modifier = Modifier
                    .size(140.dp)
                    .scale(if (isRecording) 1.1f else 1f)
                    .shadow(
                        elevation = 30.dp,
                        shape = CircleShape,
                        spotColor = Color(0xFF9C27B0).copy(alpha = 0.8f)
                    )
                    .shadow(
                        elevation = 20.dp,
                        shape = CircleShape,
                        spotColor = Color(0xFF2196F3).copy(alpha = 0.6f)
                    )
                    .zIndex(10f),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent
                ),
                contentPadding = PaddingValues(0.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF9C27B0),
                                    Color(0xFF2196F3)
                                )
                            ),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    // Inner glow
                    Box(
                        modifier = Modifier
                            .fillMaxSize(0.8f)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.3f),
                                        Color.Transparent
                                    )
                                ),
                                shape = CircleShape
                            )
                    )
                    
                    Icon(
                        imageVector = if (isRecording) Icons.Default.Stop else Icons.Default.Mic,
                        contentDescription = if (isRecording) "Stop" else "Record",
                        tint = Color.White,
                        modifier = Modifier.size(50.dp)
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(40.dp))
        
        // Analyzing indicator
        if (isAnalyzing) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier
                        .size(48.dp)
                        .shadow(8.dp, shape = CircleShape, spotColor = Color(0xFF9C27B0).copy(alpha = 0.5f))
                )
                Text(
                    "Analyse en cours...",
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.7f)
                )
            }
        }
    }
}

// MARK: - Advanced Audio Visualizer
@Composable
fun AdvancedAudioVisualizer(audioPower: Float) {
    val barCount = 30
    var animationPhase by remember { mutableStateOf(0f) }
    
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(80)
            animationPhase += 0.15f
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFF9C27B0).copy(alpha = 0.2f),
                        Color(0xFF2196F3).copy(alpha = 0.2f)
                    )
                ),
                shape = RoundedCornerShape(20.dp)
            )
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(barCount) { index ->
                val phase = index * 0.25f + animationPhase
                val variation = (sin(phase * 2).toFloat() * 0.4f + 0.6f)
                
                val targetHeight = if (audioPower > 0) {
                    val baseHeight = 15f
                    val maxHeight = 120f
                    val height = baseHeight + (maxHeight - baseHeight) * audioPower * variation
                    height.coerceIn(baseHeight, maxHeight)
                } else {
                    val idleVariation = (sin(phase * 1.5).toFloat() * 0.3f + 0.7f)
                    15f * idleVariation
                }
                
                val animatedHeight by animateFloatAsState(
                    targetValue = targetHeight,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    ),
                    label = "bar_$index"
                )
                
                val glowIntensity = (audioPower * 1.5f).coerceIn(0f, 1f)
                
                Box(
                    modifier = Modifier
                        .width(6.dp)
                        .height(animatedHeight.dp)
                        .shadow(
                            elevation = 8.dp,
                            shape = RoundedCornerShape(3.dp),
                            spotColor = Color(0xFF9C27B0).copy(alpha = 0.8f * glowIntensity)
                        )
                        .shadow(
                            elevation = 4.dp,
                            shape = RoundedCornerShape(3.dp),
                            spotColor = Color(0xFF2196F3).copy(alpha = 0.6f * glowIntensity)
                        )
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF9C27B0).copy(alpha = 0.9f),
                                    Color(0xFF2196F3).copy(alpha = 0.9f),
                                    Color(0xFF9C27B0).copy(alpha = 0.9f)
                                )
                            ),
                            shape = RoundedCornerShape(3.dp)
                        )
                )
                
                Spacer(modifier = Modifier.width(6.dp))
            }
        }
    }
}

// MARK: - Analysis Result View
@Composable
fun AnalysisResultView(
    result: AudioAnalysisResult,
    onReset: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Transcription Card with Glassmorphism
        result.transcription?.takeIf { it.isNotEmpty() }?.let { transcription ->
            GlassCard {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(15.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = null,
                            tint = Color(0xFF9C27B0),
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            "Transcription",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    
                    Text(
                        text = transcription,
                        fontSize = 16.sp,
                        color = Color.White.copy(alpha = 0.9f),
                        lineHeight = 24.sp
                    )
                }
            }
        }
        
        // Main Result Card with 3D Effect
        GlassCard {
            Column(
                modifier = Modifier.padding(25.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Text(
                    text = if (result.type == "unknown") "Mystère..." else (result.title ?: "Inconnu"),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.shadow(
                        elevation = 10.dp,
                        shape = RoundedCornerShape(4.dp),
                        spotColor = Color(0xFF9C27B0).copy(alpha = 0.5f)
                    )
                )
                
                result.year?.let {
                    Text(
                        text = it.toString(),
                        fontSize = 18.sp,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }
                
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    result.sceneType?.let { GlowingTag(text = it, color = Color(0xFF9C27B0)) }
                    result.audioSignature?.dominantEmotion?.let { GlowingTag(text = it, color = Color(0xFFFF9800)) }
                }
            }
        }
        
        // Psycho-Narrative Card
        result.psychologicalImpact?.let {
            GlassCard {
                Text(
                    text = it,
                    fontSize = 16.sp,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                    color = Color.White.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center,
                    lineHeight = 24.sp,
                    modifier = Modifier.padding(20.dp)
                )
            }
        }
        
        // Recommendations
        result.recommendations?.let { recs ->
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(15.dp)
            ) {
                Text(
                    text = "Recommandations",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                
                recs.similar.forEachIndexed { index, movie ->
                    GlassCard {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(15.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(
                                        brush = Brush.linearGradient(
                                            colors = listOf(
                                                Color(0xFF9C27B0).copy(alpha = 0.6f),
                                                Color(0xFF2196F3).copy(alpha = 0.6f)
                                            )
                                        ),
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Movie,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            
                            Text(
                                text = movie,
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.weight(1f)
                            )
                            
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            }
        }
        
        // Reset Button
        Button(
            onClick = onReset,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .shadow(
                    elevation = 15.dp,
                    shape = RoundedCornerShape(16.dp),
                    spotColor = Color(0xFF9C27B0).copy(alpha = 0.5f)
                ),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent
            ),
            shape = RoundedCornerShape(16.dp),
            contentPadding = PaddingValues(0.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFF9C27B0),
                                Color(0xFF2196F3)
                            )
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        "Nouvelle Écoute",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(20.dp))
    }
}

// MARK: - Glass Card Component
@Composable
fun GlassCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.15f),
                        Color.White.copy(alpha = 0.05f)
                    )
                ),
                shape = RoundedCornerShape(20.dp)
            )
            .shadow(
                elevation = 20.dp,
                shape = RoundedCornerShape(20.dp),
                spotColor = Color.Black.copy(alpha = 0.2f)
            ),
        content = content
    )
}

// MARK: - Glowing Tag
@Composable
fun GlowingTag(text: String, color: Color) {
    var glowIntensity by remember { mutableStateOf(0.5f) }
    
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(50)
            glowIntensity = if (glowIntensity < 1f) glowIntensity + 0.02f else 0.5f
        }
    }
    
    Text(
        text = text,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        color = color,
        modifier = Modifier
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        color.copy(alpha = 0.3f),
                        color.copy(alpha = 0.2f)
                    )
                ),
                shape = RoundedCornerShape(20.dp)
            )
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(20.dp),
                spotColor = color.copy(alpha = glowIntensity * 0.8f)
            )
            .padding(horizontal = 16.dp, vertical = 8.dp)
    )
}
