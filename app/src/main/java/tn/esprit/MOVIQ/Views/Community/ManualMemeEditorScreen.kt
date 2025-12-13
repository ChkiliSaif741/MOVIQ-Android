package tn.esprit.MOVIQ.Views.Community

import android.graphics.Bitmap
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.Canvas as AndroidCanvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculateCentroidSize
import androidx.compose.foundation.gestures.calculateRotation
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import coil.imageLoader
import coil.request.ImageRequest
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.ModelViews.MemeViewModel
import tn.esprit.MOVIQ.ui.theme.MoviqColors
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.sqrt

// ============================================================================
// DATA MODEL - Normalized Coordinates (0..1 relative to image bounds)
// ============================================================================

data class NormalizedTextItem(
    val id: String = UUID.randomUUID().toString(),
    var text: String = "TAP TO EDIT",
    var centerX: Float = 0.5f,      // 0.0 = left edge, 1.0 = right edge of image
    var centerY: Float = 0.5f,      // 0.0 = top edge, 1.0 = bottom edge of image
    var scale: Float = 1f,          // 1.0 = 48sp base size
    var rotation: Float = 0f,       // degrees
    var color: Color = Color.White
) {
    companion object {
        const val BASE_FONT_SIZE = 48f  // Base size at scale 1.0
        const val MIN_SCALE = 0.33f     // Allows ~16sp minimum
        const val MAX_SCALE = 2.5f      // Allows ~120sp maximum
    }
    
    val effectiveFontSize: Float get() = BASE_FONT_SIZE * scale
}

// Saver for rememberSaveable
val NormalizedTextItemSaver = Saver<NormalizedTextItem, Map<String, Any>>(
    save = { item ->
        mapOf(
            "id" to item.id,
            "text" to item.text,
            "centerX" to item.centerX,
            "centerY" to item.centerY,
            "scale" to item.scale,
            "rotation" to item.rotation,
            "color" to item.color.toArgb()
        )
    },
    restore = { map ->
        NormalizedTextItem(
            id = map["id"] as String,
            text = map["text"] as String,
            centerX = (map["centerX"] as Number).toFloat(),
            centerY = (map["centerY"] as Number).toFloat(),
            scale = (map["scale"] as Number).toFloat(),
            rotation = (map["rotation"] as Number).toFloat(),
            color = Color((map["color"] as Number).toInt())
        )
    }
)

// ============================================================================
// MAIN COMPOSABLE - Production-Ready Meme Editor
// ============================================================================

// Helper to calculate image rectangle based on aspect ratio
fun computeImageRect(canvasSize: IntSize, imageAspect: Float): Rect {
    if (canvasSize.width <= 0 || canvasSize.height <= 0) return Rect.Zero
    
    val canvasAspect = canvasSize.width.toFloat() / canvasSize.height.toFloat()
    
    return if (imageAspect > canvasAspect) {
        // Image wider than canvas - fit width, letterbox top/bottom
        val height = canvasSize.width / imageAspect
        val top = (canvasSize.height - height) / 2
        Rect(0f, top, canvasSize.width.toFloat(), top + height)
    } else {
        // Image taller than canvas - fit height, pillarbox left/right
        val width = canvasSize.height * imageAspect
        val left = (canvasSize.width - width) / 2
        Rect(left, 0f, left + width, canvasSize.height.toFloat())
    }
}

