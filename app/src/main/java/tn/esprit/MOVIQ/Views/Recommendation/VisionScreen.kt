package tn.esprit.MOVIQ.Views.Recommendation

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import tn.esprit.MOVIQ.Models.Movie
import tn.esprit.MOVIQ.Models.FaceBounds
import tn.esprit.MOVIQ.ModelViews.Recommendation.VisionViewModel
import tn.esprit.MOVIQ.Views.VideoBackground
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.foundation.layout.absoluteOffset
import kotlin.math.roundToInt
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.drawscope.draw
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.Path
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.PI
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.clipRect


/* ---------------------------------------------------------- */
/*  VISION SCREEN – ULTRA ATTRACTIVE                          */
/* ---------------------------------------------------------- */

@Composable
fun VisionScreen(
    navController: NavController,
    viewModel: VisionViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val selectedImage by viewModel.selectedImage.collectAsState()
    val selectedAnalysisType by viewModel.analysisType.collectAsState()
    val suggestedMovies by viewModel.suggestedMovies.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val isLoadingMovies by viewModel.isLoadingMovies.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val infoMessage by viewModel.infoMessage.collectAsState()
    val confidence by viewModel.confidence.collectAsState()
    val mood by viewModel.mood.collectAsState()
    val analysisText by viewModel.analysisText.collectAsState()
    val detectedItems by viewModel.detectedItems.collectAsState()
    val showValidationPrompt by viewModel.showValidationPrompt.collectAsState()

    val context = LocalContext.current

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            try {
                val bitmap = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                    val source = android.graphics.ImageDecoder.createSource(context.contentResolver, it)
                    android.graphics.ImageDecoder.decodeBitmap(source)
                } else {
                    @Suppress("DEPRECATION")
                    android.provider.MediaStore.Images.Media.getBitmap(context.contentResolver, it)
                }
                viewModel.analyzeImage(bitmap)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // 🎥 Vidéo de fond
        val videoUri = Uri.parse("android.resource://tn.esprit.MOVIQ/raw/background_video")
        VideoBackground(videoUri)

        // Overlay dégradé cinéma
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xCC050218),
                            Color(0xAA050218),
                            Color(0x77000000)
                        )
                    )
                )
        )

        // Particules / aura de fond légère
        VisionBackgroundAura()

        // Contenu principal
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                VisionHeader(navController = navController)
            }

            item {
                val detectedSubjects by viewModel.detectedSubjects.collectAsState()
                val faceBounds by viewModel.faceBounds.collectAsState()
                ImageUploadSection(
                    selectedImage = selectedImage,
                    isScanning = isLoading,
                    detectedSubjects = detectedSubjects,
                    faceBounds = faceBounds,
                    analysisType = selectedAnalysisType,
                    onImageSelected = { galleryLauncher.launch("image/*") }
                )
            }

            item {
                AnalysisTypeSelector(
                    selectedType = selectedAnalysisType,
                    onTypeSelected = { viewModel.setAnalysisType(it) }
                )
            }

            item {
                AnalyzeButton(
                    enabled = !isLoading && selectedImage != null,
                    isLoading = isLoading,
                    onClick = {
                        selectedImage?.let { bitmap ->
                            viewModel.analyzeImage(bitmap)
                        }
                    }
                )
            }

            if (infoMessage != null) {
                item {
                    InfoBanner(
                        icon = Icons.Default.Info,
                        iconTint = Color(0xFF00BCD4),
                        backgroundColor = Color(0xFF00BCD4).copy(alpha = 0.12f),
                        text = infoMessage.orEmpty()
                    )
                }
            }

            if (errorMessage != null) {
                item {
                    InfoBanner(
                        icon = Icons.Default.Warning,
                        iconTint = Color(0xFFFF1744),
                        backgroundColor = Color(0xFFFF1744).copy(alpha = 0.12f),
                        text = errorMessage.orEmpty()
                    )
                }
            }

            if (confidence > 0) {
                item {
                    VisionAnalysisResults(
                        confidence = confidence,
                        mood = mood,
                        detectedItems = detectedItems,
                        analysisText = analysisText,
                        analysisType = selectedAnalysisType,
                        onValidateClick = { viewModel.showValidationPrompt() }
                    )
                }
            }

            if (isLoadingMovies) {
                item {
                    LoadingMovieSection()
                }
            } else if (suggestedMovies.isNotEmpty()) {
                item {
                    VisionResults(
                        movies = suggestedMovies,
                        navController = navController,
                        movieCount = suggestedMovies.size
                    )
                }
            } else if (!isLoadingMovies && confidence > 0 && selectedAnalysisType == "actor") {
                item {
                    EmptyActorState()
                }
            }
        }

        // Modal validation
        if (showValidationPrompt) {
            ValidationModal(
                actorName = detectedItems.firstOrNull() ?: "Actor",
                onConfirm = { actorName ->
                    val faceToken = java.util.UUID.randomUUID().toString()
                    viewModel.registerValidatedFaceToken(faceToken, actorName)
                },
                onCancel = {
                    viewModel.hideValidationPrompt()
                }
            )
        }
    }
}

