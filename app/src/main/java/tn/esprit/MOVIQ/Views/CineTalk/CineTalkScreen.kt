package tn.esprit.MOVIQ.Views.CineTalk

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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import tn.esprit.MOVIQ.Models.CineTalkCharacter
import tn.esprit.MOVIQ.Models.CineTalkMessage
import tn.esprit.MOVIQ.ViewModel.CineTalkViewModel
import tn.esprit.MOVIQ.utils.VoiceManager
import androidx.compose.ui.platform.LocalContext
import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

@Composable
fun CineTalkScreen(
    viewModel: CineTalkViewModel,
    onNavigateBack: () -> Unit
) {
    val characters by viewModel.characters.collectAsState()
    val selectedCharacter by viewModel.selectedCharacter.collectAsState()
    val messages by viewModel.messages.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    if (selectedCharacter == null) {
        CharacterSelectionScreen(
            characters = characters,
            isLoading = isLoading,
            movieTitle = viewModel.movieTitle,
            onSelectCharacter = { viewModel.selectCharacter(it) },
            onBack = onNavigateBack
        )
    } else {
        ChatScreen(
            character = selectedCharacter!!,
            messages = messages,
            isLoading = isLoading,
            onSendMessage = { viewModel.sendMessage(it) },
            onBack = { viewModel.clearSelection() }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharacterSelectionScreen(
    characters: List<CineTalkCharacter>,
    isLoading: Boolean,
    movieTitle: String? = null,
    onSelectCharacter: (CineTalkCharacter) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ciné-Talk", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF141414),
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        containerColor = Color(0xFF141414)
    ) { padding ->
        if (isLoading && characters.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFFE50914))
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text(
                        if (movieTitle != null) "Chat about $movieTitle" else "Choose a Character",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Text(
                        if (movieTitle != null) "Chat with the cast and crew of this film." else "Chat with your favorite movie icons powered by AI.",
                        color = Color.Gray,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                }

                items(characters) { character ->
                    CharacterCard(character, onSelectCharacter)
                }
            }
        }
    }
}

