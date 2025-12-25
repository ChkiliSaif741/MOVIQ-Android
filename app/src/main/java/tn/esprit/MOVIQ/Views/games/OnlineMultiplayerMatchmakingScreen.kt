package tn.esprit.MOVIQ.Views.games

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.*
import kotlinx.coroutines.delay
import tn.esprit.MOVIQ.R
import tn.esprit.MOVIQ.ModelViews.games.OnlineMultiplayerViewModel
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.barcode.common.Barcode
import androidx.compose.ui.platform.LocalContext

@Composable
fun OnlineMultiplayerMatchmakingScreen(
    viewModel: OnlineMultiplayerViewModel,
    onBack: () -> Unit
) {
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val selectedRounds by viewModel.selectedRounds.collectAsState()
    val selectedDifficulty by viewModel.selectedDifficulty.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()

    var showFriendsDialog by remember { mutableStateOf(false) }

    val joinCode by viewModel.joinCode.collectAsState()

    // Animation cycle
    val animations = listOf(R.raw.fire, R.raw.idea, R.raw.money)
    var animIndex by remember { mutableStateOf(0) }

    // Auto-open if private match is active
    LaunchedEffect(joinCode) {
        if (joinCode != null) {
            showFriendsDialog = true
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1600)
            animIndex = (animIndex + 1) % animations.size
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF000000),
                        Color(0xFF240027),
                        Color(0xFF3A0067)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        Icons.Default.ChevronLeft,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = "Online Multiplayer",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.weight(1f))

                // Balance for centering
                Icon(
                    Icons.Default.ChevronLeft,
                    contentDescription = null,
                    tint = Color.Transparent,
                    modifier = Modifier.size(48.dp)
                )
            }

            Spacer(modifier = Modifier.weight(0.4f))

            // Animation
            Crossfade(targetState = animIndex) { idx ->
                val composition by rememberLottieComposition(
                    LottieCompositionSpec.RawRes(animations[idx])
                )
                val progress by animateLottieCompositionAsState(
                    composition = composition,
                    iterations = LottieConstants.IterateForever
                )

                LottieAnimation(
                    composition = composition,
                    progress = { progress },
                    modifier = Modifier.size(150.dp)
                )
            }

            Spacer(modifier = Modifier.weight(0.4f))

            // Settings
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Rounds Selection
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Number of rounds",
                        color = Color.White.copy(0.9f),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        viewModel.roundsOptions.forEachIndexed { index, r ->
                            RoundChip(
                                value = r,
                                isSelected = selectedRounds == r,
                                onClick = { viewModel.updateSelectedRounds(r) }
                            )
                            if (index < viewModel.roundsOptions.size - 1) {
                                Spacer(Modifier.width(12.dp))
                            }
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Difficulty Selection
                SwipeSelector(
                    title = "Difficulty",
                    options = viewModel.difficulties,
                    selectedOption = selectedDifficulty,
                    onOptionChange = { option: String -> viewModel.updateSelectedDifficulty(option) }
                )

                Spacer(Modifier.height(4.dp))

                // Category Selection
                SwipeSelector(
                    title = "Category",
                    options = viewModel.categories,
                    selectedOption = selectedCategory,
                    onOptionChange = { option: String -> viewModel.updateSelectedCategory(option) }
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // Buttons Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Find Random Match
                Button(
                    onClick = { viewModel.findMatch(isPrivate = false) },
                    enabled = !isLoading,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isLoading) Color.White.copy(alpha = 0.2f) else Color(0xFF40B8FF)
                    ),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = "Find Match",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(vertical = 12.dp),
                            maxLines = 1
                        )
                    }
                }

                // Play with Friends
                Button(
                    onClick = { showFriendsDialog = true },
                    enabled = !isLoading,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isLoading) Color.White.copy(alpha = 0.2f) else Color(0xFF9C27B0)
                    ),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Text(
                        text = "Play with Friends",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(vertical = 12.dp),
                        maxLines = 1
                    )
                }
            }

            errorMessage?.let { error ->
                Text(
                    text = error,
                    color = Color(0xFFFFB5AB),
                    fontSize = 13.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
        }

        // Full Screen Overlay for Play with Friends
        AnimatedVisibility(
            visible = showFriendsDialog,
            enter = slideInHorizontally(initialOffsetX = { it }) + fadeIn(),
            exit = slideOutHorizontally(targetOffsetX = { it }) + fadeOut()
        ) {
            PlayWithFriendsScreen(
                viewModel = viewModel,
                onBack = { showFriendsDialog = false }
            )
        }
    }
}