/* ---------------------------------------------------------- */
/*  BACKGROUND AURA                                           */
/* ---------------------------------------------------------- */

@Composable
private fun VisionBackgroundAura() {
    val infiniteTransition = rememberInfiniteTransition(label = "aura")
    val offset by infiniteTransition.animateFloat(
        initialValue = -80f,
        targetValue = 80f,
        animationSpec = infiniteRepeatable(
            animation = tween(6000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "auraOffset"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 80.dp)
            .graphicsLayer {
                translationX = offset
            }
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0x4400BCD4),
                        Color.Transparent
                    )
                )
            )
    )
}

/* ---------------------------------------------------------- */
/*  HEADER                                                    */
/* ---------------------------------------------------------- */

@Composable
private fun VisionHeader(navController: NavController) {
    val infiniteTransition = rememberInfiniteTransition(label = "headerPulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            IconButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            Box(
                modifier = Modifier
                    .size(60.dp)
                    .graphicsLayer {
                        scaleX = pulse
                        scaleY = pulse
                    },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFF00BCD4).copy(alpha = 0.45f),
                                    Color.Transparent
                                )
                            ),
                            shape = CircleShape
                        )
                )
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .background(
                            Color(0xFF00BCD4).copy(alpha = 0.18f),
                            shape = CircleShape
                        )
                )
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(26.dp),
                    tint = Color(0xFF00E5FF)
                )
            }

            Spacer(modifier = Modifier.width(4.dp))

            Column {
                Text(
                    text = "MOVIQ Vision",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
                Text(
                    text = "AI-powered image understanding",
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Drop an image, let MOVIQ guess the mood, actors & movies and craft the perfect recommendations.",
            fontSize = 12.sp,
            color = Color.White.copy(alpha = 0.7f),
            modifier = Modifier.padding(start = 20.dp, top = 4.dp, end = 20.dp)
        )
    }
}

/* ---------------------------------------------------------- */
/*  IMAGE UPLOAD SECTION                                      */
/* ---------------------------------------------------------- */

@Composable
private fun ImageUploadSection(
    selectedImage: Bitmap?,
    isScanning: Boolean,
    detectedSubjects: List<tn.esprit.MOVIQ.ModelViews.Recommendation.FilmSubject>,
    faceBounds: FaceBounds?,
    analysisType: String,
    onImageSelected: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(bottom = 14.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(
                            Color(0xFF00BCD4).copy(alpha = 0.18f),
                            shape = CircleShape
                        )
                )
                Icon(
                    imageVector = Icons.Default.Collections,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = Color(0xFF00E5FF)
                )
            }

            Text(
                text = "Select an Image",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            if (selectedImage != null) {
                Spacer(modifier = Modifier.weight(1f))
                TextButton(
                    onClick = onImageSelected,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Change",
                        modifier = Modifier.size(16.dp),
                        tint = Color(0xFF00BCD4)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Change",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF00BCD4)
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Color.White.copy(alpha = 0.05f),
                    RoundedCornerShape(22.dp)
                )
                .border(
                    width = 1.2.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0x3300BCD4),
                            Color(0x336B4CE5)
                        )
                    ),
                    shape = RoundedCornerShape(22.dp)
                )
                .clickable(onClick = onImageSelected),
            contentAlignment = Alignment.Center
        ) {
            if (selectedImage != null) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(22.dp),
                    tonalElevation = 0.dp,
                    color = Color.Transparent
                ) {
                    Box {
                        Image(
                            bitmap = selectedImage.asImageBitmap(),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )

                        // Overlay scanner animé avec détection de visage réelle
                        VisionScannerOverlay(
                            isActive = isScanning,
                            detectedSubjects = detectedSubjects,
                            imageBitmap = selectedImage,
                            faceBounds = faceBounds,
                            analysisType = analysisType
                        )
                    }
                }
            } else {
                EmptyUploadPlaceholder()
            }
        }
    }
}