@Composable
fun CharacterCard(
    character: CineTalkCharacter,
    onClick: (CineTalkCharacter) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick(character) },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1F1F1F))
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = character.avatarUrl,
                contentDescription = character.name,
                modifier = Modifier
                    .size(76.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        character.name,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    
                    character.role?.let { role ->
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = role,
                            modifier = Modifier
                                .background(
                                    if (role == "Director") Color(0xFF9C27B0) else Color(0xFF2196F3),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                character.character?.let { characterName ->
                    Text(
                        text = "as $characterName",
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                }

                Text(
                    character.movieTitle ?: character.movie,
                    color = Color(0xFFE50914),
                    fontSize = 14.sp
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    character: CineTalkCharacter,
    messages: List<CineTalkMessage>,
    isLoading: Boolean,
    onSendMessage: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val voiceManager = remember { VoiceManager(context) }
    var inputText by remember { mutableStateOf("") }
    var autoPlayVoice by remember { mutableStateOf(true) }
    
    // Animated gradient for header
    val infiniteTransition = rememberInfiniteTransition(label = "headerGradient")
    val gradientOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = androidx.compose.animation.core.LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "headerGradient"
    )
    
    // Permission launcher for microphone
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            voiceManager.startRecording { text ->
                inputText = text
            }
        } else {
            voiceManager.errorMessage = "Microphone permission is required for voice input"
        }
    }
    
    // Auto-play voice for character responses
    LaunchedEffect(messages.size) {
        if (autoPlayVoice && messages.isNotEmpty()) {
            val lastMessage = messages.last()
            if (!lastMessage.isUser && !voiceManager.isSpeaking) {
                voiceManager.speak(lastMessage.text, character.gender)
            }
        }
    }
    
    // Cleanup on dispose
    DisposableEffect(Unit) {
        onDispose {
            voiceManager.cleanup()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Animated gradient background
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF0F0C29),
                            Color(0xFF302B63),
                            Color(0xFF24243e),
                            Color(0xFF1a1a2e)
                        ),
                        start = androidx.compose.ui.geometry.Offset(gradientOffset, gradientOffset),
                        end = androidx.compose.ui.geometry.Offset(gradientOffset + 1000f, gradientOffset + 1000f)
                    )
                )
        )
        
        Scaffold(
            topBar = {
                // Enhanced Header with animated gradient
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF1F1F1F).copy(alpha = 0.95f),
                                    Color(0xFF141414).copy(alpha = 0.95f)
                                )
                            )
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(40.dp)
                                .background(
                                    Color.White.copy(alpha = 0.1f),
                                    shape = CircleShape
                                )
                        ) {
                            Icon(
                                Icons.Default.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White
                            )
                        }
                        
                        Spacer(modifier = Modifier.width(12.dp))
                        
                        // Character avatar with glow effect
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .shadow(
                                    elevation = 8.dp,
                                    shape = CircleShape,
                                    spotColor = Color(0xFFE50914).copy(alpha = 0.5f)
                                )
                        ) {
                            AsyncImage(
                                model = character.avatarUrl,
                                contentDescription = null,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .background(
                                        Brush.radialGradient(
                                            colors = listOf(
                                                Color(0xFFE50914).copy(alpha = 0.3f),
                                                Color.Transparent
                                            )
                                        )
                                    ),
                                contentScale = ContentScale.Crop
                            )
                        }
                        
                        Spacer(modifier = Modifier.width(12.dp))
                        
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = character.name,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(Color.Green, shape = CircleShape)
                                        .shadow(
                                            elevation = 4.dp,
                                            shape = CircleShape,
                                            spotColor = Color.Green.copy(alpha = 0.8f)
                                        )
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (voiceManager.isSpeaking) "Speaking..." else "Active now",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                        
                        // Voice toggle button with enhanced styling
                        IconButton(
                            onClick = {
                                autoPlayVoice = !autoPlayVoice
                                if (!autoPlayVoice) {
                                    voiceManager.stopSpeaking()
                                }
                            },
                            modifier = Modifier
                                .size(40.dp)
                                .background(
                                    if (autoPlayVoice) Color(0xFFE50914).copy(alpha = 0.2f) else Color.White.copy(alpha = 0.1f),
                                    shape = CircleShape
                                )
                        ) {
                            Icon(
                                if (autoPlayVoice) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                                contentDescription = if (autoPlayVoice) "Voice On" else "Voice Off",
                                tint = if (autoPlayVoice) Color(0xFFE50914) else Color.Gray,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            },
            containerColor = Color.Transparent,
        bottomBar = {
            Column {
                // Enhanced Voice recording indicator with animated audio level
                if (voiceManager.isRecording) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFFE50914).copy(alpha = 0.9f),
                                        Color(0xFFFF5A5F).copy(alpha = 0.8f)
                                    )
                                )
                            )
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                // Pulsing recording indicator
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .background(Color.White, shape = CircleShape)
                                        .shadow(
                                            elevation = 8.dp,
                                            shape = CircleShape,
                                            spotColor = Color.Red.copy(alpha = 0.8f)
                                        )
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = if (voiceManager.recognizedText.isNotEmpty()) 
                                        voiceManager.recognizedText else "Listening...",
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            
                            // Enhanced Audio level indicator with animation
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Animated audio level bars
                                repeat(7) { index ->
                                    val barHeight = (6 + index * 3) * voiceManager.audioLevel.coerceIn(0f, 1f)
                                    val isActive = voiceManager.audioLevel > index * 0.15f
                                    Box(
                                        modifier = Modifier
                                            .width(3.dp)
                                            .height(barHeight.dp.coerceAtLeast(4.dp))
                                            .background(
                                                brush = if (isActive) {
                                                    Brush.verticalGradient(
                                                        colors = listOf(
                                                            Color.Green,
                                                            Color(0xFF00FF88)
                                                        )
                                                    )
                                                } else {
                                                    Brush.verticalGradient(
                                                        colors = listOf(
                                                            Color.White.copy(alpha = 0.3f),
                                                            Color.White.copy(alpha = 0.2f)
                                                        )
                                                    )
                                                },
                                                shape = RoundedCornerShape(2.dp)
                                            )
                                            .padding(horizontal = 1.5.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = if (voiceManager.audioLevel < 0.1f) 
                                        "Parlez plus fort" else "Microphone actif",
                                    color = Color.White.copy(alpha = 0.9f),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
                
                // Enhanced Input Area with glassmorphism
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF1F1F1F).copy(alpha = 0.95f),
                                    Color(0xFF141414).copy(alpha = 0.95f)
                                )
                            )
                        )
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Enhanced Microphone button with glow
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .shadow(
                                    elevation = if (voiceManager.isRecording) 12.dp else 6.dp,
                                    shape = CircleShape,
                                    spotColor = if (voiceManager.isRecording) 
                                        Color(0xFFE50914).copy(alpha = 0.6f) else Color.Transparent
                                )
                        ) {
                            IconButton(
                                onClick = {
                                    if (voiceManager.isRecording) {
                                        voiceManager.stopRecording()
                                    } else {
                                        val permission = android.content.pm.PackageManager.PERMISSION_GRANTED
                                        val hasPermission = android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.M ||
                                            context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == permission
                                        
                                        if (hasPermission) {
                                            voiceManager.startRecording { text ->
                                                inputText = text
                                            }
                                        } else {
                                            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                        }
                                    }
                                },
                                enabled = !isLoading,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        brush = if (voiceManager.isRecording) {
                                            Brush.radialGradient(
                                                colors = listOf(
                                                    Color(0xFFE50914),
                                                    Color(0xFFFF5A5F)
                                                )
                                            )
                                        } else {
                                            Brush.radialGradient(
                                                colors = listOf(
                                                    Color(0xFF2B2B2B),
                                                    Color(0xFF1F1F1F)
                                                )
                                            )
                                        },
                                        shape = CircleShape
                                    )
                            ) {
                                Icon(
                                    if (voiceManager.isRecording) Icons.Default.Stop else Icons.Default.Mic,
                                    contentDescription = if (voiceManager.isRecording) "Stop" else "Record",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        
                        // Enhanced Text field with glassmorphism
                        OutlinedTextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            placeholder = { 
                                Text(
                                    "Type a message...", 
                                    color = Color.Gray.copy(alpha = 0.6f),
                                    fontSize = 15.sp
                                ) 
                            },
                            modifier = Modifier
                                .weight(1f)
                                .shadow(
                                    elevation = 4.dp,
                                    shape = RoundedCornerShape(28.dp),
                                    spotColor = Color.Black.copy(alpha = 0.3f)
                                ),
                            shape = RoundedCornerShape(28.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFFE50914).copy(alpha = 0.5f),
                                unfocusedBorderColor = Color.Transparent,
                                focusedContainerColor = Color(0xFF2B2B2B).copy(alpha = 0.8f),
                                unfocusedContainerColor = Color(0xFF2B2B2B).copy(alpha = 0.8f),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                cursorColor = Color(0xFFE50914)
                            ),
                            maxLines = 3,
                            textStyle = androidx.compose.ui.text.TextStyle(
                                fontSize = 15.sp,
                                color = Color.White
                            )
                        )
                        
                        // Enhanced Send button with gradient and glow
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .shadow(
                                    elevation = if (inputText.isNotBlank() && !isLoading) 12.dp else 0.dp,
                                    shape = CircleShape,
                                    spotColor = Color(0xFFE50914).copy(alpha = 0.5f)
                                )
                        ) {
                            IconButton(
                                onClick = {
                                    if (inputText.isNotBlank()) {
                                        onSendMessage(inputText)
                                        inputText = ""
                                    }
                                },
                                enabled = !isLoading && inputText.isNotBlank(),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        brush = if (inputText.isNotBlank() && !isLoading) {
                                            Brush.linearGradient(
                                                colors = listOf(
                                                    Color(0xFFE50914),
                                                    Color(0xFFFF5A5F)
                                                )
                                            )
                                        } else {
                                            Brush.radialGradient(
                                                colors = listOf(
                                                    Color(0xFF2B2B2B),
                                                    Color(0xFF1F1F1F)
                                                )
                                            )
                                        },
                                        shape = CircleShape
                                    )
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(24.dp),
                                        color = Color.White,
                                        strokeWidth = 2.5.dp
                                    )
                                } else {
                                    Icon(
                                        Icons.Default.Send,
                                        contentDescription = "Send",
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            reverseLayout = false,
            contentPadding = PaddingValues(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(messages) { message ->
                var isMessagePlaying by remember(message.id) { mutableStateOf(false) }
                
                // Track if this specific message is playing
                LaunchedEffect(voiceManager.isSpeaking, message.id) {
                    isMessagePlaying = voiceManager.isSpeaking && !message.isUser
                }
                
                MessageBubble(
                    message, 
                    character.avatarUrl,
                    character.name,
                    onPlayVoice = if (!message.isUser) {
                        { 
                            if (voiceManager.isSpeaking) {
                                voiceManager.stopSpeaking()
                            } else {
                                voiceManager.speak(message.text, character.gender)
                            }
                        }
                    } else null,
                    isPlaying = isMessagePlaying
                )
            }
        }
    }
    }
}

