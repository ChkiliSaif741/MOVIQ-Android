package tn.esprit.MOVIQ.Views.Recommendation

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.navigation.NavController
import coil.compose.AsyncImage
import tn.esprit.MOVIQ.Models.ActorRumor
import android.content.Context
import android.content.Intent
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import tn.esprit.MOVIQ.services.RecommendationService
import tn.esprit.MOVIQ.utils.KtorConfig
import java.text.SimpleDateFormat
import java.util.*
import kotlin.random.Random

@Composable
fun ActorRumorDetailScreen(
    navController: NavController,
    rumor: ActorRumor
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val httpClient = tn.esprit.MOVIQ.utils.KtorConfig.client
    val service = RecommendationService(httpClient)
    
    // Saved state
    var isBookmarked by remember { mutableStateOf(false) }
    var isLoadingBookmark by remember { mutableStateOf(false) }
    var showBookmarkSuccess by remember { mutableStateOf(false) }
    var showShareSuccess by remember { mutableStateOf(false) }
    var showConfetti by remember { mutableStateOf(false) }
    
    // Animation states
    val infiniteTransition = rememberInfiniteTransition(label = "detail")
    val shimmerOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2000f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer"
    )
    
    // Bookmark animation
    val bookmarkScale by animateFloatAsState(
        targetValue = if (showBookmarkSuccess) 1.3f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "bookmarkScale"
    )
    
    // Share animation
    val shareRotation by animateFloatAsState(
        targetValue = if (showShareSuccess) 360f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy
        ),
        label = "shareRotation"
    )
    
    var scrollOffset by remember { mutableStateOf(0f) }
    
    // Check if rumor is saved on load
    LaunchedEffect(rumor.id) {
        scope.launch {
            isBookmarked = service.isRumorSaved(rumor.id)
        }
    }
    
    // Type colors
    val typeColors = when (rumor.type) {
        "upcoming_project" -> listOf(Color(0xFF4DABF7), Color(0xFF3B82F6), Color(0xFF2563EB))
        "trending" -> listOf(Color(0xFFFF6B6B), Color(0xFFEF4444), Color(0xFFDC2626))
        "recent_release" -> listOf(Color(0xFF51CF66), Color(0xFF22C55E), Color(0xFF16A34A))
        else -> listOf(Color(0xFF845EF7), Color(0xFF6366F1), Color(0xFF4F46E5))
    }
    
    val typeLabel = when (rumor.type) {
        "upcoming_project" -> "🎬 Upcoming Project"
        "trending" -> "🔥 Trending Now"
        "recent_release" -> "✨ New Release"
        else -> "📰 Latest News"
    }
    
    // Entry animation
    var animated by remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        animated = true
    }
    
    val cardScale by animateFloatAsState(
        targetValue = if (animated) 1f else 0.8f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "cardScale"
    )
    
    val cardAlpha by animateFloatAsState(
        targetValue = if (animated) 1f else 0f,
        animationSpec = tween(600),
        label = "cardAlpha"
    )
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0F0C29),
                        Color(0xFF302B63),
                        Color(0xFF24243e),
                        Color(0xFF1a1a2e)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Hero Image Section with Parallax
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp)
            ) {
                // Background Image
                if (rumor.imageUrl != null) {
                    AsyncImage(
                        model = rumor.imageUrl,
                        contentDescription = rumor.title,
                        modifier = Modifier
                            .fillMaxSize()
                            .alpha(0.8f),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    colors = typeColors,
                                    start = Offset(0f, 0f),
                                    end = Offset(1000f, 1000f)
                                )
                            )
                    )
                }
                
                // Gradient Overlay
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.7f),
                                    Color.Black
                                )
                            )
                        )
                )
                
                // Shimmer Effect
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.1f),
                                    Color.Transparent
                                ),
                                start = Offset(shimmerOffset - 400f, 0f),
                                end = Offset(shimmerOffset, 0f)
                            )
                        )
                )
                
                // Back Button
                IconButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier
                        .padding(16.dp)
                        .background(
                            Color.Black.copy(alpha = 0.5f),
                            CircleShape
                        )
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                
                // Type Badge
                Card(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                        .scale(cardScale)
                        .alpha(cardAlpha),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.Transparent
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                Brush.linearGradient(
                                    colors = typeColors
                                ),
                                RoundedCornerShape(20.dp)
                            )
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = typeLabel,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            if (rumor.verified) {
                                Icon(
                                    imageVector = Icons.Default.Verified,
                                    contentDescription = "Verified",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
            
            // Content Section
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-40).dp)
                    .scale(cardScale)
                    .alpha(cardAlpha),
                shape = RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF1a1a2e)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                ) {
                    // Actor Profile Section
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Actor Avatar
                        if (rumor.actorProfileUrl != null) {
                            AsyncImage(
                                model = rumor.actorProfileUrl,
                                contentDescription = rumor.actorName,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .shadow(12.dp, CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            colors = typeColors
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = rumor.actorName.take(2).uppercase(),
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                        
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = rumor.actorName,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = formatRumorDate(rumor.date),
                                fontSize = 14.sp,
                                color = Color.White.copy(alpha = 0.6f)
                            )
                        }
                        
                        // Actor Detail Button
                        IconButton(
                            onClick = {
                                val encodedName = java.net.URLEncoder.encode(rumor.actorName, "UTF-8")
                                val encodedProfilePath = java.net.URLEncoder.encode(rumor.actorProfileUrl ?: "", "UTF-8")
                                navController.navigate("actorDetail/${rumor.actorId}/$encodedName//$encodedProfilePath")
                            },
                            modifier = Modifier
                                .background(
                                    Color.White.copy(alpha = 0.1f),
                                    CircleShape
                                )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "View Actor",
                                tint = Color.White
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Title
                    Text(
                        text = rumor.title,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        lineHeight = 36.sp
                    )
                    
                    Spacer(modifier = Modifier.height(20.dp))
                    
                    // Source and Date
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Source Badge
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White.copy(alpha = 0.1f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Article,
                                    contentDescription = null,
                                    tint = typeColors.first(),
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = rumor.source,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White
                                )
                            }
                        }
                        
                        // Date Badge
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White.copy(alpha = 0.1f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Schedule,
                                    contentDescription = null,
                                    tint = typeColors[1],
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = formatRumorDateFull(rumor.date),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(32.dp))
                    
                    // Content
                    Text(
                        text = rumor.content,
                        fontSize = 16.sp,
                        color = Color.White.copy(alpha = 0.9f),
                        lineHeight = 26.sp,
                        textAlign = TextAlign.Start
                    )
                    
                    Spacer(modifier = Modifier.height(40.dp))
                    
                    // Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Share Button with animation
                        Button(
                            onClick = {
                                scope.launch {
                                    showShareSuccess = true
                                    shareRumor(context, rumor)
                                    delay(1000)
                                    showShareSuccess = false
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .scale(if (showShareSuccess) 0.95f else 1f),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (showShareSuccess) typeColors[1] else Color.White.copy(alpha = 0.1f)
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Share",
                                tint = Color.White,
                                modifier = Modifier
                                    .size(20.dp)
                                    .graphicsLayer {
                                        rotationZ = shareRotation
                                    }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (showShareSuccess) "Shared!" else "Share",
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        
                        // Bookmark Button with animation
                        Button(
                            onClick = {
                                scope.launch {
                                    isLoadingBookmark = true
                                    val wasBookmarked = isBookmarked
                                    isBookmarked = !isBookmarked
                                    
                                    val success = if (isBookmarked) {
                                        service.saveRumor(rumor)
                                    } else {
                                        service.removeSavedRumor(rumor.id)
                                    }
                                    
                                    if (success) {
                                        showBookmarkSuccess = true
                                        showConfetti = true
                                        delay(500)
                                        showConfetti = false
                                        delay(300)
                                        showBookmarkSuccess = false
                                    } else {
                                        // Revert on failure
                                        isBookmarked = wasBookmarked
                                    }
                                    isLoadingBookmark = false
                                }
                            },
                            enabled = !isLoadingBookmark,
                            modifier = Modifier
                                .weight(1f)
                                .scale(bookmarkScale),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isBookmarked) typeColors.first() else Color.White.copy(alpha = 0.1f)
                            )
                        ) {
                            if (isLoadingBookmark) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                    contentDescription = "Bookmark",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when {
                                    isLoadingBookmark -> "Saving..."
                                    isBookmarked -> "Saved"
                                    else -> "Save"
                                },
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
        
        // Confetti overlay
        if (showConfetti) {
            ConfettiOverlay(colors = typeColors)
        }
    }
}

@Composable
private fun ConfettiOverlay(colors: List<Color>) {
    val particles = remember { (1..30).map { it } }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(1000f),
        contentAlignment = Alignment.TopCenter
    ) {
        particles.forEachIndexed { index, _ ->
            val startX = (Random.nextFloat() - 0.5f) * 800f
            val endX = startX + (Random.nextFloat() - 0.5f) * 400f
            val endY = 1500f + Random.nextFloat() * 300f
            val particleColor = colors[index % colors.size]
            val duration = 1500 + Random.nextInt(1000)
            
            val offsetY by animateFloatAsState(
                targetValue = endY,
                animationSpec = tween(
                    durationMillis = duration,
                    easing = LinearEasing
                ),
                label = "confettiY_$index"
            )
            
            val offsetX by animateFloatAsState(
                targetValue = endX,
                animationSpec = tween(
                    durationMillis = duration,
                    easing = LinearEasing
                ),
                label = "confettiX_$index"
            )
            
            val rotation by animateFloatAsState(
                targetValue = 720f,
                animationSpec = tween(
                    durationMillis = duration,
                    easing = LinearEasing
                ),
                label = "confettiRot_$index"
            )
            
            val alpha by animateFloatAsState(
                targetValue = 0f,
                animationSpec = tween(
                    durationMillis = duration,
                    delayMillis = (duration * 0.7).toInt(),
                    easing = LinearEasing
                ),
                label = "confettiAlpha_$index"
            )
            
            Box(
                modifier = Modifier
                    .offset(x = offsetX.dp, y = offsetY.dp)
                    .size(12.dp)
                    .alpha(alpha)
                    .graphicsLayer {
                        rotationZ = rotation
                    }
                    .background(
                        particleColor,
                        CircleShape
                    )
            )
        }
    }
}