@Composable
private fun VisionScannerOverlay(
    isActive: Boolean,
    detectedSubjects: List<tn.esprit.MOVIQ.ModelViews.Recommendation.FilmSubject>,
    imageBitmap: Bitmap?,
    faceBounds: FaceBounds?,
    analysisType: String
) {
    var containerSize by remember { mutableStateOf(androidx.compose.ui.geometry.Size.Zero) }
    val density = LocalDensity.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { coordinates ->
                containerSize = androidx.compose.ui.geometry.Size(
                    coordinates.size.width.toFloat(),
                    coordinates.size.height.toFloat()
                )
            }
            .background(if (isActive) Color.Black.copy(alpha = 0.25f) else Color.Transparent),
        contentAlignment = Alignment.Center
    ) {
        if (isActive && containerSize.width > 0f && containerSize.height > 0f) {
            // Animation de scan horizontal globale (en attendant la détection du visage)
            val infiniteTransition = rememberInfiniteTransition(label = "scanner")
            val scanOffset by infiniteTransition.animateFloat(
                initialValue = -1f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1600, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "scanOffset"
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .graphicsLayer {
                        translationY = scanOffset * (containerSize.height / 2f)
                    }
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color(0xFF00E5FF),
                                Color.Transparent
                            )
                        )
                    )
            )

            // Vignette autour de l'image
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.35f)
                        )
                    )
                )
        )
        }
        
        // === EFFET PRINCIPAL - UNIQUEMENT POUR L'ANALYSE D'ACTEUR ===
        // Ne pas afficher pour "movie" car on détecte une affiche, pas un visage
        if (analysisType == "actor" && containerSize.width > 0f && containerSize.height > 0f) {
            if (isActive) {
                if (faceBounds != null) {
                    // Convertir les coordonnées normalisées (0-1) en pixels réels
                    val faceXPx = faceBounds.x * containerSize.width
                    val faceYPx = faceBounds.y * containerSize.height
                    val faceWidthPx = faceBounds.width * containerSize.width
                    val faceHeightPx = faceBounds.height * containerSize.height
                    
                    // Cadre proche du visage (seulement 5% de marge)
                    val expandedWidth = faceWidthPx * 1.05f
                    val expandedHeight = faceHeightPx * 1.05f
                    val expandedX = faceXPx - (expandedWidth - faceWidthPx) / 2f
                    val expandedY = faceYPx - (expandedHeight - faceHeightPx) / 2f
                    
                    // Assurer que l'effet reste dans les limites
                    val finalX = expandedX.coerceIn(0f, containerSize.width - expandedWidth)
                    val finalY = expandedY.coerceIn(0f, containerSize.height - expandedHeight)
                    val finalWidth = expandedWidth.coerceIn(50f, containerSize.width)
                    val finalHeight = expandedHeight.coerceIn(50f, containerSize.height)
                    
                    FaceScanEffect(
                        containerWidth = containerSize.width,
                        containerHeight = containerSize.height,
                        faceX = finalX,
                        faceY = finalY,
                        faceWidth = finalWidth,
                        faceHeight = finalHeight,
                        isAnalyzing = true
                    )
                } else {
                    // Pendant l'analyse SANS visage détecté, afficher un effet de recherche au centre
                    val searchAreaSize = minOf(containerSize.width, containerSize.height) * 0.5f
                    val searchX = (containerSize.width - searchAreaSize) / 2f
                    val searchY = (containerSize.height - searchAreaSize) / 2f
                    
                    FaceScanEffect(
                        containerWidth = containerSize.width,
                        containerHeight = containerSize.height,
                        faceX = searchX,
                        faceY = searchY,
                        faceWidth = searchAreaSize,
                        faceHeight = searchAreaSize,
                        isAnalyzing = true
                    )
                }
            } else if (faceBounds != null) {
                // Afficher l'effet même après l'analyse si un visage a été détecté
                val faceXPx = faceBounds.x * containerSize.width
                val faceYPx = faceBounds.y * containerSize.height
                val faceWidthPx = faceBounds.width * containerSize.width
                val faceHeightPx = faceBounds.height * containerSize.height
                
                val expandedWidth = faceWidthPx * 1.05f
                val expandedHeight = faceHeightPx * 1.05f
                val expandedX = faceXPx - (expandedWidth - faceWidthPx) / 2f
                val expandedY = faceYPx - (expandedHeight - faceHeightPx) / 2f
                
                FaceScanEffect(
                    containerWidth = containerSize.width,
                    containerHeight = containerSize.height,
                    faceX = expandedX,
                    faceY = expandedY,
                    faceWidth = expandedWidth,
                    faceHeight = expandedHeight,
                    isAnalyzing = false
                )
            }
        }
    }
}



