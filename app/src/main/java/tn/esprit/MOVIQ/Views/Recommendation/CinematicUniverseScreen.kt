package tn.esprit.MOVIQ.Views.Recommendation

import androidx.compose.animation.core.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.repeatable
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import tn.esprit.MOVIQ.Models.*
import tn.esprit.MOVIQ.ModelViews.Recommendation.CinematicUniverseViewModel
import kotlin.math.sqrt
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import androidx.compose.runtime.rememberCoroutineScope

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CinematicUniverseScreen(
    navController: NavController,
    companyId: Int? = null,
    writerId: Int? = null,
    movieId: String? = null, // For finding cousins
    viewModel: CinematicUniverseViewModel = viewModel()
) {
    val universe by viewModel.universe.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val selectedNode by viewModel.selectedNode.collectAsState()
    val zoomLevel by viewModel.zoomLevel.collectAsState()
    val panOffset by viewModel.panOffset.collectAsState()
    val showFilters by viewModel.showFilters.collectAsState()
    val cinematicCousins by viewModel.cinematicCousins.collectAsState()
    
    val selectedGenres by viewModel.selectedGenres.collectAsState()
    val minRating by viewModel.minRating.collectAsState()
    val yearRange by viewModel.yearRange.collectAsState()
    val universeType by viewModel.universeType.collectAsState()
    val productionCompanyExploration by viewModel.productionCompanyExploration.collectAsState()
    val writerExploration by viewModel.writerExploration.collectAsState()
    
    val filteredNodes = remember(universe, selectedGenres, minRating, yearRange) {
        viewModel.getFilteredNodes()
    }
    
    // Load universe on first composition
    LaunchedEffect(companyId, writerId, movieId) {
        when {
            movieId != null -> {
                // Find cinematic cousins for this movie
                viewModel.findCousins(movieId)
            }
            companyId != null -> viewModel.loadUniverseByCompany(companyId)
            writerId != null -> viewModel.loadUniverseByWriter(writerId)
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF1a1a2e),
                        Color(0xFF0f0c29),
                        Color(0xFF000000)
                    )
                )
            )
    ) {
        if (isLoading) {
            AnimatedLoadingScreen(
                modifier = Modifier.align(Alignment.Center)
            )
        } else if (errorMessage != null) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Error",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = errorMessage ?: "An error occurred",
                    color = Color.White.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center
                )
            }
        } else if (universe != null) {
            // Main constellation view
            ConstellationCanvas(
                universe = universe!!,
                filteredNodes = filteredNodes,
                zoomLevel = zoomLevel,
                panOffset = panOffset,
                selectedNode = selectedNode,
                onNodeClick = { nodeId -> viewModel.selectNode(nodeId) },
                onZoomChange = { zoom -> viewModel.setZoom(zoom) },
                onPanChange = { offset -> viewModel.pan(offset) },
                modifier = Modifier.fillMaxSize()
            )
            
            // Universe Type Footer - Showing what universe we're viewing (moved to bottom)
            UniverseInfoHeader(
                universeType = universeType,
                productionCompanyExploration = productionCompanyExploration,
                writerExploration = writerExploration,
                cinematicCousins = cinematicCousins,
                onNavigateToCompany = { companyId -> viewModel.loadUniverseByCompany(companyId) },
                onNavigateToWriter = { writerId -> viewModel.loadUniverseByWriter(writerId) },
                onNavigateToCousins = { viewModel.loadCousinsUniverse() },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 16.dp, start = 16.dp, end = 16.dp)
            )
            
            // Info header for cousins view with animation and quick navigation
            if (movieId != null && cinematicCousins != null) {
                val headerAlpha by animateFloatAsState(
                    targetValue = if (universe != null) 1f else 0f,
                    animationSpec = tween(800, easing = FastOutSlowInEasing),
                    label = "headerAlpha"
                )
                val headerScale by animateFloatAsState(
                    targetValue = if (universe != null) 1f else 0.8f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    ),
                    label = "headerScale"
                )
                
                CousinsInfoHeader(
                    cousins = cinematicCousins!!,
                    onCompanyClick = { viewModel.loadUniverseByCompany(cinematicCousins!!.primaryCompany.id) },
                    onWriterClick = { viewModel.loadUniverseByWriter(cinematicCousins!!.primaryWriter.id) },
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 16.dp, top = 64.dp, end = 84.dp) // laisse la colonne des boutons de zoom libre
                        .alpha(headerAlpha)
                        .scale(headerScale)
                        .widthIn(max = 380.dp)
                        .wrapContentSize()
                )
            }
            
            // Back button
            AnimatedBackButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp)
            )
            
            // Controls overlay
            UniverseControls(
                viewModel = viewModel,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
            )
            
            // Selected node details
            selectedNode?.let { node ->
                NodeDetailsSheet(
                    node = node,
                    onDismiss = { viewModel.clearSelection() },
                    onNavigateToMovie = { movieId ->
                        navController.navigate("movieDetail/$movieId")
                    }
                )
            }
            
            // Filters sheet
            if (showFilters) {
                FiltersSheet(
                    viewModel = viewModel,
                    onDismiss = { viewModel.toggleFilters() }
                )
            }
        }
    }
}