@Composable
fun ManualMemeEditorScreen(
    navController: NavController,
    templateId: String,
    templateName: String,
    templateUrl: String,
    viewModel: MemeViewModel
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val density = LocalDensity.current
    
    // State - using rememberSaveable for rotation survival
    var textItems by rememberSaveable { mutableStateOf(listOf<NormalizedTextItem>()) }
    var selectedItemId by rememberSaveable { mutableStateOf<String?>(null) }
    var editingItemId by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }
    
    // Canvas and image geometry
    // Canvas and image geometry
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var imageAspectRatio by remember { mutableStateOf(1f) }
    var imageRect by remember { mutableStateOf(Rect.Zero) }

    // Update imageRect whenever canvas or aspect ratio changes
    LaunchedEffect(canvasSize, imageAspectRatio) {
        if (canvasSize.width > 0 && canvasSize.height > 0 && imageAspectRatio > 0) {
            imageRect = computeImageRect(canvasSize, imageAspectRatio)
        }
    }
    
    // Colors
    val accentColor = Color(0xFF00FFFF)
    val backgroundColor = Color(0xFF0A0A0F)
    val surfaceColor = Color(0xFF1A1A1F)
    
    // ========================================================================
    // COORDINATE CONVERSION HELPERS
    // ========================================================================
    
    fun normalizedToPixel(nx: Float, ny: Float): Offset {
        return Offset(
            x = imageRect.left + nx * imageRect.width,
            y = imageRect.top + ny * imageRect.height
        )
    }
    
    fun pixelToNormalized(px: Float, py: Float): Pair<Float, Float> {
        if (imageRect.width <= 0 || imageRect.height <= 0) return 0.5f to 0.5f
        return Pair(
            ((px - imageRect.left) / imageRect.width).coerceIn(0f, 1f),
            ((py - imageRect.top) / imageRect.height).coerceIn(0f, 1f)
        )
    }
    

    
    // ========================================================================
    // HELPER FUNCTIONS
    // ========================================================================
    
    fun addTextItem() {
        val newItem = NormalizedTextItem(
            text = "TAP TO EDIT",
            centerX = 0.5f,
            centerY = 0.5f,
            scale = 1f
        )
        textItems = textItems + newItem
        selectedItemId = newItem.id
        editingItemId = null
    }
    
    fun deleteSelectedItem() {
        selectedItemId?.let { id ->
            textItems = textItems.filter { it.id != id }
            selectedItemId = null
            editingItemId = null
        }
    }
    
    fun updateItem(itemId: String, transform: (NormalizedTextItem) -> NormalizedTextItem) {
        textItems = textItems.map { if (it.id == itemId) transform(it) else it }
    }
    
    fun deselectAll() {
        selectedItemId = null
        editingItemId = null
        focusManager.clearFocus()
    }
    
    fun hitTest(pixelX: Float, pixelY: Float): NormalizedTextItem? {
        return textItems.lastOrNull { item ->
            val pos = normalizedToPixel(item.centerX, item.centerY)
            val hitRadius = (item.effectiveFontSize * item.text.length * 0.35f + 40f) * density.density
            val distance = sqrt((pixelX - pos.x) * (pixelX - pos.x) + (pixelY - pos.y) * (pixelY - pos.y))
            distance <= hitRadius
        }
    }
    
    // ========================================================================
    // SAVE MEME - Frontend-Only Rendering
    // ========================================================================
    
    fun saveMeme() {
        isSaving = true
        deselectAll()
        
        coroutineScope.launch {
            try {
                val loader = context.imageLoader
                val request = ImageRequest.Builder(context)
                    .data(templateUrl)
                    .allowHardware(false)
                    .build()
                
                val result = loader.execute(request)
                val drawable = result.drawable ?: run {
                    isSaving = false
                    return@launch
                }
                
                val originalWidth = drawable.intrinsicWidth
                val originalHeight = drawable.intrinsicHeight
                
                // Target: 1080 width, preserve aspect ratio
                val targetWidth = 1080
                val targetHeight = (1080f * originalHeight / originalWidth).toInt()
                
                val bitmap = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
                val canvas = AndroidCanvas(bitmap)
                
                // Draw background image
                drawable.setBounds(0, 0, targetWidth, targetHeight)
                drawable.draw(canvas)
                
                // Setup text paint (Impact style)
                val textPaint = Paint().apply {
                    isAntiAlias = true
                    textAlign = Paint.Align.CENTER
                    typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
                }
                
                val strokePaint = Paint().apply {
                    isAntiAlias = true
                    textAlign = Paint.Align.CENTER
                    typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
                    style = Paint.Style.STROKE
                }
                
                // Draw all text items
                textItems.forEach { item ->
                    val x = item.centerX * targetWidth
                    val y = item.centerY * targetHeight
                    // Scale factor to match editor appearance
                    val scaleFactor = targetWidth.toFloat() / canvasSize.width.toFloat()
                    val fontSize = item.effectiveFontSize * scaleFactor * density.density
                    
                    textPaint.textSize = fontSize
                    textPaint.color = item.color.toArgb()
                    
                    strokePaint.textSize = fontSize
                    strokePaint.strokeWidth = fontSize / 12f
                    // Auto stroke color based on text color
                    strokePaint.color = if (item.color == Color.Black || item.color == Color(0xFF000000)) {
                        android.graphics.Color.WHITE
                    } else {
                        android.graphics.Color.BLACK
                    }
                    
                    canvas.save()
                    canvas.translate(x, y)
                    canvas.rotate(item.rotation)
                    
                    // Draw stroke then fill - use 0f for y to center properly
                    // Use FontMetrics for better vertical centering
                    val fontMetrics = textPaint.fontMetrics
                    val yOffset = -(fontMetrics.descent + fontMetrics.ascent) / 2f
                    
                    canvas.drawText(item.text, 0f, yOffset, strokePaint)
                    canvas.drawText(item.text, 0f, yOffset, textPaint)
                    
                    canvas.restore()
                }
                
                // Watermark
                val watermarkPaint = Paint().apply {
                    isAntiAlias = true
                    textAlign = Paint.Align.RIGHT
                    textSize = 28f * (targetWidth / 1080f)
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    color = android.graphics.Color.WHITE
                    alpha = 180
                }
                val watermarkStroke = Paint(watermarkPaint).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 3f
                    color = android.graphics.Color.BLACK
                    alpha = 180
                }
                canvas.drawText("@MOVIQ", targetWidth - 20f, targetHeight - 20f, watermarkStroke)
                canvas.drawText("@MOVIQ", targetWidth - 20f, targetHeight - 20f, watermarkPaint)
                
                // Save to file
                val file = File(context.cacheDir, "meme_${System.currentTimeMillis()}.png")
                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
                
                // Upload
                viewModel.uploadManualMeme(
                    file = file,
                    templateId = templateId,
                    templateName = templateName,
                    captions = emptyMap(), // Text baked into image
                    onSuccess = {
                        isSaving = false
                        navController.popBackStack()
                    },
                    onError = {
                        isSaving = false
                    }
                )
            } catch (e: Exception) {
                e.printStackTrace()
                isSaving = false
            }
        }
    }
    
    // ========================================================================
    // UI
    // ========================================================================
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar
            TopBar(
                onClose = { navController.popBackStack() },
                onSave = { saveMeme() },
                isSaving = isSaving,
                accentColor = accentColor
            )
            
            // Canvas Area
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(8.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(surfaceColor)
                    .onGloballyPositioned { coordinates ->
                        canvasSize = coordinates.size
                    }
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            val hit = hitTest(offset.x, offset.y)
                            if (hit != null) {
                                if (selectedItemId == hit.id) {
                                    editingItemId = hit.id
                                } else {
                                    selectedItemId = hit.id
                                    editingItemId = null
                                }
                            } else {
                                deselectAll()
                            }
                        }
                    }
            ) {
                // Background Image with aspect ratio tracking
                Image(
                    painter = rememberAsyncImagePainter(
                        ImageRequest.Builder(context)
                            .data(templateUrl)
                            .build(),
                        onSuccess = { state ->
                            val intrinsicSize = state.result.drawable.let {
                                it.intrinsicWidth.toFloat() to it.intrinsicHeight.toFloat()
                            }
                            if (intrinsicSize.first > 0 && intrinsicSize.second > 0) {
                                imageAspectRatio = intrinsicSize.first / intrinsicSize.second
                            }
                        }
                    ),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
                
                // Text Items
                textItems.forEach { item ->
                    val pixelPos = normalizedToPixel(item.centerX, item.centerY)
                    
                    DraggableTextItem(
                        item = item,
                        pixelX = pixelPos.x,
                        pixelY = pixelPos.y,
                        isSelected = selectedItemId == item.id,
                        isEditing = editingItemId == item.id,
                        accentColor = accentColor,
                        onSelect = {
                            selectedItemId = item.id
                            editingItemId = null
                        },
                        onStartEdit = {
                            selectedItemId = item.id
                            editingItemId = item.id
                        },
                        onEndEdit = {
                            editingItemId = null
                        },
                        onTextChange = { newText ->
                            updateItem(item.id) { it.copy(text = newText) }
                        },
                        onPositionChange = { dx, dy ->
                            val currentPixel = normalizedToPixel(item.centerX, item.centerY)
                            val newPixel = Offset(currentPixel.x + dx, currentPixel.y + dy)
                            val (nx, ny) = pixelToNormalized(newPixel.x, newPixel.y)
                            updateItem(item.id) { it.copy(centerX = nx, centerY = ny) }
                        },
                        onScaleChange = { scaleDelta ->
                            updateItem(item.id) { 
                                it.copy(scale = (it.scale * scaleDelta).coerceIn(
                                    NormalizedTextItem.MIN_SCALE, 
                                    NormalizedTextItem.MAX_SCALE
                                ))
                            }
                        },
                        onRotationChange = { rotationDelta ->
                            updateItem(item.id) { it.copy(rotation = it.rotation + rotationDelta) }
                        },
                        onDelete = { deleteSelectedItem() }
                    )
                }
                
                // Floating Add Button
                FloatingActionButton(
                    onClick = { addTextItem() },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp),
                    containerColor = MoviqColors.PurpleGradientStart,
                    contentColor = Color.White
                ) {
                    Icon(Icons.Default.Add, "Add Text")
                }
            }
            
            // Bottom Toolbar
            if (selectedItemId != null) {
                BottomToolbar(
                    selectedItem = textItems.find { it.id == selectedItemId },
                    accentColor = accentColor,
                    surfaceColor = surfaceColor,
                    onColorChange = { color ->
                        selectedItemId?.let { id ->
                            updateItem(id) { it.copy(color = color) }
                        }
                    },
                    onScaleChange = { scale ->
                        selectedItemId?.let { id ->
                            updateItem(id) { it.copy(scale = scale) }
                        }
                    },
                    onRotationChange = { rotation ->
                        selectedItemId?.let { id ->
                            updateItem(id) { it.copy(rotation = rotation) }
                        }
                    },
                    onDelete = { deleteSelectedItem() }
                )
            }
        }
        
        // Saving Overlay
        if (isSaving) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.8f)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = accentColor, strokeWidth = 3.dp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Creating your meme...", color = Color.White, fontSize = 16.sp)
                }
            }
        }
    }
}