/**
 * 🚀 EFFET D'ANALYSE AI ULTRA ATTRACTIF - STYLE IRON MAN HUD / CYBERPUNK / JARVIS
 * Effet futuriste complet avec tous les éléments visuels demandés
 */
@Composable
fun FaceScanEffect(
    containerWidth: Float,
    containerHeight: Float,
    faceX: Float,
    faceY: Float,
    faceWidth: Float,
    faceHeight: Float,
    isAnalyzing: Boolean = false
) {
    val density = LocalDensity.current
    val infiniteTransition = rememberInfiniteTransition(label = "faceScan")

    // Animation professionnelle simple : légère pulsation du cadre
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.99f,
        targetValue = 1.01f,
        animationSpec = infiniteRepeatable(
            tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    
    // Scan vertical discret (seulement pendant l'analyse)
    val scanProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(2500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "scanProgress"
    )


    // Convertir en Dp
    val faceXDp = with(density) { faceX.toDp() }
    val faceYDp = with(density) { faceY.toDp() }
    val faceWidthDp = with(density) { faceWidth.toDp() }
    val faceHeightDp = with(density) { faceHeight.toDp() }
    
    // Couleurs professionnelles
    val accentColor = Color(0xFF00E5FF)
    val borderColor = if (isAnalyzing) accentColor else Color(0xFF00BCD4)

    Box(
        modifier = Modifier
            .absoluteOffset {
                IntOffset(
                    x = faceX.roundToInt(),
                    y = faceY.roundToInt()
                )
            }
            .size(faceWidthDp, faceHeightDp)
    ) {
        // === CADRE ÉLÉGANT ET PROFESSIONNEL ===
        Box(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer {
                    scaleX = pulse
                    scaleY = pulse
                }
        ) {
            // Bordure principale professionnelle (2.5dp - épaisseur standard)
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .border(
                        width = 2.5.dp,
                        color = borderColor,
                        shape = RoundedCornerShape(12.dp)
                    )
            )
        }
        
        // === SCAN DISCRET (uniquement pendant l'analyse) ===
        if (isAnalyzing) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .graphicsLayer {
                        translationY = scanProgress * faceHeight - (faceHeight / 2f)
                        alpha = 0.5f
                    }
                    .drawBehind {
                        drawRect(
                            brush = Brush.horizontalGradient(
                                listOf(
                                    Color.Transparent,
                                    accentColor.copy(alpha = 0.4f),
                                    accentColor.copy(alpha = 0.7f),
                                    accentColor.copy(alpha = 0.4f),
                                    Color.Transparent
                                )
                            ),
                            blendMode = BlendMode.Screen
                        )
                    }
            )
        }

        // === BADGE PROFESSIONNEL ===
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp)
                .background(
                    Color.Black.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(10.dp)
                )
                .border(
                    width = 1.dp,
                    color = accentColor.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(10.dp)
                )
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (isAnalyzing) "🔍 Scanning..." else "✅ Face Detected",
                fontSize = 11.sp,
                color = Color.White,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "MOVIQ Vision AI",
                fontSize = 9.sp,
                color = accentColor.copy(alpha = 0.9f),
                fontWeight = FontWeight.Medium
            )
        }
    }
}

/**
 * Ancien effet de détection - conservé pour référence
 */