@Composable
fun ConstellationCanvas(
    universe: CinematicUniverse,
    filteredNodes: List<UniverseNode>,
    zoomLevel: Float,
    panOffset: Offset,
    selectedNode: UniverseNode?,
    onNodeClick: (String) -> Unit,
    onZoomChange: (Float) -> Unit,
    onPanChange: (Offset) -> Unit,
    modifier: Modifier = Modifier
) {
    var canvasSize by remember { mutableStateOf(androidx.compose.ui.geometry.Size.Zero) }
    val density = LocalDensity.current
    
    // Animation states - Multiple animations for rich effects
    val infiniteTransition = rememberInfiniteTransition(label = "constellation")
    
    // Pulse animation for nodes
    val pulseAnimation by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    
    // Rotation for background
    val rotationAnimation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(30000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )
    
    // Twinkle animation for stars
    val twinkleAnimation by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "twinkle"
    )
    
    // Glow pulse for connections
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowPulse"
    )
    
    // Wave animation for nebula effect
    val waveAnimation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2 * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave"
    )
    
    // Node entrance animations - using StateFlow approach
    val nodeAnimationStates = remember(filteredNodes.size) {
        List(filteredNodes.size) { mutableStateOf(0f) }
    }
    
    // Animate nodes on composition
    filteredNodes.forEachIndexed { index, _ ->
        if (index < nodeAnimationStates.size) {
            LaunchedEffect(key1 = index) {
                kotlinx.coroutines.delay(index * 100L)
                nodeAnimationStates[index].value = 1f
            }
        }
    }
    
    // Link animations - using StateFlow approach
    val linkAnimationStates = remember(universe.links.size) {
        List(universe.links.size) { mutableStateOf(0f) }
    }
    
    // Animate links on composition
    universe.links.forEachIndexed { index, _ ->
        if (index < linkAnimationStates.size) {
            LaunchedEffect(key1 = index) {
                kotlinx.coroutines.delay(300L + index * 50L)
                linkAnimationStates[index].value = 1f
            }
        }
    }
    
    Box(
        modifier = modifier
            .onSizeChanged { size ->
                canvasSize = androidx.compose.ui.geometry.Size(size.width.toFloat(), size.height.toFloat())
            }
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    onZoomChange((zoomLevel * zoom).coerceIn(0.5f, 8f)) // Augmenté la limite max
                    onPanChange(panOffset + pan)
                }
            }
            .pointerInput(Unit) {
                detectTapGestures { tapOffset ->
                    // Find clicked node
                    val centerX = canvasSize.width / 2
                    val centerY = canvasSize.height / 2
                    
                    filteredNodes.forEach { node ->
                        val nodeX = centerX + (node.x.toFloat() * zoomLevel) + panOffset.x
                        val nodeY = centerY + (node.y.toFloat() * zoomLevel) + panOffset.y
                        val dx = tapOffset.x - nodeX
                        val dy = tapOffset.y - nodeY
                        val distance = sqrt(dx * dx + dy * dy)
                        
                        if (distance < (node.size.toFloat() * zoomLevel * 2)) {
                            onNodeClick(node.id)
                        }
                    }
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val centerX = size.width / 2
            val centerY = size.height / 2
            
            // Draw animated background with multiple layers
            drawAnimatedBackground(centerX, centerY, rotationAnimation, twinkleAnimation, waveAnimation)
            
            // Draw links first (behind nodes) with animation
            universe.links.forEachIndexed { index, link ->
                val sourceNode = filteredNodes.find { it.id == link.source }
                val targetNode = filteredNodes.find { it.id == link.target }
                
                if (sourceNode != null && targetNode != null && index < linkAnimationStates.size) {
                    val linkProgress = linkAnimationStates[index].value
                    val sourceX = centerX + (sourceNode.x.toFloat() * zoomLevel) + panOffset.x
                    val sourceY = centerY + (sourceNode.y.toFloat() * zoomLevel) + panOffset.y
                    val targetX = centerX + (targetNode.x.toFloat() * zoomLevel) + panOffset.x
                    val targetY = centerY + (targetNode.y.toFloat() * zoomLevel) + panOffset.y
                    
                    // Animated link color with pulse
                    val baseColor = when (link.type) {
                        "rating" -> Color(0xFFFFD700)
                        "genre" -> Color(0xFF4DABF7)
                        "cousin" -> Color(0xFF6B4CE5)
                        else -> Color.White
                    }
                    
                    val linkAlpha = (0.3f + (glowPulse - 0.4f) * 0.4f) * linkProgress
                    val linkWidth = (link.strength.toFloat() * 4 * zoomLevel).coerceAtLeast(1.5f)
                    
                    // Draw animated glow trail behind the link
                    for (i in 1..3) {
                    drawLine(
                            color = baseColor.copy(alpha = linkAlpha * 0.3f / i),
                        start = Offset(sourceX, sourceY),
                        end = Offset(targetX, targetY),
                            strokeWidth = linkWidth * (1f + i * 0.3f)
                        )
                    }
                    
                    // Draw main animated connection line with gradient effect
                    drawLine(
                        color = baseColor.copy(alpha = linkAlpha),
                        start = Offset(sourceX, sourceY),
                        end = Offset(targetX, targetY),
                        strokeWidth = linkWidth
                    )
                    
                    // Draw multiple energy particles flowing along the link
                    if (linkProgress > 0.3f) {
                        val flowProgress = ((pulseAnimation - 0.9f) / 0.25f).coerceIn(0f, 1f)
                        val flowX = sourceX + (targetX - sourceX) * flowProgress
                        val flowY = sourceY + (targetY - sourceY) * flowProgress
                        
                        // Main energy particle
                        drawCircle(
                            color = baseColor.copy(alpha = 1f),
                            radius = 6f * zoomLevel,
                            center = Offset(flowX, flowY)
                        )
                        
                        // Glow around particle
                        drawCircle(
                            color = baseColor.copy(alpha = 0.5f),
                            radius = 10f * zoomLevel,
                            center = Offset(flowX, flowY)
                        )
                        
                        // Trailing particles
                        for (i in 1..2) {
                            val trailProgress = (flowProgress - i * 0.15f).coerceIn(0f, 1f)
                            if (trailProgress > 0f) {
                                val trailX = sourceX + (targetX - sourceX) * trailProgress
                                val trailY = sourceY + (targetY - sourceY) * trailProgress
                                drawCircle(
                                    color = baseColor.copy(alpha = 0.6f / i),
                                    radius = (4f - i * 1f) * zoomLevel,
                                    center = Offset(trailX, trailY)
                                )
                            }
                        }
                    }
                }
            }
            
            // Draw nodes with animations
            filteredNodes.forEachIndexed { index, node ->
                if (index >= nodeAnimationStates.size) return@forEachIndexed
                
                val nodeProgress = nodeAnimationStates[index].value
                val nodeX = centerX + (node.x.toFloat() * zoomLevel) + panOffset.x
                val nodeY = centerY + (node.y.toFloat() * zoomLevel) + panOffset.y
                val baseNodeSize = (node.size.toFloat() * zoomLevel).coerceAtLeast(8f)
                
                val isSelected = selectedNode?.id == node.id
                val isCenter = node.x == 0.0 && node.y == 0.0
                
                // Animated node size with bounce effect
                val bounceEffect = if (nodeProgress < 1f) {
                    // Elastic bounce on entrance
                    val t = nodeProgress
                    if (t < 0.7f) {
                        1.3f - (t / 0.7f) * 0.3f
                    } else {
                        1f + ((t - 0.7f) / 0.3f) * 0.1f * sin((t - 0.7f) * 10f)
                    }
                } else {
                    1f
                }
                
                val animatedSize = if (isCenter) {
                    baseNodeSize * pulseAnimation * bounceEffect
                } else {
                    baseNodeSize * bounceEffect
                }
                
                // Node color based on rating with rich gradients
                val baseColor = when {
                    node.rating != null && node.rating!! >= 8.0 -> Color(0xFFFFD700) // Gold
                    node.rating != null && node.rating!! >= 6.0 -> Color(0xFF4DABF7) // Blue
                    node.rating != null && node.rating!! > 0.0 -> Color(0xFF6B4CE5) // Purple
                    else -> Color(0xFF888888) // Gray
                }
                
                // Animated color pulse with saturation
                val colorIntensity = if (isCenter) {
                    val colorShift = (pulseAnimation - 0.9f) / 0.25f
                    0.8f + colorShift * 0.2f
                } else {
                    0.9f + (twinkleAnimation - 0.3f) * 0.1f
                }
                
                val nodeColor = baseColor.copy(alpha = colorIntensity)
                
                // Draw multiple outer glow rings (animated with wave effect)
                if (isCenter || isSelected) {
                    val glowIntensity = (glowPulse - 0.4f) / 0.5f
                    val glowRadius = animatedSize * (1.6f + glowIntensity * 0.6f)
                    val glowAlpha = (0.25f + glowIntensity * 0.35f) * nodeProgress
                    
                    // Multiple expanding rings
                    for (i in 1..5) {
                        val ringRadius = glowRadius * (1f + i * 0.25f)
                        val ringAlpha = (glowAlpha / i) * (1f - i * 0.1f)
                        val waveOffset = sin(waveAnimation + i) * 5f
                        
                        drawCircle(
                            color = nodeColor.copy(alpha = ringAlpha),
                            radius = ringRadius + waveOffset,
                            center = Offset(nodeX, nodeY),
                            style = Stroke(width = (3f - i * 0.4f) * zoomLevel)
                        )
                    }
                }
                
                // Draw outer glow halo
                drawCircle(
                    color = nodeColor.copy(alpha = 0.4f * nodeProgress),
                    radius = animatedSize * 1.3f,
                    center = Offset(nodeX, nodeY)
                )
                
                // Draw node circle with gradient effect (simulated with multiple circles)
                // Outer ring
                drawCircle(
                    color = nodeColor.copy(alpha = 0.8f),
                    radius = animatedSize,
                    center = Offset(nodeX, nodeY),
                    style = Stroke(width = 2f * zoomLevel)
                )
                
                // Main body
                drawCircle(
                    color = if (isSelected) Color(0xFFFF6B6B) else nodeColor,
                    radius = animatedSize * 0.95f,
                    center = Offset(nodeX, nodeY),
                    style = if (isSelected) {
                        Stroke(width = 5f * zoomLevel)
                    } else {
                        Fill
                    }
                )
                
                // Inner highlight for 3D depth effect
                if (!isSelected) {
                    val highlightOffset = animatedSize * 0.25f
                    drawCircle(
                        color = Color.White.copy(alpha = 0.5f * nodeProgress),
                        radius = animatedSize * 0.5f,
                        center = Offset(nodeX - highlightOffset, nodeY - highlightOffset)
                    )
                    
                    // Secondary highlight
                    drawCircle(
                        color = Color.White.copy(alpha = 0.2f * nodeProgress),
                        radius = animatedSize * 0.3f,
                        center = Offset(nodeX - highlightOffset * 0.7f, nodeY - highlightOffset * 0.7f)
                    )
                }
                
                // Draw sparkle effect on nodes
                if (nodeProgress > 0.8f && (isCenter || twinkleAnimation > 0.7f)) {
                    val sparkleCount = if (isCenter) 8 else 4
                    repeat(sparkleCount) { i ->
                        val sparkleAngle = (i * 360f / sparkleCount + rotationAnimation * 0.5f) * (Math.PI / 180f).toFloat()
                        val sparkleDistance = animatedSize * 1.4f
                        val sparkleX = nodeX + cos(sparkleAngle) * sparkleDistance
                        val sparkleY = nodeY + sin(sparkleAngle) * sparkleDistance
                        val sparkleAlpha = twinkleAnimation * nodeProgress
                        
                        drawCircle(
                            color = Color.White.copy(alpha = sparkleAlpha),
                            radius = 2f * zoomLevel,
                            center = Offset(sparkleX, sparkleY)
                        )
                    }
                }
                
                // Draw selection glow effect (animated with multiple layers)
                if (isSelected) {
                    val selectionGlow = (pulseAnimation - 0.9f) / 0.25f
                    val selectionAlpha = 0.5f + selectionGlow * 0.4f
                    val selectionRadius = animatedSize * (2f + selectionGlow * 0.6f)
                    
                    // Multiple glow layers
                    for (i in 1..4) {
                    drawCircle(
                            color = Color(0xFFFF6B6B).copy(alpha = selectionAlpha / i),
                            radius = selectionRadius * (1f + i * 0.2f),
                        center = Offset(nodeX, nodeY)
                    )
                    }
                }
            }
        }
    }
}