private fun formatRumorDate(dateString: String): String {
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
        val outputFormat = SimpleDateFormat("MMM d", Locale.getDefault())
        val date = inputFormat.parse(dateString) ?: return dateString
        outputFormat.format(date)
    } catch (e: Exception) {
        dateString
    }
}

private fun formatRumorDateFull(dateString: String): String {
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
        val outputFormat = SimpleDateFormat("MMM d, yyyy 'at' h:mm a", Locale.getDefault())
        val date = inputFormat.parse(dateString) ?: return dateString
        outputFormat.format(date)
    } catch (e: Exception) {
        dateString
    }
}

private fun shareRumor(context: Context, rumor: ActorRumor) {
    val typeEmoji = when (rumor.type) {
        "upcoming_project" -> "🎬"
        "trending" -> "🔥"
        "recent_release" -> "✨"
        else -> "📰"
    }
    
    val shareText = buildString {
        appendLine("$typeEmoji ${rumor.title}")
        appendLine()
        appendLine(rumor.content)
        appendLine()
        appendLine("👤 ${rumor.actorName}")
        if (rumor.imageUrl != null) {
            appendLine()
            appendLine("📷 ${rumor.imageUrl}")
        }
        appendLine()
        appendLine("Shared from MOVIQ 🎬")
    }
    
    val sendIntent = Intent().apply {
        action = Intent.ACTION_SEND
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, shareText)
        putExtra(Intent.EXTRA_SUBJECT, rumor.title)
    }
    
    val shareIntent = Intent.createChooser(sendIntent, "Share rumor about ${rumor.actorName}")
    context.startActivity(shareIntent)
}