@Composable
private fun FaceDetectionEffect(
    centerX: Float,
    centerY: Float,
    width: Float,
    height: Float,
    containerWidth: Float,
    containerHeight: Float
) {
    val density = LocalDensity.current
    val infiniteTransition = rememberInfiniteTransition(label = "faceDetection")

    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    // Taille de l'effet basée sur la taille du visage détecté
    val size = maxOf(width, height) * 1.3f // L'effet est un peu plus grand que le visage
    
    // Convertir les pixels en dp
    val sizeDp = with(density) { size.toDp() }
    val strokeWidthPx = maxOf(width, height) * 0.015f
    val strokeWidthDp = with(density) { strokeWidthPx.toDp() }
    
    // Position absolue du centre du visage (en pixels)
    val offsetX = centerX - size / 2f
    val offsetY = centerY - size / 2f

    Box(
        modifier = Modifier
            .absoluteOffset {
                IntOffset(
                    x = offsetX.roundToInt(),
                    y = offsetY.roundToInt()
                )
            }
            .size(sizeDp)
            .graphicsLayer {
                this.alpha = alpha
            },
        contentAlignment = Alignment.Center
    ) {
        // Cercle externe doux
        Box(
            modifier = Modifier
                .fillMaxSize()
                .border(
                    width = strokeWidthDp,
                    color = Color(0xFF00E5FF).copy(alpha = 0.4f),
                    shape = CircleShape
                )
        )

        // Cercle pulsant (comme un lock-on sur le visage)
        Box(
            modifier = Modifier
                .fillMaxSize(0.75f)
                .graphicsLayer {
                    scaleX = pulse
                    scaleY = pulse
                }
                .border(
                    width = strokeWidthDp * 1.5f,
                    color = Color(0xFF00E5FF),
                    shape = CircleShape
                )
        )

        // Arc tournant façon radar qui balaie autour du visage
        Box(
            modifier = Modifier
                .fillMaxSize(0.6f)
                .graphicsLayer {
                    rotationZ = rotation
                }
                .border(
                    width = strokeWidthDp * 2f,
                    brush = Brush.sweepGradient(
                        listOf(
                            Color.Transparent,
                            Color(0xFF00E5FF).copy(alpha = alpha),
                            Color(0xFF00E5FF),
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                )
        )

        // Points de détection aux coins (comme un rectangle de détection)
        val cornerSize = strokeWidthDp * 3f
        
        // Coin supérieur gauche
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = -strokeWidthDp * 0.5f, y = -strokeWidthDp * 0.5f)
                .size(cornerSize)
                .background(Color(0xFF00E5FF).copy(alpha = alpha), CircleShape)
        )

        // Coin supérieur droit
            Box(
                modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = strokeWidthDp * 0.5f, y = -strokeWidthDp * 0.5f)
                .size(cornerSize)
                .background(Color(0xFF00E5FF).copy(alpha = alpha), CircleShape)
        )

        // Coin inférieur gauche
            Box(
                modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = -strokeWidthDp * 0.5f, y = strokeWidthDp * 0.5f)
                .size(cornerSize)
                .background(Color(0xFF00E5FF).copy(alpha = alpha), CircleShape)
        )

        // Coin inférieur droit
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = strokeWidthDp * 0.5f, y = strokeWidthDp * 0.5f)
                .size(cornerSize)
                .background(Color(0xFF00E5FF).copy(alpha = alpha), CircleShape)
        )
    }
}



@Composable
private fun EmptyUploadPlaceholder() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF00BCD4).copy(alpha = 0.16f),
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(
                        Color(0xFF00BCD4).copy(alpha = 0.2f),
                        shape = CircleShape
                    )
            )
            Icon(
                imageVector = Icons.Default.PhotoCamera,
                contentDescription = null,
                modifier = Modifier.size(30.dp),
                tint = Color(0xFF00E5FF)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Tap to select",
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White
        )
        Text(
            text = "an image to analyze with MOVIQ AI",
            fontSize = 13.sp,
            color = Color.White.copy(alpha = 0.7f)
        )
    }
}

/* ---------------------------------------------------------- */
/*  ANALYSIS TYPE SELECTOR                                    */
/* ---------------------------------------------------------- */