// Draw animated background with rich effects
private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawAnimatedBackground(
    centerX: Float,
    centerY: Float,
    rotation: Float,
    twinkle: Float,
    wave: Float
) {
    // Draw animated nebula clouds
    for (i in 0..4) {
        val nebulaAngle = (i * 72f + rotation * 0.3f) * (Math.PI / 180f).toFloat()
        val nebulaDistance = 400f + i * 150f
        val nebulaX = centerX + cos(nebulaAngle) * nebulaDistance
        val nebulaY = centerY + sin(nebulaAngle) * nebulaDistance
        val nebulaSize = 150f + sin(wave + i) * 30f
        val nebulaAlpha = 0.08f + sin(wave + i * 0.5f) * 0.04f
        
        // Draw nebula cloud with gradient effect
        for (j in 1..3) {
            drawCircle(
                color = Color(0xFF6B4CE5).copy(alpha = nebulaAlpha / j),
                radius = nebulaSize * j * 0.5f,
                center = Offset(nebulaX, nebulaY)
            )
        }
    }
    
    // Draw rotating star field with twinkle
    repeat(40) { i ->
        val angle = (i * 9f + rotation) * (Math.PI / 180f).toFloat()
        val distance = 250f + (i % 5) * 80f
        val x = centerX + cos(angle) * distance
        val y = centerY + sin(angle) * distance
        
        // Twinkle effect varies per star
        val starTwinkle = twinkle * (0.7f + (i % 3) * 0.15f)
        val alpha = (0.4f + (i % 3) * 0.2f) * starTwinkle
        val size = 1.5f + (i % 3) * 0.8f + sin(wave + i) * 0.5f
        
        // Main star
        drawCircle(
            color = Color.White.copy(alpha = alpha),
            radius = size,
            center = Offset(x, y)
        )
        
        // Star glow
        drawCircle(
            color = Color(0xFF6B4CE5).copy(alpha = alpha * 0.3f),
            radius = size * 2f,
            center = Offset(x, y)
        )
    }
    
    // Draw animated gradient rings with wave effect
    for (i in 1..5) {
        val ringRadius = 180f * i
        val ringAlpha = (0.08f / i) + sin(wave + i) * 0.02f
        val ringWave = sin(wave + i * 0.5f) * 10f
        
        // Outer ring
        drawCircle(
            color = Color(0xFF6B4CE5).copy(alpha = ringAlpha),
            radius = ringRadius + ringWave,
            center = Offset(centerX, centerY),
            style = Stroke(width = 2f)
        )
        
        // Inner glow
        drawCircle(
            color = Color(0xFF4DABF7).copy(alpha = ringAlpha * 0.5f),
            radius = ringRadius * 0.9f + ringWave,
            center = Offset(centerX, centerY),
            style = Stroke(width = 1f)
        )
    }
    
    // Draw floating particles
    repeat(15) { i ->
        val particleAngle = (i * 24f + rotation * 0.5f) * (Math.PI / 180f).toFloat()
        val particleDistance = 350f + (i % 4) * 120f
        val particleX = centerX + cos(particleAngle) * particleDistance
        val particleY = centerY + sin(particleAngle) * particleDistance
        val particleSize = 1f + sin(wave + i) * 0.8f
        val particleAlpha = 0.3f + sin(wave + i * 0.7f) * 0.2f
        
        drawCircle(
            color = Color(0xFFFFD700).copy(alpha = particleAlpha),
            radius = particleSize,
            center = Offset(particleX, particleY)
        )
    }
}