// ============================================================================
// TOP BAR
// ============================================================================

@Composable
private fun TopBar(
    onClose: () -> Unit,
    onSave: () -> Unit,
    isSaving: Boolean,
    accentColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onClose) {
            Icon(Icons.Default.Close, "Close", tint = Color.White)
        }
        
        Button(
            onClick = onSave,
            enabled = !isSaving,
            colors = ButtonDefaults.buttonColors(
                containerColor = accentColor,
                contentColor = Color.Black
            ),
            shape = RoundedCornerShape(20.dp)
        ) {
            if (isSaving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    color = Color.Black,
                    strokeWidth = 2.dp
                )
            } else {
                Icon(Icons.Default.Check, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Save", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ============================================================================
// DRAGGABLE TEXT ITEM - 60 FPS Smooth Gestures
// ============================================================================

@Composable
private fun DraggableTextItem(
    item: NormalizedTextItem,
    pixelX: Float,
    pixelY: Float,
    isSelected: Boolean,
    isEditing: Boolean,
    accentColor: Color,
    onSelect: () -> Unit,
    onStartEdit: () -> Unit,
    onEndEdit: () -> Unit,
    onTextChange: (String) -> Unit,
    onPositionChange: (Float, Float) -> Unit,
    onScaleChange: (Float) -> Unit,
    onRotationChange: (Float) -> Unit,
    onDelete: () -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    val density = LocalDensity.current
    
    // Track drag offset locally for smooth dragging
    var dragOffsetX by remember { mutableStateOf(0f) }
    var dragOffsetY by remember { mutableStateOf(0f) }
    
    LaunchedEffect(isEditing) {
        if (isEditing) focusRequester.requestFocus()
    }
    
    val fontSize = item.effectiveFontSize
    val strokeColor = if (item.color == Color.Black) Color.White else Color.Black
    
    Box(
        modifier = Modifier
            .offset(
                x = with(density) { (pixelX + dragOffsetX).toDp() },
                y = with(density) { (pixelY + dragOffsetY).toDp() }
            )
            .layout { measurable, constraints ->
                val placeable = measurable.measure(constraints)
                layout(placeable.width, placeable.height) {
                    // Center the item at (0,0) relative to the offset position
                    // The offset modifier above places top-left at (pixelX, pixelY)
                    // We shift by -width/2, -height/2 to make (pixelX, pixelY) the center
                    placeable.placeRelative(-placeable.width / 2, -placeable.height / 2)
                }
            }
            .graphicsLayer(
                rotationZ = item.rotation
            )
            .zIndex(if (isSelected) 1000f else 0f)
            .then(
                if (!isEditing) {
                    Modifier.pointerInput(item.id) {
                        detectDragGesturesAfterLongPress(
                            onDragStart = { onSelect() },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                dragOffsetX += dragAmount.x
                                dragOffsetY += dragAmount.y
                            },
                            onDragEnd = {
                                onPositionChange(dragOffsetX, dragOffsetY)
                                dragOffsetX = 0f
                                dragOffsetY = 0f
                            },
                            onDragCancel = {
                                dragOffsetX = 0f
                                dragOffsetY = 0f
                            }
                        )
                    }.pointerInput(item.id) {
                        detectDragGestures(
                            onDragStart = { onSelect() },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                dragOffsetX += dragAmount.x
                                dragOffsetY += dragAmount.y
                            },
                            onDragEnd = {
                                onPositionChange(dragOffsetX, dragOffsetY)
                                dragOffsetX = 0f
                                dragOffsetY = 0f
                            },
                            onDragCancel = {
                                dragOffsetX = 0f
                                dragOffsetY = 0f
                            }
                        )
                    }.pointerInput(item.id) {
                        detectTapGestures(
                            onTap = { onSelect() },
                            onDoubleTap = { onStartEdit() }
                        )
                    }.pointerInput(item.id) {
                        // Multi-touch for scale + rotate
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false)
                            do {
                                val event = awaitPointerEvent()
                                val pointers = event.changes.filter { it.pressed }
                                if (pointers.size >= 2) {
                                    val zoom = event.calculateZoom()
                                    val rotation = event.calculateRotation()
                                    if (zoom != 1f) onScaleChange(zoom)
                                    if (rotation != 0f) onRotationChange(rotation * (180f / PI.toFloat()))
                                    pointers.forEach { it.consume() }
                                }
                            } while (event.changes.any { it.pressed })
                        }
                    }
                } else Modifier
            )
    ) {
        // Selection UI
        if (isSelected && !isEditing) {
            // Glowing border effect
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .drawBehind {
                        val padding = 16.dp.toPx()
                        drawRoundRect(
                            color = accentColor,
                            topLeft = Offset(-padding, -padding),
                            size = Size(size.width + padding * 2, size.height + padding * 2),
                            style = Stroke(
                                width = 2.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 5f))
                            ),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(8.dp.toPx())
                        )
                    }
            )
            
            // Corner handles
            val handlePositions = listOf(
                Alignment.TopStart to Offset(-20f, -20f),
                Alignment.TopEnd to Offset(20f, -20f),
                Alignment.BottomStart to Offset(-20f, 20f),
                Alignment.BottomEnd to Offset(20f, 20f)
            )
            handlePositions.forEach { (alignment, _) ->
                Box(
                    modifier = Modifier
                        .align(alignment)
                        .offset(
                            x = when (alignment) {
                                Alignment.TopStart, Alignment.BottomStart -> (-16).dp
                                else -> 16.dp
                            },
                            y = when (alignment) {
                                Alignment.TopStart, Alignment.TopEnd -> (-16).dp
                                else -> 16.dp
                            }
                        )
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                        .border(2.dp, Color.White, CircleShape)
                )
            }
            
            // Delete button
            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-32).dp)
                    .size(28.dp)
                    .background(Color(0xFFE53935), CircleShape)
            ) {
                Icon(
                    Icons.Default.Delete,
                    "Delete",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
            
            // Size indicator
            Text(
                text = "${item.effectiveFontSize.toInt()}sp",
                color = accentColor,
                fontSize = 10.sp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = 28.dp)
                    .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
        
        // Text content
        Box(
            modifier = Modifier
                .wrapContentSize()
                .shadow(if (isSelected) 8.dp else 2.dp, RoundedCornerShape(4.dp))
                .background(
                    if (isEditing) Color.White.copy(alpha = 0.95f)
                    else Color.Transparent,
                    RoundedCornerShape(4.dp)
                )
                .padding(horizontal = 8.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isEditing) {
                BasicTextField(
                    value = item.text,
                    onValueChange = onTextChange,
                    textStyle = TextStyle(
                        color = Color.Black,
                        fontSize = fontSize.sp,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center
                    ),
                    modifier = Modifier
                        .widthIn(min = 100.dp, max = 300.dp)
                        .focusRequester(focusRequester),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { onEndEdit() }),
                    singleLine = true
                )
            } else {
                // Meme text with stroke
                Box {
                    Text(
                        text = item.text,
                        style = TextStyle(
                            color = strokeColor,
                            fontSize = fontSize.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.SansSerif,
                            textAlign = TextAlign.Center,
                            drawStyle = Stroke(width = fontSize / 6f)
                        )
                    )
                    Text(
                        text = item.text,
                        style = TextStyle(
                            color = item.color,
                            fontSize = fontSize.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.SansSerif,
                            textAlign = TextAlign.Center
                        )
                    )
                }
            }
        }
    }
}