@Composable
private fun AnalysisTypeSelector(
    selectedType: String,
    onTypeSelected: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(bottom = 14.dp)
        ) {
            Box(
                modifier = Modifier.size(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(
                            Color(0xFF6B4CE5).copy(alpha = 0.2f),
                            shape = CircleShape
                        )
                )
                Icon(
                    imageVector = Icons.Default.Apps,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = Color(0xFFB39DFF)
                )
            }

            Text(
                text = "Analysis Type",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        val types = listOf(
            "actor" to Pair("👤", "Actor"),
            "movie" to Pair("🎬", "Movie")
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            types.forEach { (typeValue, typeInfo) ->
                AnalysisTypeChip(
                    icon = typeInfo.first,
                    label = typeInfo.second,
                    isSelected = selectedType == typeValue,
                    onClick = { onTypeSelected(typeValue) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun AnalysisTypeChip(
    icon: String,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundBrush = if (isSelected) {
        Brush.linearGradient(
            listOf(
                Color(0xFF6B4CE5).copy(alpha = 0.9f),
                Color(0xFF00BCD4).copy(alpha = 0.9f)
            )
        )
    } else {
        Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = 0.06f),
                Color.White.copy(alpha = 0.03f)
            )
        )
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(backgroundBrush)
            .border(
                width = if (isSelected) 1.4.dp else 1.dp,
                color = if (isSelected) Color.White.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.16f),
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp, horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = icon,
                fontSize = 20.sp
            )
            Text(
                text = label,
                fontSize = 15.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                color = if (isSelected) Color.White else Color.White.copy(alpha = 0.8f)
            )
        }
    }
}

/* ---------------------------------------------------------- */
/*  ANALYZE BUTTON                                            */
/* ---------------------------------------------------------- */

@Composable
private fun AnalyzeButton(
    enabled: Boolean,
    isLoading: Boolean,
    onClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "analyzeButton")
    val glow by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowScale"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Button(
            onClick = onClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .graphicsLayer {
                    if (enabled && !isLoading) {
                        scaleX = glow
                        scaleY = glow
                    }
                }
                .shadow(18.dp, RoundedCornerShape(18.dp)),
            enabled = enabled,
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF6B4CE5),
                disabledContainerColor = Color.White.copy(alpha = 0.1f)
            )
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = Color.White,
                    strokeWidth = 2.5.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Analyzing...",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = Color.White
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Analyze Image with MOVIQ AI",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

/* ---------------------------------------------------------- */
/*  INFO BANNERS                                              */
/* ---------------------------------------------------------- */

@Composable
private fun InfoBanner(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    backgroundColor: Color,
    text: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .background(backgroundColor, RoundedCornerShape(16.dp))
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .background(iconTint.copy(alpha = 0.16f), shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(14.dp)
            )
        }
        Text(
            text = text,
            color = Color.White.copy(alpha = 0.95f),
            fontSize = 14.sp,
            lineHeight = 20.sp
        )
    }
}

/* ---------------------------------------------------------- */
/*  ANALYSIS RESULTS                                          */
/* ---------------------------------------------------------- */

@Composable
private fun VisionAnalysisResults(
    confidence: Int,
    mood: String,
    detectedItems: List<String>,
    analysisText: String,
    analysisType: String = "actor",
    onValidateClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(0x331C0520),
                        Color(0x661C0520)
                    )
                ),
                RoundedCornerShape(22.dp)
            )
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.08f),
                shape = RoundedCornerShape(22.dp)
            )
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier.size(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(
                            Color(0xFF00BCD4).copy(alpha = 0.2f),
                            shape = CircleShape
                        )
                )
                Icon(
                    imageVector = Icons.Default.Assessment,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = Color(0xFF00E5FF)
                )
            }

            Column {
                Text(
                    text = "Vision AI Analysis",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                if (mood.isNotEmpty()) {
                    Text(
                        text = "Mood: $mood",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.75f)
                    )
                }
            }
        }

        if (confidence > 0) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Confidence",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White.copy(alpha = 0.8f)
                    )

                    Text(
                        text = "$confidence%",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF00E5FF)
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(confidence / 100f)
                            .clip(RoundedCornerShape(5.dp))
                            .background(
                                when {
                                    confidence >= 80 -> Color(0xFF0FD584)
                                    confidence >= 50 -> Color(0xFFFFD700)
                                    else -> Color(0xFFFF1744)
                                }
                            )
                    )
                }
            }
        }

        if (detectedItems.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Detected Items",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White.copy(alpha = 0.8f)
                )

                Wrap(
                    modifier = Modifier.fillMaxWidth(),
                    items = detectedItems,
                    spacing = 10.dp
                ) { item ->
                    Box(
                        modifier = Modifier
                            .background(
                                Color(0xFF6B4CE5).copy(alpha = 0.2f),
                                RoundedCornerShape(12.dp)
                            )
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = item,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFFB39DFF)
                        )
                    }
                }
            }
        }

        if (analysisText.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Color.White.copy(alpha = 0.04f),
                        RoundedCornerShape(12.dp)
                    )
                    .padding(14.dp)
            ) {
                Text(
                    text = analysisText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.9f),
                    lineHeight = 20.sp
                )
            }
        }

        if (analysisType == "actor" && detectedItems.isNotEmpty()) {
            Button(
                onClick = onValidateClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(16.dp)),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF0FD584)
                )
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Validate",
                    modifier = Modifier.size(20.dp),
                    tint = Color.White
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Validate and Save",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