@Composable
fun UniverseControls(
    viewModel: CinematicUniverseViewModel,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "controls")
    val glowAnimation by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )
    
    val floatAnimation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float"
    )
    
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Zoom controls with animations and staggered float
        AnimatedFAB(
            onClick = { viewModel.zoomIn() },
            icon = Icons.Filled.Add,
            contentDescription = "Zoom In",
            glowIntensity = glowAnimation,
            floatOffset = floatAnimation * 0f
        )
        
        AnimatedFAB(
            onClick = { viewModel.zoomOut() },
            icon = Icons.Filled.Remove,
            contentDescription = "Zoom Out",
            glowIntensity = glowAnimation,
            floatOffset = floatAnimation * 0.25f
        )
        
        AnimatedFAB(
            onClick = { viewModel.resetZoom() },
            icon = Icons.Filled.Refresh,
            contentDescription = "Reset",
            glowIntensity = glowAnimation,
            floatOffset = floatAnimation * 0.5f
        )
        
        // Filters button
        AnimatedFAB(
            onClick = { viewModel.toggleFilters() },
            icon = Icons.Filled.FilterList,
            contentDescription = "Filters",
            glowIntensity = glowAnimation,
            floatOffset = floatAnimation * 0.75f
        )
    }
}

@Composable
fun AnimatedFAB(
    onClick: () -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    glowIntensity: Float,
    floatOffset: Float = 0f
) {
    val scope = rememberCoroutineScope()
    var isPressed by remember { mutableStateOf(false) }
    var isHovered by remember { mutableStateOf(false) }
    
    val scale by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.85f
            isHovered -> 1.1f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "scale"
    )
    
    val rotation by animateFloatAsState(
        targetValue = if (isPressed) 180f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "rotation"
    )
    
    Box(
        modifier = Modifier
            .offset(y = floatOffset.dp)
            .scale(scale)
            .graphicsLayer {
                rotationZ = rotation
            }
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .shadow(
                    elevation = (12f + glowIntensity * 6f).dp,
                    shape = CircleShape,
                    spotColor = Color(0xFF6B4CE5).copy(alpha = glowIntensity * 0.7f)
                )
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF6B4CE5).copy(alpha = 0.5f + glowIntensity * 0.3f),
                            Color(0xFF4DABF7).copy(alpha = 0.4f + glowIntensity * 0.2f),
                            Color(0xFF6B4CE5).copy(alpha = 0.3f)
                        )
                    ),
                    shape = CircleShape
                )
                .clip(CircleShape)
                .clickable { 
                    isPressed = true
                    onClick()
                    scope.launch {
                        delay(150)
                        isPressed = false
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = contentDescription,
                modifier = Modifier.size(26.dp),
                tint = Color.White
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NodeDetailsSheet(
    node: UniverseNode,
    onDismiss: () -> Unit,
    onNavigateToMovie: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF1a1a2e),
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Poster
            AsyncImage(
                model = node.posterUrl,
                contentDescription = node.title,
                modifier = Modifier
                    .size(120.dp, 180.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Title
            Text(
                text = node.title,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Rating
            if (node.rating != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        Icons.Filled.Star,
                        contentDescription = "Rating",
                        tint = Color(0xFFFFD700),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = String.format("%.1f", node.rating),
                        fontSize = 18.sp,
                        color = Color.White
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Year
            if (node.year != null) {
                Text(
                    text = node.year.toString(),
                    fontSize = 16.sp,
                    color = Color.White.copy(alpha = 0.7f)
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Genres
            if (node.genres.isNotEmpty()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    node.genres.take(3).forEach { genre ->
                        Surface(
                            color = Color.White.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(
                                text = genre,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                fontSize = 12.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // View details button
            Button(
                onClick = {
                    onNavigateToMovie(node.id)
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF6B4CE5)
                )
            ) {
                Text("View Details", color = Color.White)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FiltersSheet(
    viewModel: CinematicUniverseViewModel,
    onDismiss: () -> Unit
) {
    val selectedGenres by viewModel.selectedGenres.collectAsState()
    val minRating by viewModel.minRating.collectAsState()
    val availableGenres = viewModel.getAvailableGenres()
    val (minYear, maxYear) = viewModel.getUniverseYearRange()
    
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF1a1a2e),
        contentColor = Color.White
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "Filters",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            
            item {
                Text(
                    text = "Genres",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
            
            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    availableGenres.forEach { genre ->
                        FilterChip(
                            selected = selectedGenres.contains(genre),
                            onClick = {
                                val newGenres = if (selectedGenres.contains(genre)) {
                                    selectedGenres - genre
                                } else {
                                    selectedGenres + genre
                                }
                                viewModel.setSelectedGenres(newGenres)
                            },
                            label = { Text(genre) }
                        )
                    }
                }
            }
            
            item {
                Text(
                    text = "Minimum Rating: ${minRating?.let { String.format("%.1f", it) } ?: "None"}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
            
            item {
                var sliderValue by remember { mutableStateOf(minRating ?: 0f) }
                Slider(
                    value = sliderValue,
                    onValueChange = { sliderValue = it },
                    onValueChangeFinished = { viewModel.setMinRating(sliderValue) },
                    valueRange = 0f..10f,
                    steps = 19
                )
            }
            
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Button(
                        onClick = { viewModel.clearFilters() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White.copy(alpha = 0.2f)
                        )
                    ) {
                        Text("Reset")
                    }
                    
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF6B4CE5)
                        )
                    ) {
                        Text("Apply")
                    }
                }
            }
        }
    }
}

// Extension for pow function
fun Double.pow(n: Int): Double {
    var result = 1.0
    repeat(n) { result *= this }
    return result
}

@Composable
fun AnimatedBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "backButton")
    
    val borderGlow by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "borderGlow"
    )
    
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )
    
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.9f else pulseScale,
        animationSpec = tween(100),
        label = "backButtonScale"
    )
    
    Box(
        modifier = modifier
            .size(48.dp)
            .scale(scale)
            .shadow(
                elevation = (8f + borderGlow * 4f).dp,
                shape = CircleShape,
                spotColor = Color(0xFF6B4CE5).copy(alpha = borderGlow * 0.6f)
            )
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.Black.copy(alpha = 0.85f + borderGlow * 0.1f),
                        Color(0xFF1a1a2e).copy(alpha = 0.8f + borderGlow * 0.15f)
                    )
                ),
                shape = CircleShape
            )
            .border(
                width = (1.5f + borderGlow * 0.5f).dp,
                color = Color(0xFF6B4CE5).copy(alpha = borderGlow),
                shape = CircleShape
            )
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        tryAwaitRelease()
                        isPressed = false
                    },
                    onTap = { onClick() }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Filled.ArrowBack,
            contentDescription = "Back",
            tint = Color.White,
            modifier = Modifier.size(24.dp)
        )
        
        // Glow effect
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF6B4CE5).copy(alpha = borderGlow * 0.2f),
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                )
        )
    }
}