@Composable
fun MessageBubble(
    message: CineTalkMessage, 
    characterAvatarUrl: String,
    characterName: String,
    onPlayVoice: (() -> Unit)? = null,
    isPlaying: Boolean = false
) {
    val isUser = message.isUser
    var isVisible by remember { mutableStateOf(false) }
    
    // Animation for message appearance
    LaunchedEffect(Unit) {
        isVisible = true
    }
    
    // Animated scale and opacity
    val scale by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0.8f,
        animationSpec = spring(
            dampingRatio = 0.7f,
            stiffness = 300f
        ),
        label = "messageScale"
    )
    
    val alpha by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = tween(300),
        label = "messageAlpha"
    )
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                this.alpha = alpha
            },
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        if (!isUser) {
            // Enhanced character avatar with glow
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .align(Alignment.Bottom)
                    .shadow(
                        elevation = 6.dp,
                        shape = CircleShape,
                        spotColor = Color(0xFFE50914).copy(alpha = 0.4f)
                    )
            ) {
                AsyncImage(
                    model = characterAvatarUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFFE50914).copy(alpha = 0.2f),
                                    Color.Transparent
                                )
                            )
                        ),
                    contentScale = ContentScale.Crop
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
        }

        Column(
            horizontalAlignment = if (isUser) Alignment.End else Alignment.Start,
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            // Character name for non-user messages
            if (!isUser) {
                Text(
                    text = characterName,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Gray.copy(alpha = 0.8f),
                    modifier = Modifier.padding(bottom = 4.dp, start = 4.dp)
                )
            }
            
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
            ) {
                // Enhanced message bubble with gradient and shadow
                Box(
                    modifier = Modifier
                        .shadow(
                            elevation = if (isUser) 12.dp else 8.dp,
                            shape = RoundedCornerShape(
                                topStart = if (isUser) 20.dp else 4.dp,
                                topEnd = if (isUser) 4.dp else 20.dp,
                                bottomStart = if (isUser) 20.dp else 4.dp,
                                bottomEnd = if (isUser) 4.dp else 20.dp
                            ),
                            spotColor = if (isUser) 
                                Color(0xFFE50914).copy(alpha = 0.4f) else 
                                Color.Black.copy(alpha = 0.3f)
                        )
                        .background(
                            brush = if (isUser) {
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFFE50914),
                                        Color(0xFFFF5A5F)
                                    )
                                )
                            } else {
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFF2B2B2B),
                                        Color(0xFF252525)
                                    )
                                )
                            },
                            shape = RoundedCornerShape(
                                topStart = if (isUser) 20.dp else 4.dp,
                                topEnd = if (isUser) 4.dp else 20.dp,
                                bottomStart = if (isUser) 20.dp else 4.dp,
                                bottomEnd = if (isUser) 4.dp else 20.dp
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = message.text,
                        color = Color.White,
                        fontSize = 15.sp,
                        lineHeight = 20.sp
                    )
                }
                
                // Enhanced Voice play button for character messages
                if (!isUser && onPlayVoice != null) {
                    Spacer(modifier = Modifier.width(6.dp))
                    IconButton(
                        onClick = onPlayVoice,
                        modifier = Modifier
                            .size(36.dp)
                            .shadow(
                                elevation = if (isPlaying) 6.dp else 4.dp,
                                shape = CircleShape,
                                spotColor = if (isPlaying) 
                                    Color(0xFFE50914).copy(alpha = 0.4f) else 
                                    Color(0xFFE50914).copy(alpha = 0.3f)
                            )
                            .background(
                                color = if (isPlaying) 
                                    Color(0xFFE50914).copy(alpha = 0.25f) else 
                                    Color.White.copy(alpha = 0.12f),
                                shape = CircleShape
                            )
                    ) {
                        Icon(
                            if (isPlaying) Icons.Default.VolumeUp else Icons.Default.VolumeUp,
                            contentDescription = if (isPlaying) "Stop voice" else "Play voice",
                            tint = if (isPlaying) Color(0xFFE50914) else Color.Gray.copy(alpha = 0.8f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
        
        if (isUser) {
            Spacer(modifier = Modifier.width(50.dp))
        } else {
            Spacer(modifier = Modifier.width(50.dp))
        }
    }
}