@Composable
fun PlayWithFriendsScreen(
    viewModel: OnlineMultiplayerViewModel,
    onBack: () -> Unit
) {
    var isHostMode by remember { mutableStateOf(true) }
    var joinCodeInput by remember { mutableStateOf("") }
    val joinCode by viewModel.joinCode.collectAsState()
    val matchStatus by viewModel.matchStatus.collectAsState()
    val context = LocalContext.current
    
    // Auto-create private match when entering Host Mode
    LaunchedEffect(isHostMode) {
        if (isHostMode && joinCode == null) {
             viewModel.findMatch(isPrivate = true)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF000000), Color(0xFF240027), Color(0xFF3A0067))
                )
            )
            .pointerInput(Unit) {
                // Consume all touches to prevent interaction with background
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ChevronLeft, "Back", tint = Color.White)
                }
                Text(
                    text = "Play with Friends",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 16.dp)
                )
            }

            // Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(25.dp))
                    .background(Color.White.copy(alpha = 0.1f))
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(if (isHostMode) Color(0xFF9C27B0) else Color.Transparent)
                        .pointerInput(Unit) {
                            detectTapGestures { isHostMode = true }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text("Host", color = Color.White, fontWeight = FontWeight.SemiBold)
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(if (!isHostMode) Color(0xFF40B8FF) else Color.Transparent)
                        .pointerInput(Unit) {
                            detectTapGestures { isHostMode = false }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text("Join", color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Content
            if (isHostMode) {
                if (joinCode != null) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f)),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(24.dp).fillMaxWidth()
                        ) {
                            Text("YOUR CODE", color = Color.Gray, fontSize = 12.sp, letterSpacing = 2.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = joinCode!!,
                                color = Color(0xFFFFD700),
                                fontSize = 48.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 6.sp
                            )
                            Spacer(modifier = Modifier.height(24.dp))
                            
                            // QR Code
                            androidx.compose.foundation.Image(
                                painter = coil.compose.rememberAsyncImagePainter(
                                    model = "https://api.qrserver.com/v1/create-qr-code/?size=300x300&data=${joinCode}"
                                ),
                                contentDescription = "QR Code",
                                modifier = Modifier
                                    .size(200.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.White)
                                    .padding(8.dp)
                            )
                            
                            Spacer(modifier = Modifier.height(24.dp))
                            
                            if (matchStatus == "waiting") {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text("Waiting for friend to join...", color = Color.White.copy(alpha = 0.7f))
                                }
                            }
                        }
                    }
                } else {
                     CircularProgressIndicator(color = Color.White)
                }
            } else {
                // Join Mode
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Enter your friend's 6-digit code", color = Color.White.copy(alpha = 0.7f))
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    OutlinedTextField(
                        value = joinCodeInput,
                        onValueChange = { if (it.length <= 6) joinCodeInput = it },
                        textStyle = androidx.compose.ui.text.TextStyle(
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 4.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            color = Color.White
                        ),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF40B8FF),
                            unfocusedBorderColor = Color.Gray,
                            cursorColor = Color(0xFF40B8FF)
                        ),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp)
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Text("OR", color = Color.Gray, fontSize = 12.sp)
                    
                    Spacer(modifier = Modifier.height(24.dp))

                    OutlinedButton(
                        onClick = {
                             val options = GmsBarcodeScannerOptions.Builder()
                                .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                                .build()
                             val scanner = GmsBarcodeScanning.getClient(context, options)
                             scanner.startScan()
                                 .addOnSuccessListener { barcode ->
                                     barcode.rawValue?.let { code ->
                                         joinCodeInput = code
                                         viewModel.joinPrivateGame(code) // Auto join if scanned
                                     }
                                 }
                                 .addOnFailureListener {
                                     // Handle error
                                 }
                        },
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color(0xFF40B8FF)
                        ),
                        border = BorderStroke(1.dp, Color(0xFF40B8FF)),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Filled.QrCode, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Scan QR Code")
                    }
                    
                    Spacer(modifier = Modifier.height(32.dp))
                    
                    Button(
                        onClick = { viewModel.joinPrivateGame(joinCodeInput) },
                        enabled = joinCodeInput.length == 6,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF40B8FF)),
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Connect", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun RowScope.RoundChip(
    value: Int,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) {
                Color.White.copy(alpha = 0.2f)
            } else {
                Color.White.copy(alpha = 0.05f)
            }
        ),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (isSelected) {
                Color.White
            } else {
                Color.White.copy(alpha = 0.3f)
            }
        ),
        modifier = Modifier.weight(1f),
        contentPadding = PaddingValues(0.dp)
    ) {
        Text(
            text = "$value",
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(vertical = 8.dp)
        )
    }
}

@Composable
private fun SwipeSelector(
    title: String,
    options: List<String>,
    selectedOption: String,
    onOptionChange: (String) -> Unit
) {
    var index by remember(options) { mutableStateOf(options.indexOf(selectedOption).coerceAtLeast(0)) }
    var dragOffset by remember { mutableStateOf(0f) }
    val animatedOffset by animateDpAsState(
        targetValue = dragOffset.dp,
        animationSpec = tween(durationMillis = 300, easing = LinearEasing),
        label = "SwipeAnimation"
    )

    // Arrow pulse
    val arrowAlpha by rememberInfiniteTransition().animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = title,
            color = Color.White.copy(alpha = 0.9f),
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Swipe left or right",
            color = Color.White.copy(alpha = 0.5f),
            fontSize = 11.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = 0.1f))
                .pointerInput(options) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (dragOffset > 60) {
                                if (index > 0) {
                                    index--
                                    onOptionChange(options[index])
                                }
                            } else if (dragOffset < -60) {
                                if (index < options.lastIndex) {
                                    index++
                                    onOptionChange(options[index])
                                }
                            }
                            dragOffset = 0f
                        },
                        onHorizontalDrag = { _, dragAmount ->
                            dragOffset += dragAmount
                            // Resistance at edges
                            if ((index == 0 && dragOffset > 0) || (index == options.lastIndex && dragOffset < 0)) {
                                dragOffset -= dragAmount * 0.7f
                            }
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            // Animated arrows
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 15.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "◀",
                    color = Color.White.copy(
                        alpha = if (index > 0) arrowAlpha else 0.15f
                    ),
                    fontSize = 16.sp
                )
                Text(
                    "▶",
                    color = Color.White.copy(
                        alpha = if (index < options.lastIndex) arrowAlpha else 0.15f
                    ),
                    fontSize = 16.sp
                )
            }

            // Text with slide animation
            Box(
                modifier = Modifier.offset(x = animatedOffset),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = options[index],
                    fontSize = 19.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
