package tn.esprit.MOVIQ.Views.Recommendation

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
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
    val filteredNodes by remember { derivedStateOf { viewModel.getFilteredNodes() } }
    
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
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = Color.White
            )
        } else if (errorMessage != null) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Erreur",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = errorMessage ?: "Une erreur est survenue",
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
                        navController.navigate("movie_detail/$movieId")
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
    
    Box(
        modifier = modifier
            .onSizeChanged { size ->
                canvasSize = androidx.compose.ui.geometry.Size(size.width.toFloat(), size.height.toFloat())
            }
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    onZoomChange((zoomLevel * zoom).coerceIn(0.5f, 5f))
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
            
            // Draw links first (behind nodes)
            universe.links.forEach { link ->
                val sourceNode = filteredNodes.find { it.id == link.source }
                val targetNode = filteredNodes.find { it.id == link.target }
                
                if (sourceNode != null && targetNode != null) {
                    val sourceX = centerX + (sourceNode.x.toFloat() * zoomLevel) + panOffset.x
                    val sourceY = centerY + (sourceNode.y.toFloat() * zoomLevel) + panOffset.y
                    val targetX = centerX + (targetNode.x.toFloat() * zoomLevel) + panOffset.x
                    val targetY = centerY + (targetNode.y.toFloat() * zoomLevel) + panOffset.y
                    
                    drawLine(
                        color = when (link.type) {
                            "rating" -> Color(0xFFFFD700).copy(alpha = 0.3f)
                            "genre" -> Color(0xFF4DABF7).copy(alpha = 0.3f)
                            else -> Color.White.copy(alpha = 0.2f)
                        },
                        start = Offset(sourceX, sourceY),
                        end = Offset(targetX, targetY),
                        strokeWidth = (link.strength.toFloat() * 3 * zoomLevel).coerceAtLeast(1f)
                    )
                }
            }
            
            // Draw nodes
            filteredNodes.forEach { node ->
                val nodeX = centerX + (node.x.toFloat() * zoomLevel) + panOffset.x
                val nodeY = centerY + (node.y.toFloat() * zoomLevel) + panOffset.y
                val nodeSize = (node.size.toFloat() * zoomLevel).coerceAtLeast(8f)
                
                val isSelected = selectedNode?.id == node.id
                
                // Node color based on rating
                val nodeColor = when {
                    node.rating != null && node.rating!! >= 8.0 -> Color(0xFFFFD700) // Gold
                    node.rating != null && node.rating!! >= 6.0 -> Color(0xFF4DABF7) // Blue
                    else -> Color(0xFF888888) // Gray
                }
                
                // Draw node circle
                drawCircle(
                    color = if (isSelected) Color(0xFFFF6B6B) else nodeColor,
                    radius = nodeSize,
                    center = Offset(nodeX, nodeY),
                    style = if (isSelected) {
                        Stroke(width = 4f * zoomLevel)
                    } else {
                        Fill
                    }
                )
                
                // Draw glow effect for selected node
                if (isSelected) {
                    drawCircle(
                        color = Color(0xFFFF6B6B).copy(alpha = 0.3f),
                        radius = nodeSize * 1.5f,
                        center = Offset(nodeX, nodeY)
                    )
                }
            }
        }
    }
}

@Composable
fun UniverseControls(
    viewModel: CinematicUniverseViewModel,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Zoom controls
        FloatingActionButton(
            onClick = { viewModel.zoomIn() },
            modifier = Modifier.size(48.dp),
            containerColor = Color.White.copy(alpha = 0.2f),
            contentColor = Color.White
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Zoom In")
        }
        
        FloatingActionButton(
            onClick = { viewModel.zoomOut() },
            modifier = Modifier.size(48.dp),
            containerColor = Color.White.copy(alpha = 0.2f),
            contentColor = Color.White
        ) {
            Icon(Icons.Filled.Remove, contentDescription = "Zoom Out")
        }
        
        FloatingActionButton(
            onClick = { viewModel.resetZoom() },
            modifier = Modifier.size(48.dp),
            containerColor = Color.White.copy(alpha = 0.2f),
            contentColor = Color.White
        ) {
            Icon(Icons.Filled.Refresh, contentDescription = "Reset")
        }
        
        // Filters button
        FloatingActionButton(
            onClick = { viewModel.toggleFilters() },
            modifier = Modifier.size(48.dp),
            containerColor = Color.White.copy(alpha = 0.2f),
            contentColor = Color.White
        ) {
            Icon(Icons.Filled.FilterList, contentDescription = "Filters")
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
                Text("Voir les détails", color = Color.White)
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
                    text = "Filtres",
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
                    text = "Note minimale: ${minRating?.let { String.format("%.1f", it) } ?: "Aucune"}",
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
                        Text("Réinitialiser")
                    }
                    
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF6B4CE5)
                        )
                    ) {
                        Text("Appliquer")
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