/* ---------------------------------------------------------- */
/*  SIMPLE WRAP                                               */
/* ---------------------------------------------------------- */

@Composable
private fun Wrap(
    modifier: Modifier = Modifier,
    items: List<String>,
    spacing: androidx.compose.ui.unit.Dp,
    content: @Composable (String) -> Unit
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            items.forEach { item ->
                content(item)
            }
        }
    }
}

/* ---------------------------------------------------------- */
/*  RESULTS – MOVIES                                          */
/* ---------------------------------------------------------- */

@Composable
private fun LoadingMovieSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 14.dp, end = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(
                            Color(0xFFFF1744).copy(alpha = 0.2f),
                            shape = CircleShape
                        )
                )
                Icon(
                    imageVector = Icons.Default.Movie,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = Color(0xFFFF5252)
                )
            }

            Text(
                text = "Suggested Movies",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(end = 20.dp)
        ) {
            items(3) {
                EnhancedMovieCardPlaceholder()
            }
        }
    }
}

@Composable
private fun VisionResults(
    movies: List<Movie>,
    navController: NavController,
    movieCount: Int = movies.size
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 14.dp, end = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(
                            Color(0xFFFF1744).copy(alpha = 0.2f),
                            shape = CircleShape
                        )
                )
                Icon(
                    imageVector = Icons.Default.Movie,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = Color(0xFFFF5252)
                )
            }

            Text(
                text = "Suggested Movies",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            if (movieCount > 0) {
                Text(
                    text = "• $movieCount",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.7f),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(end = 20.dp)
        ) {
            items(movies) { movie ->
                EnhancedMovieCard(
                    movie = movie,
                    onClick = {
                        navController.navigate("movieDetail/${movie.id}")
                    }
                )
            }
        }
    }
}

@Composable
private fun EmptyActorState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .background(
                    Color.White.copy(alpha = 0.08f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Movie,
                contentDescription = null,
                modifier = Modifier.size(28.dp),
                tint = Color.White.copy(alpha = 0.6f)
            )
        }
        Text(
            text = "No movies found",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White.copy(alpha = 0.8f)
        )
        Text(
            text = "Try with another image or actor",
            fontSize = 13.sp,
            color = Color.White.copy(alpha = 0.5f)
        )
    }
}

/* ---------------------------------------------------------- */
/*  VALIDATION MODAL                                          */
/* ---------------------------------------------------------- */

@Composable
private fun ValidationModal(
    actorName: String,
    onConfirm: (String) -> Unit,
    onCancel: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.5f))
            .clickable(enabled = true, onClick = onCancel),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .clip(RoundedCornerShape(24.dp))
                .clickable(enabled = false, onClick = {}),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF1A1A2E).copy(alpha = 0.96f)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(
                            Color(0xFF00BCD4).copy(alpha = 0.16f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(34.dp),
                        tint = Color(0xFF00E5FF)
                    )
                }

                Text(
                    text = "Validate Detection",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Text(
                    text = "Is this detection correct?\n\n$actorName",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onCancel,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .clip(RoundedCornerShape(16.dp)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color.White
                        ),
                        border = androidx.compose.foundation.BorderStroke(
                            1.5.dp,
                            Color.White.copy(alpha = 0.3f)
                        )
                    ) {
                        Text(
                            text = "Cancel",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Button(
                        onClick = { onConfirm(actorName) },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .clip(RoundedCornerShape(16.dp)),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF0FD584)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Validate",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