@Composable
fun AnimatedLoadingScreen(
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "loading")
    
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )
    
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )
    
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )
    
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Animated galaxy icon
        Box(
            modifier = Modifier
                .size(80.dp)
                .graphicsLayer {
                    rotationZ = rotation
                    scaleX = scale
                    scaleY = scale
                }
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF6B4CE5).copy(alpha = alpha),
                            Color(0xFF4DABF7).copy(alpha = alpha * 0.7f),
                            Color(0xFF6B4CE5).copy(alpha = alpha * 0.5f)
                        )
                    ),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "🌌",
                fontSize = 40.sp,
                modifier = Modifier.alpha(alpha)
            )
        }
        
        // Loading text with pulse
        Text(
            text = "Exploring the universe...",
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White.copy(alpha = alpha),
            modifier = Modifier.alpha(alpha)
        )
        
        // Animated dots
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            repeat(3) { index ->
                val dotScale by infiniteTransition.animateFloat(
                    initialValue = 0.5f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(600, delayMillis = index * 200, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "dot$index"
                )
                
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .scale(dotScale)
                        .background(
                            color = Color(0xFF6B4CE5).copy(alpha = alpha),
                            shape = CircleShape
                        )
                )
            }
        }
    }
}

@Composable
fun UniverseInfoHeader(
    universeType: String?,
    productionCompanyExploration: ProductionCompanyExploration?,
    writerExploration: WriterExploration?,
    cinematicCousins: CinematicCousins?,
    onNavigateToCompany: (Int) -> Unit = {},
    onNavigateToWriter: (Int) -> Unit = {},
    onNavigateToCousins: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "universeHeader")
    
    val shimmerOffset by infiniteTransition.animateFloat(
        initialValue = -200f,
        targetValue = 200f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer"
    )
    
    val borderGlow by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "borderGlow"
    )
    
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )
    
    if (universeType != null) {
        Box(
            modifier = modifier
                .scale(pulseScale)
                .shadow(
                    elevation = (8f + borderGlow * 6f).dp,
                    shape = RoundedCornerShape(16.dp),
                    spotColor = when (universeType) {
                        "company" -> Color(0xFF6B4CE5).copy(alpha = borderGlow * 0.7f)
                        "writer" -> Color(0xFF4DABF7).copy(alpha = borderGlow * 0.7f)
                        else -> Color(0xFFFFD700).copy(alpha = borderGlow * 0.7f)
                    }
                )
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.9f),
                            Color(0xFF1a1a2e).copy(alpha = 0.85f)
                        )
                    ),
                    shape = RoundedCornerShape(16.dp)
                )
                .border(
                    width = (1.5f + borderGlow * 0.5f).dp,
                    brush = Brush.linearGradient(
                        colors = when (universeType) {
                            "company" -> listOf(
                                Color(0xFF6B4CE5).copy(alpha = borderGlow),
                                Color(0xFF8B6CE5).copy(alpha = borderGlow * 0.7f)
                            )
                            "writer" -> listOf(
                                Color(0xFF4DABF7).copy(alpha = borderGlow),
                                Color(0xFF6DCBF7).copy(alpha = borderGlow * 0.7f)
                            )
                            else -> listOf(
                                Color(0xFFFFD700).copy(alpha = borderGlow),
                                Color(0xFFFFA500).copy(alpha = borderGlow * 0.7f)
                            )
                        }
                    ),
                    shape = RoundedCornerShape(16.dp)
                )
                .clip(RoundedCornerShape(16.dp))
        ) {
            // Shimmer effect overlay
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.15f * borderGlow),
                                Color.Transparent
                            ),
                            start = Offset(shimmerOffset, 0f),
                            end = Offset(shimmerOffset + 150f, 0f)
                        )
                    )
            )
            
            Row(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Icon based on universe type
                val (icon, iconColor, label, subtitle) = when (universeType) {
                    "company" -> {
                        val name = productionCompanyExploration?.name ?: "Production Company"
                        Quadruple(
                            "🏢",
                            Color(0xFF6B4CE5),
                            "Production Universe",
                            name
                        )
                    }
                    "writer" -> {
                        val name = writerExploration?.name ?: "Screenwriter"
                        Quadruple(
                            "✍️",
                            Color(0xFF4DABF7),
                            "Writer Universe",
                            name
                        )
                    }
                    else -> {
                        Quadruple(
                            "🌌",
                            Color(0xFFFFD700),
                            "Cinematic Cousins",
                            "Related Films"
                        )
                    }
                }
                
                // Animated icon
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    iconColor.copy(alpha = borderGlow * 0.8f),
                                    iconColor.copy(alpha = borderGlow * 0.4f)
                                )
                            ),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = icon,
                        fontSize = 16.sp
                    )
                }
                
                Column(
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = label,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.alpha(0.95f)
                    )
                    
                    Text(
                        text = subtitle,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White.copy(alpha = 0.7f),
                        maxLines = 1
                    )
                }
                
                Spacer(modifier = Modifier.weight(1f))
                
                // Navigation buttons
                val companyId = cinematicCousins?.primaryCompany?.id
                val writerId = cinematicCousins?.primaryWriter?.id
                
                // Cousins Button
                if (cinematicCousins != null && universeType != "cousins") {
                    Surface(
                        color = Color(0xFFFFD700).copy(alpha = 0.15f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.clickable { onNavigateToCousins() }
                    ) {
                        Row(
                            modifier = Modifier.padding(8.dp, 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                Icons.Filled.Star, // Using Star as generic icon for cousins/related
                                contentDescription = null,
                                modifier = Modifier.size(12.dp),
                                tint = Color(0xFFFFD700)
                            )
                            Text(
                                text = "Cousins",
                                fontSize = 9.sp,
                                color = Color.White
                            )
                        }
                    }
                }

                if (companyId != null && universeType != "company") {
                    Surface(
                        color = Color(0xFF6B4CE5).copy(alpha = 0.15f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.clickable { onNavigateToCompany(companyId) }
                    ) {
                        Row(
                            modifier = Modifier.padding(8.dp, 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                Icons.Filled.Business, // Assuming Business is available or use generic
                                contentDescription = null,
                                modifier = Modifier.size(12.dp),
                                tint = Color(0xFF6B4CE5)
                            )
                            Text(
                                text = "Company",  
                                fontSize = 9.sp,
                                color = Color.White
                            )
                        }
                    }
                }
                
                if (writerId != null && universeType != "writer") {
                    Surface(
                        color = Color(0xFF4DABF7).copy(alpha = 0.15f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.clickable { onNavigateToWriter(writerId) }
                    ) {
                        Row(
                            modifier = Modifier.padding(8.dp, 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                Icons.Filled.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(12.dp),
                                tint = Color(0xFF4DABF7)
                            )
                            Text(
                                text = "Writer",
                                fontSize = 9.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

// Helper data class for quadruple values
data class Quadruple<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)

@Composable
fun CousinsInfoHeader(
    cousins: CinematicCousins,
    onCompanyClick: () -> Unit,
    onWriterClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "header")
    
    val shimmerOffset by infiniteTransition.animateFloat(
        initialValue = -300f,
        targetValue = 300f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer"
    )
    
    val borderGlow by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "borderGlow"
    )
    
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.02f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )
    
    val iconRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "iconRotation"
    )
    
    Box(
        modifier = modifier
            .wrapContentSize()
            .scale(pulseScale)
            .shadow(
                elevation = (6f + borderGlow * 4f).dp,
                shape = RoundedCornerShape(10.dp),
                spotColor = Color(0xFF6B4CE5).copy(alpha = borderGlow * 0.6f)
            )
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Black.copy(alpha = 0.85f + borderGlow * 0.1f),
                        Color(0xFF1a1a2e).copy(alpha = 0.8f + borderGlow * 0.15f)
                    )
                ),
                shape = RoundedCornerShape(10.dp)
            )
            .border(
                width = (1f + borderGlow * 0.2f).dp,
                color = Color(0xFF6B4CE5).copy(alpha = borderGlow),
                shape = RoundedCornerShape(10.dp)
            )
            .clip(RoundedCornerShape(10.dp))
    ) {
        // Shimmer effect overlay
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.1f * borderGlow),
                            Color.Transparent
                        ),
                        start = Offset(shimmerOffset, 0f),
                        end = Offset(shimmerOffset + 200f, 0f)
                    )
                )
        )
        
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .graphicsLayer {
                            rotationZ = iconRotation
                        }
                        .size(18.dp)
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFF6B4CE5).copy(alpha = borderGlow),
                                    Color(0xFF4DABF7).copy(alpha = borderGlow * 0.7f)
                                )
                            ),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "🌌",
                        fontSize = 10.sp
                    )
                }
                Text(
                    text = "Cinematic Universe",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.alpha(0.9f + borderGlow * 0.1f)
                )
            }
            
            val messageAlpha by infiniteTransition.animateFloat(
                initialValue = 0.7f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(2000, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "messageAlpha"
            )
            
            Text(
                text = cousins.message,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White.copy(alpha = messageAlpha),
                lineHeight = 12.sp,
                maxLines = 2
            )
            
            // Company and Writer in one compact row
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Company info (compact)
                Surface(
                    color = Color.White.copy(alpha = 0.05f),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.clickable(onClick = onCompanyClick)
                ) {
                    Row(
                        modifier = Modifier.padding(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Filled.Business,
                            contentDescription = "Production Company",
                            modifier = Modifier.size(12.dp),
                            tint = Color(0xFF6B4CE5).copy(alpha = borderGlow)
                        )
                        Text(
                            text = cousins.primaryCompany.name,
                            fontSize = 9.sp,
                            color = Color.White.copy(alpha = 0.85f),
                            maxLines = 1
                        )
                    }
                }
                
                Text(
                    text = "•",
                    fontSize = 8.sp,
                    color = Color.White.copy(alpha = 0.5f)
                )
                
                // Writer info (compact)
                Surface(
                    color = Color.White.copy(alpha = 0.05f),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.clickable(onClick = onWriterClick)
                ) {
                    Row(
                        modifier = Modifier.padding(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Filled.Edit,
                            contentDescription = "Screenwriter",
                            modifier = Modifier.size(12.dp),
                            tint = Color(0xFF4DABF7).copy(alpha = borderGlow)
                        )
                        Text(
                            text = cousins.primaryWriter.name,
                            fontSize = 9.sp,
                            color = Color.White.copy(alpha = 0.85f),
                            maxLines = 1
                        )
                    }
                }
                
                Spacer(modifier = Modifier.width(4.dp))
                
                // Connection strength (inline)
                val strengthColor = when (cousins.connectionStrength.lowercase()) {
                    "strong" -> Color(0xFF4CAF50)
                    "medium" -> Color(0xFFFFC107)
                    else -> Color(0xFF888888)
                }
                
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .background(
                            color = strengthColor,
                            shape = CircleShape
                        )
                )
                Text(
                    text = cousins.connectionStrength,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
            
            // Hint text for navigation
            Text(
                text = "💡 Tap company or writer to explore their universe",
                fontSize = 8.sp,
                fontWeight = FontWeight.Normal,
                color = Color(0xFF4DABF7).copy(alpha = messageAlpha * 0.7f),
                lineHeight = 10.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}
