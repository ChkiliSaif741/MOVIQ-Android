package tn.esprit.MOVIQ.Views.CineTalk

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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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

import tn.esprit.MOVIQ.Views.Components.AuroraBackground

@Composable
fun CineTalkScreen(
    viewModel: CineTalkViewModel,
    onNavigateBack: () -> Unit
) {
    val characters by viewModel.characters.collectAsState()
    val selectedCharacter by viewModel.selectedCharacter.collectAsState()
    val messages by viewModel.messages.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        AuroraBackground()
        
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
                    containerColor = Color.Transparent,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        containerColor = Color.Transparent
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
                voiceManager.speak(lastMessage.text)
            }
        }
    }

    // Cleanup on dispose
    DisposableEffect(Unit) {
        onDispose {
            voiceManager.cleanup()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AsyncImage(
                            model = character.avatarUrl,
                            contentDescription = null,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(character.name, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text("Online", fontSize = 12.sp, color = Color.Green)
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        containerColor = Color.Transparent,
        bottomBar = {
            Column {
                // Voice recording indicator with audio level
                if (voiceManager.isRecording) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFE50914).copy(alpha = 0.8f))
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (voiceManager.recognizedText.isNotEmpty())
                                        voiceManager.recognizedText else "Listening...",
                                    color = Color.White,
                                    fontSize = 14.sp
                                )
                            }

                            // Audio level indicator
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Audio level bars
                                repeat(5) { index ->
                                    val barHeight = (8 + index * 4) * voiceManager.audioLevel.coerceIn(0f, 1f)
                                    Box(
                                        modifier = Modifier
                                            .width(4.dp)
                                            .height(barHeight.dp.coerceAtLeast(2.dp))
                                            .background(
                                                color = if (voiceManager.audioLevel > index * 0.2f)
                                                    Color.Green else Color.White.copy(alpha = 0.3f),
                                                shape = RoundedCornerShape(2.dp)
                                            )
                                            .padding(horizontal = 1.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (voiceManager.audioLevel < 0.1f)
                                        "Speak louder" else "Microphone active",
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1F1F1F).copy(alpha = 0.8f))
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Microphone button
                    IconButton(
                        onClick = {
                            if (voiceManager.isRecording) {
                                voiceManager.stopRecording()
                            } else {
                                // Check and request permission before starting recording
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
                            .size(48.dp)
                            .background(
                                color = if (voiceManager.isRecording)
                                    Color(0xFFE50914) else Color(0xFF2B2B2B),
                                shape = CircleShape
                            )
                    ) {
                        Icon(
                            if (voiceManager.isRecording) Icons.Default.Stop else Icons.Default.Mic,
                            contentDescription = if (voiceManager.isRecording) "Stop" else "Record",
                            tint = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = { Text("Type a message...", color = Color.Gray) },
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = Color(0xFF2B2B2B),
                            unfocusedContainerColor = Color(0xFF2B2B2B),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        maxLines = 3
                    )

                    // Voice toggle button
                    IconButton(
                        onClick = {
                            autoPlayVoice = !autoPlayVoice
                            if (!autoPlayVoice) {
                                voiceManager.stopSpeaking()
                            }
                        },
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            if (autoPlayVoice) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                            contentDescription = if (autoPlayVoice) "Voice On" else "Voice Off",
                            tint = if (autoPlayVoice) Color(0xFFE50914) else Color.Gray
                        )
                    }

                    IconButton(
                        onClick = {
                            if (inputText.isNotBlank()) {
                                onSendMessage(inputText)
                                inputText = ""
                            }
                        },
                        enabled = !isLoading && inputText.isNotBlank(),
                        modifier = Modifier
                            .size(48.dp)
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(Color(0xFFE50914), Color(0xFFFF5A5F))
                                ),
                                shape = CircleShape
                            )
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                Icons.Default.Send,
                                contentDescription = "Send",
                                tint = Color.White
                            )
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
                .padding(horizontal = 16.dp),
            reverseLayout = false,
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(messages) { message ->
                MessageBubble(
                    message,
                    character.avatarUrl,
                    onPlayVoice = if (!message.isUser) {
                        { voiceManager.speak(message.text) }
                    } else null
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun MessageBubble(
    message: CineTalkMessage,
    characterAvatarUrl: String,
    onPlayVoice: (() -> Unit)? = null
) {
    val isUser = message.isUser

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        if (!isUser) {
            AsyncImage(
                model = characterAvatarUrl,
                contentDescription = null,
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .align(Alignment.Bottom),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(8.dp))
        }

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .background(
                        color = if (isUser) Color(0xFFE50914) else Color(0xFF2B2B2B),
                        shape = RoundedCornerShape(
                            topStart = 16.dp,
                            topEnd = 16.dp,
                            bottomStart = if (isUser) 16.dp else 4.dp,
                            bottomEnd = if (isUser) 4.dp else 16.dp
                        )
                    )
                    .padding(12.dp)
                    .widthIn(max = 280.dp)
            ) {
                Text(
                    text = message.text,
                    color = Color.White,
                    fontSize = 16.sp
                )
            }

            // Voice play button for character messages
            if (!isUser && onPlayVoice != null) {
                Spacer(modifier = Modifier.width(4.dp))
                IconButton(
                    onClick = onPlayVoice,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        Icons.Default.VolumeUp,
                        contentDescription = "Play voice",
                        tint = Color(0xFFE50914),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}