// ============================================================================
// BOTTOM TOOLBAR
// ============================================================================

@Composable
private fun BottomToolbar(
    selectedItem: NormalizedTextItem?,
    accentColor: Color,
    surfaceColor: Color,
    onColorChange: (Color) -> Unit,
    onScaleChange: (Float) -> Unit,
    onRotationChange: (Float) -> Unit,
    onDelete: () -> Unit
) {
    val colors = listOf(
        Color.White, Color.Black, Color.Yellow,
        Color.Red, Color.Green, Color.Blue,
        Color.Magenta, Color.Cyan, Color(0xFFFF6B00)
    )
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(surfaceColor)
            .padding(16.dp)
    ) {
        if (selectedItem != null) {
            Text("Color", color = Color.Gray, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                colors.forEach { color ->
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (selectedItem.color == color) 3.dp else 1.dp,
                                color = if (selectedItem.color == color) accentColor else Color.Gray,
                                shape = CircleShape
                            )
                            .clickable { onColorChange(color) }
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Size slider
            Text(
                "Size: ${selectedItem.effectiveFontSize.toInt()}sp",
                color = accentColor,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            
            Slider(
                value = selectedItem.scale,
                onValueChange = { onScaleChange(it) },
                valueRange = NormalizedTextItem.MIN_SCALE..NormalizedTextItem.MAX_SCALE,
                steps = 20,
                colors = SliderDefaults.colors(
                    thumbColor = accentColor,
                    activeTrackColor = accentColor,
                    inactiveTrackColor = Color.Gray.copy(alpha = 0.3f)
                )
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Rotation slider
            Text(
                "Rotation: ${selectedItem.rotation.toInt()}°",
                color = accentColor,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            
            Slider(
                value = selectedItem.rotation,
                onValueChange = { onRotationChange(it) },
                valueRange = -180f..180f,
                steps = 36,
                colors = SliderDefaults.colors(
                    thumbColor = accentColor,
                    activeTrackColor = accentColor,
                    inactiveTrackColor = Color.Gray.copy(alpha = 0.3f)
                )
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Button(
                onClick = onDelete,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Delete, null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Delete Text")
            }
        }
    }
}
